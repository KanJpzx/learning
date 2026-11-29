package com.kanjpz.meowski.worldgen.predicate;

import com.kanjpz.meowski.meowski;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicateType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockPredicates {
    public static final DeferredRegister<BlockPredicateType<?>> BLOCK_PREDICATE_TYPES =
            DeferredRegister.create(Registries.BLOCK_PREDICATE_TYPE, meowski.MOD_ID);

    public static final DeferredHolder<BlockPredicateType<?>, BlockPredicateType<FluidTagPredicate>> FLUID_TAG =
            BLOCK_PREDICATE_TYPES.register("fluid_tag", () -> () -> FluidTagPredicate.CODEC);

    public static final DeferredHolder<BlockPredicateType<?>, BlockPredicateType<NotFreezingPredicate>> NOT_FREEZING =
            BLOCK_PREDICATE_TYPES.register("not_freezing", () -> () -> NotFreezingPredicate.CODEC);

    public static void register(IEventBus modEventBus) {
        BLOCK_PREDICATE_TYPES.register(modEventBus);
    }
}
