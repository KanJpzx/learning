package com.kanjpz.meowski.worldgen.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

import java.util.List;

/**
 * Like the bee nest decorator: some trees (chance = probability) get ONE spore blossom hanging under a log
 * with air below it (in practice under a branch, since trunk logs sit on logs/dirt).
 * Works in worldgen and when the tree grows from a sapling.
 */
public class SporeBlossomDecorator extends TreeDecorator {
    public static final MapCodec<SporeBlossomDecorator> CODEC = Codec.floatRange(0.0F, 1.0F)
            .fieldOf("probability")
            .xmap(SporeBlossomDecorator::new, d -> d.probability);

    private final float probability;

    public SporeBlossomDecorator(float probability) {
        this.probability = probability;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return ModTrunkPlacerTypes.SPORE_BLOSSOM.get();
    }

    @Override
    public void place(Context context) {
        if (context.random().nextFloat() >= probability) return;

        List<BlockPos> spots = context.logs().stream()
                .map(BlockPos::below)
                .filter(context::isAir)
                .toList();
        if (spots.isEmpty()) return;

        BlockPos pos = spots.get(context.random().nextInt(spots.size()));
        context.setBlock(pos, Blocks.SPORE_BLOSSOM.defaultBlockState());
    }
}
