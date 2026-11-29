package com.kanjpz.meowski.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * WOODED BADLANDS: the plateau's vanilla coarse dirt surface becomes normal grass (coarse + rooted dirt come back
 * later as separate patches). Only columns that are really wooded badlands are touched, so chunks on a biome border
 * stay correct. Runs in RAW_GENERATION, before the patches, trees and grass.
 */
public class WoodedBadlandsGrassFeature extends Feature<NoneFeatureConfiguration> {

    public WoodedBadlandsGrassFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ChunkPos chunk = new ChunkPos(context.origin());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean changed = false;

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = chunk.getMinBlockX() + dx, z = chunk.getMinBlockZ() + dz;
                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
                pos.set(x, top, z);
                if (!level.getBlockState(pos).is(Blocks.COARSE_DIRT)) continue;
                if (!level.getBiome(pos).is(Biomes.WOODED_BADLANDS)) continue;
                level.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                changed = true;
            }
        }
        return changed;
    }
}
