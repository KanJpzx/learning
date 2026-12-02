package com.kanjpz.meowski.worldgen;

import com.kanjpz.meowski.meowski;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.data.worldgen.placement.MiscOverworldPlacements;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.Biomes;
import com.kanjpz.meowski.worldgen.biome.ModBiomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.holdersets.AndHolderSet;
import net.neoforged.neoforge.registries.holdersets.NotHolderSet;
import net.neoforged.neoforge.registries.holdersets.OrHolderSet;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.data.worldgen.placement.VegetationPlacements;

import java.util.List;


public class ModBiomeModifiers {

    // =========================================================
    // SWAMP COLORS
    // =========================================================

    // Our single swamp grass color.
    private static final int SWAMP_GRASS_COLOR = 0x748D5E;
    private static final int SWAMP_FOLIAGE_COLOR = 0x769945;
    private static final int SWAMP_WATER_COLOR = 0x488385;
    private static final int SWAMP_WATER_FOG_COLOR = 0x294849;

    // DARK FOREST (English oak wood pasture) colors — change these to whatever you like.
    // Right now: a slightly warm meadow green instead of vanilla's dark-forest darkening; water stays vanilla.
    private static final int DARK_FOREST_GRASS_COLOR = 0x6A9A3C;
    private static final int DARK_FOREST_FOLIAGE_COLOR = 0x5E9A35;
    /** Mushroom fields: purplish grass and leaves. */
    private static final int MUSHROOM_GRASS_COLOR = 0x8E7E81; // 2026-11-30: x grass texture (gray ~199) = mycelium top #6F6265
    /** Windswept hills / forest: warm, meadow-like grass and leaves (vanilla's are cold grey-green). */
    private static final int WINDSWEPT_GRASS_COLOR = 0x80B463;
    private static final int WINDSWEPT_FOLIAGE_COLOR = 0x62A843;
    /** Pine forest: warmer, greener grass / leaves than the taiga's cold blue-green. */
    private static final int PINE_FOREST_GRASS_COLOR = 0x7DAE5A;
    private static final int PINE_FOREST_FOLIAGE_COLOR = 0x64A244;
    private static final int MUSHROOM_FOLIAGE_COLOR = 0xC4AEB3; // 2026-11-30: x leaves texture (gray ~144) = mycelium #6F6265
    private static final int DARK_FOREST_WATER_COLOR = 0x3F76E4;     // vanilla default
    private static final int DARK_FOREST_WATER_FOG_COLOR = 0x050533; // vanilla default


    // =========================================================
    // CUSTOM BIOME MODIFIER CODEC
    // =========================================================

    private static final DeferredRegister<MapCodec<? extends BiomeModifier>>
            BIOME_MODIFIER_SERIALIZERS =
            DeferredRegister.create(
                    NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS,
                    meowski.MOD_ID);

    private static final DeferredHolder<
            MapCodec<? extends BiomeModifier>,
            MapCodec<SwampColorsModifier>
            > SWAMP_COLORS_CODEC =
            BIOME_MODIFIER_SERIALIZERS.register(
                    "swamp_colors",
                    () -> RecordCodecBuilder.mapCodec(instance ->
                            instance.group(

                                    Biome.LIST_CODEC
                                            .fieldOf("biomes")
                                            .forGetter(SwampColorsModifier::biomes),

                                    Codec.INT
                                            .fieldOf("grass_color")
                                            .forGetter(SwampColorsModifier::grassColor),

                                    Codec.INT
                                            .fieldOf("foliage_color")
                                            .forGetter(SwampColorsModifier::foliageColor),

                                    Codec.INT
                                            .fieldOf("water_color")
                                            .forGetter(SwampColorsModifier::waterColor),

                                    Codec.INT
                                            .fieldOf("water_fog_color")
                                            .forGetter(SwampColorsModifier::waterFogColor)

                            ).apply(
                                    instance,
                                    SwampColorsModifier::new
                            )
                    )
            );



    // =========================================================
    // BIOME MODIFIER KEYS
    // =========================================================

    public static final ResourceKey<BiomeModifier> SWAMP_OAK_TREES_KEY =
            registerKey("swamp_oak_trees");


    public static final ResourceKey<BiomeModifier> OAK_KEY =
            registerKey("oak");
    public static final ResourceKey<BiomeModifier> BIRCH_KEY =
            registerKey("birch");
    public static final ResourceKey<BiomeModifier> TAIGA_KEY =
            registerKey("taiga");
    public static final ResourceKey<BiomeModifier> BIRCH_FOREST_KEY =
            registerKey("birch_forest");

    public static final ResourceKey<BiomeModifier> BUSH_KEY =
            registerKey("bush");


    public static final ResourceKey<BiomeModifier> CATTAILS_KEY =
            registerKey("cattails");




    public static final ResourceKey<BiomeModifier> REMOVE_VANILLA_TREES =
            registerKey("remove_vanilla_trees");





    public static final ResourceKey<BiomeModifier> SWAMP_COLORS_KEY =
            registerKey("swamp_color");
    public static final ResourceKey<BiomeModifier> DARK_FOREST_COLORS_KEY =
            registerKey("dark_forest_colors");

