package com.kanjpz.meowski.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Wild wheat field: a big, messy patch of FULLY GROWN wheat. Wheat can only live on farmland, so every wheat
 * block gets dry farmland under it. (Farmland with a crop on it never turns back into dirt.)
 * <p>
 * Shape: 4-7 overlapping blobs of different sizes scattered around the centre, each one only ~75% filled,
 * so you get a ragged, lumpy field with holes and stray stalks instead of a neat circle.
 */
public class WildWheatFeature extends Feature<NoneFeatureConfiguration> {

    /** How far the blob centres can be from the patch centre. */
    private static final int SPREAD = 6;
    /** Blob radius range. */
    private static final int MIN_BLOB = 2, MAX_BLOB = 4;
    /** Chance a spot inside a blob actually gets wheat (the rest are holes). */
    private static final float FILL = 0.75F;
    /** Chance of a stray stalk just outside the blobs. */
    private static final float STRAY = 0.12F;

    public WildWheatFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int blobs = 4 + random.nextInt(4);
        int[][] blob = new int[blobs][3]; // x offset, z offset, radius
        for (int i = 0; i < blobs; i++) {
            blob[i][0] = random.nextInt(SPREAD * 2 + 1) - SPREAD;
            blob[i][1] = random.nextInt(SPREAD * 2 + 1) - SPREAD;
            blob[i][2] = MIN_BLOB + random.nextInt(MAX_BLOB - MIN_BLOB + 1);
        }

        BlockState wheat = Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        BlockState farmland = Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 0);
        int reach = SPREAD + MAX_BLOB + 1;
        boolean placed = false;

        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                // inside any blob? (slightly squashed circles so blobs aren't perfectly round)
                boolean inside = false, near = false;
                for (int[] b : blob) {
                    double d = Math.sqrt(sq(dx - b[0]) + sq(dz - b[1]) * 1.2);
                    if (d <= b[2]) inside = true;
                    else if (d <= b[2] + 1.5) near = true;
                }
                float chance = inside ? FILL : near ? STRAY : 0F;
                if (chance == 0F || random.nextFloat() >= chance) continue;

                int x = origin.getX() + dx, z = origin.getZ() + dz;
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z); // first non-solid block
                BlockPos crop = new BlockPos(x, y, z);
                BlockPos ground = crop.below();
                if (Math.abs(y - origin.getY()) > 3) continue; // stay on roughly the same level, no cliffs

                BlockState groundState = level.getBlockState(ground);
                if (!groundState.is(Blocks.GRASS_BLOCK) && !groundState.is(Blocks.DIRT)) continue;
                if (!isClearable(level.getBlockState(crop))) continue;
                BlockState above = level.getBlockState(crop.above());
                if (!above.isAir() && !isClearable(above)) continue;

                // remove grass / tall grass (both halves) that was standing here
                if (!above.isAir()) level.setBlock(crop.above(), Blocks.AIR.defaultBlockState(), 2);
                level.setBlock(ground, farmland, 2);
                level.setBlock(crop, wheat, 2);
                placed = true;
            }
        }
        return placed;
    }

    /** Air or a plant we may replace (grass, flowers), never water. */
    private static boolean isClearable(BlockState state) {
        return state.isAir() || (state.canBeReplaced() && state.getFluidState().isEmpty());
    }

    private static double sq(double v) {
        return v * v;
    }
}
