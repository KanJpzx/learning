package com.kanjpz.meowski.worldgen.feature;

import com.kanjpz.meowski.worldgen.ModConfiguredFeatures;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * DESERT OASIS POND (rare): a small, wobbly-edged pond sunk into the sand, with a lively shore around it that frays out
 * into the desert: grass, moss, rooted + coarse dirt, sugar cane, grass and ferns, azaleas and bushes.
 * <p>
 * The water level is the LOWEST ground around the pond, and the shore is cut down towards it, so the pond sits in
 * a little hollow and never spills. Spots that are too uneven (big dune slopes) are skipped.
 */
public class OasisPondFeature extends Feature<NoneFeatureConfiguration> {

    /** Pond radius in blocks (before the edge wobble). */
    private static final int MIN_RADIUS = 3, MAX_RADIUS = 6;
    /** Inner shore (cut into a bowl, mostly green) width in blocks. */
    private static final int SHORE = 3;
    /** How far past the inner shore the dirt/grass keeps fraying out into the desert. */
    private static final int FRINGE = 5;
    /** Skip spots where the ground around the pond varies more than this. */
    private static final int MAX_UNEVEN = 5;

    public OasisPondFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos center = context.origin();

        int radius = Mth.nextInt(random, MIN_RADIUS, MAX_RADIUS);
        int reach = radius + SHORE + FRINGE + 2;
        // wobbly edge: a random radius every 45 degrees, blended in between
        double[] edge = new double[8];
        for (int i = 0; i < 8; i++) edge[i] = radius * (0.75 + random.nextDouble() * 0.5);

        // ground top at the center must be sand, no water around
        int cy = TerrainEdit.top(level, center.getX(), center.getZ());
        if (!level.getBlockState(new BlockPos(center.getX(), cy, center.getZ())).is(BlockTags.SAND)) return false;