    // preset tree generation
    public static final ResourceKey<BiomeModifier> DARK_FOREST_TREES_KEY = registerKey("dark_forest_trees");
    public static final ResourceKey<BiomeModifier> JUNGLE_TREES_KEY = registerKey("jungle_trees");
    public static final ResourceKey<BiomeModifier> SPARSE_JUNGLE_TREES_KEY = registerKey("sparse_jungle_trees");
    public static final ResourceKey<BiomeModifier> SAVANNA_TREES_KEY = registerKey("savanna_trees");
    public static final ResourceKey<BiomeModifier> SAVANNA_VEGETATION_KEY = registerKey("savanna_vegetation");
    public static final ResourceKey<BiomeModifier> SAVANNA_FLOOR_KEY = registerKey("savanna_floor");
    public static final ResourceKey<BiomeModifier> JUNGLE_VEGETATION_KEY = registerKey("jungle_vegetation");
    public static final ResourceKey<BiomeModifier> JUNGLE_FLOOR_KEY = registerKey("jungle_floor");
    public static final ResourceKey<BiomeModifier> REMOVE_JUNGLE_VINES_KEY = registerKey("remove_jungle_vines");
    public static final ResourceKey<BiomeModifier> JUNGLE_FROGS_KEY = registerKey("jungle_frogs");
    public static final ResourceKey<BiomeModifier> DESERT_PONDS_KEY = registerKey("desert_ponds");
    public static final ResourceKey<BiomeModifier> MANGROVE_WATER_KEY = registerKey("mangrove_water");
    public static final ResourceKey<BiomeModifier> MANGROVE_VEGETATION_KEY = registerKey("mangrove_vegetation");
    public static final ResourceKey<BiomeModifier> SWAMP_FLOOR_KEY = registerKey("swamp_floor");
    public static final ResourceKey<BiomeModifier> WOODED_BADLANDS_COLORS_KEY = registerKey("wooded_badlands_colors");
    public static final ResourceKey<BiomeModifier> WOODED_BADLANDS_SURFACE_KEY = registerKey("wooded_badlands_surface");
    public static final ResourceKey<BiomeModifier> WOODED_BADLANDS_FLOOR_KEY = registerKey("wooded_badlands_floor");
    public static final ResourceKey<BiomeModifier> WOODED_BADLANDS_TREES_KEY = registerKey("wooded_badlands_trees");
    public static final ResourceKey<BiomeModifier> WOODED_BADLANDS_VEGETATION_KEY = registerKey("wooded_badlands_vegetation");
    public static final ResourceKey<BiomeModifier> BADLANDS_BOULDERS_KEY = registerKey("badlands_boulders");
    public static final ResourceKey<BiomeModifier> MUSHROOM_FIELDS_COLORS_KEY = registerKey("mushroom_fields_colors");
    public static final ResourceKey<BiomeModifier> MUSHROOM_FIELDS_FLOOR_KEY = registerKey("mushroom_fields_floor");
    public static final ResourceKey<BiomeModifier> MUSHROOM_FIELDS_VEGETATION_KEY = registerKey("mushroom_fields_vegetation");
    public static final ResourceKey<BiomeModifier> OLD_GROWTH_FLOOR_KEY = registerKey("old_growth_floor");
    public static final ResourceKey<BiomeModifier> OLD_GROWTH_GRASS_KEY = registerKey("old_growth_grass");
    public static final ResourceKey<BiomeModifier> OLD_GROWTH_REMOVE_ROCKS_KEY = registerKey("old_growth_remove_rocks");
    public static final ResourceKey<BiomeModifier> WINDSWEPT_COLORS_KEY = registerKey("windswept_colors");
    public static final ResourceKey<BiomeModifier> TAIGA_PINES_KEY = registerKey("taiga_pines");
    public static final ResourceKey<BiomeModifier> PINE_FOREST_COLORS_KEY = registerKey("pine_forest_colors");
    public static final ResourceKey<BiomeModifier> WINDSWEPT_FLOOR_KEY = registerKey("windswept_floor");
    public static final ResourceKey<BiomeModifier> WINDSWEPT_FOREST_FLOOR_KEY = registerKey("windswept_forest_floor");
    public static final ResourceKey<BiomeModifier> WINDSWEPT_GRASS_KEY = registerKey("windswept_grass");
    public static final ResourceKey<BiomeModifier> WINDSWEPT_HILLS_TREES_KEY = registerKey("windswept_hills_trees");
    public static final ResourceKey<BiomeModifier> WINDSWEPT_FOREST_TREES_KEY = registerKey("windswept_forest_trees");
    public static final ResourceKey<BiomeModifier> DESERT_FLOOR_KEY = registerKey("desert_floor");
    public static final ResourceKey<BiomeModifier> CHERRY_TREES_KEY = registerKey("cherry_trees");
    public static final ResourceKey<BiomeModifier> MANGROVE_TREES_KEY = registerKey("mangrove_trees");
    public static final ResourceKey<BiomeModifier> PINE_TREES_KEY = registerKey("pine_trees");
    public static final ResourceKey<BiomeModifier> PINE_FOREST_TREES_KEY = registerKey("pine_forest_trees");
    public static final ResourceKey<BiomeModifier> OLD_GROWTH_SPRUCE_TREES_KEY = registerKey("old_growth_spruce_trees");

    public static final ResourceKey<BiomeModifier> FOREST_FLOOR_MIX_KEY =
            registerKey("forest_floor_mix");
    public static final ResourceKey<BiomeModifier> THICK_MOSS_PATCH_KEY =
            registerKey("thick_moss_patch");
    public static final ResourceKey<BiomeModifier> PODZOL_PATCH_KEY =
            registerKey("podzol_patch");
    public static final ResourceKey<BiomeModifier> THICK_MOSS_CARPET_KEY =
            registerKey("thick_moss_carpet_patch");
    public static final ResourceKey<BiomeModifier> SWEET_BERRY_BUSH_KEY =
            registerKey("sweet_berry_bush_patch");
    public static final ResourceKey<BiomeModifier> FOREST_UNDERGROWTH_KEY =
            registerKey("forest_undergrowth");

    public static final ResourceKey<BiomeModifier> BOULDER_KEY =
            registerKey("boulder");
    public static final ResourceKey<BiomeModifier> LARGE_BOULDER_KEY =
            registerKey("large_boulder");

    public static final ResourceKey<BiomeModifier> DENSE_FOREST_GRASS_KEY =
            registerKey("dense_forest_grass");

    public static final ResourceKey<BiomeModifier> AUTUMN_OAK_KEY =
            registerKey("autumn_oak");
    public static final ResourceKey<BiomeModifier> TALL_BIRCH_KEY =
            registerKey("tall_birch");

    public static final ResourceKey<BiomeModifier> WILLOW_NEAR_WATER_KEY =
            registerKey("willow_near_water");
    public static final ResourceKey<BiomeModifier> FLOWER_FOREST_TREES_KEY =
            registerKey("flower_forest_trees");
    public static final ResourceKey<BiomeModifier> FLOWER_THICK_MOSS_KEY =
            registerKey("flower_thick_moss");
    public static final ResourceKey<BiomeModifier> LILY_PADS_KEY =
            registerKey("lily_pads");
    public static final ResourceKey<BiomeModifier> UNCOMMON_SPRUCE_KEY =
            registerKey("uncommon_spruce");
    public static final ResourceKey<BiomeModifier> MEADOW_SPRUCE_GROUPS_KEY =
            registerKey("meadow_spruce_groups");
    public static final ResourceKey<BiomeModifier> MEADOW_THICK_MOSS_KEY =
            registerKey("meadow_thick_moss");
    public static final ResourceKey<BiomeModifier> REMOVE_VANILLA_ORES_KEY =
            registerKey("remove_vanilla_ores");
    public static final ResourceKey<BiomeModifier> SNOWY_GROUND_KEY =
            registerKey("snowy_ground");

    public static final ResourceKey<BiomeModifier> PLAINS_MOSS_KEY =
            registerKey("plains_moss");

    public static final ResourceKey<BiomeModifier> PLAINS_TREES_KEY =
            registerKey("plains_trees");
    public static final ResourceKey<BiomeModifier> PLAINS_FLOWERS_KEY =
            registerKey("plains_flowers");

    public static final ResourceKey<BiomeModifier> FALLEN_OAK_LOG_KEY =
            registerKey("fallen_oak_log");
    public static final ResourceKey<BiomeModifier> FALLEN_BIRCH_LOG_KEY =
            registerKey("fallen_birch_log");
    public static final ResourceKey<BiomeModifier> FALLEN_SPRUCE_LOG_KEY =
            registerKey("fallen_spruce_log");

