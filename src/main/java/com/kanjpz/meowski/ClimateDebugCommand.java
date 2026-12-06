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
import net.minecraft.world.level.levelgen.DensityFunction;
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
        // /landcensus [radius]: how much land vs ocean (vs rivers / lakes) the world makes, by distance rings
        dispatcher.register(Commands.literal("landcensus")
                .requires(source -> source.hasPermission(0))
                .executes(ctx -> { landCensus(ctx.getSource().getLevel(), BlockPos.containing(ctx.getSource().getPosition()), 16000,
                        m -> ctx.getSource().sendSuccess(() -> Component.literal(m), false)); return 1; })
                .then(Commands.argument("radius", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1000, 40000))
                        .executes(ctx -> { landCensus(ctx.getSource().getLevel(), BlockPos.containing(ctx.getSource().getPosition()),
                                com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "radius"),
                                m -> ctx.getSource().sendSuccess(() -> Component.literal(m), false)); return 1; })));
        dispatcher.register(Commands.literal("biomecensus")
                .requires(source -> source.hasPermission(0))
                .executes(ctx -> census(ctx, 3000))
                .then(Commands.argument("radius", com.mojang.brigadier.arguments.IntegerArgumentType.integer(256, 12000))
                        .executes(ctx -> census(ctx, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "radius")))));
    }

    /**
     * /finddry [radius]: fast finder for the Dry areas (badlands / desert / savanna). /locate biome runs the whole terrain + biome lookup every
     * 32 blocks (very slow far out); this only asks the climate (DryBiomes.slice) every
     * 128 blocks, and prints the nearest badlands / desert / savanna area with a click-to-teleport.
     */
    public static void registerFindDry(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("finddry")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> findDry(ctx, 16000))
                .then(Commands.argument("radius", com.mojang.brigadier.arguments.IntegerArgumentType.integer(512, 40000))
                        .executes(ctx -> findDry(ctx, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "radius")))));
        // /findfrozen [radius]: same idea for the Frozen group (climate temperature row 0), land only
        dispatcher.register(Commands.literal("findfrozen")
                .requires(source -> source.hasPermission(2))
                .executes(ctx -> findFrozen(ctx, 16000))
                .then(Commands.argument("radius", com.mojang.brigadier.arguments.IntegerArgumentType.integer(512, 40000))
                        .executes(ctx -> findFrozen(ctx, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "radius")))));
    }

    /** Nearest land spot in the Frozen group: only the climate temperature + estimated ground, every 128 blocks. */
    private static int findFrozen(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx, int radius) {
        ServerLevel level = ctx.getSource().getLevel();
        BlockPos c = BlockPos.containing(ctx.getSource().getPosition());
        Climate.Sampler sampler = level.getChunkSource().randomState().sampler();
        long best = Long.MAX_VALUE;
        int[] at = null;
        int step = 128, land = 0, frozenSea = 0;
        long start = System.currentTimeMillis();
        for (int dx = -radius; dx <= radius; dx += step) {
            for (int dz = -radius; dz <= radius; dz += step) {
                long d2 = (long) dx * dx + (long) dz * dz;
                if (d2 > (long) radius * radius) continue;
                int x = c.getX() + dx, z = c.getZ() + dz;
                float t = (float) sampler.temperature().compute(new DensityFunction.SinglePointContext(x, 0, z));
                if (com.kanjpz.meowski.worldgen.biome.MeowskiBiomeBuilder.temperatureIndex(t) != 0) continue;
                if (com.kanjpz.meowski.worldgen.biome.FloodedLand.estimatedSurface(
                        QuartPos.fromBlock(x), QuartPos.fromBlock(z), sampler) < 64) {
                    frozenSea++;
                    continue;
                }
                land++;
                if (d2 < best) {
                    best = d2;
                    at = new int[]{x, z};
                }
            }
        }
        long ms = System.currentTimeMillis() - start;
        int area = land, sea = frozenSea;
        ctx.getSource().sendSuccess(() -> Component.literal("Frozen search, " + radius + " blocks (" + ms + " ms): "
                + area + " land samples, " + sea + " frozen sea samples"), false);
        if (at == null) {
            ctx.getSource().sendSuccess(() -> Component.literal("  Frozen land: none in range"), false);
            return 1;
        }
        int x = at[0], z = at[1], dist = (int) Math.sqrt(best);
        Component line = Component.literal("  Frozen land: " + x + " ~ " + z + " (" + dist + " blocks) [click to tp]")
                .withStyle(st -> st.withColor(net.minecraft.ChatFormatting.AQUA)
                        .withClickEvent(new net.minecraft.network.chat.ClickEvent(
                                net.minecraft.network.chat.ClickEvent.Action.SUGGEST_COMMAND, "/tp @s " + x + " 200 " + z)));
        ctx.getSource().sendSuccess(() -> line, false);
        return 1;
    }

    private static int findDry(com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx, int radius) {
        ServerLevel level = ctx.getSource().getLevel();
        BlockPos c = BlockPos.containing(ctx.getSource().getPosition());
        Climate.Sampler sampler = level.getChunkSource().randomState().sampler();
        String[] names = {"badlands region", "desert", "savanna"}; // DryBiomes.slice: 0 badlands, 1 desert, 2 savanna
        long[] best = {Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE};
        int[][] at = new int[3][];
        int step = 128;
        long start = System.currentTimeMillis();
        for (int dx = -radius; dx <= radius; dx += step) {
            for (int dz = -radius; dz <= radius; dz += step) {
                long d2 = (long) dx * dx + (long) dz * dz;
                if (d2 > (long) radius * radius) continue;
                int x = c.getX() + dx, z = c.getZ() + dz;
                int s = com.kanjpz.meowski.worldgen.biome.DryBiomes.slice(QuartPos.fromBlock(x), QuartPos.fromBlock(z), sampler);
                // land only (a Dry climate over the sea is just warm ocean)
                if (s >= 0 && d2 < best[s] && com.kanjpz.meowski.worldgen.biome.FloodedLand.estimatedSurface(
                        QuartPos.fromBlock(x), QuartPos.fromBlock(z), sampler) >= 64) {
                    best[s] = d2;
                    at[s] = new int[]{x, z};
                }
            }
        }
        long ms = System.currentTimeMillis() - start;
        ctx.getSource().sendSuccess(() -> Component.literal("Dry area search, " + radius + " blocks (" + ms + " ms):"), false);
        for (int i = 0; i < 3; i++) {
            if (at[i] == null) {
                String n = names[i];
                ctx.getSource().sendSuccess(() -> Component.literal("  " + n + ": none in range"), false);
                continue;
            }
            int x = at[i][0], z = at[i][1], dist = (int) Math.sqrt(best[i]);
            Component line = Component.literal("  " + names[i] + ": " + x + " ~ " + z + " (" + dist + " blocks) [click to tp]")
                    .withStyle(st -> st.withColor(net.minecraft.ChatFormatting.GREEN)
                            .withClickEvent(new net.minecraft.network.chat.ClickEvent(
                                    net.minecraft.network.chat.ClickEvent.Action.SUGGEST_COMMAND, "/tp @s " + x + " 200 " + z)));
            ctx.getSource().sendSuccess(() -> line, false);
        }
        return 1;
    }

    private static boolean treeLogged;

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
    /** Land / ocean / inland-water share on a 128-block grid (estimated ground + the biome there), per distance ring. */
    public static void landCensus(ServerLevel level, BlockPos center, int radius, java.util.function.Consumer<String> out) {
        Climate.Sampler sampler = level.getChunkSource().randomState().sampler();
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        int[] rings = {2000, 5000, 10000, 20000, 40000};
        long[][] n = new long[rings.length][4]; // land, ocean, deep ocean, inland water
        int step = radius > 20000 ? 256 : 128;
        long start = System.currentTimeMillis();
        for (int dx = -radius; dx <= radius; dx += step) for (int dz = -radius; dz <= radius; dz += step) {
            long d2 = (long) dx * dx + (long) dz * dz;
            if (d2 > (long) radius * radius) continue;
            int x = center.getX() + dx, z = center.getZ() + dz, qx = QuartPos.fromBlock(x), qz = QuartPos.fromBlock(z);
            double y = com.kanjpz.meowski.worldgen.biome.FloodedLand.estimatedSurface(qx, qz, sampler);
            var biome = source.getNoiseBiome(qx, QuartPos.fromBlock((int) Math.max(63, y)), qz, sampler);
            int kind;
            if (biome.is(net.minecraft.tags.BiomeTags.IS_OCEAN)) kind = biome.is(net.minecraft.tags.BiomeTags.IS_DEEP_OCEAN) ? 2 : 1;
            else kind = y < 63 ? 3 : 0;
            double d = Math.sqrt(d2);
            for (int r = 0; r < rings.length; r++) if (d <= rings[r]) { n[r][kind]++; break; }
        }
        String head = String.format(java.util.Locale.ROOT, "Land census, %d blocks around %d %d, every %d blocks (%d s):",
                radius, center.getX(), center.getZ(), step, (System.currentTimeMillis() - start) / 1000);
        var log = org.slf4j.LoggerFactory.getLogger("meowski-census");
        out.accept(head); log.info(head);
        long[] tot = new long[4];
        int from = 0;
        for (int r = 0; r < rings.length && from < radius; r++) {
            long all = n[r][0] + n[r][1] + n[r][2] + n[r][3];
            for (int k = 0; k < 4; k++) tot[k] += n[r][k];
            if (all > 0) { String m = ringLine(from + "-" + Math.min(rings[r], radius), n[r], all); out.accept(m); log.info(m); }
            from = rings[r];
        }
        String m = ringLine("ALL", tot, tot[0] + tot[1] + tot[2] + tot[3]);
        out.accept(m); log.info(m);
    }
    /** River water widths: at river-biome points below sea level on land, the shortest water chord through the point
     *  over 16 directions (= the width across the river), from the estimated ground (4-block steps). */
    public static void riverWidths(ServerLevel level, BlockPos center, int radius, java.util.function.Consumer<String> out) {
        Climate.Sampler sampler = level.getChunkSource().randomState().sampler();
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        var fl = com.kanjpz.meowski.worldgen.biome.FloodedLand.class;
        java.util.List<Integer> widths = new java.util.ArrayList<>();
        long start = System.currentTimeMillis();
        for (int dx = -radius; dx <= radius; dx += 96) for (int dz = -radius; dz <= radius; dz += 96) {
            int x = center.getX() + dx, z = center.getZ() + dz;
            if (water(x, z, sampler) == false) continue;
            double cont = sampler.continentalness().compute(new DensityFunction.SinglePointContext(x, 0, z));
            if (cont < -0.12) continue;
            if (!source.getNoiseBiome(QuartPos.fromBlock(x), 15, QuartPos.fromBlock(z), sampler).is(net.minecraft.tags.BiomeTags.IS_RIVER)) continue;
            int best = Integer.MAX_VALUE; double bestA = 0;
            for (int d = 0; d < 16; d++) {
                double a = Math.PI * d / 16, ux = Math.cos(a), uz = Math.sin(a);
                int len = 0;
                for (int sgn = -1; sgn <= 1; sgn += 2)
                    for (int t = 4; t <= 200; t += 4) {
                        if (!water((int) Math.round(x + sgn * ux * t), (int) Math.round(z + sgn * uz * t), sampler)) break;
                        len += 4;
                    }
                if (len + 4 < best) { best = len + 4; bestA = a; }
            }
            if (best < 400) widths.add(best);
            if (best < 400 && best < 40 && System.getenv("MEOWSKIS_AUTORIVERS") != null) {
                double sideMax = 0;
                for (int d = 0; d < 16; d += 4) { double a = Math.PI * d / 16;
                    for (int sgn = -1; sgn <= 1; sgn += 2) sideMax = Math.max(sideMax, com.kanjpz.meowski.worldgen.biome.FloodedLand.estimatedSurface(
                            QuartPos.fromBlock((int) (x + sgn * Math.cos(a) * 60)), QuartPos.fromBlock((int) (z + sgn * Math.sin(a) * 60)), sampler)); }
                DensityFunction.SinglePointContext pc = new DensityFunction.SinglePointContext(x, 0, z);
                org.slf4j.LoggerFactory.getLogger("meowski-census").info(String.format(java.util.Locale.ROOT, "narrow %d at %d %d: C %.3f, highest ground 60 out %.0f | river_dist %.1f rel %.1f ridge %.4f", best, x, z, cont, sideMax, wired(level, "border/river_dist").compute(pc), wired(level, "border/river_rel").compute(pc), wired(level, "tectonic:__constants/noise/ridge").compute(pc)));
                StringBuilder prof = new StringBuilder("   across:");
                for (int t = -48; t <= 48; t += 8) { int px = (int) Math.round(x + Math.cos(bestA) * t), pz = (int) Math.round(z + Math.sin(bestA) * t); var c2 = new DensityFunction.SinglePointContext(px, 0, pz);
                    prof.append(String.format(java.util.Locale.ROOT, " [%d: rel %.0f Y%.0f]", t, wired(level, "border/river_rel").compute(c2), com.kanjpz.meowski.worldgen.biome.FloodedLand.estimatedSurface(QuartPos.fromBlock(px), QuartPos.fromBlock(pz), sampler))); }
                org.slf4j.LoggerFactory.getLogger("meowski-census").info(prof.toString());
                org.slf4j.LoggerFactory.getLogger("meowski-census").info(String.format(java.util.Locale.ROOT, "   offset/final %.3f (Y%.0f) | raw_continents %.3f | badlands_mask %.2f | est Y%.1f", wired(level, "tectonic:terrain_spline/offset/final").compute(pc), 128 * (1 + wired(level, "tectonic:terrain_spline/offset/final").compute(pc)), wired(level, "tectonic:noise/raw_continents").compute(pc), wired(level, "border/badlands_mask").compute(pc), com.kanjpz.meowski.worldgen.biome.FloodedLand.estimatedSurface(QuartPos.fromBlock(x), QuartPos.fromBlock(z), sampler)));
            }
        }
        java.util.Collections.sort(widths);
        var log = org.slf4j.LoggerFactory.getLogger("meowski-census");
        String m;
        if (widths.isEmpty()) m = "River widths: no river points found";
        else {
            int n = widths.size(), under40 = 0, over60 = 0;
            for (int w : widths) { if (w < 40) under40++; if (w > 60) over60++; }
            m = String.format(java.util.Locale.ROOT, "River widths (%d points, %d s): p10 %d  p25 %d  median %d  p75 %d  p90 %d | under 40: %.0f%%, over 60: %.0f%%",
                    n, (System.currentTimeMillis() - start) / 1000, widths.get(n / 10), widths.get(n / 4), widths.get(n / 2),
                    widths.get(n * 3 / 4), widths.get(n * 9 / 10), 100.0 * under40 / n, 100.0 * over60 / n);
        }
        out.accept(m); log.info(m);
    }
    private static final java.util.Map<String, DensityFunction> WIRED = new java.util.HashMap<>();
    private static DensityFunction wired(ServerLevel level, String id) {
        return WIRED.computeIfAbsent(id, k -> {
            var rs = level.getChunkSource().randomState();
            var loc = k.contains(":") ? net.minecraft.resources.ResourceLocation.parse(k) : net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("meowskis", k);
            return level.registryAccess().registryOrThrow(Registries.DENSITY_FUNCTION).get(loc).mapAll(new DensityFunction.Visitor() {
                public DensityFunction apply(DensityFunction f) { return f; }
                public DensityFunction.NoiseHolder visitNoise(DensityFunction.NoiseHolder h) {
                    return new DensityFunction.NoiseHolder(h.noiseData(), rs.getOrCreateNoise(h.noiseData().unwrapKey().orElseThrow()));
                }
            });
        });
    }
    private static boolean water(int x, int z, Climate.Sampler sampler) {
        return com.kanjpz.meowski.worldgen.biome.FloodedLand.estimatedSurface(QuartPos.fromBlock(x), QuartPos.fromBlock(z), sampler) < 62.5;
    }

    private static String ringLine(String name, long[] c, long all) {
        return String.format(java.util.Locale.ROOT, "  %s: land %.1f%% | ocean %.1f%% (shallow %.1f%%, deep %.1f%%) | rivers/lakes %.1f%%",
                name, 100.0 * c[0] / all, 100.0 * (c[1] + c[2]) / all, 100.0 * c[1] / all, 100.0 * c[2] / all, 100.0 * c[3] / all);
    }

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
        // Dry region (v13): the hot + dry core of the climate; area from the dry_split noise (DryBiomes)
        int slice = com.kanjpz.meowski.worldgen.biome.DryBiomes.slice(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getZ()), sampler);
        double dryX = com.kanjpz.meowski.worldgen.biome.DryBiomes.dryX(pos.getX(), pos.getZ(), sampler);
        String dry = String.format(java.util.Locale.ROOT, "dry region: %s | dry_x=%.3f (> 0 = Dry; 0.1 = ~740 blocks)",
                slice < 0 ? "no" : "YES, " + new String[]{"badlands region", "savanna-desert region, desert side", "savanna-desert region, savanna side"}[slice], dryX);
        if (!treeLogged) {
            treeLogged = true;
            String tree = sampler.temperature().toString();
            org.slf4j.LoggerFactory.getLogger("meowski-climate").info("temperature function tree: {}",
                    tree.length() > 6000 ? tree.substring(0, 6000) + "..." : tree);
        }
        ctx.getSource().sendSuccess(() -> Component.literal(dry), false);
        org.slf4j.LoggerFactory.getLogger("meowski-climate").info(dry);
        // also dump to the log so it's easy to copy/paste later without chat truncation
        org.slf4j.LoggerFactory.getLogger("meowski-climate").info(msg);
        return 1;
    }
}
