package com.kanjpz.meowski.worldgen.biome;

import it.unimi.dsi.fastutil.longs.Long2DoubleLinkedOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.neoforged.neoforge.common.Tags;

/**
 * Land biomes on ground that ends up under water become a water biome.
 * <p>
 * The biome is picked from the climate, but the terrain height comes from Tectonic's terrain noise, so a land biome
 * (forest, plains, ...) can land on ground that's below sea level. That gives a flooded "forest": trees and mushrooms
 * in the water, and land structures (villages etc.) spawning on the lake. This checks the terrain's estimated surface
 * height and, if it's below sea level, uses river (frozen river in frozen climates) instead. Swamps and mangroves are
 * meant to be wet and are left alone, as are oceans, rivers, beaches, shores, mushroom fields and cave biomes.
 * <p>
 * Surface estimate: the overworld "depth" density function is a height gradient (1 at y=0, -1/128 per block) plus the
 * terrain offset, and the ground surface is roughly where depth = 0. So surface Y ~= 128 * depth(y = 0). It ignores
 * small 3D noise bumps, which is fine for spotting lakes.
 */
public final class FloodedLand {

    /** Sea level of the overworld. Ground estimated below this is under water. */
    private static final double SEA_LEVEL = 63.0;
    /** Small margin so shorelines that are just at sea level stay land. */
    private static final double MARGIN = 1.0;
    /** Ground below this is real sea floor (not a shallow lake / river bed). */
    private static final double SEA_FLOOR = 50.0;
    /** Swamp / mangrove ground deeper than this is open sea floor: it becomes the ocean. Kept well below sea level,
     *  because Tectonic's wetland terrain sits a few blocks under water and must stay swamp. */
    private static final double WETLAND_MIN = 52.0;

    private static final ThreadLocal<Long2DoubleLinkedOpenHashMap> SURFACE_CACHE = ThreadLocal.withInitial(() -> {
        Long2DoubleLinkedOpenHashMap map = new Long2DoubleLinkedOpenHashMap();
        map.defaultReturnValue(Double.NaN);
        return map;
    });
    private static final int CACHE_SIZE = 1024;

    private FloodedLand() {
    }

    /**
     * @param picked     the biome the climate picked
     * @param river      the river biome holder
     * @param frozenRiver the frozen river biome holder
     */
    public static Holder<Biome> fix(Holder<Biome> picked, int quartX, int quartZ, Climate.Sampler sampler,
                                    java.util.Map<ResourceKey<Biome>, Holder<Biome>> biomes) {
        Holder<Biome> river = biomes.get(Biomes.RIVER), frozenRiver = biomes.get(Biomes.FROZEN_RIVER);
        if (river == null) return picked;
        if (isWetland(picked)) {
            // swamps / mangroves may stand in shallow water, but not out on real sea floor ("swamp in the ocean")
            if (estimatedSurface(quartX, quartZ, sampler) >= WETLAND_MIN) return picked;
            Holder<Biome> ocean = biomes.get(oceanFor(sampler, quartX, quartZ));
            return ocean != null ? ocean : picked;
        }
        if (isWaterFriendly(picked)) return picked;
        if (estimatedSurface(quartX, quartZ, sampler) >= SEA_LEVEL - MARGIN) return picked;
        // small ponds keep their land biome (trees already skip water): only big open water becomes river / sea,
        // otherwise every little pond in a forest turned into a river patch
        if (!largeWater(quartX, quartZ, sampler)) return picked;
        // shallow water next to the open sea (a coast sloping into the water, the shallows round an island) is sea,
        // not a river: otherwise every coast got a river strip between the land and the ocean
        if (nearSea(quartX, quartZ, sampler)) {
            Holder<Biome> ocean = biomes.get(oceanFor(sampler, quartX, quartZ));
            if (ocean != null) return ocean;
        }
        if (isFrozen(picked) && frozenRiver != null) return frozenRiver;
        // big standalone water on land: river biome (2026-12-05: the meowskis:lake biome was removed, user request)
        return river;
    }

    /** How far out (in quarts, 4 blocks each) the size check looks: 6 quarts = 24 blocks. */
    private static final int LARGE_WATER_RADIUS = 6;
    /** How many of the 8 probes must also be under water for this to count as a big lake, not a pond. */
    private static final int LARGE_WATER_HITS = 6;

    /** True when the water here is big: most points ~24 blocks away in 8 directions are also below sea level. */
    private static boolean largeWater(int quartX, int quartZ, Climate.Sampler sampler) {
        int r = LARGE_WATER_RADIUS, d = (int) Math.round(r * 0.7071);
        int[][] dirs = {{r, 0}, {-r, 0}, {0, r}, {0, -r}, {d, d}, {d, -d}, {-d, d}, {-d, -d}};
        int hits = 0;
        for (int i = 0; i < dirs.length; i++) {
            if (estimatedSurface(quartX + dirs[i][0], quartZ + dirs[i][1], sampler) < SEA_LEVEL - MARGIN) hits++;
            if (hits >= LARGE_WATER_HITS) return true;
            if (hits + (dirs.length - 1 - i) < LARGE_WATER_HITS) return false; // can't reach the threshold anymore
        }
        return false;
    }