    // cherry grove rework
    public static final ResourceKey<BiomeModifier> STONE_SLOPES_KEY =
            registerKey("stone_slopes");
    public static final ResourceKey<BiomeModifier> STONY_SHORE_ROCK_KEY =
            registerKey("stony_shore_rock");
    public static final ResourceKey<BiomeModifier> REMOVE_DIRT_ORE_KEY =
            registerKey("remove_dirt_ore");
    public static final ResourceKey<BiomeModifier> BIRCH_THICK_MOSS_KEY =
            registerKey("birch_thick_moss");

    public static final ResourceKey<BiomeModifier> REMOVE_CHERRY_PETALS_KEY =
            registerKey("remove_cherry_petals");
    public static final ResourceKey<BiomeModifier> CHERRY_GROVE_VEGETATION_KEY =
            registerKey("cherry_grove_vegetation");
    public static final ResourceKey<BiomeModifier> CHERRY_GROVE_FLOOR_KEY =
            registerKey("cherry_grove_floor");
    public static final ResourceKey<BiomeModifier> DARK_FOREST_VEGETATION_KEY =
            registerKey("dark_forest_vegetation");
    public static final ResourceKey<BiomeModifier> DARK_FOREST_FLOOR_KEY =
            registerKey("dark_forest_floor");


    // =========================================================
    // REGISTER THE CUSTOM CODEC
    // =========================================================

    public static void register(IEventBus modEventBus) {
        BIOME_MODIFIER_SERIALIZERS.register(modEventBus);
    }


    // =========================================================
    // DATAGEN BOOTSTRAP
    // =========================================================

