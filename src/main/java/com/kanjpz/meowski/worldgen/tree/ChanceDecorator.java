package com.kanjpz.meowski.worldgen.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

/**
 * Runs another decorator on only some trees: with this chance per tree. E.g. vines on ~1 in 3 mangroves instead of
 * on every one (vanilla's vine decorator rolls per leaf block, so every tree ends up with some).
 */
public class ChanceDecorator extends TreeDecorator {
    public static final MapCodec<ChanceDecorator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(d -> d.chance),
            TreeDecorator.CODEC.fieldOf("decorator").forGetter(d -> d.decorator)
    ).apply(i, ChanceDecorator::new));

    private final float chance;
    private final TreeDecorator decorator;

    public ChanceDecorator(float chance, TreeDecorator decorator) {
        this.chance = chance;
        this.decorator = decorator;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return ModTrunkPlacerTypes.CHANCE.get();
    }

    @Override
    public void place(Context context) {
        if (context.random().nextFloat() < chance) decorator.place(context);
    }
}
