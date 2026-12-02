package com.kanjpz.meowski.worldgen;


import com.kanjpz.meowski.worldgen.predicate.NotFreezingPredicate;
import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.meowski;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.VegetationFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.material.Fluids;

import java.util.List;



public class ModPlacedFeatures {
    public static final ResourceKey<PlacedFeature> WILLOW_KEY = registerKey("willow");
    public static final ResourceKey<PlacedFeature> OAK_KEY = registerKey("oak");
    public static final ResourceKey<PlacedFeature> BIRCH_KEY = registerKey("birch");
    public static final ResourceKey<PlacedFeature> TAIGA_KEY = registerKey("taiga");
    public static final ResourceKey<PlacedFeature> BIRCH_FOREST_KEY = registerKey("birch_forest");

    public static final ResourceKey<PlacedFeature> BUSH_KEY = registerKey("bush");
    public static final ResourceKey<PlacedFeature> CATTAILS_KEY = registerKey("cattails");
    public static final ResourceKey<PlacedFeature> LILY_PADS_KEY = registerKey("lily_pads");
    public static final ResourceKey<PlacedFeature> UNCOMMON_SPRUCE_KEY = registerKey("uncommon_spruce");
    public static final ResourceKey<PlacedFeature> MEADOW_SPRUCE_GROUP_KEY = registerKey("meadow_spruce_group");
    public static final ResourceKey<PlacedFeature> MEADOW_THICK_MOSS_KEY = registerKey("meadow_thick_moss");
    public static final ResourceKey<PlacedFeature> SNOWY_GROUND_KEY = registerKey("snowy_ground");
    public static final ResourceKey<PlacedFeature> STONE_SLOPES_KEY = registerKey("stone_slopes");
    public static final ResourceKey<PlacedFeature> STONY_SHORE_ROCK_KEY = registerKey("stony_shore_rock");
    public static final ResourceKey<PlacedFeature> BIRCH_THICK_MOSS_KEY = registerKey("birch_thick_moss");

    public static final ResourceKey<PlacedFeature> FOREST_FLOOR_MIX_KEY = registerKey("forest_floor_mix");
    public static final ResourceKey<PlacedFeature> THICK_MOSS_PATCH_KEY = registerKey("thick_moss_patch");
    public static final ResourceKey<PlacedFeature> PODZOL_PATCH_KEY = registerKey("podzol_patch");
    public static final ResourceKey<PlacedFeature> THICK_MOSS_CARPET_KEY = registerKey("thick_moss_carpet_patch");

    public static final ResourceKey<PlacedFeature> BOULDER_KEY = registerKey("boulder");
    public static final ResourceKey<PlacedFeature> LARGE_BOULDER_KEY = registerKey("large_boulder");

    public static final ResourceKey<PlacedFeature> DENSE_FOREST_GRASS_KEY = registerKey("dense_forest_grass");
    public static final ResourceKey<PlacedFeature> DENSE_TALL_GRASS_KEY = registerKey("dense_tall_grass");

    public static final ResourceKey<PlacedFeature> TALL_BIRCH_KEY = registerKey("tall_birch");
    public static final ResourceKey<PlacedFeature> AUTUMN_OAK_KEY = registerKey("autumn_oak");

    public static final ResourceKey<PlacedFeature> PLAINS_OAK_KEY = registerKey("plains_oak");
    public static final ResourceKey<PlacedFeature> PLAINS_BIRCH_KEY = registerKey("plains_birch");
    public static final ResourceKey<PlacedFeature> PLAINS_EXTRA_FLOWERS_KEY = registerKey("plains_extra_flowers");

