package com.kanjpz.meowski.worldgen.feature;

import com.kanjpz.meowski.block.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Bedrock-style fallen tree: a short stump, a one-block gap, then the trunk lying on the ground.
 * The ground around it is turned into forest moss with forest moss carpet on top,
 * fading out the further you get from the log.
 */
public class FallenLogFeature extends Feature<FallenLogConfiguration> {

    private static final int MOSS_RADIUS = 3;

    public FallenLogFeature(Codec<FallenLogConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<FallenLogConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        FallenLogConfiguration config = context.config();
        BlockPos origin = context.origin();

        int groundY = findGroundY(level, origin.getX(), origin.getZ(), origin.getY() + 2, 8);
        if (groundY == Integer.MIN_VALUE) return false;
        if (!level.getBlockState(new BlockPos(origin.getX(), groundY, origin.getZ())).is(BlockTags.DIRT)) return false;

        Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Direction.Axis axis = dir.getAxis();
        int length = config.length().sample(random);
        boolean hasStump = random.nextFloat() < 0.6f;

        // pick ONE log type for this whole fallen tree
        BlockState baseLog = config.log().getState(random, origin);

        BlockPos stumpPos = new BlockPos(origin.getX(), groundY + 1, origin.getZ());
        int trunkStart = hasStump ? 2 : 0; // stump, 1 block gap, then the lying trunk

        // 1. collect + validate every trunk position: must lie flat on ground, in free space
        List<BlockPos> trunk = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            BlockPos p = stumpPos.relative(dir, trunkStart + i);
            if (findGroundY(level, p.getX(), p.getZ(), groundY + 2, 4) != groundY) return false; // slope / hole
            if (!isFree(level.getBlockState(p))) return false;
            trunk.add(p);
        }
        if (hasStump && !isFree(level.getBlockState(stumpPos))) return false;

        // 2. place the log
        BlockState lying = withAxis(baseLog, axis);
        for (BlockPos p : trunk) {
            level.setBlock(p, lying, 2);
        }
        List<BlockPos> logFootprint = new ArrayList<>(trunk);
        if (hasStump) {
            BlockState upright = withAxis(baseLog, Direction.Axis.Y);
            level.setBlock(stumpPos, upright, 2);
            if (random.nextFloat() < 0.3f && isFree(level.getBlockState(stumpPos.above()))) {
                level.setBlock(stumpPos.above(), upright, 2); // occasionally a 2-tall stump
            }
            logFootprint.add(stumpPos);
        }

        // 3. moss on top of the trunk
        BlockState carpet = config.carpet();
        for (BlockPos p : trunk) {
            if (random.nextFloat() < 0.4f && level.isEmptyBlock(p.above())) {
                level.setBlock(p.above(), carpet, 2);
            }
        }

        // 4. moss ground around the log, fading with distance
        spreadMoss(level, random, config, logFootprint, groundY);
        return true;
    }

    static void spreadMoss(WorldGenLevel level, RandomSource random, FallenLogConfiguration config,
                                   List<BlockPos> footprint, int groundY) {
        BlockState moss = config.moss();
        BlockState carpet = config.carpet();

        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos p : footprint) {
            minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX());
            minZ = Math.min(minZ, p.getZ()); maxZ = Math.max(maxZ, p.getZ());
        }

        for (int x = minX - MOSS_RADIUS; x <= maxX + MOSS_RADIUS; x++) {
            for (int z = minZ - MOSS_RADIUS; z <= maxZ + MOSS_RADIUS; z++) {
                // distance to the closest log block (chebyshev = square-ish blob around the log)
                int dist = Integer.MAX_VALUE;
                for (BlockPos p : footprint) {
                    dist = Math.min(dist, Math.max(Math.abs(p.getX() - x), Math.abs(p.getZ() - z)));
                }
                float chance = switch (dist) {
                    case 0, 1 -> 0.9f;
                    case 2 -> 0.6f;
                    case 3 -> 0.25f;
                    default -> 0f;
                };
                if (random.nextFloat() >= chance) continue;

                int y = findGroundY(level, x, z, groundY + 2, 5);
                if (y == Integer.MIN_VALUE || Math.abs(y - groundY) > 1) continue;

                BlockPos ground = new BlockPos(x, y, z);
                BlockState groundState = level.getBlockState(ground);
                if (!groundState.is(BlockTags.DIRT)) continue; // grass, dirt, podzol, coarse dirt...
                if (!level.getFluidState(ground.above()).isEmpty()) continue;

                level.setBlock(ground, moss, 2);

                // carpet on top where it's open; keep existing grass/ferns so it stays mixed
                if (level.isEmptyBlock(ground.above()) && random.nextFloat() < 0.5f) {
                    level.setBlock(ground.above(), carpet, 2);
                }
            }
        }
    }

    static BlockState withAxis(BlockState state, Direction.Axis axis) {
        return state.hasProperty(RotatedPillarBlock.AXIS) ? state.setValue(RotatedPillarBlock.AXIS, axis) : state;
    }

    /** Air or soft stuff like grass/flowers (not water). */
    static boolean isFree(BlockState state) {
        return (state.isAir() || state.canBeReplaced()) && state.getFluidState().isEmpty();
    }

    static int findGroundY(WorldGenLevel level, int x, int z, int startY, int maxDepth) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, startY, z);
        for (int i = 0; i < maxDepth && pos.getY() > level.getMinBuildHeight(); i++) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && !state.canBeReplaced()) return pos.getY();
            pos.move(0, -1, 0);
        }
        return Integer.MIN_VALUE;
    }
}
