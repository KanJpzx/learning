package com.kanjpz.meowski.worldgen;

import com.kanjpz.meowski.worldgen.predicate.NotFreezingPredicate;
import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.meowski;
import com.kanjpz.meowski.worldgen.feature.BoulderConfiguration;
import com.kanjpz.meowski.worldgen.feature.FallenLogConfiguration;
import com.kanjpz.meowski.worldgen.feature.ModFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.configurations.*;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.*;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseThresholdProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.world.level.levelgen.feature.treedecorators.BeehiveDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.LeaveVineDecorator;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

public class ModConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> WILLOW_KEY = registerKey("willow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SWAMP_OAK_KEY = registerKey("swamp_oak");

    public static final ResourceKey<ConfiguredFeature<?, ?>> OAK_KEY = registerKey("oak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMN_OAK_KEY = registerKey("autumn_oak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> JUNGLE_BUSH_KEY = registerKey("jungle_bush");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_JUNGLE_LOG_KEY = registerKey("fallen_jungle_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TORCHFLOWER_PATCH_KEY = registerKey("torchflower_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PITCHER_PATCH_KEY = registerKey("pitcher_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OASIS_POND_KEY = registerKey("oasis_pond");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WATER_POOL_KEY = registerKey("water_pool");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WOODED_BADLANDS_GRASS_KEY = registerKey("wooded_badlands_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BADLANDS_BOULDER_KEY = registerKey("badlands_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BADLANDS_LARGE_BOULDER_KEY = registerKey("badlands_large_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OASIS_BUSH_KEY = registerKey("oasis_bush");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SMOOTH_SANDSTONE_PATCH_KEY = registerKey("smooth_sandstone_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DESERT_BOULDER_KEY = registerKey("desert_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DESERT_LARGE_BOULDER_KEY = registerKey("desert_large_boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIRCH_KEY = registerKey("birch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OAK_BEES_KEY = registerKey("oak_bees");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIRCH_BEES_KEY = registerKey("birch_bees");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TAIGA_KEY = registerKey("taiga");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIRCH_FOREST_KEY = registerKey("birch_forest");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BUSH_KEY = registerKey("bush");

    public static final ResourceKey<ConfiguredFeature<?, ?>> CATTAILS_KEY = registerKey("cattails");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LILY_PAD_PATCH_KEY = registerKey("lily_pad_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SNOWY_GROUND_KEY = registerKey("snowy_ground");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STONE_SLOPES_KEY = registerKey("stone_slopes");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STONY_SHORE_ROCK_KEY = registerKey("stony_shore_rock");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BRANCHING_MUSHROOM_KEY = registerKey("branching_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_RED_MUSHROOM_KEY = registerKey("giant_red_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_BROWN_MUSHROOM_KEY = registerKey("giant_brown_mushroom");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYCELIUM_PODZOL_KEY = registerKey("mycelium_podzol");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYCELIUM_COARSE_DIRT_KEY = registerKey("mycelium_coarse_dirt");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MYCELIUM_ROOTED_DIRT_KEY = registerKey("mycelium_rooted_dirt");

    public static final ResourceKey<ConfiguredFeature<?, ?>> FOREST_FLOOR_MIX_KEY = registerKey("forest_floor_mix");
    public static final ResourceKey<ConfiguredFeature<?, ?>> THICK_MOSS_PATCH_KEY = registerKey("thick_moss_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PODZOL_PATCH_KEY = registerKey("podzol_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> THICK_MOSS_CARPET_KEY = registerKey("thick_moss_carpet_patch");

    public static final ResourceKey<ConfiguredFeature<?, ?>> DENSE_FOREST_GRASS_KEY = registerKey("dense_forest_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_GRASS_CLUMP_KEY = registerKey("tall_grass_clump");
    /** Big tall grass / large fern patch (wooded badlands fields). */
    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_GRASS_PATCH_KEY = registerKey("tall_grass_patch");

    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_BIRCH_KEY = registerKey("tall_birch");

    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_OAK_LOG_KEY = registerKey("fallen_oak_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_BIRCH_LOG_KEY = registerKey("fallen_birch_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_SPRUCE_LOG_KEY = registerKey("fallen_spruce_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_PINE_LOG_KEY = registerKey("fallen_pine_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_FLOWER_FOREST_LOG_KEY = registerKey("fallen_flower_forest_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_CHERRY_LOG_KEY = registerKey("fallen_cherry_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_DARK_OAK_LOG_KEY = registerKey("fallen_dark_oak_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHERRY_PETAL_PATCH_KEY = registerKey("cherry_petal_patch");

    // savanna
    public static final ResourceKey<ConfiguredFeature<?, ?>> FALLEN_ACACIA_LOG_KEY = registerKey("fallen_acacia_log");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAVANNA_TALL_GRASS_KEY = registerKey("savanna_tall_grass");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PACKED_MUD_PATCH_KEY = registerKey("packed_mud_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WILD_WHEAT_KEY = registerKey("wild_wheat");
    public static final ResourceKey<ConfiguredFeature<?, ?>> COARSE_DIRT_PATCH_KEY = registerKey("coarse_dirt_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROCK_PATCH_KEY = registerKey("rock_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ROOTED_DIRT_PATCH_KEY = registerKey("rooted_dirt_patch");

    public static final ResourceKey<ConfiguredFeature<?, ?>> MOSS_PATCH_KEY = registerKey("moss_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> THICK_MOSS_VEGETATION_PATCH_KEY = registerKey("thick_moss_vegetation_patch");

    public static final ResourceKey<ConfiguredFeature<?, ?>> BOULDER_KEY = registerKey("boulder");
    public static final ResourceKey<ConfiguredFeature<?, ?>> LARGE_BOULDER_KEY = registerKey("large_boulder");


    public static final ResourceKey<ConfiguredFeature<?, ?>> VANILLA_OAK_OVERRIDE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.withDefaultNamespace("oak"));

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        var blockGetter = context.lookup(Registries.BLOCK);

        // all the preset trees (jungle, acacia, dark oak, cherry, mangrove, pine + 2x2 versions)
        ModTreePresets.bootstrap(context);

        register(context, WILLOW_KEY, Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(ModBlocks.WILLOW_LOG.get()),
                        new FancyTrunkPlacer(
                                9,
                                5,
                                2),
                        BlockStateProvider.simple(ModBlocks.WILLOW_LEAVES.get()),
                        new CherryFoliagePlacer(
                                ConstantInt.of(4),
                                ConstantInt.of(1),
                                ConstantInt.of(4),
                                0.75F,
                                0.65F,
                                0.3F,
                                0.6F),
                        new TwoLayersFeatureSize(0, 0, 0))
                        .ignoreVines()
                        .build());

        // Swamp oak: same shape as the willow (trunk + leaves), swamp oak wood, no vines
        register(context, SWAMP_OAK_KEY, Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(ModBlocks.SWAMP_OAK_LOG.get()),
                        new FancyTrunkPlacer(9, 5, 2),
                        BlockStateProvider.simple(ModBlocks.SWAMP_OAK_LEAVES.get()),
                        new CherryFoliagePlacer(
                                ConstantInt.of(4),
                                ConstantInt.of(1),
                                ConstantInt.of(4),
                                0.75F,
                                0.65F,
                                0.3F,
                                0.6F),
                        new TwoLayersFeatureSize(0, 0, 0))
                        .ignoreVines()
                        .build());

        // AZALEA REWORK — overrides vanilla's minecraft:azalea_tree, so EVERY azalea tree uses it:
        // bonemealed azalea / flowering azalea bushes, rooted azalea trees above lush caves, and ours in flower forests.
        // Same shape as our oak, just shorter (7-11 instead of 12-20), with azalea leaves and some flowering ones mixed in.
        register(context, TreeFeatures.AZALEA_TREE, Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(Blocks.OAK_LOG),
                        new FancyTrunkPlacer(7, 3, 1),
                        new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.AZALEA_LEAVES.defaultBlockState(), 3)
                                .add(Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState(), 1) // ~25% flowering
                                .build()),
                        new CherryFoliagePlacer(
                                ConstantInt.of(4),
                                ConstantInt.of(1),
                                ConstantInt.of(4),
                                0.45F,
                                0.65F,
                                0.3F,
                                0.45F),
                        new TwoLayersFeatureSize(0, 0, 0))
                        .dirt(BlockStateProvider.simple(Blocks.ROOTED_DIRT)) // azaleas root into rooted dirt, like vanilla
                        .forceDirt()
                        .ignoreVines()
                        .build());

        register(context, OAK_KEY, Feature.TREE, oakTree().build());
        // autumn oak: our oak shape with yellow autumn leaves (birch forests)
        register(context, AUTUMN_OAK_KEY, Feature.TREE,
                oakTree(ModBlocks.AUTUMN_OAK_LEAVES.get().defaultBlockState()).build());
        register(context, BIRCH_KEY, Feature.TREE, birchTree().build());

        // Same trees, but with bee nests — used in plains and when saplings grow near flowers.
        // 0.35 = 35% of these trees get a nest (vanilla plains is 2%, flower forest 1%).
        register(context, OAK_BEES_KEY, Feature.TREE,
                oakTree().decorators(List.of(new BeehiveDecorator(0.35F))).build());
        register(context, BIRCH_BEES_KEY, Feature.TREE,
                birchTree().decorators(List.of(new BeehiveDecorator(0.35F))).build());

        // Old growth birch forest: same look as BIRCH_KEY, just taller (11-15 → 14-19)
        register(context, TALL_BIRCH_KEY, Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(Blocks.BIRCH_LOG.defaultBlockState()),
                        new FancyTrunkPlacer(
                                14,
                                3,
                                2),
                        BlockStateProvider.simple(Blocks.BIRCH_LEAVES.defaultBlockState()),
                        new CherryFoliagePlacer(
                                ConstantInt.of(4),
                                ConstantInt.of(2),
                                ConstantInt.of(4),
                                0.45F,
                                0.65F,
                                0.1F,
                                0.25F),
                        new TwoLayersFeatureSize(0, 0, 0))
                        .ignoreVines()
                        .build());

        register(context, BIRCH_FOREST_KEY, Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(Blocks.BIRCH_LOG.defaultBlockState()),
                        new FancyTrunkPlacer(
                                11,
                                3,
                                1),
                        BlockStateProvider.simple(Blocks.BIRCH_LEAVES.defaultBlockState()),
                        new CherryFoliagePlacer(
                                ConstantInt.of(4),
                                ConstantInt.of(2),
                                ConstantInt.of(4),
                                0.45F,
                                0.65F,
                                0.1F,
                                0.25F),          // leafPlacementAttempts — higher = denser leaf scatter
                        new TwoLayersFeatureSize(0, 0, 0))
                        .ignoreVines()
                        .build());

        register(context, TAIGA_KEY, Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(Blocks.SPRUCE_LOG.defaultBlockState()),
                        new StraightTrunkPlacer(
                                15,  // baseHeight   — minimum trunk height
                                3,  // heightRandA  — adds 0-to-this extra height (roll #1)
                                1), // heightRandB  — adds 0-to-this extra height (roll #2, stacked with A)
                        BlockStateProvider.simple(Blocks.SPRUCE_LEAVES.defaultBlockState()),
                        new SpruceFoliagePlacer(
                                ConstantInt.of(3),         // radius
                                ConstantInt.of(3),         // offset
                                UniformInt.of(4, 7)),      // trunkHeight — taller = longer cone
                        new TwoLayersFeatureSize(0, 0, 0))
                        .ignoreVines()
                        .build());

        register(context, BUSH_KEY, Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(Blocks.OAK_LOG.defaultBlockState()),
                        new StraightTrunkPlacer(
                                1,  // baseHeight   — minimum trunk height
                                0,  // heightRandA  — adds 0-to-this extra height (roll #1)
                                0), // heightRandB  — adds 0-to-this extra height (roll #2, stacked with A)
                        BlockStateProvider.simple(Blocks.OAK_LEAVES.defaultBlockState()),
                        new AcaciaFoliagePlacer(
                                ConstantInt.of(2),
                                ConstantInt.of(0)),
                        new TwoLayersFeatureSize(0, 0, 0))
                        .ignoreVines()
                        .build());





        register(context, CATTAILS_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        24, 3, 1, // tight ~7x7 clump; ySpread 1 so it catches uneven pond/river edges at any height
                        PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(
                                        BlockStateProvider.simple(ModBlocks.CATTAILS.get())),
                                BlockPredicateFilter.forPredicate(cattailsPlacementPredicate()))));

        // Lily pads: a loose, messy group — half our small pads, half vanilla lily pads.
        // 6 tries spread over ~13x13, so pads end up scattered instead of packed together.
        // SIMPLE_BLOCK checks canSurvive → only lands on water with air above. (Vanilla lily pads only
        // survive on vanilla water, so on Streams rivers only the small pads appear.)
        // NotFreezing: never on water cold enough to freeze (frozen rivers, cold Streams rivers, biome borders).
        register(context, LILY_PAD_PATCH_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        6, 6, 0,
                        PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(new WeightedStateProvider(
                                        SimpleWeightedRandomList.<BlockState>builder()
                                                .add(ModBlocks.LILY_PADS.get().defaultBlockState(), 1)
                                                .add(Blocks.LILY_PAD.defaultBlockState(), 1)
                                                .build())),
                                BlockPredicate.allOf(
                                        BlockPredicate.ONLY_IN_AIR_PREDICATE,
                                        NotFreezingPredicate.INSTANCE))));

        // Snow block ground in snowy biomes (see SnowyGroundFeature)
        register(context, SNOWY_GROUND_KEY, ModFeatures.SNOWY_GROUND.get(), NoneFeatureConfiguration.INSTANCE);
        ModOres.bootstrapConfigured(context); // ore balancing table (vanilla ore copies)

        // Steep slopes → rock (see StoneSlopeFeature)
        register(context, STONE_SLOPES_KEY, ModFeatures.STONE_SLOPES.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, STONY_SHORE_ROCK_KEY, ModFeatures.STONY_SHORE_ROCK.get(), NoneFeatureConfiguration.INSTANCE);
        // mushroom trees: branched stem with small flat caps (BranchingMushroomFeature)
        register(context, BRANCHING_MUSHROOM_KEY, ModFeatures.BRANCHING_MUSHROOM.get(), NoneFeatureConfiguration.INSTANCE);
        // mushroom fields: giant red / brown mushrooms (GiantMushroomFeature) and ground patches on the mycelium
        register(context, GIANT_RED_MUSHROOM_KEY, ModFeatures.GIANT_RED_MUSHROOM.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, GIANT_BROWN_MUSHROOM_KEY, ModFeatures.GIANT_BROWN_MUSHROOM.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, MYCELIUM_PODZOL_KEY, Feature.RANDOM_PATCH, myceliumPatch(Blocks.PODZOL.defaultBlockState()));
        register(context, MYCELIUM_COARSE_DIRT_KEY, Feature.RANDOM_PATCH, myceliumPatch(Blocks.COARSE_DIRT.defaultBlockState()));
        register(context, MYCELIUM_ROOTED_DIRT_KEY, Feature.RANDOM_PATCH, myceliumPatch(Blocks.ROOTED_DIRT.defaultBlockState()));

// Main floor blend — grass/coarse dirt/rooted dirt, moss removed from here
        register(context, FOREST_FLOOR_MIX_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        120, 4, 2, // more tries + bigger spread = more frequent coverage
                        PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(forestFloorWeightedProvider()),
                                BlockPredicateFilter.forPredicate(
                                        BlockPredicate.matchesBlocks(Blocks.GRASS_BLOCK)))));

// Moss — its own feature, tight radius so tries overlap into an actual clump
        register(context, THICK_MOSS_PATCH_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        100, // lots of tries...
                        3,  // ...concentrated in a small area = solid-looking patch, not scatter
                        2,
                        PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(
                                        BlockStateProvider.simple(ModBlocks.THICK_MOSS.get())),
                                BlockPredicateFilter.forPredicate(
                                        BlockPredicate.matchesBlocks(Blocks.GRASS_BLOCK)))));

        register(context, PODZOL_PATCH_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        100, // lots of tries...
                        3,  // ...concentrated in a small area = solid-looking patch, not scatter
                        2,
                        PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(
                                        BlockStateProvider.simple(Blocks.PODZOL)),
                                BlockPredicateFilter.forPredicate(
                                        BlockPredicate.matchesBlocks(Blocks.GRASS_BLOCK)))));

        register(context, THICK_MOSS_CARPET_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        60, 4, 2, // moderate tries/spread = partial coverage, not blanket
                        PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(
                                        BlockStateProvider.simple(ModBlocks.THICK_MOSS_CARPET.get())),
                                BlockPredicateFilter.forPredicate(thickMossCarpetPlacementPredicate()))));

        register(context, BOULDER_KEY, ModFeatures.BOULDER.get(),
                new BoulderConfiguration(
                        boulderStateProvider(),
                        UniformInt.of(2, 3),   // main rock radius: ~5-7 blocks wide, 2-3 tall
                        UniformInt.of(1, 2))); // 1 = lone rock, 2 = rock with a smaller one beside it

        register(context, LARGE_BOULDER_KEY, ModFeatures.BOULDER.get(),
                new BoulderConfiguration(
                        boulderStateProvider(),
                        UniformInt.of(3, 4),   // ~7-9 blocks wide, 3-4 tall
                        UniformInt.of(2, 3)));

        // Bedrock-style fallen logs with a moss bed around them
        register(context, FALLEN_OAK_LOG_KEY, ModFeatures.FALLEN_LOG.get(),
                new FallenLogConfiguration(
                        new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.OAK_LOG.defaultBlockState(), 7)
                                .add(Blocks.BIRCH_LOG.defaultBlockState(), 3) // forest has both trees
                                .build()),
                        UniformInt.of(4, 7),
                        ModBlocks.THICK_MOSS.get().defaultBlockState(),
                        ModBlocks.THICK_MOSS_CARPET.get().defaultBlockState()));

        register(context, FALLEN_BIRCH_LOG_KEY, ModFeatures.FALLEN_LOG.get(),
                new FallenLogConfiguration(
                        BlockStateProvider.simple(Blocks.BIRCH_LOG),
                        UniformInt.of(4, 7),
                        ModBlocks.THICK_MOSS.get().defaultBlockState(),
                        ModBlocks.THICK_MOSS_CARPET.get().defaultBlockState()));

        register(context, FALLEN_SPRUCE_LOG_KEY, ModFeatures.FALLEN_LOG.get(),
                new FallenLogConfiguration(
                        BlockStateProvider.simple(Blocks.SPRUCE_LOG),
                        UniformInt.of(5, 8), // spruces are tall, so their logs are longer
                        ModBlocks.THICK_MOSS.get().defaultBlockState(),
                        ModBlocks.THICK_MOSS_CARPET.get().defaultBlockState()));

        register(context, FALLEN_PINE_LOG_KEY, ModFeatures.FALLEN_LOG.get(),
                new FallenLogConfiguration(
                        BlockStateProvider.simple(ModBlocks.PINE_LOG.get()),
                        UniformInt.of(5, 8),
                        ModBlocks.THICK_MOSS.get().defaultBlockState(),
                        ModBlocks.THICK_MOSS_CARPET.get().defaultBlockState()));

        // Flower forest: oak/birch fallen logs with VANILLA moss + moss carpet
        register(context, FALLEN_FLOWER_FOREST_LOG_KEY, ModFeatures.FALLEN_LOG.get(),
                new FallenLogConfiguration(
                        new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.OAK_LOG.defaultBlockState(), 6)
                                .add(Blocks.BIRCH_LOG.defaultBlockState(), 4)
                                .build()),
                        UniformInt.of(4, 7),
                        Blocks.MOSS_BLOCK.defaultBlockState(),
                        Blocks.MOSS_CARPET.defaultBlockState()));

        // Dark forest: big 2x2 fallen dark oaks, snapped off unevenly (BigFallenLogFeature), vanilla moss bed
        register(context, FALLEN_DARK_OAK_LOG_KEY, ModFeatures.BIG_FALLEN_LOG.get(),
                new FallenLogConfiguration(
                        BlockStateProvider.simple(Blocks.DARK_OAK_LOG),
                        UniformInt.of(6, 10),
                        Blocks.MOSS_BLOCK.defaultBlockState(),
                        Blocks.MOSS_CARPET.defaultBlockState()));

        // Cherry grove: fallen cherry logs with a normal (vanilla) moss bed
        register(context, FALLEN_CHERRY_LOG_KEY, ModFeatures.FALLEN_LOG.get(),
                new FallenLogConfiguration(
                        BlockStateProvider.simple(Blocks.CHERRY_LOG),
                        UniformInt.of(4, 7),
                        Blocks.MOSS_BLOCK.defaultBlockState(),
                        Blocks.MOSS_CARPET.defaultBlockState()));

        // Jungle: fallen jungle logs, no moss (the ground around stays grass, nothing on top)
        register(context, FALLEN_JUNGLE_LOG_KEY, ModFeatures.FALLEN_LOG.get(),
                new FallenLogConfiguration(
                        BlockStateProvider.simple(Blocks.JUNGLE_LOG),
                        UniformInt.of(4, 7),
                        Blocks.GRASS_BLOCK.defaultBlockState(),
                        Blocks.AIR.defaultBlockState()));

        // Jungle bush: 1 log with a smaller version of the oak tree's leaf blob around it (ragged edges = dense, overgrown)
        register(context, JUNGLE_BUSH_KEY, Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(Blocks.JUNGLE_LOG.defaultBlockState()),
                        new StraightTrunkPlacer(1, 0, 0),
                        BlockStateProvider.simple(Blocks.JUNGLE_LEAVES.defaultBlockState()),
                        new CherryFoliagePlacer(
                                ConstantInt.of(3),  // radius (the oak tree uses 4)
                                ConstantInt.of(1),  // offset: blob sits on the ground around the log
                                ConstantInt.of(4),  // height (4 is the minimum for this placer)
                                0.45F, 0.65F, 0.3F, 0.45F), // same leaf scatter as the oak tree
                        new TwoLayersFeatureSize(0, 0, 0))
                        .ignoreVines()
                        .build());

        // ---------------- Mangrove swamp / wooded badlands ----------------
        register(context, WATER_POOL_KEY, ModFeatures.WATER_POOL.get(), NoneFeatureConfiguration.INSTANCE);
        register(context, WOODED_BADLANDS_GRASS_KEY, ModFeatures.WOODED_BADLANDS_GRASS.get(), NoneFeatureConfiguration.INSTANCE);

        // badlands boulders: terracotta in the badlands' own colors + a bit of red sandstone
        WeightedStateProvider badlandsRock = new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                .add(Blocks.TERRACOTTA.defaultBlockState(), 30)
                .add(Blocks.ORANGE_TERRACOTTA.defaultBlockState(), 20)
                .add(Blocks.RED_TERRACOTTA.defaultBlockState(), 15)
                .add(Blocks.BROWN_TERRACOTTA.defaultBlockState(), 10)
                .add(Blocks.YELLOW_TERRACOTTA.defaultBlockState(), 8)
                .add(Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState(), 7)
                .add(Blocks.RED_SANDSTONE.defaultBlockState(), 10)
                .build());
        register(context, BADLANDS_BOULDER_KEY, ModFeatures.BOULDER.get(),
                new BoulderConfiguration(badlandsRock, UniformInt.of(2, 3), UniformInt.of(1, 2)));
        register(context, BADLANDS_LARGE_BOULDER_KEY, ModFeatures.BOULDER.get(),
                new BoulderConfiguration(badlandsRock, UniformInt.of(3, 4), UniformInt.of(2, 3)));

        // ---------------- Desert ----------------
        register(context, OASIS_POND_KEY, ModFeatures.OASIS_POND.get(), NoneFeatureConfiguration.INSTANCE);

        // oasis bush: 1 oak log with a small round clump of azalea + flowering azalea leaves
        register(context, OASIS_BUSH_KEY, Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(Blocks.OAK_LOG.defaultBlockState()),
                        new StraightTrunkPlacer(1, 0, 0),
                        new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                                .add(Blocks.AZALEA_LEAVES.defaultBlockState(), 3)
                                .add(Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState(), 1)
                                .build()),
                        new BushFoliagePlacer(ConstantInt.of(2), ConstantInt.of(1), 2),
                        new TwoLayersFeatureSize(0, 0, 0))
                        .ignoreVines()
                        .build());

        // smooth sandstone patches flush with the sand
        register(context, SMOOTH_SANDSTONE_PATCH_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        90, 3, 2,
                        PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SMOOTH_SANDSTONE)),
                                BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Blocks.SAND)))));

        // desert boulders: smooth sandstone + sandstone (+ a little cut sandstone for texture)
        WeightedStateProvider desertRock = new WeightedStateProvider(SimpleWeightedRandomList.<BlockState>builder()
                .add(Blocks.SMOOTH_SANDSTONE.defaultBlockState(), 50)
                .add(Blocks.SANDSTONE.defaultBlockState(), 40)
                .add(Blocks.CUT_SANDSTONE.defaultBlockState(), 10)
                .build());
        register(context, DESERT_BOULDER_KEY, ModFeatures.BOULDER.get(),
                new BoulderConfiguration(desertRock, UniformInt.of(2, 3), UniformInt.of(1, 2)));
        register(context, DESERT_LARGE_BOULDER_KEY, ModFeatures.BOULDER.get(),
                new BoulderConfiguration(desertRock, UniformInt.of(3, 4), UniformInt.of(2, 3)));

        // Jungle: rare small flower patches, torchflowers and pitcher plants separately (never mixed)
        register(context, TORCHFLOWER_PATCH_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(20, 3, 1,
                        PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.TORCHFLOWER)))));
        register(context, PITCHER_PATCH_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(16, 3, 1,
                        PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, // places both halves of the tall plant
                                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.PITCHER_PLANT)))));

        // Savanna: fallen acacias. Dry ground, so instead of moss they get a bed of coarse dirt and no carpet (air).
        register(context, FALLEN_ACACIA_LOG_KEY, ModFeatures.FALLEN_LOG.get(),
                new FallenLogConfiguration(
                        BlockStateProvider.simple(Blocks.ACACIA_LOG),
                        UniformInt.of(4, 7),
                        Blocks.COARSE_DIRT.defaultBlockState(),
                        Blocks.AIR.defaultBlockState()));

        // Savanna: dense patches of ONLY tall grass (no large ferns, it's dry), ~9x9 area
        register(context, SAVANNA_TALL_GRASS_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        48, 4, 2,
                        PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.TALL_GRASS)),
                                BlockPredicate.ONLY_IN_AIR_PREDICATE)));

        // Savanna: big messy fields of fully grown wild wheat (WildWheatFeature)
        register(context, WILD_WHEAT_KEY, ModFeatures.WILD_WHEAT.get(), NoneFeatureConfiguration.INSTANCE);

        // Savanna ground: separate solid patches of packed mud / coarse dirt / rooted dirt (replaces grass blocks)
        register(context, PACKED_MUD_PATCH_KEY, Feature.RANDOM_PATCH, groundPatch(Blocks.PACKED_MUD.defaultBlockState()));
        register(context, COARSE_DIRT_PATCH_KEY, Feature.RANDOM_PATCH, groundPatch(Blocks.COARSE_DIRT.defaultBlockState()));
        register(context, ROOTED_DIRT_PATCH_KEY, Feature.RANDOM_PATCH, groundPatch(Blocks.ROOTED_DIRT.defaultBlockState()));
        // windswept hills / forest: deep rock patches in the grass (RockPatchFeature)
        register(context, ROCK_PATCH_KEY, ModFeatures.ROCK_PATCH.get(), NoneFeatureConfiguration.INSTANCE);

        // Cherry grove: pink petals in small separate patches (replaces vanilla's petal carpet)
        register(context, CHERRY_PETAL_PATCH_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        40, 3, 1, // 40 tries in a ~7x7 area = a dense little patch
                        PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(pinkPetalsProvider()),
                                BlockPredicate.ONLY_IN_AIR_PREDICATE)));

        // Vanilla moss patches on the surface: small moss-block blobs with moss carpet, grass and ferns on top
        register(context, MOSS_PATCH_KEY, Feature.VEGETATION_PATCH,
                new VegetationPatchConfiguration(
                        BlockTags.DIRT,                                 // turns grass/dirt/podzol... into moss
                        BlockStateProvider.simple(Blocks.MOSS_BLOCK),
                        PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(new WeightedStateProvider(
                                        SimpleWeightedRandomList.<BlockState>builder()
                                                .add(Blocks.MOSS_CARPET.defaultBlockState(), 50)
                                                .add(Blocks.SHORT_GRASS.defaultBlockState(), 35)
                                                .add(Blocks.FERN.defaultBlockState(), 15)
                                                .build()))),
                        CaveSurface.FLOOR,
                        ConstantInt.of(1),      // 1 block deep
                        0.0F,
                        5,                      // vertical search range
                        0.6F,                   // 60% of moss blocks get something on top
                        UniformInt.of(2, 4),    // patch radius
                        0.3F));                 // ragged edges

        // Meadow thick moss: like the plains' vanilla moss patches, but thick moss + thick moss carpet
        register(context, THICK_MOSS_VEGETATION_PATCH_KEY, Feature.VEGETATION_PATCH,
                new VegetationPatchConfiguration(
                        BlockTags.DIRT,                                 // turns grass/dirt... into thick moss
                        BlockStateProvider.simple(ModBlocks.THICK_MOSS.get()),
                        PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(new WeightedStateProvider(
                                        SimpleWeightedRandomList.<BlockState>builder()
                                                .add(ModBlocks.THICK_MOSS_CARPET.get().defaultBlockState(), 45)
                                                .add(Blocks.SHORT_GRASS.defaultBlockState(), 40)
                                                .add(Blocks.FERN.defaultBlockState(), 15)
                                                .build()))),
                        CaveSurface.FLOOR,
                        ConstantInt.of(1),      // 1 block deep
                        0.0F,
                        5,                      // vertical search range
                        0.6F,                   // 60% of moss blocks get something on top
                        UniformInt.of(2, 4),    // patch radius
                        0.3F));                 // ragged edges

        // Ground cover: many small patches of short grass + small ferns.
        // ySpread 3 matters — with 0, every try on a slope misses the ground, which is why coverage was patchy on hills.
        // SIMPLE_BLOCK already checks canSurvive, so this grows on grass, dirt, coarse/rooted dirt, podzol, moss...
        register(context, DENSE_FOREST_GRASS_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        48, 5, 3,
                        PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(denseGrassWeightedProvider()),
                                BlockPredicate.ONLY_IN_AIR_PREDICATE)));

        // Tall grass / large fern: small loose clumps instead of vanilla's 96-try blob
        register(context, TALL_GRASS_CLUMP_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        16, 3, 2,
                        PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(tallGrassWeightedProvider()),
                                BlockPredicate.ONLY_IN_AIR_PREDICATE)));
        // big patch: 96 tries over ~13 blocks across, so it reads as a field of tall grass / large ferns
        register(context, TALL_GRASS_PATCH_KEY, Feature.RANDOM_PATCH,
                new RandomPatchConfiguration(
                        96, 6, 2,
                        PlacementUtils.filtered(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(tallGrassWeightedProvider()),
                                BlockPredicate.ONLY_IN_AIR_PREDICATE)));
    }

    private static BlockPredicate cattailsPlacementPredicate() {
        return BlockPredicate.allOf(
                WaterPredicates.isWater(), // vanilla water AND Streams river/lake water
                BlockPredicate.matchesBlocks(BlockPos.ZERO.above(), Blocks.AIR),
                NotFreezingPredicate.INSTANCE, // no cattails in freezing water, even where a patch spills over a biome border
                BlockPredicate.anyOf(
                        BlockPredicate.matchesTag(BlockPos.ZERO.below(), BlockTags.DIRT),
                        BlockPredicate.matchesTag(BlockPos.ZERO.below(), BlockTags.SAND),
                        BlockPredicate.matchesBlocks(
                                BlockPos.ZERO.below(),
                                Blocks.CLAY,
                                Blocks.MUD,
                                Blocks.GRAVEL)));

    }

    private static WeightedStateProvider denseGrassWeightedProvider() {
        return new WeightedStateProvider(
                SimpleWeightedRandomList.<BlockState>builder()
                        .add(Blocks.SHORT_GRASS.defaultBlockState(), 65)
                        .add(Blocks.FERN.defaultBlockState(), 35)
                        .build());
    }

    // ---------------- shared tree shapes ----------------

    private static TreeConfiguration.TreeConfigurationBuilder oakTree() {
        return oakTree(Blocks.OAK_LEAVES.defaultBlockState());
    }

    private static TreeConfiguration.TreeConfigurationBuilder oakTree(BlockState leaves) {
        return new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(Blocks.OAK_LOG.defaultBlockState()),
                new FancyTrunkPlacer(
                        12,
                        5,
                        3),
                BlockStateProvider.simple(leaves),
                new CherryFoliagePlacer(
                        ConstantInt.of(4),
                        ConstantInt.of(2),
                        ConstantInt.of(4),
                        0.45F,
                        0.65F,
                        0.3F,
                        0.45F),
                new TwoLayersFeatureSize(0, 0, 0))
                .ignoreVines();
    }

    private static TreeConfiguration.TreeConfigurationBuilder birchTree() {
        return new TreeConfiguration.TreeConfigurationBuilder(BlockStateProvider.simple(Blocks.BIRCH_LOG.defaultBlockState()),
                new FancyTrunkPlacer(
                        11,
                        3,
                        1),
                BlockStateProvider.simple(Blocks.BIRCH_LEAVES.defaultBlockState()),
                new CherryFoliagePlacer(
                        ConstantInt.of(4),
                        ConstantInt.of(2),
                        ConstantInt.of(4),
                        0.45F,
                        0.65F,
                        0.1F,
                        0.25F),          // leafPlacementAttempts — higher = denser leaf scatter
                new TwoLayersFeatureSize(0, 0, 0))
                .ignoreVines();
    }

    private static WeightedStateProvider tallGrassWeightedProvider() {
        return new WeightedStateProvider(
                SimpleWeightedRandomList.<BlockState>builder()
                        .add(Blocks.TALL_GRASS.defaultBlockState(), 70)
                        .add(Blocks.LARGE_FERN.defaultBlockState(), 30)
                        .build());
    }


    private static WeightedStateProvider boulderStateProvider() {
        return new WeightedStateProvider(
                SimpleWeightedRandomList.<BlockState>builder()
                        .add(Blocks.STONE.defaultBlockState(), 55)
                        .add(Blocks.ANDESITE.defaultBlockState(), 25)
                        .add(Blocks.COBBLESTONE.defaultBlockState(), 12)       // breaks up the flat stone texture
                        .add(Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 8)  // weathered look
                        .build());


    }
    private static BlockPredicate clearOfWaterPredicate() {
        return BlockPredicate.allOf(
                // the ground right here must not be water/a fluid at all
                BlockPredicate.not(BlockPredicate.matchesFluids(Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(BlockPos.ZERO.below(), Fluids.WATER)),
                // check a ring several blocks out — rejects anywhere close enough
                // to a pond/lake/river edge that the boulder would hang over it
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(5, 0, 0), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(-5, 0, 0), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(0, 0, 5), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(0, 0, -5), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(3, 0, 3), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(-3, 0, -3), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(3, 0, -3), Fluids.WATER)),
                BlockPredicate.not(BlockPredicate.matchesFluids(new BlockPos(-3, 0, 3), Fluids.WATER)));
    }

    /** Pink petals with 1-4 flowers, facing any way (same mix as vanilla's cherry grove). */
    private static WeightedStateProvider pinkPetalsProvider() {
        SimpleWeightedRandomList.Builder<BlockState> petals = SimpleWeightedRandomList.builder();
        for (int amount = 1; amount <= 4; amount++) {
            for (net.minecraft.core.Direction facing : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                petals.add(Blocks.PINK_PETALS.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.PinkPetalsBlock.AMOUNT, amount)
                        .setValue(net.minecraft.world.level.block.PinkPetalsBlock.FACING, facing), 1);
            }
        }
        return new WeightedStateProvider(petals.build());
    }

    private static WeightedStateProvider forestFloorWeightedProvider() {
        return new WeightedStateProvider(
                SimpleWeightedRandomList.<BlockState>builder()
                        .add(Blocks.GRASS_BLOCK.defaultBlockState(), 60)
                        .add(Blocks.COARSE_DIRT.defaultBlockState(), 30)
                        .add(Blocks.ROOTED_DIRT.defaultBlockState(), 30)
                        .build());
    }

    /** Like groundPatch, but replacing mycelium (mushroom fields). */
    private static RandomPatchConfiguration myceliumPatch(BlockState ground) {
        return new RandomPatchConfiguration(
                100, 3, 2,
                PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(BlockStateProvider.simple(ground)),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Blocks.MYCELIUM))));
    }

    /** A solid ~7x7 blob of one ground block, only replacing grass blocks (same setup as the podzol patches). */
    private static RandomPatchConfiguration groundPatch(BlockState ground) {
        return new RandomPatchConfiguration(
                100, 3, 2,
                PlacementUtils.inlinePlaced(Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(BlockStateProvider.simple(ground)),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Blocks.GRASS_BLOCK))));
    }

    private static BlockPredicate thickMossCarpetPlacementPredicate() {
        return BlockPredicate.allOf(
                BlockPredicate.matchesBlocks(Blocks.AIR), // the spot itself must be empty
                BlockPredicate.matchesBlocks(BlockPos.ZERO.below(), ModBlocks.THICK_MOSS.get())); // moss specifically below — not dirt, not grass
    }


    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID, name));
    }

    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(BootstrapContext<ConfiguredFeature<?, ?>> context,
                                                                                          ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }
}