    public static final ResourceKey<PlacedFeature> FALLEN_OAK_LOG_KEY = registerKey("fallen_oak_log");
    public static final ResourceKey<PlacedFeature> FALLEN_BIRCH_LOG_KEY = registerKey("fallen_birch_log");
    public static final ResourceKey<PlacedFeature> FALLEN_SPRUCE_LOG_KEY = registerKey("fallen_spruce_log");
    public static final ResourceKey<PlacedFeature> FALLEN_PINE_LOG_KEY = registerKey("fallen_pine_log");
    // pine forest (meowskis:pine_forest) gets its own copies so its feature order can never clash with other biomes
    public static final ResourceKey<PlacedFeature> PINE_FOREST_TREES_KEY = registerKey("pine_forest_trees");
    public static final ResourceKey<PlacedFeature> FALLEN_FLOWER_FOREST_LOG_KEY = registerKey("fallen_flower_forest_log");
    public static final ResourceKey<PlacedFeature> FALLEN_CHERRY_LOG_KEY = registerKey("fallen_cherry_log");
    public static final ResourceKey<PlacedFeature> CHERRY_PETAL_PATCH_KEY = registerKey("cherry_petal_patch");
    // cherry grove copies of shared features — own placed features so the grove can never cause a feature order cycle
    public static final ResourceKey<PlacedFeature> CHERRY_GROVE_AZALEA_KEY = registerKey("cherry_grove_azalea");
    public static final ResourceKey<PlacedFeature> CHERRY_GROVE_GRASS_KEY = registerKey("cherry_grove_grass");
    public static final ResourceKey<PlacedFeature> CHERRY_GROVE_FLOOR_MIX_KEY = registerKey("cherry_grove_floor_mix");
    public static final ResourceKey<PlacedFeature> CHERRY_GROVE_MOSS_KEY = registerKey("cherry_grove_moss");
    // dark forest copies of shared features (same reason: no feature order cycles)
    public static final ResourceKey<PlacedFeature> DARK_FOREST_GRASS_KEY = registerKey("dark_forest_grass");
    public static final ResourceKey<PlacedFeature> DARK_FOREST_FLOOR_MIX_KEY = registerKey("dark_forest_floor_mix");
    public static final ResourceKey<PlacedFeature> DARK_FOREST_MUSHROOM_KEY = registerKey("dark_forest_mushroom");
    public static final ResourceKey<PlacedFeature> GIANT_RED_MUSHROOM_KEY = registerKey("giant_red_mushroom");
    public static final ResourceKey<PlacedFeature> GIANT_BROWN_MUSHROOM_KEY = registerKey("giant_brown_mushroom");
    public static final ResourceKey<PlacedFeature> MUSHROOM_FIELDS_BRANCHING_KEY = registerKey("mushroom_fields_branching");
    public static final ResourceKey<PlacedFeature> MUSHROOM_FIELDS_GRASS_KEY = registerKey("mushroom_fields_grass");
    public static final ResourceKey<PlacedFeature> MYCELIUM_PODZOL_KEY = registerKey("mycelium_podzol");
    public static final ResourceKey<PlacedFeature> MYCELIUM_COARSE_DIRT_KEY = registerKey("mycelium_coarse_dirt");
    public static final ResourceKey<PlacedFeature> MYCELIUM_ROOTED_DIRT_KEY = registerKey("mycelium_rooted_dirt");
    public static final ResourceKey<PlacedFeature> OLD_GROWTH_PODZOL_KEY = registerKey("old_growth_podzol");
    public static final ResourceKey<PlacedFeature> OLD_GROWTH_COARSE_DIRT_KEY = registerKey("old_growth_coarse_dirt");
    public static final ResourceKey<PlacedFeature> OLD_GROWTH_ROOTED_DIRT_KEY = registerKey("old_growth_rooted_dirt");
    public static final ResourceKey<PlacedFeature> OLD_GROWTH_FLOOR_MIX_KEY = registerKey("old_growth_floor_mix");
    public static final ResourceKey<PlacedFeature> OLD_GROWTH_GRASS_KEY = registerKey("old_growth_grass");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_COARSE_DIRT_KEY = registerKey("windswept_coarse_dirt");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_ROCK_KEY = registerKey("windswept_rock");
    public static final ResourceKey<PlacedFeature> TAIGA_PINE_KEY = registerKey("taiga_pine");
    public static final ResourceKey<PlacedFeature> PINE_FOREST_SPRUCE_KEY = registerKey("pine_forest_spruce");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_THICK_MOSS_KEY = registerKey("windswept_thick_moss");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_MOSS_CARPET_KEY = registerKey("windswept_moss_carpet");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_FLOWERS_KEY = registerKey("windswept_flowers");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_PODZOL_KEY = registerKey("windswept_podzol");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_FLOOR_MIX_KEY = registerKey("windswept_floor_mix");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_GRASS_KEY = registerKey("windswept_grass");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_HILLS_OAK_KEY = registerKey("windswept_hills_oak");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_HILLS_SPRUCE_KEY = registerKey("windswept_hills_spruce");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_HILLS_PINE_KEY = registerKey("windswept_hills_pine");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_FOREST_OAK_KEY = registerKey("windswept_forest_oak");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_FOREST_BIRCH_KEY = registerKey("windswept_forest_birch");
    public static final ResourceKey<PlacedFeature> WINDSWEPT_FOREST_SPRUCE_KEY = registerKey("windswept_forest_spruce");
    public static final ResourceKey<PlacedFeature> DARK_FOREST_PODZOL_KEY = registerKey("dark_forest_podzol");
    public static final ResourceKey<PlacedFeature> FALLEN_DARK_OAK_LOG_KEY = registerKey("fallen_dark_oak_log");
    public static final ResourceKey<PlacedFeature> DARK_FOREST_OAK_KEY = registerKey("dark_forest_oak");

    public static final ResourceKey<PlacedFeature> WILLOW_NEAR_WATER_KEY = registerKey("willow_near_water");
    public static final ResourceKey<PlacedFeature> SWAMP_OAK_KEY = registerKey("swamp_oak");
    public static final ResourceKey<PlacedFeature> FLOWER_FOREST_AZALEA_KEY = registerKey("flower_forest_azalea");
    public static final ResourceKey<PlacedFeature> FLOWER_FOREST_OAK_KEY = registerKey("flower_forest_oak");
    public static final ResourceKey<PlacedFeature> FLOWER_FOREST_BIRCH_KEY = registerKey("flower_forest_birch");
    public static final ResourceKey<PlacedFeature> MOSS_PATCH_KEY = registerKey("moss_patch");