    public static void bootstrap(BootstrapContext<BiomeModifier> context) {

        // CF -> PF -> BM
        var placedFeatures =
                context.lookup(Registries.PLACED_FEATURE);

        var biomes =
                context.lookup(Registries.BIOME);


        // -----------------------------------------------------
        // REMOVE EVERY VANILLA TREE FEATURE FROM EVERY OVERWORLD BIOME
        // -----------------------------------------------------
        // Applied to all of #minecraft:is_overworld, so it also strips these from any
        // Terralith biome that reuses a vanilla tree feature. Terralith's OWN tree
        // features (terralith:...) are untouched.
        // Comment out a line to bring that vanilla tree back.

        context.register(REMOVE_VANILLA_TREES,
                BiomeModifiers.RemoveFeaturesBiomeModifier.allSteps(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(
                                // plains / snowy
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_PLAINS),            // plains, sunflower plains
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_SNOWY),             // snowy plains, ice spikes
                                // forests
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_BIRCH_AND_OAK),     // forest
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_FLOWER_FOREST),     // flower forest
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_BIRCH),             // birch forest
                                placedFeatures.getOrThrow(VegetationPlacements.BIRCH_TALL),              // old growth birch forest
                                placedFeatures.getOrThrow(VegetationPlacements.DARK_FOREST_VEGETATION),  // dark forest (also its huge mushrooms!)
                                // taiga / mountains
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_TAIGA),             // taiga, snowy taiga
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_OLD_GROWTH_SPRUCE_TAIGA), // old growth spruce taiga
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_OLD_GROWTH_PINE_TAIGA),   // old growth pine taiga
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_GROVE),             // grove
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_MEADOW),            // meadow
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_CHERRY),            // cherry grove
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_WINDSWEPT_HILLS),   // windswept hills, windswept gravelly hills
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_WINDSWEPT_FOREST),  // windswept forest
                                // warm / dry
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_SAVANNA),           // savanna, savanna plateau
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_WINDSWEPT_SAVANNA), // windswept savanna
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_BADLANDS),          // wooded badlands
                                // jungle
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_JUNGLE),            // jungle
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_SPARSE_JUNGLE),     // sparse jungle
                                placedFeatures.getOrThrow(VegetationPlacements.BAMBOO_VEGETATION),       // bamboo jungle (trees only, bamboo stays)
                                // wet
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_SWAMP),             // swamp
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_MANGROVE),          // mangrove swamp
                                placedFeatures.getOrThrow(VegetationPlacements.TREES_WATER))));          // rare oaks in rivers & oceans




        // -----------------------------------------------------
        // ADD OUR WILLOW TREES
        // -----------------------------------------------------

        // Swamps grow swamp oaks only (willows are kept out of swamps — see willowWaterBiomes).
        context.register(SWAMP_OAK_TREES_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.SWAMP_OAK_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(OAK_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(List.of(biomes.getOrThrow(Biomes.FOREST))),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.OAK_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(BIRCH_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(List.of(biomes.getOrThrow(Biomes.FOREST))),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.BIRCH_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(TAIGA_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(List.of(
                                biomes.getOrThrow(Biomes.TAIGA),
                                biomes.getOrThrow(Biomes.SNOWY_TAIGA))), // snowy taiga uses our spruce too
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.TAIGA_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        // -----------------------------------------------------
        // PLAINS: rare lone oaks/birches with bee nests + more flowers
        // -----------------------------------------------------
        // plains trees with bee nests — also in meadows (meadow gets ONLY these, no moss / extra flowers)
        context.register(PLAINS_TREES_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.PLAINS),
                                biomes.getOrThrow(Biomes.SUNFLOWER_PLAINS),
                                biomes.getOrThrow(Biomes.MEADOW)),
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.PLAINS_OAK_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.PLAINS_BIRCH_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(PLAINS_FLOWERS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.PLAINS),
                                biomes.getOrThrow(Biomes.SUNFLOWER_PLAINS)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.PLAINS_EXTRA_FLOWERS_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        // -----------------------------------------------------
        // WILLOWS ALONG WATER (vanilla + Streams rivers & lakes)
        // -----------------------------------------------------
        context.register(WILLOW_NEAR_WATER_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        willowWaterBiomes(biomes),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.WILLOW_NEAR_WATER_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        // -----------------------------------------------------
        // FLOWER FOREST: oak/birch, vanilla moss patches, fallen logs with vanilla moss
        // -----------------------------------------------------
        context.register(FLOWER_FOREST_TREES_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.FLOWER_FOREST_OAK_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.FLOWER_FOREST_BIRCH_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.FLOWER_FOREST_AZALEA_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.FALLEN_FLOWER_FOREST_LOG_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        // vanilla moss patches in plains (not meadow)
        // -----------------------------------------------------
        // LILY PADS: any overworld water EXCEPT oceans and snowy biomes (rivers, ponds, lakes, swamps all fine)
        // -----------------------------------------------------
        context.register(LILY_PADS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        new AndHolderSet<>(
                                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                                not(biomes.getOrThrow(BiomeTags.IS_OCEAN)),
                                not(biomes.getOrThrow(Tags.Biomes.IS_SNOWY))),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.LILY_PADS_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        // -----------------------------------------------------
        // UNCOMMON LONE SPRUCES: every snowy land biome (vanilla AND Terralith),
        // except frozen rivers, frozen oceans and snowy beaches. Spots without grass/dirt
        // (ice spikes, frozen peaks) just fail the sapling-survival check.
        // -----------------------------------------------------
        context.register(UNCOMMON_SPRUCE_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        new AndHolderSet<>(
                                biomes.getOrThrow(Tags.Biomes.IS_SNOWY),
                                not(biomes.getOrThrow(Tags.Biomes.IS_RIVER)),
                                not(biomes.getOrThrow(BiomeTags.IS_OCEAN)),
                                not(biomes.getOrThrow(BiomeTags.IS_BEACH))),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.UNCOMMON_SPRUCE_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        // -----------------------------------------------------
        // MEADOW: rare little groups of spruces + lots of thick moss (like the plains' moss)
        // -----------------------------------------------------
        context.register(MEADOW_SPRUCE_GROUPS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.MEADOW)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MEADOW_SPRUCE_GROUP_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(MEADOW_THICK_MOSS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.MEADOW)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MEADOW_THICK_MOSS_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS)); // before grass/flowers, so they grow on top

        // birch forests get the same bigger thick moss patches as the meadow
        context.register(BIRCH_THICK_MOSS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.BIRCH_FOREST),
                                biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.BIRCH_THICK_MOSS_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        // -----------------------------------------------------
        // STONY SLOPES: steep slopes (~68°+) in every non-snowy biome become stone/andesite/cobble (StoneSlopeFeature).
        // Added to every overworld biome; it checks each column itself (steepness, snow, water).
        // RAW_GENERATION = the very first step, so moss, dirt mixes, boulders, trees and plants all come after.
        // -----------------------------------------------------
        context.register(STONE_SLOPES_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        new AndHolderSet<>(List.of(
                                biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                                not(biomes.getOrThrow(BiomeTags.IS_BADLANDS)))), // wooded badlands kept stone-free
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.STONE_SLOPES_KEY)),
                        GenerationStep.Decoration.RAW_GENERATION));

        // STONY SHORE: chaotic andesite / cobblestone / mossy cobblestone blobs through the stone (StonyShoreRockFeature)
        context.register(STONY_SHORE_ROCK_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.STONY_SHORE)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.STONY_SHORE_ROCK_KEY)),
                        GenerationStep.Decoration.RAW_GENERATION));

        // no more dirt blobs inside the stone (vanilla ore_dirt) anywhere in the overworld
        context.register(REMOVE_DIRT_ORE_KEY,
                BiomeModifiers.RemoveFeaturesBiomeModifier.allSteps(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(placedFeatures.getOrThrow(OrePlacements.ORE_DIRT))));

        // -----------------------------------------------------
        // ORES (2026-11-30): all vanilla overworld ore placements are removed and replaced by our own copies of them
        // (worldgen/ModOres: one row per vanilla placement, vanilla values as the start, tune there). Rock blobs
        // (granite, diorite, andesite, tuff, gravel, infested) stay vanilla. Modded ores are untouched.
        // -----------------------------------------------------
        context.register(REMOVE_VANILLA_ORES_KEY,
                BiomeModifiers.RemoveFeaturesBiomeModifier.allSteps(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(
                                placedFeatures.getOrThrow(OrePlacements.ORE_COAL_UPPER),
                                placedFeatures.getOrThrow(OrePlacements.ORE_COAL_LOWER),
                                placedFeatures.getOrThrow(OrePlacements.ORE_IRON_UPPER),
                                placedFeatures.getOrThrow(OrePlacements.ORE_IRON_MIDDLE),
                                placedFeatures.getOrThrow(OrePlacements.ORE_IRON_SMALL),
                                placedFeatures.getOrThrow(OrePlacements.ORE_GOLD_EXTRA),
                                placedFeatures.getOrThrow(OrePlacements.ORE_GOLD),
                                placedFeatures.getOrThrow(OrePlacements.ORE_GOLD_LOWER),
                                placedFeatures.getOrThrow(OrePlacements.ORE_REDSTONE),
                                placedFeatures.getOrThrow(OrePlacements.ORE_REDSTONE_LOWER),
                                placedFeatures.getOrThrow(OrePlacements.ORE_DIAMOND),
                                placedFeatures.getOrThrow(OrePlacements.ORE_DIAMOND_MEDIUM),
                                placedFeatures.getOrThrow(OrePlacements.ORE_DIAMOND_LARGE),
                                placedFeatures.getOrThrow(OrePlacements.ORE_DIAMOND_BURIED),
                                placedFeatures.getOrThrow(OrePlacements.ORE_LAPIS),
                                placedFeatures.getOrThrow(OrePlacements.ORE_LAPIS_BURIED),
                                placedFeatures.getOrThrow(OrePlacements.ORE_COPPER),
                                placedFeatures.getOrThrow(OrePlacements.ORE_COPPER_LARGE),
                                placedFeatures.getOrThrow(OrePlacements.ORE_EMERALD))));
        ModOres.bootstrapModifiers(context); // our copies of the vanilla ores (tune them in ModOres)

        // -----------------------------------------------------
        // DEEP SNOW + snow drifts + stone snowy beaches (see SnowyGroundFeature).
        // Added to every overworld biome: the feature itself checks per column whether it's a snowy
        // biome (c:is_snowy tag OR cold temperature), so it also catches untagged modded snowy biomes.
        // TOP_LAYER_MODIFICATION = after trees, plants and vanilla's snow layers.
        // -----------------------------------------------------
        context.register(SNOWY_GROUND_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        biomes.getOrThrow(BiomeTags.IS_OVERWORLD),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.SNOWY_GROUND_KEY)),
                        GenerationStep.Decoration.TOP_LAYER_MODIFICATION));

        context.register(PLAINS_MOSS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.PLAINS),
                                biomes.getOrThrow(Biomes.SUNFLOWER_PLAINS)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MOSS_PATCH_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        context.register(FLOWER_THICK_MOSS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MOSS_PATCH_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS)); // before grass/flowers, so they grow on top

        // yellow autumn oaks mixed into both birch forests
        context.register(AUTUMN_OAK_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.BIRCH_FOREST),
                                biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.AUTUMN_OAK_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(TALL_BIRCH_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.TALL_BIRCH_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        // -----------------------------------------------------
        // FALLEN LOGS (with a thick moss bed around them)
        // -----------------------------------------------------
        context.register(FALLEN_OAK_LOG_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.FOREST)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.FALLEN_OAK_LOG_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(FALLEN_BIRCH_LOG_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.BIRCH_FOREST),
                                biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.FALLEN_BIRCH_LOG_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(FALLEN_SPRUCE_LOG_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.TAIGA)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.FALLEN_SPRUCE_LOG_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(BIRCH_FOREST_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(List.of(biomes.getOrThrow(Biomes.BIRCH_FOREST))),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.BIRCH_FOREST_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(BUSH_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.FOREST)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.BUSH_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(CATTAILS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        cattailBiomes(biomes),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.CATTAILS_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(FOREST_FLOOR_MIX_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.FOREST),
                                biomes.getOrThrow(Biomes.BIRCH_FOREST),
                                biomes.getOrThrow(Biomes.BIRCH_FOREST),
                                biomes.getOrThrow(Biomes.TAIGA),
                                biomes.getOrThrow(ModBiomes.PINE_FOREST),
                                biomes.getOrThrow(Biomes.TAIGA)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.FOREST_FLOOR_MIX_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        context.register(THICK_MOSS_PATCH_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.FOREST),
                                biomes.getOrThrow(Biomes.BIRCH_FOREST),
                                biomes.getOrThrow(Biomes.TAIGA),
                                biomes.getOrThrow(ModBiomes.PINE_FOREST),
                                biomes.getOrThrow(Biomes.MEADOW)),  // thick moss patches in meadows too
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.THICK_MOSS_PATCH_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        context.register(PODZOL_PATCH_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.FOREST),
                                biomes.getOrThrow(Biomes.TAIGA),
                                biomes.getOrThrow(ModBiomes.PINE_FOREST),
                                biomes.getOrThrow(Biomes.TAIGA)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.PODZOL_PATCH_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        context.register(THICK_MOSS_CARPET_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.FOREST),
                                biomes.getOrThrow(Biomes.BIRCH_FOREST),
                                biomes.getOrThrow(Biomes.TAIGA),
                                biomes.getOrThrow(ModBiomes.PINE_FOREST),
                                biomes.getOrThrow(Biomes.MEADOW)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.THICK_MOSS_CARPET_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));
        // vanilla taiga sweet berry patches (same placed feature taiga uses) — now in forests too
        context.register(SWEET_BERRY_BUSH_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.FOREST),
                                biomes.getOrThrow(Biomes.BIRCH_FOREST)),
                        HolderSet.direct(placedFeatures.getOrThrow(VegetationPlacements.PATCH_BERRY_COMMON)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        // Boulders use biome TAGS so they also show up in Terralith's forests/plains/taigas,
        // not just the handful of vanilla biomes. OrHolderSet = "in any of these tags".
        context.register(BOULDER_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        boulderBiomes(biomes),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.BOULDER_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        context.register(LARGE_BOULDER_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        boulderBiomes(biomes),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.LARGE_BOULDER_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        context.register(FOREST_UNDERGROWTH_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.FOREST)),
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.DENSE_TALL_GRASS_KEY),
                                placedFeatures.getOrThrow(VegetationPlacements.BROWN_MUSHROOM_NORMAL),
                                placedFeatures.getOrThrow(VegetationPlacements.RED_MUSHROOM_NORMAL)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(DENSE_FOREST_GRASS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(
                                biomes.getOrThrow(Biomes.FOREST),
                                biomes.getOrThrow(Biomes.BIRCH_FOREST),
                                biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST),
                                biomes.getOrThrow(Biomes.TAIGA),
                                biomes.getOrThrow(ModBiomes.PINE_FOREST),

                                biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.DENSE_FOREST_GRASS_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));






        // NOTE: thick_moss_patch / coarse_dirt_patch / rooted_dirt_patch used to be
        // registered here as scattered AddFeaturesBiomeModifier disk placements. That job
        // is now done continuously by the ModSurfaceRules "forest floor" blend wired into
        // minecraft:overworld's surface rule (see ModNoiseGeneratorSettings), so these are
        // removed to avoid double-placing the same blocks. The old ConfiguredFeature /
        // PlacedFeature entries (ModConfiguredFeatures / ModPlacedFeatures) are now unused
        // and safe to delete once you've confirmed the surface-rule version looks right.

        // -----------------------------------------------------
        // CHANGE SWAMP GRASS COLOR
        // -----------------------------------------------------

        context.register(SWAMP_COLORS_KEY,
                new SwampColorsModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)),
                        SWAMP_GRASS_COLOR,
                        SWAMP_FOLIAGE_COLOR,
                        SWAMP_WATER_COLOR,
                        SWAMP_WATER_FOG_COLOR));

        // -----------------------------------------------------
        // DARK FOREST COLORS (same modifier type as the swamp; colors at the top of this file)
        // -----------------------------------------------------
        context.register(DARK_FOREST_COLORS_KEY,
                new SwampColorsModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.DARK_FOREST)),
                        DARK_FOREST_GRASS_COLOR,
                        DARK_FOREST_FOLIAGE_COLOR,
                        DARK_FOREST_WATER_COLOR,
                        DARK_FOREST_WATER_FOG_COLOR));

        // -----------------------------------------------------
        // PRESET TREE GENERATION (trees: ModTreePresets, amounts: ModPlacedFeatures)
        // -----------------------------------------------------
        addTrees(context, DARK_FOREST_TREES_KEY, biomes, List.of(Biomes.DARK_FOREST),
                placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_DARK_OAK_KEY)); // only giant dark oaks

        // DARK FOREST floor: mushroom trees (BranchingMushroomFeature) + short grass/ferns in the vegetation step,
        // coarse/rooted dirt mix before that. (Vanilla's small brown/red mushrooms are still there.)
        context.register(DARK_FOREST_VEGETATION_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.DARK_FOREST)),
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.DARK_FOREST_OAK_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.FALLEN_DARK_OAK_LOG_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.DARK_FOREST_MUSHROOM_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.DARK_FOREST_GRASS_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));



        // -----------------------------------------------------
        // OLD GROWTH SPRUCE / PINE TAIGA: vanilla's striped podzol / coarse dirt surface is replaced by grass (surface
        // rule meowskis:lithostitched/worldgen_modifier/forest_grass_surface), then taiga-style patches with extra podzol
        // and coarse dirt go on top. Vanilla's mossy cobblestone rocks are removed (our boulders come via IS_TAIGA).
        // -----------------------------------------------------
        HolderSet<Biome> oldGrowthTaigas = HolderSet.direct(
                biomes.getOrThrow(Biomes.OLD_GROWTH_SPRUCE_TAIGA),
                biomes.getOrThrow(Biomes.OLD_GROWTH_PINE_TAIGA));
        context.register(OLD_GROWTH_FLOOR_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(oldGrowthTaigas,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.OLD_GROWTH_PODZOL_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.OLD_GROWTH_COARSE_DIRT_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.OLD_GROWTH_ROOTED_DIRT_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.OLD_GROWTH_FLOOR_MIX_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        context.register(OLD_GROWTH_GRASS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(oldGrowthTaigas,
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.OLD_GROWTH_GRASS_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(OLD_GROWTH_REMOVE_ROCKS_KEY,
                BiomeModifiers.RemoveFeaturesBiomeModifier.allSteps(oldGrowthTaigas,
                        HolderSet.direct(placedFeatures.getOrThrow(MiscOverworldPlacements.FOREST_ROCK))));

        // -----------------------------------------------------
        // WINDSWEPT HILLS + WINDSWEPT FOREST (steep mountain sides; one family with the meadow): warm meadow-like
        // colours, grass (surface rule) with coarse dirt + stone / cobblestone / andesite patches, forest grass + ferns,
        // boulders. Hills: scattered oak / spruce / pine. Forest: oak + birch + spruce, plus the taiga's podzol.
        // -----------------------------------------------------
        HolderSet<Biome> windswept = HolderSet.direct(
                biomes.getOrThrow(Biomes.WINDSWEPT_HILLS),
                biomes.getOrThrow(Biomes.WINDSWEPT_FOREST));
        context.register(WINDSWEPT_COLORS_KEY,
                new SwampColorsModifier(windswept,
                        WINDSWEPT_GRASS_COLOR,
                        WINDSWEPT_FOLIAGE_COLOR,
                        DARK_FOREST_WATER_COLOR,       // = vanilla default water
                        DARK_FOREST_WATER_FOG_COLOR));
        context.register(WINDSWEPT_FLOOR_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(windswept,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_COARSE_DIRT_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_ROCK_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_THICK_MOSS_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        context.register(WINDSWEPT_FOREST_FLOOR_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.WINDSWEPT_FOREST)),
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_PODZOL_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_FLOOR_MIX_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        context.register(WINDSWEPT_GRASS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(windswept,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_MOSS_CARPET_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_FLOWERS_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_GRASS_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));
        addTrees(context, WINDSWEPT_HILLS_TREES_KEY, biomes, List.of(Biomes.WINDSWEPT_HILLS),
                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_HILLS_OAK_KEY),
                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_HILLS_SPRUCE_KEY),
                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_HILLS_PINE_KEY));
        addTrees(context, WINDSWEPT_FOREST_TREES_KEY, biomes, List.of(Biomes.WINDSWEPT_FOREST),
                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_FOREST_SPRUCE_KEY),
                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_FOREST_OAK_KEY),
                placedFeatures.getOrThrow(ModPlacedFeatures.WINDSWEPT_FOREST_BIRCH_KEY));
        // -----------------------------------------------------
        // MUSHROOM FIELDS: purple grass / foliage, podzol / coarse / rooted dirt patches on the mycelium, giant red and
        // brown mushrooms, the dark forest's branching mushroom trees, short grass + ferns. (Vanilla's huge mushrooms
        // and small mushrooms stay.)
        // -----------------------------------------------------
        HolderSet<Biome> mushroomFields = HolderSet.direct(biomes.getOrThrow(Biomes.MUSHROOM_FIELDS));
        context.register(MUSHROOM_FIELDS_COLORS_KEY,
                new SwampColorsModifier(mushroomFields,
                        MUSHROOM_GRASS_COLOR,
                        MUSHROOM_FOLIAGE_COLOR,
                        DARK_FOREST_WATER_COLOR,       // = vanilla default water
                        DARK_FOREST_WATER_FOG_COLOR));
        context.register(MUSHROOM_FIELDS_FLOOR_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(mushroomFields,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.MYCELIUM_PODZOL_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.MYCELIUM_COARSE_DIRT_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.MYCELIUM_ROOTED_DIRT_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        context.register(MUSHROOM_FIELDS_VEGETATION_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(mushroomFields,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.GIANT_RED_MUSHROOM_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.GIANT_BROWN_MUSHROOM_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.MUSHROOM_FIELDS_BRANCHING_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.MUSHROOM_FIELDS_GRASS_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(DARK_FOREST_FLOOR_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.DARK_FOREST)),
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.DARK_FOREST_FLOOR_MIX_KEY), // coarse + rooted dirt
                                placedFeatures.getOrThrow(ModPlacedFeatures.DARK_FOREST_PODZOL_KEY)),   // podzol patches
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        addTrees(context, JUNGLE_TREES_KEY, biomes, List.of(Biomes.JUNGLE, Biomes.BAMBOO_JUNGLE),
                placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_JUNGLE_KEY), // giants FIRST, or the small trees' crowns block them
                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_KEY));
        addTrees(context, SPARSE_JUNGLE_TREES_KEY, biomes, List.of(Biomes.SPARSE_JUNGLE),
                placedFeatures.getOrThrow(ModPlacedFeatures.SPARSE_JUNGLE_KEY));

        addTrees(context, SAVANNA_TREES_KEY, biomes, List.of(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA),
                placedFeatures.getOrThrow(ModPlacedFeatures.ACACIA_KEY),
                placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_ACACIA_KEY));

        // -----------------------------------------------------
        // SAVANNA: extra tall grass patches, fallen acacias, packed mud / coarse dirt / rooted dirt ground patches,
        // boulders. All savanna-only placed copies (no feature order cycles).
        // -----------------------------------------------------
        HolderSet<Biome> savannas = HolderSet.direct(
                biomes.getOrThrow(Biomes.SAVANNA),
                biomes.getOrThrow(Biomes.SAVANNA_PLATEAU),
                biomes.getOrThrow(Biomes.WINDSWEPT_SAVANNA));

        context.register(SAVANNA_VEGETATION_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        savannas,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.FALLEN_ACACIA_LOG_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.SAVANNA_WILD_WHEAT_KEY),  // before the tall grass
                                placedFeatures.getOrThrow(ModPlacedFeatures.SAVANNA_TALL_GRASS_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        // ground + boulders first (LOCAL_MODIFICATIONS), so trees and grass come after
        context.register(SAVANNA_FLOOR_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        savannas,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.SAVANNA_PACKED_MUD_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.SAVANNA_COARSE_DIRT_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.SAVANNA_ROOTED_DIRT_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.SAVANNA_BOULDER_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.SAVANNA_LARGE_BOULDER_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        // -----------------------------------------------------
        // JUNGLE floor: bushes, fallen logs, short grass + ferns (VEGETAL), coarse/rooted dirt + boulders (LOCAL_MODIFICATIONS)
        // -----------------------------------------------------
        HolderSet<Biome> jungles = HolderSet.direct(
                biomes.getOrThrow(Biomes.JUNGLE),
                biomes.getOrThrow(Biomes.SPARSE_JUNGLE),
                biomes.getOrThrow(Biomes.BAMBOO_JUNGLE));

        context.register(JUNGLE_VEGETATION_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        jungles,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.FALLEN_JUNGLE_LOG_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_BUSH_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_TORCHFLOWER_KEY), // flowers before the grass
                                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_PITCHER_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_TALL_GRASS_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_GRASS_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_VINES_KEY)), // rare vines (replaces vanilla's)
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        // frogs in jungles (swamp + mangrove swamp already have them in vanilla, weight 10).
        // Their color is randomized on spawn, see entity/RandomFrogVariants.
        context.register(JUNGLE_FROGS_KEY,
                BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                        jungles,
                        new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                                net.minecraft.world.entity.EntityType.FROG, 8, 2, 4))); // weight 8, groups of 2-4

        // vanilla jungle vines: 127 tries per chunk on every wall from y64-100 → removed, our rarer copy above
        context.register(REMOVE_JUNGLE_VINES_KEY,
                BiomeModifiers.RemoveFeaturesBiomeModifier.allSteps(
                        jungles,
                        HolderSet.direct(placedFeatures.getOrThrow(VegetationPlacements.VINES))));

        context.register(JUNGLE_FLOOR_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        jungles,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_PODZOL_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_COARSE_DIRT_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_ROOTED_DIRT_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_BOULDER_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.JUNGLE_LARGE_BOULDER_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        // -----------------------------------------------------
        // MANGROVE SWAMP: extra pools of open water (LAKES), more lily pads (VEGETAL).
        // Frogs: vanilla already spawns them here; their color is randomized (entity/RandomFrogVariants).
        // -----------------------------------------------------
        HolderSet<Biome> mangroves = HolderSet.direct(biomes.getOrThrow(Biomes.MANGROVE_SWAMP));
        context.register(MANGROVE_WATER_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(mangroves,
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MANGROVE_POOL_KEY)),
                        GenerationStep.Decoration.LAKES));
        context.register(MANGROVE_VEGETATION_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(mangroves,
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MANGROVE_LILY_PADS_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        // SWAMP: coarse + rooted dirt patches
        context.register(SWAMP_FLOOR_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)),
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.SWAMP_COARSE_DIRT_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.SWAMP_ROOTED_DIRT_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        // -----------------------------------------------------
        // WOODED BADLANDS: grass instead of the coarse dirt surface, coarse/rooted dirt patches, swamp grass +
        // leaf colors, pine trees. ALL BADLANDS: terracotta boulders (+ fossils, see structure/desert_fossil.json).
        // -----------------------------------------------------
        HolderSet<Biome> woodedBadlands = HolderSet.direct(biomes.getOrThrow(Biomes.WOODED_BADLANDS));
        context.register(WOODED_BADLANDS_COLORS_KEY,
                new SwampColorsModifier(woodedBadlands,
                        SWAMP_GRASS_COLOR,
                        SWAMP_FOLIAGE_COLOR,
                        DARK_FOREST_WATER_COLOR,       // = vanilla default water
                        DARK_FOREST_WATER_FOG_COLOR));
        context.register(WOODED_BADLANDS_SURFACE_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(woodedBadlands,
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.WOODED_BADLANDS_GRASS_KEY)),
                        GenerationStep.Decoration.RAW_GENERATION));
        context.register(WOODED_BADLANDS_FLOOR_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(woodedBadlands,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.WOODED_BADLANDS_PODZOL_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.WOODED_BADLANDS_COARSE_DIRT_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.WOODED_BADLANDS_ROOTED_DIRT_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));
        context.register(WOODED_BADLANDS_TREES_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(woodedBadlands,
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.WOODED_BADLANDS_PINE_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));
        // short grass + ferns, tall grass / large fern clumps (after the trees)
        context.register(WOODED_BADLANDS_VEGETATION_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(woodedBadlands,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.WOODED_BADLANDS_FERNS_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.WOODED_BADLANDS_TALL_GRASS_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.WOODED_BADLANDS_TALL_PATCH_KEY)),
                        GenerationStep.Decoration.VEGETAL_DECORATION));
        // 2026-11-29: the terracotta boulders in badlands were removed (user)

        // -----------------------------------------------------
        // DESERT: oasis ponds, smooth sandstone + boulders.
        // Fossils are a structure: data/meowskis/worldgen/structure/desert_fossil.json
        // -----------------------------------------------------
        HolderSet<Biome> desert = HolderSet.direct(biomes.getOrThrow(Biomes.DESERT));
        context.register(DESERT_PONDS_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(desert,
                        HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.OASIS_POND_KEY)),
                        GenerationStep.Decoration.LAKES));
        context.register(DESERT_FLOOR_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(desert,
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.DESERT_SMOOTH_SANDSTONE_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.DESERT_BOULDER_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.DESERT_LARGE_BOULDER_KEY)),
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        addTrees(context, CHERRY_TREES_KEY, biomes, List.of(Biomes.CHERRY_GROVE),
                placedFeatures.getOrThrow(ModPlacedFeatures.CHERRY_KEY));

        // -----------------------------------------------------
        // CHERRY GROVE: birch-shaped cherries (ModTreePresets.CHERRY) + azaleas, petals only in patches,
        // short grass + small ferns, fallen cherry logs, coarse/rooted dirt floor like the forest.
        // Boulders come from boulderBiomes().
        // -----------------------------------------------------
        context.register(REMOVE_CHERRY_PETALS_KEY,
                BiomeModifiers.RemoveFeaturesBiomeModifier.allSteps(
                        HolderSet.direct(biomes.getOrThrow(Biomes.CHERRY_GROVE)),
                        HolderSet.direct(placedFeatures.getOrThrow(VegetationPlacements.FLOWER_CHERRY)))); // vanilla petal carpet

        context.register(CHERRY_GROVE_VEGETATION_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.CHERRY_GROVE)),
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.CHERRY_GROVE_AZALEA_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.FALLEN_CHERRY_LOG_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.CHERRY_PETAL_PATCH_KEY),
                                placedFeatures.getOrThrow(ModPlacedFeatures.CHERRY_GROVE_GRASS_KEY)),  // short grass + small ferns
                        GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(CHERRY_GROVE_FLOOR_KEY,
                new BiomeModifiers.AddFeaturesBiomeModifier(
                        HolderSet.direct(biomes.getOrThrow(Biomes.CHERRY_GROVE)),
                        HolderSet.direct(
                                placedFeatures.getOrThrow(ModPlacedFeatures.CHERRY_GROVE_FLOOR_MIX_KEY), // coarse + rooted dirt
                                placedFeatures.getOrThrow(ModPlacedFeatures.CHERRY_GROVE_MOSS_KEY)),     // vanilla moss patches
                        GenerationStep.Decoration.LOCAL_MODIFICATIONS));

        addTrees(context, MANGROVE_TREES_KEY, biomes, List.of(Biomes.MANGROVE_SWAMP),
                placedFeatures.getOrThrow(ModPlacedFeatures.MANGROVE_KEY),
                placedFeatures.getOrThrow(ModPlacedFeatures.MANGROVE_ROOTLESS_KEY));

        // old growth PINE taiga becomes a pine forest
        addTrees(context, PINE_TREES_KEY, biomes, List.of(Biomes.OLD_GROWTH_PINE_TAIGA),
                placedFeatures.getOrThrow(ModPlacedFeatures.PINE_KEY),
                placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_PINE_KEY));

        // old growth SPRUCE taiga stays spruce (our spruce + giant spruce)
        addTrees(context, OLD_GROWTH_SPRUCE_TREES_KEY, biomes, List.of(Biomes.OLD_GROWTH_SPRUCE_TAIGA),
                placedFeatures.getOrThrow(ModPlacedFeatures.OLD_GROWTH_SPRUCE_KEY),
                placedFeatures.getOrThrow(ModPlacedFeatures.GIANT_SPRUCE_KEY));

        // pine forest (our biome): a taiga with pines - pines + fallen pine logs (its other ground cover is in the
        // taiga lists above)
        // taiga: a few pines among the spruces
        addTrees(context, TAIGA_PINES_KEY, biomes, List.of(Biomes.TAIGA),
                placedFeatures.getOrThrow(ModPlacedFeatures.TAIGA_PINE_KEY));
        // pine forest: a bit warmer and greener than the taiga (grass + leaves), the pines' own leaves are greener too
        context.register(PINE_FOREST_COLORS_KEY,
                new SwampColorsModifier(HolderSet.direct(biomes.getOrThrow(ModBiomes.PINE_FOREST)),
                        PINE_FOREST_GRASS_COLOR,
                        PINE_FOREST_FOLIAGE_COLOR,
                        DARK_FOREST_WATER_COLOR,       // = vanilla default water
                        DARK_FOREST_WATER_FOG_COLOR));
        addTrees(context, PINE_FOREST_TREES_KEY, biomes, List.of(ModBiomes.PINE_FOREST),
                placedFeatures.getOrThrow(ModPlacedFeatures.PINE_FOREST_TREES_KEY),
                placedFeatures.getOrThrow(ModPlacedFeatures.PINE_FOREST_SPRUCE_KEY),
                placedFeatures.getOrThrow(ModPlacedFeatures.FALLEN_PINE_LOG_KEY));



    }

    /**
     * "Every biome NOT in this set". During datagen there is no biome registry lookup (biomes are vanilla, not
     * generated), but NotHolderSet only uses the lookup lazily when it's resolved and never writes it to JSON —
     * the game supplies the real lookup when it loads the biome modifier. So null is safe here.
     */
    private static HolderSet<Biome> not(HolderSet<Biome> set) {
        return new NotHolderSet<>(null, set);
    }

    /** Adds tree placed features to a list of biomes in the vegetation step. */
    @SafeVarargs
    private static void addTrees(BootstrapContext<BiomeModifier> context, ResourceKey<BiomeModifier> key,
                                 HolderGetter<Biome> biomes, List<ResourceKey<Biome>> biomeKeys,
                                 Holder<net.minecraft.world.level.levelgen.placement.PlacedFeature>... trees) {
        context.register(key, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomeKeys.stream().map(biomes::getOrThrow).toList()),
                HolderSet.direct(trees),
                GenerationStep.Decoration.VEGETAL_DECORATION));
    }

    private static HolderSet<Biome> boulderBiomes(HolderGetter<Biome> biomes) {
        return new OrHolderSet<>(
                biomes.getOrThrow(Tags.Biomes.IS_PLAINS),
                biomes.getOrThrow(BiomeTags.IS_FOREST),
                biomes.getOrThrow(BiomeTags.IS_TAIGA),
                HolderSet.direct(biomes.getOrThrow(Biomes.CHERRY_GROVE), // cherry grove isn't in any of those tags
                        biomes.getOrThrow(Biomes.WINDSWEPT_HILLS), biomes.getOrThrow(Biomes.WINDSWEPT_FOREST)));
    }

    /** Biomes where willows can grow along rivers/lakes: anything river-tagged (incl. Streams' stream biome), plains, deciduous forests. NOT swamps. */
    private static HolderSet<Biome> willowWaterBiomes(HolderGetter<Biome> biomes) {
        return new OrHolderSet<>(
                biomes.getOrThrow(Tags.Biomes.IS_RIVER),
                biomes.getOrThrow(Tags.Biomes.IS_PLAINS),
                HolderSet.direct(
                        biomes.getOrThrow(Biomes.FOREST),
                        biomes.getOrThrow(Biomes.FLOWER_FOREST),
                        biomes.getOrThrow(Biomes.BIRCH_FOREST),
                        biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)));
    }

    private static HolderSet<Biome> cattailBiomes(HolderGetter<Biome> biomes) {
        // No river biomes and no snowy/frozen biomes. (Streams rivers running THROUGH e.g. a forest still get them,
        // because there the biome is the forest, not a river.)
        return HolderSet.direct(List.of(
                biomes.getOrThrow(Biomes.PLAINS),
                biomes.getOrThrow(Biomes.SUNFLOWER_PLAINS),
                biomes.getOrThrow(Biomes.DESERT),
                biomes.getOrThrow(Biomes.SWAMP),
                biomes.getOrThrow(Biomes.MANGROVE_SWAMP),
                biomes.getOrThrow(Biomes.FOREST),
                biomes.getOrThrow(Biomes.FLOWER_FOREST),
                biomes.getOrThrow(Biomes.BIRCH_FOREST),
                biomes.getOrThrow(Biomes.DARK_FOREST),
                biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST),
                biomes.getOrThrow(Biomes.OLD_GROWTH_PINE_TAIGA),
                biomes.getOrThrow(Biomes.OLD_GROWTH_SPRUCE_TAIGA),
                biomes.getOrThrow(Biomes.TAIGA),
                biomes.getOrThrow(ModBiomes.LAKE),
                biomes.getOrThrow(ModBiomes.PINE_FOREST),
                biomes.getOrThrow(Biomes.SAVANNA),
                biomes.getOrThrow(Biomes.SAVANNA_PLATEAU),
                biomes.getOrThrow(Biomes.JUNGLE),
                biomes.getOrThrow(Biomes.SPARSE_JUNGLE),
                biomes.getOrThrow(Biomes.BAMBOO_JUNGLE),
                biomes.getOrThrow(Biomes.BADLANDS),
                biomes.getOrThrow(Biomes.ERODED_BADLANDS),
                biomes.getOrThrow(Biomes.CHERRY_GROVE),
                biomes.getOrThrow(Biomes.STONY_SHORE),
                biomes.getOrThrow(Biomes.MUSHROOM_FIELDS)
        ));
    }


    // =========================================================
    // CUSTOM SWAMP COLOR MODIFIER
    // =========================================================

    public record SwampColorsModifier(
            HolderSet<Biome> biomes,
            int grassColor,
            int foliageColor,
            int waterColor,
            int waterFogColor
    ) implements BiomeModifier {

        @Override
        public void modify(
                Holder<Biome> biome,
                Phase phase,
                ModifiableBiomeInfo.BiomeInfo.Builder builder
        ) {

            if (phase == Phase.MODIFY && biomes.contains(biome)) {

                var effects = builder.getSpecialEffects();

                effects.grassColorOverride(grassColor);

                effects.grassColorModifier(
                        BiomeSpecialEffects.GrassColorModifier.NONE
                );

                effects.foliageColorOverride(foliageColor);
                effects.waterColor(waterColor);
                effects.waterFogColor(waterFogColor);
            }
        }

        @Override
        public MapCodec<? extends BiomeModifier> codec() {
            return SWAMP_COLORS_CODEC.get();
        }
    }


    // =========================================================
    // RESOURCE KEY HELPER
    // =========================================================

    private static ResourceKey<BiomeModifier> registerKey(
            String name) {

        return ResourceKey.create(

                NeoForgeRegistries.Keys.BIOME_MODIFIERS,

                ResourceLocation.fromNamespaceAndPath(
                        meowski.MOD_ID, name));
    }
}
