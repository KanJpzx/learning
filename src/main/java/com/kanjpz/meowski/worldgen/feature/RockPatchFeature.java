package com.kanjpz.meowski.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * ROCK PATCH (windswept hills / forest): a lumpy patch of bare rock in the grass that goes DEEP, like the stone slopes:
 * the soil under it (grass, dirt, coarse dirt...) becomes rock all the way down to the stone, and the stone below gets
 * the same andesite / cobblestone / mossy cobblestone blobs ({@link RockBlobs}). So it looks like bedrock poking out,
 * not a paint layer, and digging into it stays rocky.
 * <p>
 * Shape: a rough disc, radius 3-6, with a wobbly edge. Never under water.
 */
public class RockPatchFeature extends Feature<NoneFeatureConfiguration> {

    private static final int MIN_RADIUS = 3, RADIUS_RANDOM = 4;
    /** Soil gets replaced down to this deep (it stops earlier where the stone starts). */
    private static final int MAX_SOIL_DEPTH = 8;
    /** Below the soil, the stone gets rock blobs this far down. */
    private static final int ROCK_DEPTH = 10;

    public RockPatchFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        long seed = level.getSeed();
        BlockPos origin = context.origin();
        int radius = MIN_RADIUS + random.nextInt(RADIUS_RANDOM);
        // edge wobble: a few random bumps around the rim
        double p1 = random.nextDouble() * Math.PI * 2, p2 = random.nextDouble() * Math.PI * 2;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean changed = false;

        for (int dx = -radius - 1; dx <= radius + 1; dx++) {
            for (int dz = -radius - 1; dz <= radius + 1; dz++) {
                double angle = Math.atan2(dz, dx);
                double r = radius * (1.0 + 0.2 * Math.sin(3 * angle + p1) + 0.12 * Math.sin(5 * angle + p2));
                if (dx * dx + dz * dz > r * r) continue;

                int x = origin.getX() + dx, z = origin.getZ() + dz;
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                if (level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1 != top) continue; // under water

                int d = 0;
                for (; d < MAX_SOIL_DEPTH; d++) {
                    pos.set(x, top - d, z);
                    BlockState state = level.getBlockState(pos);
                    if (!state.is(BlockTags.DIRT) && !state.is(Blocks.GRAVEL)) break;
                    BlockState blob = RockBlobs.at(seed, x, top - d, z);
                    level.setBlock(pos, blob != null ? blob : Blocks.STONE.defaultBlockState(), 2);
                    changed = true;
                }
                for (int e = 0; e < ROCK_DEPTH; e++, d++) {
                    pos.set(x, top - d, z);
                    if (!StonyShoreRockFeature.isPlainStone(level.getBlockState(pos))) break;
                    BlockState blob = RockBlobs.at(seed, x, top - d, z);
                    if (blob != null) level.setBlock(pos, blob, 2);
                }
            }
        }
        return changed;
    }
}