    /** Continentalness below this is open sea (MeowskiBiomeBuilder's OCEAN band ends here; COAST starts). */
    private static final double SEA_CONTINENTALNESS = -0.19;

    /**
     * Open sea within ~128 blocks in any of 8 directions: real sea floor (well below sea level) AND sea by the climate.
     * 2026-12-05: the climate check is new. Our big rivers are dug ~10-15 blocks deep, so a river bed alone counted as
     * "sea floor" and the river (and the flooded land along it) became ocean: warm ocean in hot rivers.
     */
    private static boolean nearSea(int quartX, int quartZ, Climate.Sampler sampler) {
        for (int r = 16; r <= 32; r += 16) { // 64 and 128 blocks
            int d = (int) Math.round(r * 0.7071);
            int[][] dirs = {{r, 0}, {-r, 0}, {0, r}, {0, -r}, {d, d}, {d, -d}, {-d, d}, {-d, -d}};
            for (int[] o : dirs) {
                int qx = quartX + o[0], qz = quartZ + o[1];
                double c = sampler.continentalness().compute(new DensityFunction.SinglePointContext(
                        QuartPos.toBlock(qx), 0, QuartPos.toBlock(qz)));
                if (c < SEA_CONTINENTALNESS && estimatedSurface(qx, qz, sampler) < SEA_FLOOR) return true;
            }
        }
        return false;
    }

    /** The shallow ocean biome matching the climate here (same temperature rows as the builder's oceans). */
    private static ResourceKey<Biome> oceanFor(Climate.Sampler sampler, int quartX, int quartZ) {
        float t = (float) sampler.temperature().compute(new DensityFunction.SinglePointContext(
                QuartPos.toBlock(quartX), 0, QuartPos.toBlock(quartZ)));
        return oceanFor(MeowskiBiomeBuilder.temperatureIndex(t));
    }

    /** The shallow ocean biome for a temperature row (0 frozen .. 5 very hot). */
    public static ResourceKey<Biome> oceanFor(int temperatureRow) {
        return switch (temperatureRow) {
            case 0 -> Biomes.FROZEN_OCEAN;
            case 1 -> Biomes.COLD_OCEAN;
            case 2 -> Biomes.OCEAN;
            case 3 -> Biomes.LUKEWARM_OCEAN;
            default -> Biomes.WARM_OCEAN;
        };
    }

    /** Estimated ground surface Y of a quart column (cached per thread). */
    public static double estimatedSurface(int quartX, int quartZ, Climate.Sampler sampler) {
        long key = ((long) quartX << 32) | (quartZ & 0xFFFFFFFFL);
        Long2DoubleLinkedOpenHashMap cache = SURFACE_CACHE.get();
        double cached = cache.get(key);
        if (!Double.isNaN(cached)) return cached;

        // Tectonic caps the router depth: min(depth, 1.3) below y=32 and min(depth, 0.8) from y=32 up. A single sample
        // at y=0 can't see ground above ~166, so tall mountains looked 166 high. Below the cap the gradient is exact
        // (surface = y + 128 * depth(y)); if a sample is capped, sample again higher up until it isn't.
        int bx = QuartPos.toBlock(quartX), bz = QuartPos.toBlock(quartZ);
        double depth = sampler.depth().compute(new DensityFunction.SinglePointContext(bx, 0, bz));
        double surface = 128.0 * depth;
        for (int y = 160; depth >= 0.79 && y <= 640; y += 96) {
            depth = sampler.depth().compute(new DensityFunction.SinglePointContext(bx, y, bz));
            surface = y + 128.0 * depth;
        }
        if (cache.size() >= CACHE_SIZE) cache.removeFirstDouble();
        cache.put(key, surface);
        return surface;
    }

    /** Biomes that are fine in water, or that this rule must not touch. */
    private static boolean isWaterFriendly(Holder<Biome> b) {
        return b.is(BiomeTags.IS_OCEAN) || b.is(BiomeTags.IS_RIVER) || b.is(BiomeTags.IS_BEACH)
                || b.is(Tags.Biomes.IS_OCEAN) || b.is(Tags.Biomes.IS_RIVER) || b.is(Tags.Biomes.IS_BEACH)
                || b.is(Tags.Biomes.IS_STONY_SHORES) || b.is(Tags.Biomes.IS_MUSHROOM)
                || b.is(Tags.Biomes.IS_CAVE) || b.is(Tags.Biomes.IS_UNDERGROUND)
                || isWetland(b);
    }

    private static boolean isWetland(Holder<Biome> b) {
        return b.is(Biomes.SWAMP) || b.is(Biomes.MANGROVE_SWAMP);
    }

    private static boolean isFrozen(Holder<Biome> b) {
        return b.is(Tags.Biomes.IS_SNOWY) || b.value().getBaseTemperature() < 0.15F;
    }
}
