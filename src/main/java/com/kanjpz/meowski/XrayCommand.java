package com.kanjpz.meowski;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * {@code /xray [radius]} (operators only, permission level 2): a cheat to check the ore generation (2026-11-30).
 * <p>
 * No rendering hooks (Sodium + Iris break those): the server sends ONLY the user glowing block display "ghost" copies
 * of the ores around them. The glow outline shows through walls, coloured per ore. They are packet-only entities,
 * never added to the world, so other players don't see them and nothing is saved.
 * <p>
 * While it's on, everyone on the server is told "X-ray activated: NAME is using it" when it's turned on, then again
 * after 30 and 60 seconds (3 messages). Run {@code /xray} again to turn it off.
 */
public final class XrayCommand {
    private XrayCommand() {
    }

    /** Default / max scan radius (blocks) and the most ghosts shown at once (nearest first). */
    private static final int DEFAULT_RADIUS = 32, MAX_RADIUS = 128, MAX_GHOSTS = 2500;
    /** Rescan every this many ticks (3 seconds). */
    private static final int REFRESH_TICKS = 60;
    /** Announcement: this many messages, this many ticks apart (30 seconds). */
    private static final int ANNOUNCE_COUNT = 3, ANNOUNCE_TICKS = 600;

    private static final class Session {
        final int radius;
        final long startTick;
        int announced;
        /** Ore position -> ghost entity id currently shown to the player. */
        final Map<BlockPos, Integer> ghosts = new HashMap<>();

