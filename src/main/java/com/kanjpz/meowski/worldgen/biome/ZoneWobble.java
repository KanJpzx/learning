package com.kanjpz.meowski.worldgen.biome;

import net.minecraft.core.QuartPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * A slow 2D noise (-1..1) that shifts the altitude-zone lines up and down, so taiga and meadow (etc.) form big
 * interlocking clumps instead of perfect rings that follow a mountain's contour lines.
 * <p>
 * It's seeded from the world: the climate sampler has no seed, so we sample the climate at two fixed far-away points
 * (different for every seed, same every time for one seed) and hash those.
 */
public final class ZoneWobble {

    private record Seeded(Climate.Sampler sampler, SimplexNoise big, SimplexNoise small, SimplexNoise patch) {
    }

    private static volatile Seeded current;

    private ZoneWobble() {
    }

    /**
     * Which of two biomes sharing one zone wins here (> 0 = the second one), in big ~350-block patches with wavy
     * ~120-block edges. Independent of {@link #at}, so the patches don't just follow the zone lines.
     */
    public static double patch(int blockX, int blockZ, Climate.Sampler sampler) {
        Seeded s = seeded(sampler);
        // v6.15: 3x bigger (was 350 / 120)
        return 0.75 * s.patch.getValue(blockX / 1050.0, blockZ / 1050.0)
                + 0.25 * s.small.getValue(blockX / 300.0 + 500.0, blockZ / 300.0 - 500.0);
    }

    private static Seeded seeded(Climate.Sampler sampler) {
        Seeded s = current;
        if (s == null || s.sampler != sampler) {
            s = seed(sampler);
            current = s;
        }
        return s;
    }

    public static double at(int blockX, int blockZ, Climate.Sampler sampler) {
        Seeded s = seeded(sampler);
        // ~1200-block clumps with ~330-block lobes on their edges (v6.15: 3x, was 400 / 130)
        double n = 0.75 * s.big.getValue(blockX / 1200.0, blockZ / 1200.0)
                + 0.25 * s.small.getValue(blockX / 330.0, blockZ / 330.0);
        return Math.max(-1.0, Math.min(1.0, n * 1.3));
    }

    private static Seeded seed(Climate.Sampler sampler) {
        long seed = 0x6D656F77736B69L; // "meowski"
        int[][] points = {{987_654, -123_456}, {-456_789, 765_432}};
        for (int[] p : points) {
            DensityFunction.SinglePointContext at = new DensityFunction.SinglePointContext(p[0], 0, p[1]);
            seed = seed * 31 + Double.doubleToLongBits(sampler.temperature().compute(at));
            seed = seed * 31 + Double.doubleToLongBits(sampler.weirdness().compute(at));
        }
        RandomSource random = RandomSource.create(seed);
        return new Seeded(sampler, new SimplexNoise(random), new SimplexNoise(random), new SimplexNoise(random));
    }
}
