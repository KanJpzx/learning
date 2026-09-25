package com.kanjpz.meowski.block.custom;

import com.kanjpz.meowski.block.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Thick moss: slows you down (speedFactor in ModBlocks), counts as dirt so grass, flowers,
 * ferns, saplings and berry bushes can be planted on it (via the minecraft:dirt tag in
 * ModBlockTagProvider), and spreads with bonemeal like vanilla moss.
 */
public class ThickMossBlock extends Block implements BonemealableBlock {
    public static final MapCodec<ThickMossBlock> CODEC =
            simpleCodec(ThickMossBlock::new);

    private static final int SPREAD_RADIUS = 3;

    public ThickMossBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<ThickMossBlock> codec() {
        return CODEC;
    }

    // ---------------- bonemeal ----------------

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return level.getBlockState(pos.above()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    /**
     * Like vanilla moss: turns nearby stone/dirt/grass into thick moss (more likely closer in),
     * then sprinkles thick moss carpet, short grass and ferns on top.
     */
    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        BlockState moss = ModBlocks.THICK_MOSS.get().defaultBlockState();

        for (BlockPos target : BlockPos.betweenClosed(
                pos.offset(-SPREAD_RADIUS, -1, -SPREAD_RADIUS),
                pos.offset(SPREAD_RADIUS, 1, SPREAD_RADIUS))) {

            int dist = Math.max(Math.abs(target.getX() - pos.getX()), Math.abs(target.getZ() - pos.getZ()));
            float chance = dist <= 1 ? 0.9f : dist == 2 ? 0.6f : 0.3f;
            if (random.nextFloat() >= chance) continue;

            BlockState current = level.getBlockState(target);
            BlockPos above = target.above();
            BlockState aboveState = level.getBlockState(above);

            // only convert exposed ground, never bury stuff
            if (!(aboveState.isAir() || aboveState.canBeReplaced())) continue;
            if (!aboveState.getFluidState().isEmpty()) continue;

            boolean isMoss = current.is(this);
            if (!isMoss && !current.is(BlockTags.MOSS_REPLACEABLE)) continue; // stone, dirt, grass, deepslate...

            if (!isMoss) {
                level.setBlock(target, moss, 3);
            }

            if (aboveState.isAir()) {
                BlockState plant = pickPlant(random);
                if (plant != null && plant.canSurvive(level, above)) {
                    level.setBlock(above, plant, 3);
                }
            }
        }
    }

    private static BlockState pickPlant(RandomSource random) {
        float roll = random.nextFloat();
        if (roll < 0.30f) return ModBlocks.THICK_MOSS_CARPET.get().defaultBlockState();
        if (roll < 0.45f) return Blocks.SHORT_GRASS.defaultBlockState();
        if (roll < 0.52f) return Blocks.FERN.defaultBlockState();
        return null; // leave some bare moss
    }
}