    // ---------------- preset tree generation (trees in ModTreePresets) ----------------
    public static final ResourceKey<PlacedFeature> DARK_OAK_KEY = registerKey("dark_oak");
    public static final ResourceKey<PlacedFeature> MEGA_DARK_OAK_KEY = registerKey("mega_dark_oak");
    public static final ResourceKey<PlacedFeature> JUNGLE_KEY = registerKey("jungle");
    public static final ResourceKey<PlacedFeature> SPARSE_JUNGLE_KEY = registerKey("sparse_jungle");
    public static final ResourceKey<PlacedFeature> MEGA_JUNGLE_KEY = registerKey("mega_jungle");
    public static final ResourceKey<PlacedFeature> JUNGLE_BUSH_KEY = registerKey("jungle_bush");
    public static final ResourceKey<PlacedFeature> FALLEN_JUNGLE_LOG_KEY = registerKey("fallen_jungle_log");
    public static final ResourceKey<PlacedFeature> JUNGLE_GRASS_KEY = registerKey("jungle_grass");
    public static final ResourceKey<PlacedFeature> JUNGLE_VINES_KEY = registerKey("jungle_vines");
    public static final ResourceKey<PlacedFeature> JUNGLE_TALL_GRASS_KEY = registerKey("jungle_tall_grass");
    public static final ResourceKey<PlacedFeature> OASIS_POND_KEY = registerKey("oasis_pond");
    public static final ResourceKey<PlacedFeature> MANGROVE_POOL_KEY = registerKey("mangrove_pool");
    public static final ResourceKey<PlacedFeature> MANGROVE_LILY_PADS_KEY = registerKey("mangrove_lily_pads");
    public static final ResourceKey<PlacedFeature> SWAMP_COARSE_DIRT_KEY = registerKey("swamp_coarse_dirt");
    public static final ResourceKey<PlacedFeature> SWAMP_ROOTED_DIRT_KEY = registerKey("swamp_rooted_dirt");
    public static final ResourceKey<PlacedFeature> WOODED_BADLANDS_GRASS_KEY = registerKey("wooded_badlands_grass");
    public static final ResourceKey<PlacedFeature> WOODED_BADLANDS_FERNS_KEY = registerKey("wooded_badlands_ferns");
    public static final ResourceKey<PlacedFeature> WOODED_BADLANDS_TALL_GRASS_KEY = registerKey("wooded_badlands_tall_grass");
    public static final ResourceKey<PlacedFeature> WOODED_BADLANDS_TALL_PATCH_KEY = registerKey("wooded_badlands_tall_patch");
    public static final ResourceKey<PlacedFeature> WOODED_BADLANDS_COARSE_DIRT_KEY = registerKey("wooded_badlands_coarse_dirt");
    public static final ResourceKey<PlacedFeature> WOODED_BADLANDS_PODZOL_KEY = registerKey("wooded_badlands_podzol");
    public static final ResourceKey<PlacedFeature> WOODED_BADLANDS_ROOTED_DIRT_KEY = registerKey("wooded_badlands_rooted_dirt");
    public static final ResourceKey<PlacedFeature> WOODED_BADLANDS_PINE_KEY = registerKey("wooded_badlands_pine");
    public static final ResourceKey<PlacedFeature> BADLANDS_BOULDER_KEY = registerKey("badlands_boulder");
    public static final ResourceKey<PlacedFeature> BADLANDS_LARGE_BOULDER_KEY = registerKey("badlands_large_boulder");
    public static final ResourceKey<PlacedFeature> DESERT_SMOOTH_SANDSTONE_KEY = registerKey("desert_smooth_sandstone");
    public static final ResourceKey<PlacedFeature> DESERT_BOULDER_KEY = registerKey("desert_boulder");
    public static final ResourceKey<PlacedFeature> DESERT_LARGE_BOULDER_KEY = registerKey("desert_large_boulder");
    public static final ResourceKey<PlacedFeature> JUNGLE_PODZOL_KEY = registerKey("jungle_podzol");
    public static final ResourceKey<PlacedFeature> JUNGLE_TORCHFLOWER_KEY = registerKey("jungle_torchflower");
    public static final ResourceKey<PlacedFeature> JUNGLE_PITCHER_KEY = registerKey("jungle_pitcher");
    public static final ResourceKey<PlacedFeature> JUNGLE_COARSE_DIRT_KEY = registerKey("jungle_coarse_dirt");
    public static final ResourceKey<PlacedFeature> JUNGLE_ROOTED_DIRT_KEY = registerKey("jungle_rooted_dirt");
    public static final ResourceKey<PlacedFeature> JUNGLE_BOULDER_KEY = registerKey("jungle_boulder");
    public static final ResourceKey<PlacedFeature> JUNGLE_LARGE_BOULDER_KEY = registerKey("jungle_large_boulder");
    public static final ResourceKey<PlacedFeature> ACACIA_KEY = registerKey("acacia");
    public static final ResourceKey<PlacedFeature> MEGA_ACACIA_KEY = registerKey("mega_acacia");
    // savanna (own copies of shared features → no feature order cycles)
    public static final ResourceKey<PlacedFeature> SAVANNA_TALL_GRASS_KEY = registerKey("savanna_tall_grass");
    public static final ResourceKey<PlacedFeature> SAVANNA_WILD_WHEAT_KEY = registerKey("savanna_wild_wheat");
    public static final ResourceKey<PlacedFeature> SAVANNA_PACKED_MUD_KEY = registerKey("savanna_packed_mud");
    public static final ResourceKey<PlacedFeature> SAVANNA_COARSE_DIRT_KEY = registerKey("savanna_coarse_dirt");
    public static final ResourceKey<PlacedFeature> SAVANNA_ROOTED_DIRT_KEY = registerKey("savanna_rooted_dirt");
    public static final ResourceKey<PlacedFeature> FALLEN_ACACIA_LOG_KEY = registerKey("fallen_acacia_log");
    public static final ResourceKey<PlacedFeature> SAVANNA_BOULDER_KEY = registerKey("savanna_boulder");
    public static final ResourceKey<PlacedFeature> SAVANNA_LARGE_BOULDER_KEY = registerKey("savanna_large_boulder");
    public static final ResourceKey<PlacedFeature> CHERRY_KEY = registerKey("cherry");
    public static final ResourceKey<PlacedFeature> MANGROVE_KEY = registerKey("mangrove");
    public static final ResourceKey<PlacedFeature> MANGROVE_ROOTLESS_KEY = registerKey("mangrove_rootless");
    public static final ResourceKey<PlacedFeature> PINE_KEY = registerKey("pine");
    public static final ResourceKey<PlacedFeature> MEGA_PINE_KEY = registerKey("mega_pine");
    public static final ResourceKey<PlacedFeature> OLD_GROWTH_SPRUCE_KEY = registerKey("old_growth_spruce");
    public static final ResourceKey<PlacedFeature> GIANT_SPRUCE_KEY = registerKey("giant_spruce");


