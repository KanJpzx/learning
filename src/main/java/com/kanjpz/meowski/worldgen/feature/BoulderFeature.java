package com.kanjpz.meowski.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

import java.util.HashSet;
import java.util.Set;

/**
 * A natural-looking field boulder.
 * <p>
 * The shape is the union of several overlapping, slightly squashed round blobs
 * (one main blob + a few smaller ones pushed out to the sides), sitting half-buried
 * in the ground. A cleanup pass then removes lone sticking-out blocks, so you get a
 * rounded, lumpy rock — no stepped layers or single-block "pillars" on top.
 * <p>
 * Refuses to generate on slopes so rocks don't hang off hillsides.
 */
public class BoulderFeature extends Feature<BoulderConfiguration> {

    /** Max height difference (in blocks) of the ground around the boulder. Anything steeper is a hillside. */
    private static final int MAX_GROUND_HEIGHT_DIFFERENCE = 2;


    public BoulderFeature(Codec<BoulderConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<BoulderConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BoulderConfiguration config = context.config();
        BlockPos origin = context.origin();

        // 1. find the real ground (skip down through air, grass, flowers, snow layers...)
        int groundY = findGroundY(level, origin.getX(), origin.getZ(), origin.getY() + 2, 12);
        if (groundY == Integer.MIN_VALUE) return false;
        BlockPos ground = new BlockPos(origin.getX(), groundY, origin.getZ());
        if (!isNaturalGround(level.getBlockState(ground))) return false;

        int radius = config.radius().sample(random);

        // 2. flatness check
        if (!isFlatEnough(level, ground, radius + 2)) return false;

        // 3. build the shape in memory first
        Set<BlockPos> shape = new HashSet<>();

        // main blob — its centre is 1 block above the ground, so only the bottom part is buried.
        // Random width/depth/height + random rotation → long, wide, squat or chunky rocks, not always round.
        BlockPos base = ground.above();
        addBlob(shape, base, random, radius, 0.75f, 0.5f, 0.55f, 0.4f);

        // extra blobs: different sizes, pushed out at random angles, some a bit higher or lower
        int extraBlobs = 1 + config.lumps().sample(random);
        for (int i = 0; i < extraBlobs; i++) {
            float blobRadius = radius * (0.4f + random.nextFloat() * 0.5f);
            double angle = random.nextDouble() * Math.PI * 2;
            double push = radius * (0.3 + random.nextDouble() * 0.7);
            int dy = random.nextInt(4) == 0 ? 1 : -random.nextInt(2); // mostly same/lower, 25% a raised knob
            BlockPos c = base.offset(
                    (int) Math.round(Math.cos(angle) * push),
                    dy,
                    (int) Math.round(Math.sin(angle) * push));
            addBlob(shape, c, random, blobRadius, 0.7f, 0.6f, 0.5f, 0.5f);
        }

        // 4. sometimes slice one side off at an angle → a flat broken face, like a split rock
        if (random.nextFloat() < 0.45f) {
            sliceFace(shape, base, random, radius);
        }

        // 5. weathering: knock random chunks off the outer surface
        erode(shape, groundY, random, 0.18f);

        // 6. smooth: remove blocks that barely touch the rest (spikes, floating bits)
        smooth(shape, groundY);
        smooth(shape, groundY);

        // 5. place
        boolean placedAny = false;
        for (BlockPos pos : shape) {
            BlockState existing = level.getBlockState(pos);
            if (!existing.getFluidState().isEmpty()) continue; // never put rock in water
            if (canReplace(existing)) {
                level.setBlock(pos, config.stateProvider().getState(random, pos), 2);
                placedAny = true;
            }
        }
        return placedAny;
    }

    /**
     * Adds a rotated ellipsoid. Each axis gets its own random size:
     * horizontal radii = r * (hMin .. hMin+hRange), vertical = r * (vMin .. vMin+vRange).
     */
    private static void addBlob(Set<BlockPos> shape, BlockPos center, RandomSource random, float r,
                                float hMin, float hRange, float vMin, float vRange) {
        float rx = Math.max(1.0f, r * (hMin + random.nextFloat() * hRange));
        float rz = Math.max(1.0f, r * (hMin + random.nextFloat() * hRange));
        float ry = Math.max(1.0f, r * (vMin + random.nextFloat() * vRange));
        double rot = random.nextDouble() * Math.PI;   // rotate so long rocks can point any direction
        double cos = Math.cos(rot), sin = Math.sin(rot);

        int e = (int) Math.ceil(Math.max(rx, rz)) + 1;
        int ey = (int) Math.ceil(ry);
        for (int x = -e; x <= e; x++) {
            for (int y = -ey; y <= ey; y++) {
                for (int z = -e; z <= e; z++) {
                    double lx = x * cos + z * sin;
                    double lz = -x * sin + z * cos;
                    // +0.5 so small radii still give a nice block shape instead of a plus sign
                    double d = (lx * lx) / ((rx + 0.5) * (rx + 0.5))
                            + (lz * lz) / ((rz + 0.5) * (rz + 0.5))
                            + (y * y) / ((ry + 0.5) * (ry + 0.5));
                    if (d <= 1.0) shape.add(center.offset(x, y, z));
                }
            }
        }
    }

