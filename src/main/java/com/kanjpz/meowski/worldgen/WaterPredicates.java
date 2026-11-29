package com.kanjpz.meowski.worldgen;

import com.kanjpz.meowski.worldgen.predicate.FluidTagPredicate;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

import java.util.ArrayList;
import java.util.List;

/**
 * Water checks for worldgen that also work with Streams: Reflowing.
 * <p>
 * Streams rivers are NOT vanilla water — they use their own fluids
 * ({@code streamsreflowing:stream} / {@code flowing_stream}). Checking for {@code Fluids.WATER}
 * or {@code Blocks.WATER} misses them completely. Streams adds its fluids to the
 * {@code #minecraft:water} fluid tag, so matching the TAG catches vanilla water,
 * flowing water and Streams rivers/lakes alike.
 */
public final class WaterPredicates {

    private WaterPredicates() {}


    /** Any water (vanilla or Streams) at the given offset. */
    public static BlockPredicate isWater(Vec3i offset) {
        return new FluidTagPredicate(FluidTags.WATER, offset);
    }

    /** Any water (vanilla or Streams) at the position itself. */
    public static BlockPredicate isWater() {
        return isWater(Vec3i.ZERO);
    }

    /**
     * True if there's water in a ring around the position, at the given horizontal distances,
     * checked 1 and 2 blocks down (the water surface next to a bank is usually at or a bit below ground level).
     * 8 directions per distance.
     */
    public static BlockPredicate waterNearby(int... distances) {
        List<BlockPredicate> checks = new ArrayList<>();
        for (int d : distances) {
            int diag = Math.max(1, Math.round(d * 0.7f));
            int[][] offsets = {{d, 0}, {-d, 0}, {0, d}, {0, -d}, {diag, diag}, {-diag, -diag}, {diag, -diag}, {-diag, diag}};
            for (int[] o : offsets) {
                for (int dy = -1; dy >= -2; dy--) {
                    checks.add(isWater(new Vec3i(o[0], dy, o[1])));
                }
            }
        }
        return BlockPredicate.anyOf(checks);
    }

    /** The inverse ring check used by boulders: no water at the position or within ~5 blocks. */
    public static BlockPredicate noWaterNearby() {
        List<BlockPredicate> checks = new ArrayList<>();
        checks.add(BlockPredicate.not(isWater()));
        checks.add(BlockPredicate.not(isWater(new Vec3i(0, -1, 0))));
        int[][] offsets = {{5, 0}, {-5, 0}, {0, 5}, {0, -5}, {3, 3}, {-3, -3}, {3, -3}, {-3, 3}};
        for (int[] o : offsets) {
            checks.add(BlockPredicate.not(isWater(new Vec3i(o[0], 0, o[1]))));
            checks.add(BlockPredicate.not(isWater(new Vec3i(o[0], -1, o[1]))));
        }
        return BlockPredicate.allOf(checks);
    }
}