        Session(int radius, long startTick) {
            this.radius = radius;
            this.startTick = startTick;
        }
    }

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("xray")
                .requires(src -> src.hasPermission(2))
                .executes(ctx -> toggle(ctx.getSource(), DEFAULT_RADIUS))
                .then(Commands.argument("radius", IntegerArgumentType.integer(4, MAX_RADIUS))
                        .executes(ctx -> toggle(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "radius")))));
    }

    /** Hook the tick + logout listeners (call once from the mod constructor). */
    public static void init() {
        NeoForge.EVENT_BUS.addListener(XrayCommand::onServerTick);
        NeoForge.EVENT_BUS.addListener(XrayCommand::onLogout);
    }

    private static int toggle(CommandSourceStack src, int radius) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = src.getPlayerOrException();
        Session old = SESSIONS.remove(player.getUUID());
        if (old != null) {
            clear(player, old);
            src.sendSuccess(() -> Component.literal("X-ray off").withStyle(ChatFormatting.GRAY), false);
            return 0;
        }
        SESSIONS.put(player.getUUID(), new Session(radius, src.getServer().getTickCount()));
        src.sendSuccess(() -> Component.literal("X-ray on (radius " + radius + "), /xray again to turn it off")
                .withStyle(ChatFormatting.GRAY), false);
        return 1;
    }

    private static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        SESSIONS.remove(e.getEntity().getUUID());
    }

    private static void onServerTick(ServerTickEvent.Post e) {
        if (SESSIONS.isEmpty()) return;
        MinecraftServer server = e.getServer();
        long now = server.getTickCount();
        for (Map.Entry<UUID, Session> entry : SESSIONS.entrySet()) {
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) continue;
            Session s = entry.getValue();
            long age = now - s.startTick;
            // announcements: at 0s, 30s, 60s
            if (s.announced < ANNOUNCE_COUNT && age >= (long) s.announced * ANNOUNCE_TICKS) {
                s.announced++;
                server.getPlayerList().broadcastSystemMessage(Component.literal("X-ray activated: ")
                        .withStyle(ChatFormatting.RED)
                        .append(Component.literal(player.getGameProfile().getName()).withStyle(ChatFormatting.YELLOW))
                        .append(Component.literal(" is using it").withStyle(ChatFormatting.RED)), false);
            }
            if (age % REFRESH_TICKS == 0) refresh(player, s);
        }
    }

    /** Rescan round the player: remove ghosts that are gone / out of range, add new ones. */
    private static void refresh(ServerPlayer player, Session s) {
        ServerLevel level = player.serverLevel();
        BlockPos c = player.blockPosition();
        int r = s.radius;
        // Scan per 16x16x16 section: a section's palette says whether it can hold an ore at all, so sections without
        // ores (almost all of them) are skipped without looking at a single block. Fast enough for radius 128.
        List<Map.Entry<BlockPos, BlockState>> hits = new java.util.ArrayList<>();
        long r2 = (long) r * r;
        int minSecY = Math.max(level.getMinSection(), (c.getY() - r) >> 4);
        int maxSecY = Math.min(level.getMaxSection() - 1, (c.getY() + r) >> 4);
        for (int cx = (c.getX() - r) >> 4; cx <= (c.getX() + r) >> 4; cx++) {
            for (int cz = (c.getZ() - r) >> 4; cz <= (c.getZ() + r) >> 4; cz++) {
                net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (int sy = minSecY; sy <= maxSecY; sy++) {
                    net.minecraft.world.level.chunk.LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(sy));
                    if (section.hasOnlyAir() || !section.maybeHas(st -> st.is(Tags.Blocks.ORES))) continue;
                    for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (!state.is(Tags.Blocks.ORES)) continue;
                        BlockPos pos = new BlockPos((cx << 4) + x, (sy << 4) + y, (cz << 4) + z);
                        if (pos.distSqr(c) > r2) continue;
                        hits.add(Map.entry(pos, state));
                    }
                }
            }
        }
        // keep the nearest ones if there are too many
        if (hits.size() > MAX_GHOSTS) {
            hits.sort(java.util.Comparator.comparingDouble(h -> h.getKey().distSqr(c)));
            hits = hits.subList(0, MAX_GHOSTS);
        }
        Map<BlockPos, BlockState> found = new HashMap<>();
        for (Map.Entry<BlockPos, BlockState> h : hits) found.put(h.getKey(), h.getValue());
        // remove ghosts whose ore is gone or out of range
        var gone = s.ghosts.entrySet().stream().filter(g -> !found.containsKey(g.getKey())).toList();
        if (!gone.isEmpty()) {
            player.connection.send(new ClientboundRemoveEntitiesPacket(gone.stream().mapToInt(Map.Entry::getValue).toArray()));
            gone.forEach(g -> s.ghosts.remove(g.getKey()));
        }
        // add new ghosts
        for (Map.Entry<BlockPos, BlockState> f : found.entrySet()) {
            if (s.ghosts.containsKey(f.getKey())) continue;
            s.ghosts.put(f.getKey(), sendGhost(player, level, f.getKey(), f.getValue()));
        }
    }

    private static void clear(ServerPlayer player, Session s) {
        if (!s.ghosts.isEmpty()) {
            player.connection.send(new ClientboundRemoveEntitiesPacket(s.ghosts.values().stream().mapToInt(Integer::intValue).toArray()));
        }
        s.ghosts.clear();
    }

    /** Sends one glowing block display (only to this player); returns its entity id. */
    private static int sendGhost(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
        Display.BlockDisplay ghost = new Display.BlockDisplay(EntityType.BLOCK_DISPLAY, level);
        CompoundTag tag = new CompoundTag();
        tag.put("block_state", NbtUtils.writeBlockState(state));
        tag.putBoolean("Glowing", true);
        tag.putInt("glow_color_override", colour(state.getBlock()));
        CompoundTag bright = new CompoundTag();
        bright.putInt("sky", 15);
        bright.putInt("block", 15);
        tag.put("brightness", bright);
        // a hair bigger than the block, so it doesn't flicker against the real one
        CompoundTag tf = new CompoundTag();
        tf.put("translation", floats(-0.005f, -0.005f, -0.005f));
        tf.put("left_rotation", floats(0f, 0f, 0f, 1f));
        tf.put("scale", floats(1.01f, 1.01f, 1.01f));
        tf.put("right_rotation", floats(0f, 0f, 0f, 1f));
        tag.put("transformation", tf);
        tag.putFloat("view_range", 3.0f); // x64 = visible up to ~190 blocks, enough for radius 128
        ghost.load(tag);
        ghost.setPos(pos.getX(), pos.getY(), pos.getZ());
        player.connection.send(new ClientboundAddEntityPacket(ghost, 0, pos));
        List<SynchedEntityData.DataValue<?>> data = ghost.getEntityData().getNonDefaultValues();
        if (data != null) player.connection.send(new ClientboundSetEntityDataPacket(ghost.getId(), data));
        return ghost.getId();
    }

    private static ListTag floats(float... v) {
        ListTag list = new ListTag();
        for (float f : v) list.add(FloatTag.valueOf(f));
        return list;
    }

    /** Outline colour per ore (modded ores: white). */
    private static int colour(Block b) {
        if (b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE) return 0x4AEDD9;
        if (b == Blocks.GOLD_ORE || b == Blocks.DEEPSLATE_GOLD_ORE || b == Blocks.NETHER_GOLD_ORE) return 0xFFD700;
        if (b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE) return 0xD8AF93;
        if (b == Blocks.COPPER_ORE || b == Blocks.DEEPSLATE_COPPER_ORE) return 0xE0733C;
        if (b == Blocks.COAL_ORE || b == Blocks.DEEPSLATE_COAL_ORE) return 0x333333;
        if (b == Blocks.REDSTONE_ORE || b == Blocks.DEEPSLATE_REDSTONE_ORE) return 0xFF2020;
        if (b == Blocks.LAPIS_ORE || b == Blocks.DEEPSLATE_LAPIS_ORE) return 0x2850FF;
        if (b == Blocks.EMERALD_ORE || b == Blocks.DEEPSLATE_EMERALD_ORE) return 0x17DD62;
        if (b == Blocks.NETHER_QUARTZ_ORE) return 0xF0EBE0;
        return 0xFFFFFF;
    }
}
