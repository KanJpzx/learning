package com.kanjpz.meowski.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Small, shallow, wobbly-edged pool of water sunk into soft ground (mud, grass, dirt), with a mud floor.
 * Used to give the mangrove swamp more open water. The water level is the lowest ground around the pool, so it
 * never spills; bumpy spots are skipped.
 */
public class WaterPoolFeature extends Feature<NoneFeatureConfiguration> {

    private static final int MIN_RADIUS = 2, MAX_RADIUS = 5;
    private static final int MAX_UNEVEN = 3;

    public WaterPoolFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos center = context.origin();

        int radius = Mth.nextInt(random, MIN_RADIUS, MAX_RADIUS);
        double[] edge = new double[8];
        for (int i = 0; i < 8; i++) edge[i] = radius * (0.7 + random.nextDouble() * 0.6);
        int reach = radius + 3;

        int waterY = Integer.MAX_VALUE, highest = Integer.MIN_VALUE;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                if (dist(dx, dz, edge) > 1.0 + 1.5 / radius) continue;
                int x = center.getX() + dx, z = center.getZ() + dz;
                int y = TerrainEdit.top(level, x, z);
                BlockState ground = level.getBlockState(new BlockPos(x, y, z));
                if (!ground.getFluidState().isEmpty()) continue;           // already water: fine, joins it
                if (!ground.is(BlockTags.DIRT) && !ground.is(Blocks.CLAY)) return false; // only soft ground
                waterY = Math.min(waterY, y);
                highest = Math.max(highest, y);
            }
        }
        if (waterY == Integer.MAX_VALUE || highest - waterY > MAX_UNEVEN) return false;

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean placed = false;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double d = dist(dx, dz, edge);
                if (d >= 1.0) continue;
                int x = center.getX() + dx, z = center.getZ() + dz;
                int ground = TerrainEdit.top(level, x, z);
                if (!level.getFluidState(pos.set(x, ground, z)).isEmpty()) continue;

                for (int y = waterY + 1; y <= ground; y++) {
                    TerrainEdit.set(level, pos.set(x, y, z), Blocks.AIR.defaultBlockState());
                }
                int depth = d < 0.5 ? 2 : 1;
                for (int y = waterY - depth + 1; y <= waterY; y++) {
                    TerrainEdit.set(level, pos.set(x, y, z), Blocks.WATER.defaultBlockState());
                }
                TerrainEdit.set(level, pos.set(x, waterY - depth, z), Blocks.MUD.defaultBlockState());
                placed = true;
            }
        }
        return placed;
    }

    private static double dist(int dx, int dz, double[] edge) {
        double angle = Math.atan2(dz, dx) / (Math.PI * 2) * 8;
        if (angle < 0) angle += 8;
        int i = (int) angle;
        double t = angle - i;
        t = t * t * (3 - 2 * t);
        double r = Mth.lerp(t, edge[i % 8], edge[(i + 1) % 8]);
        return Math.sqrt(dx * dx + dz * dz) / r;
    }
}
