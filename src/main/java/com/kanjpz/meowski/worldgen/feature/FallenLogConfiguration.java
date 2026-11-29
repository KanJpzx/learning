package com.kanjpz.meowski.worldgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * @param log    which log to use — sampled ONCE per fallen log, so a weighted provider
 *               (e.g. 70% oak / 30% birch) gives whole oak or whole birch logs, never mixed
 * @param length how many blocks the lying trunk is
 * @param moss   ground block placed around the log (e.g. forest moss, vanilla moss block)
 * @param carpet carpet placed on the moss and on top of the log
 */
public record FallenLogConfiguration(
        BlockStateProvider log,
        IntProvider length,
        BlockState moss,
        BlockState carpet
) implements FeatureConfiguration {
    public static final Codec<FallenLogConfiguration> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BlockStateProvider.CODEC.fieldOf("log").forGetter(FallenLogConfiguration::log),
                    IntProvider.CODEC.fieldOf("length").forGetter(FallenLogConfiguration::length),
                    BlockState.CODEC.fieldOf("moss").forGetter(FallenLogConfiguration::moss),
                    BlockState.CODEC.fieldOf("carpet").forGetter(FallenLogConfiguration::carpet)
            ).apply(instance, FallenLogConfiguration::new));
}
