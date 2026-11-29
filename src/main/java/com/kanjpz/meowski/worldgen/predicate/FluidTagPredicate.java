package com.kanjpz.meowski.worldgen.predicate;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicateType;
import net.minecraft.world.level.material.Fluid;

/**
 * Block predicate: "is the fluid at (pos + offset) in this fluid tag?"
 * <p>
 * Vanilla's own fluid predicate can't be built from a tag in code, and we need the
 * {@code #minecraft:water} tag so Streams: Reflowing river water counts as water.
 * JSON: {@code {"type": "meowskis:fluid_tag", "tag": "minecraft:water", "offset": [1, -1, 0]}}
 */
public record FluidTagPredicate(TagKey<Fluid> tag, Vec3i offset) implements BlockPredicate {

    public static final MapCodec<FluidTagPredicate> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TagKey.codec(Registries.FLUID).fieldOf("tag").forGetter(FluidTagPredicate::tag),
            Vec3i.offsetCodec(16).optionalFieldOf("offset", Vec3i.ZERO).forGetter(FluidTagPredicate::offset)
    ).apply(instance, FluidTagPredicate::new));

    @Override
    public boolean test(WorldGenLevel level, BlockPos pos) {
        return level.getFluidState(pos.offset(offset)).is(tag);
    }

    @Override
    public BlockPredicateType<?> type() {
        return ModBlockPredicates.FLUID_TAG.get();
    }
}
