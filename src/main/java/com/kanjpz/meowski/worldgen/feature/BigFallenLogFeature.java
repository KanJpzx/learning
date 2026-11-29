package com.kanjpz.meowski.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Big fallen tree for 2x2 trees (dark oak): a 2x2 trunk lying on the ground, snapped off unevenly.
 * <p>
 * The trunk is 4 strands of logs (2 side by side, 2 high). Every strand starts and ends at its own random spot,
 * so both ends are jagged like a broken trunk instead of a clean cut. The top strands never stick out past the
 * bottom ones (nothing floats). Usually there's a broken 2x2 stump too, its 4 logs at different heights (1-3).
 * Moss + carpet around it like {@link FallenLogFeature}.
 */
public class BigFallenLogFeature extends Feature<FallenLogConfiguration> {

    /** Most a strand's end can be broken back (blocks), at each end. */
    private static final int JAG = 2;

    public BigFallenLogFeature(Codec<FallenLogConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<FallenLogConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        FallenLogConfiguration config = context.config();
        BlockPos origin = context.origin();

        int groundY = FallenLogFeature.findGroundY(level, origin.getX(), origin.getZ(), origin.getY() + 2, 8);
        if (groundY == Integer.MIN_VALUE) return false;
        if (!level.getBlockState(new BlockPos(origin.getX(), groundY, origin.getZ())).is(BlockTags.DIRT)) return false;

        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction side = dir.getClockWise();
        int length = config.length().sample(random);
        boolean hasStump = random.nextFloat() < 0.6f;
        BlockState baseLog = config.log().getState(random, origin);
        BlockPos base = new BlockPos(origin.getX(), groundY + 1, origin.getZ());
        int trunkStart = hasStump ? 2 + random.nextInt(2) : 0; // stump, 1-2 block gap, then the lying trunk

        // 1. plan: each strand (s = side 0/1, h = layer 0/1) gets its own broken start and end
        List<BlockPos> logs = new ArrayList<>();
        List<BlockPos> footprint = new ArrayList<>();
        for (int s = 0; s < 2; s++) {
            int bottomFrom = random.nextInt(JAG + 1), bottomTo = length - 1 - random.nextInt(JAG + 1);
            int topFrom = bottomFrom + random.nextInt(JAG + 1), topTo = bottomTo - random.nextInt(JAG + 1);
            for (int i = bottomFrom; i <= bottomTo; i++) {
                BlockPos p = base.relative(dir, trunkStart + i).relative(side, s);
                // must lie on the ground (a 1 block dip under it is fine), in free space
                int ground = FallenLogFeature.findGroundY(level, p.getX(), p.getZ(), groundY + 2, 5);
                if (ground != groundY && ground != groundY - 1) return false;
                if (!FallenLogFeature.isFree(level.getBlockState(p))) return false;
                logs.add(p);
                footprint.add(p);
                if (i >= topFrom && i <= topTo) {
                    if (!FallenLogFeature.isFree(level.getBlockState(p.above()))) return false;
                    logs.add(p.above());
                }
            }
        }

        // the stump: 2x2, each log snapped at its own height (1-3)
        List<BlockPos> stump = new ArrayList<>();
        if (hasStump) {
            for (int s = 0; s < 2; s++) {
                for (int b = 0; b < 2; b++) {
                    BlockPos column = base.relative(side, s).relative(dir, -b);
                    int ground = FallenLogFeature.findGroundY(level, column.getX(), column.getZ(), groundY + 2, 5);
                    if (ground != groundY) return false;
                    footprint.add(column);
                    int height = 1 + random.nextInt(3);
                    for (int y = 0; y < height; y++) {
                        if (!FallenLogFeature.isFree(level.getBlockState(column.above(y)))) return false;
                        stump.add(column.above(y));
                    }
                }
            }
        }

        // 2. place
        BlockState lying = FallenLogFeature.withAxis(baseLog, dir.getAxis());
        for (BlockPos p : logs) level.setBlock(p, lying, 2);
        BlockState upright = FallenLogFeature.withAxis(baseLog, Direction.Axis.Y);
        for (BlockPos p : stump) level.setBlock(p, upright, 2);

        // 3. moss carpet on top of the log, and the moss bed around it
        for (BlockPos p : logs) {
            if (random.nextFloat() < 0.35f && level.isEmptyBlock(p.above())) level.setBlock(p.above(), config.carpet(), 2);
        }
        FallenLogFeature.spreadMoss(level, random, config, footprint, groundY);
        return true;
    }
}
