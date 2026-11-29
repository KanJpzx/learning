package com.kanjpz.meowski.worldgen.tree;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Shared parts of our trunk placers: a 1x1/2x2 trunk column, and crooked limbs that grow out of it with a
 * leaf clump at the end. Used by {@link EnglishOakTrunkPlacer} and {@link TwoSectionTrunkPlacer}.
 */
public abstract class LimbTrunkPlacer extends TrunkPlacer {

    protected LimbTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    /** Trunk logs from {@code fromY} up to (not including) {@code toY}, {@code width} x {@code width}. Dirt under it at the bottom. */
    protected void placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                              TreeConfiguration config, BlockPos origin, int width, int fromY, int toY) {
        for (int dx = 0; dx < width; dx++) {
            for (int dz = 0; dz < width; dz++) {
                BlockPos column = origin.offset(dx, 0, dz);
                if (fromY == 0) setDirtAt(level, blockSetter, random, column.below(), config);
                for (int y = fromY; y < toY; y++) {
                    placeLog(level, blockSetter, random, column.above(y), config);
                }
            }
        }
    }

    /** Middle of the trunk (for 2x2 that's the corner the 4 logs share), x or z. */
    protected static double trunkCenter(int originCoord, int width) {
        return originCoord + width / 2.0;
    }

    /** The trunk's footprint, so steps a limb takes inside the trunk don't count toward its length. */
    protected record Trunk(int minX, int minZ, int width) {
        static Trunk of(BlockPos origin, int width) {
            return new Trunk(origin.getX(), origin.getZ(), width);
        }

        boolean contains(BlockPos pos) {
            return pos.getX() >= minX && pos.getX() < minX + width && pos.getZ() >= minZ && pos.getZ() < minZ + width;
        }
    }

    /**
     * One limb: walks outward from (x, y, z) with the given angle, climbing {@code rise} blocks per block outward.
     * {@code length} counts only the steps outside the trunk, so it's how far the limb really sticks out.
     *
     * @param wiggle        how much the direction wanders per step (radians)
     * @param levelOut      how much the climb drops per step (limbs slowly bend flat); 0 = keeps its climb
     * @param forkChance    chance the limb splits in two somewhere along it
     * @param maxForkLength the longest a limb may reach; a fork arm only gets the room that's left (so a limb plus
     *                      its fork never sticks out more than this + 1)
     * @param trunk         the trunk it grows out of, or null for a fork arm (fork arms never fork again)
     */
    protected void growLimb(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                            TreeConfiguration config, List<FoliagePlacer.FoliageAttachment> foliage,
                            double x, double y, double z, double angle, double rise, int length,
                            double wiggle, double levelOut, float forkChance, int maxForkLength, Trunk trunk) {
        BlockPos last = BlockPos.containing(x, y, z);
        // fork somewhere along the limb, but not at its very end (unless the limb is only 1 long)
        int forkAt = trunk != null && random.nextFloat() < forkChance ? 1 + random.nextInt(Math.max(1, length - 1)) : -1;

        int outside = 0;
        for (int guard = 0; outside < length && guard < length + 8; guard++) {
            angle += (random.nextDouble() - 0.5) * wiggle;
            rise += (random.nextDouble() - 0.5) * 0.2 - levelOut;

            // move at most 1 block on each axis per step so the limb stays connected
            double dx = Math.cos(angle), dz = Math.sin(angle), dy = rise;
            double longest = Math.max(Math.max(Math.abs(dx), Math.abs(dz)), Math.abs(dy));
            dx /= longest; dy /= longest; dz /= longest;
            x += dx; y += dy; z += dz;

            BlockPos next = BlockPos.containing(x, y, z);
            connect(level, blockSetter, random, config, last, next, axisOf(dx, dy, dz));
            last = next;
            if (trunk != null && trunk.contains(next)) continue; // still inside the trunk
            outside++;

            if (outside == forkAt) {
                double side = random.nextBoolean() ? 1 : -1;
                // the fork may only reach as far as a full-length limb would (+1), so forks never make limbs longer
                int room = Math.max(1, maxForkLength - outside + 1);
                int forkLength = room <= 2 ? room : 2 + random.nextInt(room - 1);
                growLimb(level, blockSetter, random, config, foliage, x, y, z,
                        angle + side * (0.7 + random.nextDouble() * 0.5), rise + 0.2,
                        forkLength, wiggle, levelOut, 0, maxForkLength, null);
                angle -= side * 0.35; // the main limb bends away from its fork, so they make a clear Y
            }
        }
        foliage.add(new FoliagePlacer.FoliageAttachment(last.above(), 0, false));
    }

    /** Places logs from {@code from} to {@code to} one axis at a time, so blocks always share a face. */
    private void connect(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random,
                         TreeConfiguration config, BlockPos from, BlockPos to, Direction.Axis axis) {
        BlockPos.MutableBlockPos pos = from.mutable();
        while (!pos.equals(to)) {
            if (pos.getY() != to.getY()) pos.move(0, Integer.signum(to.getY() - pos.getY()), 0);
            else if (pos.getX() != to.getX()) pos.move(Integer.signum(to.getX() - pos.getX()), 0, 0);
            else pos.move(0, 0, Integer.signum(to.getZ() - pos.getZ()));
            placeLog(level, blockSetter, random, pos, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, axis));
        }
    }

    private static Direction.Axis axisOf(double dx, double dy, double dz) {
        double ax = Math.abs(dx), ay = Math.abs(dy), az = Math.abs(dz);
        if (ay >= ax && ay >= az) return Direction.Axis.Y;
        return ax >= az ? Direction.Axis.X : Direction.Axis.Z;
    }
}
