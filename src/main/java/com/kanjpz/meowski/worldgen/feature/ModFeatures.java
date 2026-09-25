package com.kanjpz.meowski.worldgen.feature;

import com.kanjpz.meowski.meowski;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, meowski.MOD_ID);

    public static final DeferredHolder<Feature<?>, BoulderFeature> BOULDER =
            FEATURES.register("boulder", () -> new BoulderFeature(BoulderConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, FallenLogFeature> FALLEN_LOG =
            FEATURES.register("fallen_log", () -> new FallenLogFeature(FallenLogConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, SnowyGroundFeature> SNOWY_GROUND =
            FEATURES.register("snowy_ground", () -> new SnowyGroundFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, StoneSlopeFeature> STONE_SLOPES =
            FEATURES.register("stone_slopes", () -> new StoneSlopeFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, BranchingMushroomFeature> BRANCHING_MUSHROOM =
            FEATURES.register("branching_mushroom", () -> new BranchingMushroomFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, RockPatchFeature> ROCK_PATCH =
            FEATURES.register("rock_patch", () -> new RockPatchFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, GiantMushroomFeature> GIANT_RED_MUSHROOM =
            FEATURES.register("giant_red_mushroom", () -> new GiantMushroomFeature(NoneFeatureConfiguration.CODEC, true));
    public static final DeferredHolder<Feature<?>, GiantMushroomFeature> GIANT_BROWN_MUSHROOM =
            FEATURES.register("giant_brown_mushroom", () -> new GiantMushroomFeature(NoneFeatureConfiguration.CODEC, false));

    public static final DeferredHolder<Feature<?>, StonyShoreRockFeature> STONY_SHORE_ROCK =
            FEATURES.register("stony_shore_rock", () -> new StonyShoreRockFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, BigFallenLogFeature> BIG_FALLEN_LOG =
            FEATURES.register("big_fallen_log", () -> new BigFallenLogFeature(FallenLogConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, WildWheatFeature> WILD_WHEAT =
            FEATURES.register("wild_wheat", () -> new WildWheatFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, OasisPondFeature> OASIS_POND =
            FEATURES.register("oasis_pond", () -> new OasisPondFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, WaterPoolFeature> WATER_POOL =
            FEATURES.register("water_pool", () -> new WaterPoolFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, WoodedBadlandsGrassFeature> WOODED_BADLANDS_GRASS =
            FEATURES.register("wooded_badlands_grass", () -> new WoodedBadlandsGrassFeature(NoneFeatureConfiguration.CODEC));

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
    }
}