    /** Ground patches / grass: the given amount, spread in the chunk, on the surface, in the biome. */
    private static List<PlacementModifier> groundPatchPlacement(PlacementModifier amount) {
        return List.of(amount, InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome());
    }
    private static List<PlacementModifier> fallenLogPlacement() {
        return List.of(CountPlacement.of(1),
                RarityFilter.onAverageOnceEvery(3),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                BiomeFilter.biome());
    }


    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);
        var vanillaConfiguredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, WILLOW_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.WILLOW_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(2,0.2f, 1),
                        ModBlocks.WILLOW_SAPLING.get()));

        // Willows along rivers/lakes (vanilla AND Streams water): on land, within ~6 blocks of water.
        // ~1 attempt per chunk; only attempts that land on a bank succeed → uncommon, only near water.
        register(context, WILLOW_NEAR_WATER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.WILLOW_KEY),
                List.of(CountPlacement.of(3),
                        RarityFilter.onAverageOnceEvery(3),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(0),          // never standing in water
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BlockPredicateFilter.forPredicate(WaterPredicates.waterNearby(2, 4, 6)),
                        PlacementUtils.filteredByBlockSurvival(ModBlocks.WILLOW_SAPLING.get()), // on dirt/grass = land
                        BiomeFilter.biome()));

        // Swamp oaks in swamps — like vanilla swamp trees they may stand in shallow water (up to 2 deep)
        register(context, SWAMP_OAK_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.SWAMP_OAK_KEY),
                List.of(PlacementUtils.countExtra(2, 0.1f, 1),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(2),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BiomeFilter.biome(),
                        PlacementUtils.filteredByBlockSurvival(ModBlocks.SWAMP_OAK_SAPLING.get())));

        // Reworked azalea trees in flower forests: ~1 every 2 chunks
        register(context, FLOWER_FOREST_AZALEA_KEY, configuredFeatures.getOrThrow(TreeFeatures.AZALEA_TREE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(0, 0.5f, 1), Blocks.AZALEA));

        // Flower forest: fewer trees than the forest (~4.6 oak + 1.1 birch per chunk there),
        // way more than plains. Here: ~1.5 oak + ~0.5 birch per chunk.
        register(context, FLOWER_FOREST_OAK_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.OAK_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.5f, 1), Blocks.OAK_SAPLING));
        register(context, FLOWER_FOREST_BIRCH_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BIRCH_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(2), Blocks.BIRCH_SAPLING));

        register(context, FALLEN_FLOWER_FOREST_LOG_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FALLEN_FLOWER_FOREST_LOG_KEY),
                fallenLogPlacement());

        // 1-2 small vanilla moss patches per chunk
        register(context, MOSS_PATCH_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MOSS_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(1, 2)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));

        register(context, OAK_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.OAK_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(4, 0.2f, 3),
                        Blocks.OAK_SAPLING));

        register(context, BIRCH_FOREST_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BIRCH_FOREST_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(4, 0.2f, 3),
                        Blocks.BIRCH_SAPLING));

        register(context, TAIGA_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TAIGA_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(4, 0.2f, 3),
                        Blocks.SPRUCE_SAPLING));

        // Plains: lone forest oaks/birches, with bee nests. Vanilla plains = 1 tree per ~20 chunks;
        // this is oak 1 per ~12 chunks + birch 1 per ~36 chunks ≈ a tree every ~9 chunks (a bit over 2x vanilla).
        register(context, PLAINS_OAK_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.OAK_BEES_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(12), Blocks.OAK_SAPLING));
        register(context, PLAINS_BIRCH_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BIRCH_BEES_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(36), Blocks.BIRCH_SAPLING));

        // Extra plains flower patches on top of vanilla's (same flower mix: dandelion, poppy, tulips, oxeye, cornflower...)
        register(context, PLAINS_EXTRA_FLOWERS_KEY, vanillaConfiguredFeatures.getOrThrow(VegetationFeatures.FLOWER_PLAIN),
                List.of(RarityFilter.onAverageOnceEvery(2),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP,
                        BiomeFilter.biome()));

        register(context, TALL_BIRCH_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TALL_BIRCH_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(5, 0.2f, 2),
                        Blocks.BIRCH_SAPLING));

        // autumn oaks between the birches: ~1.5 per chunk (birch forests have ~4.5 birches per chunk)
        register(context, AUTUMN_OAK_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.AUTUMN_OAK_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(0, 0.5f, 1), Blocks.OAK_SAPLING)); // avg 0.5 per chunk (half the chunks get one)

        // fallen logs: 1 attempt per chunk at 1-in-3 (about half as many as before); slopes reject some
        register(context, FALLEN_OAK_LOG_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FALLEN_OAK_LOG_KEY),
                fallenLogPlacement());
        register(context, FALLEN_BIRCH_LOG_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FALLEN_BIRCH_LOG_KEY),
                fallenLogPlacement());
        register(context, FALLEN_SPRUCE_LOG_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FALLEN_SPRUCE_LOG_KEY),
                fallenLogPlacement());
        register(context, FALLEN_PINE_LOG_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FALLEN_PINE_LOG_KEY),
                fallenLogPlacement());
        // pine forest: same density as taiga, pines instead of spruces
        register(context, PINE_FOREST_TREES_KEY, configuredFeatures.getOrThrow(ModTreePresets.PINE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(4, 0.2f, 3), ModBlocks.PINE_SAPLING.get()));
        register(context, FALLEN_CHERRY_LOG_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FALLEN_CHERRY_LOG_KEY),
                fallenLogPlacement());

        // cherry grove petal patches: 1-2 patches in every chunk
        register(context, CHERRY_PETAL_PATCH_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.CHERRY_PETAL_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(1, 2)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));

        // cherry grove: azaleas (~1.5 per chunk), short grass + small ferns, coarse/rooted dirt floor
        register(context, CHERRY_GROVE_AZALEA_KEY, configuredFeatures.getOrThrow(TreeFeatures.AZALEA_TREE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.5f, 1), Blocks.AZALEA));
        register(context, CHERRY_GROVE_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.DENSE_FOREST_GRASS_KEY),
                List.of(CountPlacement.of(UniformInt.of(8, 12)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, CHERRY_GROVE_FLOOR_MIX_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FOREST_FLOOR_MIX_KEY),
                List.of(CountPlacement.of(3),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // cherry grove: vanilla moss patches, same amount as the plains (1-2 per chunk)
        register(context, CHERRY_GROVE_MOSS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MOSS_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(1, 2)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));

        // dark forest: short grass + small ferns and the coarse/rooted dirt floor, same amounts as the forest
        register(context, DARK_FOREST_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.DENSE_FOREST_GRASS_KEY),
                List.of(CountPlacement.of(UniformInt.of(8, 12)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, DARK_FOREST_FLOOR_MIX_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FOREST_FLOOR_MIX_KEY),
                List.of(CountPlacement.of(3),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // dark forest podzol patches, same as the taiga's (2 per chunk)
        register(context, DARK_FOREST_PODZOL_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.PODZOL_PATCH_KEY),
                List.of(CountPlacement.of(2),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // dark forest: big fallen dark oaks (same amount as the other fallen logs) + some normal oaks between the giants
        // (~2 per chunk, a bit more than the cherry grove's azaleas)
        // big fallen dark oaks are rarer than the other fallen logs (1 try per 8 chunks instead of per 3)
        register(context, FALLEN_DARK_OAK_LOG_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FALLEN_DARK_OAK_LOG_KEY),
                List.of(RarityFilter.onAverageOnceEvery(8),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, DARK_FOREST_OAK_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.OAK_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.5f, 2), Blocks.OAK_SAPLING));
        // dark forest mushroom trees: 1 try per chunk at 1-in-2. Tries that land under thick canopy fail (no room),
        // so they end up in the gaps between the oaks.
        // ---- old growth spruce / pine taiga ground: taiga-style patches (more podzol + coarse dirt) instead of
        //      vanilla's striped surface pattern (that's replaced by grass in the surface rule) ----
        register(context, OLD_GROWTH_PODZOL_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.PODZOL_PATCH_KEY),
                groundPatchPlacement(CountPlacement.of(4)));
        register(context, OLD_GROWTH_COARSE_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.COARSE_DIRT_PATCH_KEY),
                groundPatchPlacement(CountPlacement.of(2)));
        register(context, OLD_GROWTH_ROOTED_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.ROOTED_DIRT_PATCH_KEY),
                groundPatchPlacement(CountPlacement.of(1)));
        register(context, OLD_GROWTH_FLOOR_MIX_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FOREST_FLOOR_MIX_KEY),
                groundPatchPlacement(CountPlacement.of(3)));
        register(context, OLD_GROWTH_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.DENSE_FOREST_GRASS_KEY),
                groundPatchPlacement(CountPlacement.of(UniformInt.of(5, 8))));

        // ---- windswept hills + windswept forest (one family with the meadow): grass with coarse dirt and rocky
        //      patches, forest grass + ferns; windswept forest also gets the taiga's podzol / floor mix ----
        register(context, WINDSWEPT_COARSE_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.COARSE_DIRT_PATCH_KEY),
                groundPatchPlacement(CountPlacement.of(2)));
        // deep rock patches (RockPatchFeature): ~1 per chunk
        register(context, WINDSWEPT_ROCK_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.ROCK_PATCH_KEY),
                groundPatchPlacement(CountPlacement.of(UniformInt.of(0, 2))));
        // meadow-like: thick moss vegetation patches + moss carpets, meadow flowers
        register(context, WINDSWEPT_THICK_MOSS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.THICK_MOSS_VEGETATION_PATCH_KEY),
                groundPatchPlacement(CountPlacement.of(UniformInt.of(1, 2))));
        register(context, WINDSWEPT_MOSS_CARPET_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.THICK_MOSS_CARPET_KEY),
                groundPatchPlacement(CountPlacement.of(2)));
        register(context, WINDSWEPT_FLOWERS_KEY, configuredFeatures.getOrThrow(VegetationFeatures.FLOWER_MEADOW),
                groundPatchPlacement(CountPlacement.of(1)));
        register(context, WINDSWEPT_PODZOL_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.PODZOL_PATCH_KEY),
                groundPatchPlacement(CountPlacement.of(2)));
        register(context, WINDSWEPT_FLOOR_MIX_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FOREST_FLOOR_MIX_KEY),
                groundPatchPlacement(CountPlacement.of(2)));
        register(context, WINDSWEPT_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.DENSE_FOREST_GRASS_KEY),
                groundPatchPlacement(CountPlacement.of(UniformInt.of(10, 14))));
        // windswept hills trees: scattered autumn oak, spruce and pine (~1 tree per chunk in all)
        register(context, WINDSWEPT_HILLS_OAK_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.AUTUMN_OAK_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(3), Blocks.OAK_SAPLING));
        register(context, WINDSWEPT_HILLS_SPRUCE_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TAIGA_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(3), Blocks.SPRUCE_SAPLING));
        register(context, WINDSWEPT_HILLS_PINE_KEY, configuredFeatures.getOrThrow(ModTreePresets.PINE),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(4), ModBlocks.PINE_SAPLING.get()));
        // windswept forest trees: autumn oak + birch + spruce mix, a bit less dense than a taiga
        register(context, WINDSWEPT_FOREST_OAK_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.AUTUMN_OAK_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.25f, 1), Blocks.OAK_SAPLING));
        register(context, WINDSWEPT_FOREST_BIRCH_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BIRCH_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.25f, 1), Blocks.BIRCH_SAPLING));
        register(context, WINDSWEPT_FOREST_SPRUCE_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TAIGA_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.25f, 1), Blocks.SPRUCE_SAPLING));
        // a few pines among the taiga's spruces (~1 per 2 chunks); the pine forest gets a real share of spruces
        register(context, TAIGA_PINE_KEY, configuredFeatures.getOrThrow(ModTreePresets.PINE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(0, 0.5f, 1), ModBlocks.PINE_SAPLING.get()));
        // ~2.5 spruces per chunk among ~4.6 pines (2026-11-28b: was ~0.5)
        register(context, PINE_FOREST_SPRUCE_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TAIGA_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.5f, 1), Blocks.SPRUCE_SAPLING));
        // ---- mushroom fields (own placed copies → no feature order cycles) ----
        // giant mushrooms: ~1 of each per 4 chunks (tries without room fail, so a bit fewer)
        register(context, GIANT_RED_MUSHROOM_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.GIANT_RED_MUSHROOM_KEY),
                List.of(RarityFilter.onAverageOnceEvery(4),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, GIANT_BROWN_MUSHROOM_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.GIANT_BROWN_MUSHROOM_KEY),
                List.of(RarityFilter.onAverageOnceEvery(4),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // the dark forest's branching mushroom trees, 1 per chunk
        register(context, MUSHROOM_FIELDS_BRANCHING_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BRANCHING_MUSHROOM_KEY),
                List.of(CountPlacement.of(1),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // short grass + ferns (purple from the biome colour)
        register(context, MUSHROOM_FIELDS_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.DENSE_FOREST_GRASS_KEY),
                List.of(CountPlacement.of(UniformInt.of(4, 7)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // ground patches on the mycelium: podzol 2 / chunk, coarse dirt 1 / chunk, rooted dirt 1 per 2 chunks
        register(context, MYCELIUM_PODZOL_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MYCELIUM_PODZOL_KEY),
                List.of(CountPlacement.of(2),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, MYCELIUM_COARSE_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MYCELIUM_COARSE_DIRT_KEY),
                List.of(CountPlacement.of(1),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, MYCELIUM_ROOTED_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MYCELIUM_ROOTED_DIRT_KEY),
                List.of(RarityFilter.onAverageOnceEvery(2),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));

        register(context, DARK_FOREST_MUSHROOM_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BRANCHING_MUSHROOM_KEY),
                List.of(RarityFilter.onAverageOnceEvery(2),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));

        register(context, BIRCH_KEY,configuredFeatures.getOrThrow(ModConfiguredFeatures.BIRCH_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1f, 1),
                        Blocks.BIRCH_SAPLING));

        register(context, BUSH_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BUSH_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.1f, 2),
                        Blocks.OAK_SAPLING));

        register(context, CATTAILS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.CATTAILS_KEY),
                List.of(CountPlacement.of(1), // 1 try per chunk (was 6) → separate clumps instead of a wall along every shore
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_TOP_SOLID,   // just above the ground/lake floor: in shallow water that's the water block
                        BiomeFilter.biome()));

        // Lily pads: 4 tries per chunk, only tries that land ON (non-freezing) water continue, then 1-in-6 of those
        // actually spawn a loose group → some ponds/rivers get a few, many get none. Raise the 6 for even fewer.
        // HEIGHTMAP (motion blocking, not the _WG one) sees Streams rivers, which are carved after terrain.
        register(context, LILY_PADS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.LILY_PAD_PATCH_KEY),
                List.of(CountPlacement.of(4),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP,
                        BlockPredicateFilter.forPredicate(BlockPredicate.allOf(
                                WaterPredicates.isWater(new Vec3i(0, -1, 0)),
                                NotFreezingPredicate.INSTANCE)),
                        RarityFilter.onAverageOnceEvery(6),
                        BiomeFilter.biome()));

        // Uncommon lone spruces (our tall spruce) for snowy biomes — about as rare as the plains oaks
        register(context, UNCOMMON_SPRUCE_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TAIGA_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(12), Blocks.SPRUCE_SAPLING));

        // Meadow spruce GROUPS: once every ~16 chunks a spot is picked, then 3-5 spruces are scattered within
        // ~7 blocks of it → small loose groups (next to each other, not packed), and still rare overall.
        register(context, MEADOW_SPRUCE_GROUP_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TAIGA_KEY),
                List.of(RarityFilter.onAverageOnceEvery(16),
                        InSquarePlacement.spread(),
                        CountPlacement.of(UniformInt.of(3, 5)),
                        RandomOffsetPlacement.horizontal(UniformInt.of(-7, 7)),
                        SurfaceWaterDepthFilter.forMaxDepth(0),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        PlacementUtils.filteredByBlockSurvival(Blocks.SPRUCE_SAPLING),
                        BiomeFilter.biome()));

        // Meadow thick moss: 1-2 patches per chunk, same as the plains' vanilla moss (was 2-3 — too much)
        register(context, MEADOW_THICK_MOSS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.THICK_MOSS_VEGETATION_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(1, 2)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));

        // =================== PRESET TREE GENERATION ===================
        // countExtra(base, chance, extra) = "base trees per chunk, and chance of chunks get +extra".
        // chance MUST be 1/whole number (0.5, 0.25, 0.2, 0.1...) or datagen crashes.
        // RarityFilter.onAverageOnceEvery(n) = 1 tree per n chunks. Vanilla forest ≈ 10 per chunk for reference.

        // Dark forest → English oak wood pasture: big lone oaks with lots of space between them.
        // ~1.25 per chunk (vanilla dark forest is ~16!) + a veteran 2x2 oak every ~5 chunks.
        register(context, DARK_OAK_KEY, configuredFeatures.getOrThrow(ModTreePresets.DARK_OAK),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.5f, 1), Blocks.DARK_OAK_SAPLING)); // NOT USED: small dark oaks were removed (only MEGA_DARK_OAK spawns)
        register(context, MEGA_DARK_OAK_KEY, configuredFeatures.getOrThrow(ModTreePresets.MEGA_DARK_OAK),
                VegetationPlacements.treePlacement(CountPlacement.of(2), Blocks.DARK_OAK_SAPLING)); // 2 per chunk: open enough to let light in (the only dark oak)

        // Jungle: dense small jungle trees + ~1 giant per chunk; sparse jungle gets just a few
        register(context, JUNGLE_KEY, configuredFeatures.getOrThrow(ModTreePresets.JUNGLE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(6, 0.1f, 1), Blocks.JUNGLE_SAPLING));
        register(context, SPARSE_JUNGLE_KEY, configuredFeatures.getOrThrow(ModTreePresets.JUNGLE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1f, 1), Blocks.JUNGLE_SAPLING));
        register(context, MEGA_JUNGLE_KEY, configuredFeatures.getOrThrow(ModTreePresets.MEGA_JUNGLE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.5f, 1), Blocks.JUNGLE_SAPLING)); // ~2.5 giant attempts per chunk (was 1.5)

        // Savanna: ~1 acacia per chunk, like vanilla
        register(context, ACACIA_KEY, configuredFeatures.getOrThrow(ModTreePresets.ACACIA),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(1, 0.1f, 1), Blocks.ACACIA_SAPLING));
        // + a 2x2 savanna giant every ~4 chunks
        register(context, MEGA_ACACIA_KEY, configuredFeatures.getOrThrow(ModTreePresets.MEGA_ACACIA),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(4), Blocks.ACACIA_SAPLING));

        // savanna tall grass: 1-3 extra dense patches per chunk (on top of vanilla's savanna grass)
        register(context, SAVANNA_TALL_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.SAVANNA_TALL_GRASS_KEY),
                List.of(CountPlacement.of(UniformInt.of(1, 3)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // savanna wild wheat fields: rare, 1 every ~20 chunks (but each one is big, up to ~20 blocks across)
        register(context, SAVANNA_WILD_WHEAT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.WILD_WHEAT_KEY),
                List.of(RarityFilter.onAverageOnceEvery(20),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(WaterPredicates.noWaterNearby()), // not on river banks
                        BiomeFilter.biome()));
        // savanna ground patches per chunk: packed mud 2-3, coarse dirt 3-4, rooted dirt 2-3
        register(context, SAVANNA_PACKED_MUD_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.PACKED_MUD_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(2, 3)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, SAVANNA_COARSE_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.COARSE_DIRT_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(3, 4)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, SAVANNA_ROOTED_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.ROOTED_DIRT_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(2, 3)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // fallen acacias: same amount as the other fallen logs (1 try per 3 chunks)
        register(context, FALLEN_ACACIA_LOG_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FALLEN_ACACIA_LOG_KEY),
                fallenLogPlacement());
        // savanna boulders: twice as common as in forests/plains (rocky savanna)
        register(context, SAVANNA_BOULDER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BOULDER_KEY),
                List.of(RarityFilter.onAverageOnceEvery(20),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(WaterPredicates.noWaterNearby()),
                        BiomeFilter.biome()));
        register(context, SAVANNA_LARGE_BOULDER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.LARGE_BOULDER_KEY),
                List.of(RarityFilter.onAverageOnceEvery(75),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(WaterPredicates.noWaterNearby()),
                        BiomeFilter.biome()));

        // ---------------- Mangrove swamp ----------------
        // extra open water: 2 small pool attempts per chunk
        register(context, MANGROVE_POOL_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.WATER_POOL_KEY),
                List.of(CountPlacement.of(2),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // lots more lily pads (half small pads, half vanilla), on top of the normal ones
        register(context, MANGROVE_LILY_PADS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.LILY_PAD_PATCH_KEY),
                List.of(CountPlacement.of(6),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP,
                        BlockPredicateFilter.forPredicate(WaterPredicates.isWater(new Vec3i(0, -1, 0))),
                        BiomeFilter.biome()));

        // ---------------- Swamp ----------------
        register(context, SWAMP_COARSE_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.COARSE_DIRT_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(2, 3)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, SWAMP_ROOTED_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.ROOTED_DIRT_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(2, 3)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));

        // ---------------- Badlands ----------------
        // wooded badlands: coarse dirt surface → grass (once per chunk, the feature checks every column)
        register(context, WOODED_BADLANDS_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.WOODED_BADLANDS_GRASS_KEY),
                List.of());
        // wooded badlands (2026-11-30, user): short grass + small ferns, and a few tall grass / large fern clumps
        // (own copies of the forest ones, so the biome has its own feature order)
        register(context, WOODED_BADLANDS_FERNS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.DENSE_FOREST_GRASS_KEY),
                List.of(CountPlacement.of(UniformInt.of(3, 5)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, WOODED_BADLANDS_TALL_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TALL_GRASS_CLUMP_KEY),
                List.of(CountPlacement.of(UniformInt.of(0, 2)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // big tall grass / large fern fields: about one every 2 chunks
        register(context, WOODED_BADLANDS_TALL_PATCH_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TALL_GRASS_PATCH_KEY),
                List.of(RarityFilter.onAverageOnceEvery(2),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // wooded badlands: podzol patches under the trees (3-4 per chunk, on the grass)
        register(context, WOODED_BADLANDS_PODZOL_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.PODZOL_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(3, 4)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, WOODED_BADLANDS_COARSE_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.COARSE_DIRT_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(2, 3)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, WOODED_BADLANDS_ROOTED_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.ROOTED_DIRT_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(1, 2)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // pines on the grassy plateau (~4 per chunk; the sapling check keeps them off terracotta/red sand)
        register(context, WOODED_BADLANDS_PINE_KEY, configuredFeatures.getOrThrow(ModTreePresets.PINE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(4, 0.1f, 1), ModBlocks.PINE_SAPLING.get()));
        // terracotta boulders in all badlands: small 1 per 30 chunks, large 1 per 110 (same as the desert)
        register(context, BADLANDS_BOULDER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BADLANDS_BOULDER_KEY),
                List.of(RarityFilter.onAverageOnceEvery(30),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(WaterPredicates.noWaterNearby()),
                        BiomeFilter.biome()));
        register(context, BADLANDS_LARGE_BOULDER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BADLANDS_LARGE_BOULDER_KEY),
                List.of(RarityFilter.onAverageOnceEvery(110),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(WaterPredicates.noWaterNearby()),
                        BiomeFilter.biome()));

        // oasis ponds: very rare, ~1 per 400 chunks (about one per 320x320 blocks of desert)
        register(context, OASIS_POND_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.OASIS_POND_KEY),
                List.of(RarityFilter.onAverageOnceEvery(400),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // smooth sandstone patches, 2-3 per chunk
        register(context, DESERT_SMOOTH_SANDSTONE_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.SMOOTH_SANDSTONE_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(2, 3)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // boulders: small 1 per 30 chunks, large 1 per 110
        register(context, DESERT_BOULDER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.DESERT_BOULDER_KEY),
                List.of(RarityFilter.onAverageOnceEvery(30),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(WaterPredicates.noWaterNearby()),
                        BiomeFilter.biome()));
        register(context, DESERT_LARGE_BOULDER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.DESERT_LARGE_BOULDER_KEY),
                List.of(RarityFilter.onAverageOnceEvery(110),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(WaterPredicates.noWaterNearby()),
                        BiomeFilter.biome()));

        // ---------------- Jungle floor ----------------
        // bushes like the oak forest (~2.2 per chunk), fallen logs like the other forests
        register(context, JUNGLE_BUSH_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.JUNGLE_BUSH_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.1f, 2), Blocks.JUNGLE_SAPLING));
        register(context, FALLEN_JUNGLE_LOG_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FALLEN_JUNGLE_LOG_KEY),
                fallenLogPlacement());
        // short grass + small ferns, same amount as the forest; NO_LEAVES so it lands on the ground under the trees
        register(context, JUNGLE_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.DENSE_FOREST_GRASS_KEY),
                List.of(CountPlacement.of(UniformInt.of(8, 12)),
                        InSquarePlacement.spread(),
                        net.minecraft.world.level.levelgen.placement.HeightmapPlacement.onHeightmap(
                                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome()));
        // vines: vanilla's jungle vines but 16 tries per chunk instead of 127 (~8x rarer)
        register(context, JUNGLE_VINES_KEY,
                configuredFeatures.getOrThrow(net.minecraft.data.worldgen.features.VegetationFeatures.VINES),
                List.of(CountPlacement.of(16),
                        InSquarePlacement.spread(),
                        net.minecraft.world.level.levelgen.placement.HeightRangePlacement.uniform(
                                net.minecraft.world.level.levelgen.VerticalAnchor.absolute(64),
                                net.minecraft.world.level.levelgen.VerticalAnchor.absolute(100)),
                        BiomeFilter.biome()));
        // tall grass + large fern clumps, 2-4 per chunk
        register(context, JUNGLE_TALL_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TALL_GRASS_CLUMP_KEY),
                List.of(CountPlacement.of(UniformInt.of(2, 4)),
                        InSquarePlacement.spread(),
                        net.minecraft.world.level.levelgen.placement.HeightmapPlacement.onHeightmap(
                                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome()));
        // rare flower patches, each its own feature so they never mix: ~1 patch per 12 chunks each
        register(context, JUNGLE_TORCHFLOWER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TORCHFLOWER_PATCH_KEY),
                List.of(RarityFilter.onAverageOnceEvery(12),
                        InSquarePlacement.spread(),
                        net.minecraft.world.level.levelgen.placement.HeightmapPlacement.onHeightmap(
                                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome()));
        register(context, JUNGLE_PITCHER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.PITCHER_PATCH_KEY),
                List.of(RarityFilter.onAverageOnceEvery(12),
                        InSquarePlacement.spread(),
                        net.minecraft.world.level.levelgen.placement.HeightmapPlacement.onHeightmap(
                                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome()));
        // podzol patches, 2-3 per chunk
        register(context, JUNGLE_PODZOL_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.PODZOL_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(2, 3)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // coarse + rooted dirt patches, 2-3 of each per chunk
        register(context, JUNGLE_COARSE_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.COARSE_DIRT_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(2, 3)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        register(context, JUNGLE_ROOTED_DIRT_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.ROOTED_DIRT_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(2, 3)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
        // boulders: a bit more than forests/plains (small 1 per 25 chunks, large 1 per 100; forest = 40 / 150)
        register(context, JUNGLE_BOULDER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BOULDER_KEY),
                List.of(RarityFilter.onAverageOnceEvery(25),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(WaterPredicates.noWaterNearby()),
                        BiomeFilter.biome()));
        register(context, JUNGLE_LARGE_BOULDER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.LARGE_BOULDER_KEY),
                List.of(RarityFilter.onAverageOnceEvery(100),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(WaterPredicates.noWaterNearby()),
                        BiomeFilter.biome()));

        // Cherry grove
        register(context, CHERRY_KEY, configuredFeatures.getOrThrow(ModTreePresets.CHERRY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(6, 0.1f, 1), Blocks.CHERRY_SAPLING));

        // Mangrove swamp: rooted mangroves (like vanilla, may stand in water up to 5 deep) + rootless ones on land /
        // very shallow water. Fewer root blocks = less lag and less overgrowth.
        register(context, MANGROVE_KEY, configuredFeatures.getOrThrow(ModTreePresets.MANGROVE),
                List.of(CountPlacement.of(3), // rooted: 3 per chunk (rootless adds 4 more)
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(5),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BiomeFilter.biome(),
                        PlacementUtils.filteredByBlockSurvival(Blocks.MANGROVE_PROPAGULE)));
        register(context, MANGROVE_ROOTLESS_KEY, configuredFeatures.getOrThrow(ModTreePresets.MANGROVE_ROOTLESS),
                List.of(CountPlacement.of(4),
                        InSquarePlacement.spread(),
                        SurfaceWaterDepthFilter.forMaxDepth(1),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                        BiomeFilter.biome(),
                        PlacementUtils.filteredByBlockSurvival(Blocks.MANGROVE_PROPAGULE)));

        // Old growth pine taiga → pine forest: pines + ~4 giant pines per chunk
        register(context, PINE_KEY, configuredFeatures.getOrThrow(ModTreePresets.PINE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(4, 0.2f, 3), ModBlocks.PINE_SAPLING.get()));
        register(context, MEGA_PINE_KEY, configuredFeatures.getOrThrow(ModTreePresets.MEGA_PINE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(5, 0.5f, 2), ModBlocks.PINE_SAPLING.get())); // ~6 per chunk (2026-11-28b: was ~4)

        // Old growth spruce taiga: stays spruce — our spruce + giant spruces
        register(context, OLD_GROWTH_SPRUCE_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TAIGA_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(3, 0.2f, 2), Blocks.SPRUCE_SAPLING));
        register(context, GIANT_SPRUCE_KEY, configuredFeatures.getOrThrow(ModTreePresets.GIANT_SPRUCE),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(5, 0.5f, 2), Blocks.SPRUCE_SAPLING)); // ~6 per chunk (2026-11-28b: was ~4)

        ModOres.bootstrapPlaced(context); // ore balancing table (vanilla ore copies)

        // Snowy ground: runs once per chunk (no placement modifiers → origin = chunk corner), checks biome per column itself
        register(context, SNOWY_GROUND_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.SNOWY_GROUND_KEY),
                List.of());

        // Stony slopes: once per chunk, checks every column itself (see StoneSlopeFeature)
        register(context, STONE_SLOPES_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.STONE_SLOPES_KEY),
                List.of());
        // once per chunk (the feature does the whole chunk itself, like the stone slopes)
        register(context, STONY_SHORE_ROCK_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.STONY_SHORE_ROCK_KEY),
                List.of());

        // Birch forests: bigger thick moss patches (moss + carpet + grass/ferns), same as the meadow ones
        register(context, BIRCH_THICK_MOSS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.THICK_MOSS_VEGETATION_PATCH_KEY),
                List.of(CountPlacement.of(UniformInt.of(1, 2)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));

        register(context, FOREST_FLOOR_MIX_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.FOREST_FLOOR_MIX_KEY),
                List.of(CountPlacement.of(3), // was 1 — much more common now
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));

        register(context, THICK_MOSS_PATCH_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.THICK_MOSS_PATCH_KEY),
                List.of(CountPlacement.of(2), // occasional distinct moss clumps
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));
        register(context, PODZOL_PATCH_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.PODZOL_PATCH_KEY),
                List.of(CountPlacement.of(2), // occasional distinct moss clumps
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE, BiomeFilter.biome()));

        register(context, THICK_MOSS_CARPET_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.THICK_MOSS_CARPET_KEY),
                List.of(CountPlacement.of(3),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));

        register(context, BOULDER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.BOULDER_KEY),
                List.of(RarityFilter.onAverageOnceEvery(40),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(WaterPredicates.noWaterNearby()), // also sees Streams rivers
                        BiomeFilter.biome()));

        register(context, LARGE_BOULDER_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.LARGE_BOULDER_KEY),
                List.of(RarityFilter.onAverageOnceEvery(150),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BlockPredicateFilter.forPredicate(WaterPredicates.noWaterNearby()), // also sees Streams rivers
                        BiomeFilter.biome()));

        register(context, DENSE_FOREST_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.DENSE_FOREST_GRASS_KEY),
                List.of(CountPlacement.of(UniformInt.of(8, 12)), // many small patches spread over the chunk = even carpet
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));

        // 1-3 small tall grass / large fern clumps per chunk — accents, not a wall
        register(context, DENSE_TALL_GRASS_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.TALL_GRASS_CLUMP_KEY),
                List.of(CountPlacement.of(UniformInt.of(1, 3)),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome()));
    }
    private static BlockPredicate clearOfWaterPredicate() {
        return BlockPredicate.allOf(
                BlockPredicate.not(BlockPredicate.matchesFluids(Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(BlockPos.ZERO.below(), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(5, 0, 0), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(-5, 0, 0), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(0, 0, 5), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(0, 0, -5), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(3, 0, 3), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(-3, 0, -3), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(3, 0, -3), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(-3, 0, 3), Fluids.WATER)));
    }
    private static WeightedStateProvider boulderStateProvider() {
        return new WeightedStateProvider(
                SimpleWeightedRandomList.<BlockState>builder()
                        .add(Blocks.STONE.defaultBlockState(), 40)
                        .add(Blocks.ANDESITE.defaultBlockState(), 20)
                        .add(Blocks.COAL_ORE.defaultBlockState(), 15)
                        .add(Blocks.IRON_ORE.defaultBlockState(), 15)
                        .add(Blocks.COPPER_ORE.defaultBlockState(), 10)
                        .build());
    }

    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID, name));
    }


    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<ConfiguredFeature<?, ?>> configuration,
                                 List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }
}