    /** Cuts away everything above ground beyond a tilted plane on one random side. */
    private static void sliceFace(Set<BlockPos> shape, BlockPos ground, RandomSource random, int r) {
        double angle = random.nextDouble() * Math.PI * 2;
        double nx = Math.cos(angle), nz = Math.sin(angle);
        double tilt = 0.4 + random.nextDouble() * 0.6;          // how much the face leans
        double cut = r * (0.35 + random.nextDouble() * 0.35);   // how deep into the rock
        shape.removeIf(p -> p.getY() > ground.getY()
                && (p.getX() - ground.getX()) * nx + (p.getZ() - ground.getZ()) * nz
                   + (p.getY() - ground.getY()) * tilt > cut);
    }

    /** Randomly removes exposed above-ground blocks, so edges look chipped instead of perfectly smooth. */
    private static void erode(Set<BlockPos> shape, int groundY, RandomSource random, float chance) {
        Set<BlockPos> remove = new HashSet<>();
        for (BlockPos pos : shape) {
            if (pos.getY() <= groundY) continue;
            boolean exposed = !shape.contains(pos.above())
                    || !shape.contains(pos.north()) || !shape.contains(pos.south())
                    || !shape.contains(pos.east()) || !shape.contains(pos.west());
            if (exposed && random.nextFloat() < chance) remove.add(pos);
        }
        shape.removeAll(remove);
    }

    /** Removes above-ground blocks with fewer than 3 neighbours in the shape. */
    private static void smooth(Set<BlockPos> shape, int groundY) {
        Set<BlockPos> remove = new HashSet<>();
        for (BlockPos pos : shape) {
            if (pos.getY() <= groundY) continue; // buried part doesn't matter visually
            int neighbours = 0;
            for (Direction d : Direction.values()) {
                if (shape.contains(pos.relative(d))) neighbours++;
            }
            boolean supported = shape.contains(pos.below()) || pos.getY() == groundY + 1;
            if (neighbours < 3 || !supported) remove.add(pos);
        }
        shape.removeAll(remove);
    }

    /** Checks the ground height at 8 points around the boulder; rejects slopes and cliff edges. */
    private static boolean isFlatEnough(WorldGenLevel level, BlockPos ground, int distance) {
        int min = ground.getY();
        int max = ground.getY();
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                if (ox == 0 && oz == 0) continue;
                int y = findGroundY(level, ground.getX() + ox * distance, ground.getZ() + oz * distance,
                        ground.getY() + MAX_GROUND_HEIGHT_DIFFERENCE + 1, MAX_GROUND_HEIGHT_DIFFERENCE * 2 + 3);
                if (y == Integer.MIN_VALUE) return false; // big drop = cliff / ravine edge
                min = Math.min(min, y);
                max = Math.max(max, y);
                if (max - min > MAX_GROUND_HEIGHT_DIFFERENCE) return false;
            }
        }
        return true;
    }

    /** Scans down from startY and returns the Y of the first solid block, or MIN_VALUE if none within maxDepth. */
    private static int findGroundY(WorldGenLevel level, int x, int z, int startY, int maxDepth) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, startY, z);
        int minY = level.getMinBuildHeight();
        for (int i = 0; i < maxDepth && pos.getY() > minY; i++) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && !state.canBeReplaced()) return pos.getY();
            pos.move(0, -1, 0);
        }
        return Integer.MIN_VALUE;
    }

    private static boolean isNaturalGround(BlockState state) {
        return state.is(BlockTags.DIRT)
                || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.GRAVEL)
                || state.is(BlockTags.SAND) || state.is(Blocks.SANDSTONE) // desert boulders
                || state.is(BlockTags.TERRACOTTA) || state.is(Blocks.RED_SANDSTONE); // badlands boulders
    }

    private static boolean canReplace(BlockState state) {
        return state.isAir()
                || state.canBeReplaced()
                || state.is(BlockTags.DIRT)
                || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.GRAVEL)
                || state.is(BlockTags.SAND) || state.is(Blocks.SANDSTONE) // desert boulders
                || state.is(BlockTags.TERRACOTTA) || state.is(Blocks.RED_SANDSTONE); // badlands boulders
    }
}
