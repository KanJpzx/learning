package com.kanjpz.meowski;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.RandomState;

/**
 * /climate - dumps exact worldgen climate values + biome + height at the
 * player's current position. Use this to calibrate terrain overrides instead
 * of eyeballing F3 - this gives the precise numbers the density functions
 * actually see.
 */
public class ClimateDebugCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("climate")
                .requires(source -> source.hasPermission(0)) // anyone can run it, singleplayer-friendly
                .executes(ClimateDebugCommand::run));
        // /biomecensus [radius]: which surface biomes this world makes around you, and how much of each
        dispatcher.register(Commands.literal("biomecensus")
                .requires(source -> source.hasPermission(0))
                .executes(ctx -> census(ctx, 3000))
                .then(Commands.argument("radius", com.mojang.brigadier.arguments.IntegerArgumentType.integer(256, 12000))
                        .executes(ctx -> census(ctx, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "radius")))));
    }

    /** Biomes that should exist in every big enough area; listed even when missing. */
    private static final String[] WATCH = {
            "plains", "forest", "flower_forest", "birch_forest", "old_growth_birch_forest", "dark_forest", "taiga",
            "meowskis:pine_forest", "old_growth_pine_taiga", "old_growth_spruce_taiga", "meadow", "cherry_grove",
            "windswept_hills", "windswept_forest", "grove", "snowy_slopes", "jagged_peaks", "frozen_peaks",
            "snowy_plains", "snowy_taiga", "swamp", "mangrove_swamp", "jungle", "sparse_jungle", "bamboo_jungle",
            "savanna", "savanna_plateau", "desert", "badlands", "eroded_badlands", "beach", "river"};

    /**
     * Samples the surface biome on a grid (every 64 blocks) in a square around the player, at the estimated ground
     * height, through the real biome source (so all our biome rules apply), and prints the share of each biome.
     */
    private static int census(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx, int radius) {
        ServerLevel level = ctx.getSource().getLevel();
        BlockPos center = BlockPos.containing(ctx.getSource().getPosition());
        Climate.Sampler sampler = level.getChunkSource().randomState().sampler();
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        java.util.Map<String, Integer> counts = new java.util.HashMap<>();
        int total = 0, step = 64;
        long start = System.currentTimeMillis();
        for (int x = center.getX() - radius; x <= center.getX() + radius; x += step) {
            for (int z = center.getZ() - radius; z <= center.getZ() + radius; z += step) {
                int qx = QuartPos.fromBlock(x), qz = QuartPos.fromBlock(z);
                double y = com.kanjpz.meowski.worldgen.biome.FloodedLand.estimatedSurface(qx, qz, sampler);
                String name = source.getNoiseBiome(qx, QuartPos.fromBlock((int) Math.max(63, y)), qz, sampler)
                        .unwrapKey().map(k -> k.location().toString().replace("minecraft:", "")).orElse("?");
                counts.merge(name, 1, Integer::sum);
                total++;
            }
        }
        final int all = total;
        var log = org.slf4j.LoggerFactory.getLogger("meowski-census");
        String head = String.format(java.util.Locale.ROOT, "Biome census, %d blocks around %d %d (%d samples, %d s):",
                radius, center.getX(), center.getZ(), all, (System.currentTimeMillis() - start) / 1000);
        ctx.getSource().sendSuccess(() -> Component.literal(head), false);
        log.info(head);
        StringBuilder line = new StringBuilder();
        for (var e : counts.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).toList()) {
            line.append(String.format(java.util.Locale.ROOT, "%s %.1f%%, ", e.getKey(), 100.0 * e.getValue() / all));
        }
        StringBuilder missing = new StringBuilder();
        for (String w : WATCH) if (!counts.containsKey(w)) missing.append(w).append(", ");
        String found = line.toString(), lost = "MISSING: " + (missing.isEmpty() ? "none" : missing.toString());
        ctx.getSource().sendSuccess(() -> Component.literal(found), false);
        ctx.getSource().sendSuccess(() -> Component.literal(lost), false);
        log.info(found);
        log.info(lost);
        return 1;
    }

    private static int run(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx) {
        ServerPlayer player;
        try {
            player = ctx.getSource().getPlayerOrException();
        } catch (Exception e) {
            ctx.getSource().sendFailure(Component.literal("Run this as a player, not from console."));
            return 0;
        }

        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();

        RandomState randomState = level.getChunkSource().randomState();
        Climate.Sampler sampler = randomState.sampler();

        Climate.TargetPoint target = sampler.sample(
                QuartPos.fromBlock(pos.getX()),
                QuartPos.fromBlock(pos.getY()),
                QuartPos.fromBlock(pos.getZ()));

        double continentalness = Climate.unquantizeCoord(target.continentalness());
        double erosion = Climate.unquantizeCoord(target.erosion());
        double temperature = Climate.unquantizeCoord(target.temperature());
        double humidity = Climate.unquantizeCoord(target.humidity());
        double weirdness = Climate.unquantizeCoord(target.weirdness());
        double depth = Climate.unquantizeCoord(target.depth());

        var biomeHolder = level.getBiome(pos);
        String biomeName = biomeHolder.unwrapKey()
                .map(k -> k.location().toString())
                .orElse("unknown");

        int surfaceY = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,
                pos.getX(), pos.getZ());

        String msg = String.format(
                "biome=%s | group=%s | feetY=%d | surfaceY=%d | estSurfaceY=%.1f | %s || C=%.4f E=%.4f T=%.4f H=%.4f W=%.4f D=%.4f",
                biomeName,
                com.kanjpz.meowski.worldgen.biome.MeowskiBiomeBuilder.groupName(
                        com.kanjpz.meowski.worldgen.biome.MeowskiBiomeBuilder.groupAt((float) temperature, (float) humidity)),
                pos.getY(), surfaceY,
                com.kanjpz.meowski.worldgen.biome.FloodedLand.estimatedSurface(
                        QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getZ()), sampler),
                com.kanjpz.meowski.worldgen.biome.ElevationBiomes.debug(
                        QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getZ()), sampler),
                continentalness, erosion, temperature, humidity, weirdness, depth);

        ctx.getSource().sendSuccess(() -> Component.literal(msg), false);
        // Dry continent: is this spot on one, which slice, how far in / out of the coast
        double dryX = com.kanjpz.meowski.worldgen.density.DryContinentMap.active("dry_x", pos.getX(), pos.getZ(), -9);
        int slice = com.kanjpz.meowski.worldgen.biome.DryBiomes.slice(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getZ()));
        String dry = dryX <= -9 ? "dry continent: NOT ACTIVE (bug)" : String.format(java.util.Locale.ROOT,
                "dry continent: %s | %s ~%d blocks | land=%.3f warm=%.2f",
                slice < 0 ? "no" : "YES, " + new String[]{"badlands", "desert", "savanna"}[slice] + " slice",
                dryX >= 0 ? "inland" : "past the coast", Math.round(Math.abs(dryX) * 2000),
                com.kanjpz.meowski.worldgen.density.DryContinentMap.active("land", pos.getX(), pos.getZ(), 0),
                com.kanjpz.meowski.worldgen.density.DryContinentMap.active("warm", pos.getX(), pos.getZ(), 0));
        ctx.getSource().sendSuccess(() -> Component.literal(dry), false);
        org.slf4j.LoggerFactory.getLogger("meowski-climate").info(dry);
        // also dump to the log so it's easy to copy/paste later without chat truncation
        org.slf4j.LoggerFactory.getLogger("meowski-climate").info(msg);
        return 1;
    }
}
