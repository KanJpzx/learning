package com.kanjpz.meowski.worldgen.tree;

import com.kanjpz.meowski.meowski;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Our own trunk placers. */
public class ModTrunkPlacerTypes {
    public static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACER_TYPES =
            DeferredRegister.create(Registries.TRUNK_PLACER_TYPE, meowski.MOD_ID);

    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<EnglishOakTrunkPlacer>> ENGLISH_OAK =
            TRUNK_PLACER_TYPES.register("english_oak", () -> new TrunkPlacerType<>(EnglishOakTrunkPlacer.CODEC));

    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<TwoSectionTrunkPlacer>> TWO_SECTION =
            TRUNK_PLACER_TYPES.register("two_section", () -> new TrunkPlacerType<>(TwoSectionTrunkPlacer.CODEC));

    // ---- tree decorators ----
    public static final DeferredRegister<net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<?>> TREE_DECORATOR_TYPES =
            DeferredRegister.create(Registries.TREE_DECORATOR_TYPE, meowski.MOD_ID);

    public static final DeferredHolder<net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<?>,
            net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<SporeBlossomDecorator>> SPORE_BLOSSOM =
            TREE_DECORATOR_TYPES.register("spore_blossom",
                    () -> new net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<>(SporeBlossomDecorator.CODEC));

    public static final DeferredHolder<net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<?>,
            net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<ChanceDecorator>> CHANCE =
            TREE_DECORATOR_TYPES.register("chance",
                    () -> new net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType<>(ChanceDecorator.CODEC));


    // ---- foliage placers ----
    public static final DeferredRegister<net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType<?>> FOLIAGE_PLACER_TYPES =
            DeferredRegister.create(Registries.FOLIAGE_PLACER_TYPE, meowski.MOD_ID);

    public static final DeferredHolder<net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType<?>,
            net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType<BranchedSpruceFoliagePlacer>> BRANCHED_SPRUCE_FOLIAGE =
            FOLIAGE_PLACER_TYPES.register("branched_spruce",
                    () -> new net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType<>(BranchedSpruceFoliagePlacer.CODEC));
    public static void register(IEventBus modEventBus) {
        TRUNK_PLACER_TYPES.register(modEventBus);
        TREE_DECORATOR_TYPES.register(modEventBus);
        FOLIAGE_PLACER_TYPES.register(modEventBus);
    }
}
