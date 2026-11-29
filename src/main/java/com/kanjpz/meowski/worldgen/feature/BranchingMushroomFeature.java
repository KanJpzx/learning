package com.kanjpz.meowski.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.HashMap;
import java.util.Map;

/**
 * MUSHROOM TREE: a huge mushroom with a stem that has branches, and a small cap (1 block thick: flat for brown, a little dome for red) on the stem's
 * top and on the end of every branch. So instead of one big blob cap you get several little mushroom "shelves"
 * at different heights. Red or brown (whole mushroom is one color).
 * <p>
 * Everything is planned first and only placed if every spot is free (air or plants, not leaves), so it never cuts into
 * trees, terrain or water. Needs dirt-type ground (grass, dirt, podzol, moss, mycelium...) under the stem.
 */
public class BranchingMushroomFeature extends Feature<NoneFeatureConfiguration> {

    /** Stem height (top cap sits on top of it). */
    private static final int MIN_HEIGHT = 6, HEIGHT_RANDOM = 4;      // 6-9
    /** Branches per mushroom. */
    private static final int MIN_BRANCHES = 2, BRANCHES_RANDOM = 3;  // 2-4
    /** How far a branch reaches out from the stem. */
    private static final int MIN_BRANCH_LENGTH = 2, BRANCH_LENGTH_RANDOM = 2; // 2-3
    /** Golden angle: each branch turns this far from the last, so they spread all around the stem. */
    private static final double GOLDEN_ANGLE = 2.39996;

    private enum Part { STEM, CAP }

    public BranchingMushroomFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = groundBelow(level, context.origin());
        if (origin == null) return false;

        boolean red = random.nextBoolean();
        Block capBlock = red ? Blocks.RED_MUSHROOM_BLOCK : Blocks.BROWN_MUSHROOM_BLOCK;
        Map<BlockPos, Part> parts = new HashMap<>();
        int height = MIN_HEIGHT + random.nextInt(HEIGHT_RANDOM);

        // main stem + top cap (radius 2-3)
        for (int y = 0; y < height; y++) parts.put(origin.above(y), Part.STEM);
        cap(parts, origin.above(height), 2 + random.nextInt(2), red);

        // branches: spread evenly up the stem (lowest at 2), each turned by the golden angle
        int branches = MIN_BRANCHES + random.nextInt(BRANCHES_RANDOM);
        double angle = random.nextDouble() * Math.PI * 2;
        int lowest = 2, highest = height - 3;
        for (int b = 0; b < branches; b++) {
            int startY = branches == 1 ? lowest : lowest + (highest - lowest) * b / (branches - 1);
            branch(parts, origin.above(startY), angle, MIN_BRANCH_LENGTH + random.nextInt(BRANCH_LENGTH_RANDOM), red, random);
            angle += GOLDEN_ANGLE;
        }

        // only grow if every block has room
        for (BlockPos pos : parts.keySet()) {
            BlockState there = level.getBlockState(pos);
            if (there.is(BlockTags.LEAVES) || (!there.isAir() && !there.is(BlockTags.REPLACEABLE_BY_TREES))) return false;
        }
        for (Map.Entry<BlockPos, Part> e : parts.entrySet()) {
            Block block = e.getValue() == Part.STEM ? Blocks.MUSHROOM_STEM : capBlock;
            setBlock(level, e.getKey(), faces(block.defaultBlockState(), e.getKey(), e.getValue(), parts));
        }
        return true;
    }

    /**
     * The placement height can land on top of tree leaves, so walk down through air, plants and leaves to the
     * real ground. Returns the spot just above it, or null if the ground isn't dirt-type.
     */
    private static BlockPos groundBelow(WorldGenLevel level, BlockPos start) {
        BlockPos.MutableBlockPos pos = start.mutable();
        for (int i = 0; i < 40 && pos.getY() > level.getMinBuildHeight(); i++) {
            BlockState state = level.getBlockState(pos);
            if (state.is(BlockTags.DIRT)) return pos.above().immutable();
            if (!state.isAir() && !state.is(BlockTags.LEAVES) && !state.is(BlockTags.REPLACEABLE_BY_TREES)) return null;
            pos.move(0, -1, 0);
        }
        return null;
    }

    /**
     * A branch: steps outward and up in a staircase (every block touches the last by a face), then goes 1 straight
     * up and gets a small cap (radius 1-2).
     */
    private static void branch(Map<BlockPos, Part> parts, BlockPos start, double angle, int length, boolean dome, RandomSource random) {
        angle += (random.nextDouble() - 0.5) * 0.6;
        double cos = Math.cos(angle), sin = Math.sin(angle);
        BlockPos.MutableBlockPos pos = start.mutable();
        for (int step = 1; step <= length; step++) {
            int targetX = start.getX() + (int) Math.round(step * cos);
            int targetZ = start.getZ() + (int) Math.round(step * sin);
            // walk out one axis at a time so the stem stays connected
            while (pos.getX() != targetX) { pos.move(Integer.signum(targetX - pos.getX()), 0, 0); parts.putIfAbsent(pos.immutable(), Part.STEM); }
            while (pos.getZ() != targetZ) { pos.move(0, 0, Integer.signum(targetZ - pos.getZ())); parts.putIfAbsent(pos.immutable(), Part.STEM); }
            pos.move(0, 1, 0);
            parts.putIfAbsent(pos.immutable(), Part.STEM);
        }
        pos.move(0, 1, 0);
        parts.putIfAbsent(pos.immutable(), Part.STEM);
        cap(parts, pos.above(), 1 + random.nextInt(2), dome);
    }

    /**
     * A 1-block-thick cap. Brown = flat disc. Red (dome) = rounder: a smaller disc on top and a ring one block lower
     * around it, so the edge droops like a little dome (still only 1 block thick).
     */
    private static void cap(Map<BlockPos, Part> parts, BlockPos center, int radius, boolean dome) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (!inDisc(dx, dz, radius)) continue;
                // caps win over stems (the stem tip is under the cap)
                if (!dome || inDisc(dx, dz, radius - 1)) parts.put(center.offset(dx, 0, dz), Part.CAP); // top
                else parts.put(center.offset(dx, -1, dz), Part.CAP);                                   // drooping rim
            }
        }
    }

    /** Radius 0 = 1 block, 1 = 3x3 square, 2+ = round (corners cut). */
    private static boolean inDisc(int dx, int dz, int radius) {
        if (radius <= 1) return Math.abs(dx) <= radius && Math.abs(dz) <= radius;
        return dx * dx + dz * dz <= radius * radius + 1;
    }

    /**
     * Mushroom blocks show the outside texture (cap skin / stem bark) on a face only where it's true. Faces that
     * touch another part of the mushroom are hidden; cap undersides show the pores, like vanilla.
     */
    private static BlockState faces(BlockState state, BlockPos pos, Part part, Map<BlockPos, Part> parts) {
        for (Direction dir : Direction.values()) {
            Part next = parts.get(pos.relative(dir));
            boolean show;
            if (part == Part.CAP) show = dir != Direction.DOWN && next != Part.CAP;
            else show = next == null;
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(dir), show);
        }
        return state;
    }
}
