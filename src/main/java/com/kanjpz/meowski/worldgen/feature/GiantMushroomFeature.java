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
 * GIANT MUSHROOM (mushroom fields): a mushroom 2-3x the size of vanilla's huge ones.
 * <ul>
 *   <li><b>Red:</b> thick stem (a 3-wide plus shape), leaning a little, under a big hollow dome cap (radius 6-7) with
 *       a rim that curls down.</li>
 *   <li><b>Brown:</b> thick stem under a huge flat cap (radius 8-10), 1 block thick, its edge drooping a block.</li>
 * </ul>
 * Everything is planned first and only placed if every spot is free (air or plants), so it never cuts into terrain,
 * trees or other mushrooms. Needs dirt-type ground (mycelium, dirt, podzol...) under the stem.
 */
public class GiantMushroomFeature extends Feature<NoneFeatureConfiguration> {

    /** Red: stem height and dome radius. */
    private static final int RED_MIN_HEIGHT = 13, RED_HEIGHT_RANDOM = 6, RED_MIN_RADIUS = 6, RED_RADIUS_RANDOM = 2;
    /** Brown: stem height and cap radius. */
    private static final int BROWN_MIN_HEIGHT = 11, BROWN_HEIGHT_RANDOM = 6, BROWN_MIN_RADIUS = 8, BROWN_RADIUS_RANDOM = 3;
    /** How far the stem's top may be shifted sideways from its base (a slight lean). */
    private static final int MAX_LEAN = 2;
    /** Red domes are squashed a bit (not a full half sphere). */
    private static final double DOME_SQUASH = 1.35;

    private enum Part { STEM, CAP }

    private final boolean red;

    public GiantMushroomFeature(Codec<NoneFeatureConfiguration> codec, boolean red) {
        super(codec);
        this.red = red;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = groundBelow(level, context.origin());
        if (origin == null) return false;

        Map<BlockPos, Part> parts = new HashMap<>();
        int height = red ? RED_MIN_HEIGHT + random.nextInt(RED_HEIGHT_RANDOM) : BROWN_MIN_HEIGHT + random.nextInt(BROWN_HEIGHT_RANDOM);
        int radius = red ? RED_MIN_RADIUS + random.nextInt(RED_RADIUS_RANDOM) : BROWN_MIN_RADIUS + random.nextInt(BROWN_RADIUS_RANDOM);
        int leanX = random.nextInt(MAX_LEAN * 2 + 1) - MAX_LEAN, leanZ = random.nextInt(MAX_LEAN * 2 + 1) - MAX_LEAN;

        // the stem goes up into the cap (red: well into the dome, so it's not floating inside it)
        int stemTop = red ? height + radius / 2 : height;
        BlockPos top = origin.offset(leanX, height, leanZ);
        for (int y = 0; y < stemTop; y++) {
            double f = Math.min(1.0, (double) y / height);
            int cx = origin.getX() + (int) Math.round(leanX * f * f), cz = origin.getZ() + (int) Math.round(leanZ * f * f);
            BlockPos c = new BlockPos(cx, origin.getY() + y, cz);
            parts.put(c, Part.STEM);
            parts.put(c.east(), Part.STEM);
            parts.put(c.west(), Part.STEM);
            parts.put(c.north(), Part.STEM);
            parts.put(c.south(), Part.STEM);
        }

        if (red) dome(parts, top, radius);
        else flatCap(parts, top, radius);

        // only grow if every block has room
        for (BlockPos pos : parts.keySet()) {
            BlockState there = level.getBlockState(pos);
            if (!there.isAir() && !there.is(BlockTags.REPLACEABLE_BY_TREES)) return false;
        }
        Block capBlock = red ? Blocks.RED_MUSHROOM_BLOCK : Blocks.BROWN_MUSHROOM_BLOCK;
        for (Map.Entry<BlockPos, Part> e : parts.entrySet()) {
            Block block = e.getValue() == Part.STEM ? Blocks.MUSHROOM_STEM : capBlock;
            setBlock(level, e.getKey(), faces(block.defaultBlockState(), e.getKey(), e.getValue(), parts, top, radius));
        }
        return true;
    }

    /** Hollow dome: a 1-2 block shell, squashed vertically, plus a rim one block below the widest ring. */
    private void dome(Map<BlockPos, Part> parts, BlockPos center, int radius) {
        int up = (int) Math.ceil(radius / DOME_SQUASH);
        for (int dy = -1; dy <= up; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz + (dy * DOME_SQUASH) * (dy * DOME_SQUASH));
                    boolean shell = dy >= 0 ? d <= radius + 0.5 && d > radius - 1.2
                            : Math.sqrt(dx * dx + dz * dz) <= radius + 0.5 && Math.sqrt(dx * dx + dz * dz) > radius - 0.7; // rim
                    if (shell) parts.put(center.offset(dx, dy, dz), Part.CAP);
                }
            }
        }
    }

    /** Flat 1-block cap, the outer ring one block lower so the edge droops. */
    private static void flatCap(Map<BlockPos, Part> parts, BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > radius + 0.4) continue;
                parts.put(center.offset(dx, d > radius - 1.0 ? -1 : 0, dz), Part.CAP);
            }
        }
    }

    /** Walk down through air and plants to the ground. Returns the spot just above it, or null if it isn't dirt-type. */
    private static BlockPos groundBelow(WorldGenLevel level, BlockPos start) {
        BlockPos.MutableBlockPos pos = start.mutable();
        for (int i = 0; i < 12 && pos.getY() > level.getMinBuildHeight(); i++) {
            BlockState state = level.getBlockState(pos);
            if (state.is(BlockTags.DIRT)) return pos.above().immutable();
            if (!state.isAir() && !state.is(BlockTags.REPLACEABLE_BY_TREES)) return null;
            pos.move(0, -1, 0);
        }
        return null;
    }

    /**
     * Skin (outside texture) on a face only where it faces out: stem faces touching nothing, cap faces that don't touch
     * cap and point away from the middle. Faces pointing into the dome / down under the cap show the pores.
     */
    private BlockState faces(BlockState state, BlockPos pos, Part part, Map<BlockPos, Part> parts, BlockPos center, int radius) {
        for (Direction dir : Direction.values()) {
            BlockPos next = pos.relative(dir);
            Part there = parts.get(next);
            boolean show;
            if (part == Part.STEM) {
                show = there == null;
            } else if (there == Part.CAP || dir == Direction.DOWN) {
                show = false;
            } else if (red) {
                // outward = the neighbour is further from the dome's middle than this block
                show = dist(next, center) > dist(pos, center);
            } else {
                show = true;
            }
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(dir), show);
        }
        return state;
    }

    private static double dist(BlockPos p, BlockPos c) {
        double dx = p.getX() - c.getX(), dy = (p.getY() - c.getY()) * DOME_SQUASH, dz = p.getZ() - c.getZ();
        return dx * dx + dy * dy + dz * dz;
    }
}