        // water level = lowest ground over the pond + its first shore ring; reject very uneven spots
        int waterY = Integer.MAX_VALUE, highest = Integer.MIN_VALUE;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double d = dist(dx, dz, edge);
                if (d > 1.0 + 1.5 / radius) continue;
                int x = center.getX() + dx, z = center.getZ() + dz;
                int y = TerrainEdit.top(level, x, z);
                if (!level.getFluidState(new BlockPos(x, y, z)).isEmpty()) return false; // water already here
                waterY = Math.min(waterY, y);
                highest = Math.max(highest, y);
            }
        }
        if (highest - waterY > MAX_UNEVEN) return false;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        List<BlockPos> shoreSpots = new ArrayList<>();  // inner shore (green)
        List<BlockPos> fringeSpots = new ArrayList<>(); // outer fringe (patchy, drier)

        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                int x = center.getX() + dx, z = center.getZ() + dz;
                double d = dist(dx, dz, edge);
                double blocksOut = (d - 1.0) * radius; // blocks outside the pond edge (negative = inside)
                int ground = TerrainEdit.top(level, x, z);

                if (d < 1.0) {
                    // ---- water ----
                    int depth = 1 + (int) Math.round((1.0 - d) * 2.5); // 1 at the edge, 3 in the middle
                    clearAbove(level, pos, x, waterY, ground, z);
                    for (int y = waterY - depth + 1; y <= waterY; y++) {
                        TerrainEdit.set(level, pos.set(x, y, z), Blocks.WATER.defaultBlockState());
                    }
                    int floorY = waterY - depth;
                    float r = random.nextFloat();
                    BlockState floor = r < 0.45F ? Blocks.DIRT.defaultBlockState()
                            : r < 0.75F ? Blocks.SAND.defaultBlockState()
                            : r < 0.9F ? Blocks.CLAY.defaultBlockState()
                            : Blocks.MUD.defaultBlockState();
                    TerrainEdit.set(level, pos.set(x, floorY, z), floor);
                    TerrainEdit.set(level, pos.set(x, floorY - 1, z), Blocks.DIRT.defaultBlockState());
                } else if (blocksOut <= SHORE + 0.5) {
                    // ---- inner shore: cut down into a gentle bowl; lush grass with moss, rooted + coarse dirt ----
                    int maxY = waterY + (int) Math.floor(blocksOut * 0.75);
                    int surface = Math.min(ground, Math.max(maxY, waterY));
                    clearAbove(level, pos, x, surface, ground, z);

                    float r = random.nextFloat();
                    BlockState top = r < 0.55F ? Blocks.GRASS_BLOCK.defaultBlockState()
                            : r < 0.70F ? Blocks.MOSS_BLOCK.defaultBlockState()
                            : r < 0.85F ? Blocks.ROOTED_DIRT.defaultBlockState()
                            : Blocks.COARSE_DIRT.defaultBlockState();
                    TerrainEdit.set(level, pos.set(x, surface, z), top);
                    for (int y = 1; y <= 2; y++) {
                        TerrainEdit.set(level, pos.set(x, surface - y, z), Blocks.DIRT.defaultBlockState());
                    }
                    if (level.isEmptyBlock(pos.set(x, surface + 1, z))) {
                        shoreSpots.add(new BlockPos(x, surface + 1, z));
                    }
                } else if (blocksOut <= SHORE + FRINGE + 0.5) {
                    // ---- fringe: the ground stays as it is (dune shape kept), patches of dirt/grass on the sand,
                    // thinning out the further into the desert ----
                    double out = (blocksOut - SHORE) / FRINGE; // 0 = next to the shore, 1 = outer edge
                    if (random.nextFloat() > 0.85F - 0.75F * out) continue;
                    if (!level.getBlockState(pos.set(x, ground, z)).is(BlockTags.SAND)) continue;

                    float r = random.nextFloat();
                    BlockState top = r < 0.35F ? Blocks.GRASS_BLOCK.defaultBlockState()
                            : r < 0.65F ? Blocks.COARSE_DIRT.defaultBlockState()
                            : r < 0.90F ? Blocks.ROOTED_DIRT.defaultBlockState()
                            : Blocks.DIRT.defaultBlockState();
                    TerrainEdit.set(level, pos.set(x, ground, z), top);
                    TerrainEdit.set(level, pos.set(x, ground - 1, z), Blocks.DIRT.defaultBlockState());
                    if (level.isEmptyBlock(pos.set(x, ground + 1, z))) {
                        fringeSpots.add(new BlockPos(x, ground + 1, z));
                    }
                }
            }
        }

        decorate(level, context.chunkGenerator(), random, shoreSpots, fringeSpots);
        return true;
    }

    /**
     * Shore: 2-4 azaleas, 3-6 bushes, sugar cane along the water, lots of short grass, ferns, some tall grass,
     * moss carpet. Fringe: a bush or tree now and then, sparse grass and dead bushes.
     */
    private static void decorate(WorldGenLevel level, ChunkGenerator generator, RandomSource random,
                                 List<BlockPos> shore, List<BlockPos> fringe) {
        if (shore.isEmpty()) return;

        // trees + bushes first (they need the free space)
        int trees = Mth.nextInt(random, 2, 4);
        int bushes = Mth.nextInt(random, 3, 6);
        for (int i = 0; i < trees + bushes; i++) {
            // mostly on the shore, sometimes out in the fringe
            List<BlockPos> from = !fringe.isEmpty() && random.nextFloat() < 0.3F ? fringe : shore;
            BlockPos at = from.get(random.nextInt(from.size()));
            if (!level.isEmptyBlock(at) || !level.getBlockState(at.below()).is(BlockTags.DIRT)) continue;
            ResourceKey<ConfiguredFeature<?, ?>> key = i < trees ? TreeFeatures.AZALEA_TREE : ModConfiguredFeatures.OASIS_BUSH_KEY;
            placeFeature(level, generator, random, key, at);
        }

        for (BlockPos at : shore) {
            if (!level.isEmptyBlock(at)) continue;
            BlockState below = level.getBlockState(at.below());
            float r = random.nextFloat();
            if (nextToWater(level, at.below()) && r < 0.35F) {
                // sugar cane along the water edge, 1-3 tall
                int h = Mth.nextInt(random, 1, 3);
                for (int y = 0; y < h && level.isEmptyBlock(at.above(y)); y++) {
                    level.setBlock(at.above(y), Blocks.SUGAR_CANE.defaultBlockState(), 2);
                }
            } else if (below.is(Blocks.MOSS_BLOCK)) {
                if (r < 0.45F) level.setBlock(at, Blocks.MOSS_CARPET.defaultBlockState(), 2);
            } else if (below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.ROOTED_DIRT)) {
                if (r < 0.40F) level.setBlock(at, Blocks.SHORT_GRASS.defaultBlockState(), 2);
                else if (r < 0.52F) level.setBlock(at, Blocks.FERN.defaultBlockState(), 2);
                else if (r < 0.58F && level.isEmptyBlock(at.above())) {
                    DoublePlantBlock.placeAt(level, Blocks.TALL_GRASS.defaultBlockState(), at, 2);
                }
            }
        }

        for (BlockPos at : fringe) {
            if (!level.isEmptyBlock(at)) continue;
            BlockState below = level.getBlockState(at.below());
            float r = random.nextFloat();
            if (below.is(Blocks.GRASS_BLOCK)) {
                if (r < 0.35F) level.setBlock(at, Blocks.SHORT_GRASS.defaultBlockState(), 2);
            } else if (below.is(Blocks.COARSE_DIRT) || below.is(Blocks.DIRT)) {
                if (r < 0.10F) level.setBlock(at, Blocks.DEAD_BUSH.defaultBlockState(), 2);
                else if (r < 0.25F) level.setBlock(at, Blocks.SHORT_GRASS.defaultBlockState(), 2);
            }
        }
    }

    private static boolean nextToWater(WorldGenLevel level, BlockPos ground) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (level.getFluidState(ground.relative(d)).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    private static void placeFeature(WorldGenLevel level, ChunkGenerator generator, RandomSource random,
                                     ResourceKey<ConfiguredFeature<?, ?>> key, BlockPos at) {
        level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).getHolder(key)
                .map(Holder::value)
                .ifPresent(feature -> feature.place(level, generator, random, at));
    }

    /** Removes sand above the new surface (the pond/shore is cut into the dune). */
    private static void clearAbove(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int surface, int ground, int z) {
        for (int y = surface + 1; y <= ground; y++) {
            TerrainEdit.set(level, pos.set(x, y, z), Blocks.AIR.defaultBlockState());
        }
    }

    /** Distance from the center in "pond radii" (1.0 = on the wobbly edge). */
    private static double dist(int dx, int dz, double[] edge) {
        double angle = Math.atan2(dz, dx) / (Math.PI * 2) * 8; // 0..8
        if (angle < 0) angle += 8;
        int i = (int) angle;
        double t = angle - i;
        t = t * t * (3 - 2 * t);
        double r = Mth.lerp(t, edge[i % 8], edge[(i + 1) % 8]);
        return Math.sqrt(dx * dx + dz * dz) / r;
    }
}
