package com.kanjpz.meowski.worldgen;

import com.kanjpz.meowski.meowski;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.common.world.BiomeModifiers;

import java.util.ArrayList;
import java.util.List;

/**
 * Ore balancing table (2026-11-30). The user dropped our own vein system ("i know the problem with vanilla cuz i play
 * it alot, we will rebalance theirs"), so the ores are vanilla's own ore features again, but as OUR copies, one row
 * per vanilla placement, so every vein can be tuned here. The vanilla placements themselves are removed by
 * {@code remove_vanilla_ores} (ModBiomeModifiers).
 * <p>
 * <b>Starting point = vanilla 1.21 exactly</b>, except:
 * <ul>
 *   <li>The world goes down to -128 (Tectonic min_y), not -64. Rows vanilla ties to the world BOTTOM (diamonds, lower
 *       redstone, small iron, buried lapis, lowest gold) keep that tie, so they move down with it: diamonds peak near
 *       -128 like they peak near -64 in vanilla, and the new deep layer is where the best ores are. Rows with fixed
 *       heights (coal, upper iron, copper, normal gold, emerald...) stay exactly where vanilla has them.</li>
 *   <li>{@link #VEIN_SIZE_MULT}: every vein a bit bigger than vanilla ("a bit more ores in a vein").</li>
 * </ul>
 * After changing anything here: run {@code ./gradlew runData}, then test in a NEW world (or unexplored chunks).
 * <p>
 * Columns: {@code size} = blocks per vein (vanilla OreConfiguration size, max 64), {@code air} = chance an ore block
 * touching air is dropped (0 = always visible in caves, 1 = fully buried), {@code count} = tries per chunk, or
 * {@code rarity} = one try every N chunks (use one of the two, the other 0), {@code minY / maxY} with {@code triangle}
 * (most veins in the middle of the range) or uniform (evenly spread), {@code where} = which biomes.
 * Giant veins (copper, iron + our lapis, gold, coal, emerald, redstone) are separate: worldgen/GiantVeins.
 */
public final class ModOres {
    private ModOres() {
    }

    /** Every vein's size is multiplied by this (1.0 = vanilla). */
    public static final float VEIN_SIZE_MULT = 1.0f; // 2026-11-30: was 1.25, user removed the bonus

    /** Where a row generates. */
    public enum Where { ALL, BADLANDS, MOUNTAINS, DRIPSTONE }

    public record Row(String name, Block stone, Block deepslate, int size, float air,
                      int count, int rarity, int minY, int maxY, boolean triangle, Where where) {
    }

    // ---------------------------------------------------------------------------------------------------------------
    // THE TABLE (vanilla values; heights already converted to the -128 world, see the class comment)
    // ---------------------------------------------------------------------------------------------------------------
    public static final Row[] ROWS = {
            //      name                stone ore               deepslate ore                     size  air   count rarity minY  maxY  triangle where
            new Row("coal_upper",       Blocks.COAL_ORE,        Blocks.DEEPSLATE_COAL_ORE,        17, 0.0f,  18,  0,   136,  448, false, Where.ALL), // 2026-11-29: count 30 -> 18 (user: coal a bit too common)
            new Row("coal_lower",       Blocks.COAL_ORE,        Blocks.DEEPSLATE_COAL_ORE,        17, 0.5f,  12,  0,     0,  192, true,  Where.ALL), // 2026-11-29: count 20 -> 12
            new Row("iron_upper",       Blocks.IRON_ORE,        Blocks.DEEPSLATE_IRON_ORE,         20, 0.0f,   8,  0,    80,  384, true,  Where.ALL), // 2026-11-29: size 27 -> 20, count 22 -> 8 (user: iron far too common above Y80; vanilla 9 x 90 only works with vanilla's rare mountains)
            new Row("iron_middle",      Blocks.IRON_ORE,        Blocks.DEEPSLATE_IRON_ORE,         27, 0.0f,   3,  0,   -24,   56, true,  Where.ALL), // 3x size, ~1/4 the count (vanilla 9, 10)
            new Row("iron_small",       Blocks.IRON_ORE,        Blocks.DEEPSLATE_IRON_ORE,         12, 0.0f,   3,  0,  -128,   72, false, Where.ALL), // vanilla: bottom..72; 3x size, ~1/4 the count (vanilla 4, 10)
            new Row("copper",           Blocks.COPPER_ORE,      Blocks.DEEPSLATE_COPPER_ORE,      10, 0.0f,  10,  0,   -16,  112, true,  Where.ALL), // 2026-11-29: count 16 -> 10 (user: copper a bit too common)
            new Row("copper_large",     Blocks.COPPER_ORE,      Blocks.DEEPSLATE_COPPER_ORE,      20, 0.0f,  10,  0,   -16,  112, true,  Where.DRIPSTONE), // 2026-11-29: count 16 -> 10
            new Row("gold",             Blocks.GOLD_ORE,        Blocks.DEEPSLATE_GOLD_ORE,         9, 0.5f,   4,  0,   -64,   32, true,  Where.ALL),
            new Row("gold_lower",       Blocks.GOLD_ORE,        Blocks.DEEPSLATE_GOLD_ORE,         9, 0.5f,   0,  2,  -128, -112, false, Where.ALL), // vanilla: -64..-48, 0-1 per chunk
            new Row("gold_extra",       Blocks.GOLD_ORE,        Blocks.DEEPSLATE_GOLD_ORE,         9, 0.0f,  50,  0,    32,  256, false, Where.BADLANDS),
            new Row("redstone",         Blocks.REDSTONE_ORE,    Blocks.DEEPSLATE_REDSTONE_ORE,     8, 0.0f,   4,  0,  -128,   15, false, Where.ALL), // vanilla: bottom..15
            new Row("redstone_lower",   Blocks.REDSTONE_ORE,    Blocks.DEEPSLATE_REDSTONE_ORE,     8, 0.0f,   8,  0,  -160,  -96, true,  Where.ALL), // vanilla: bottom-32..bottom+32
            new Row("lapis",            Blocks.LAPIS_ORE,       Blocks.DEEPSLATE_LAPIS_ORE,        7, 0.0f,   2,  0,   -32,   32, true,  Where.ALL),
            new Row("lapis_buried",     Blocks.LAPIS_ORE,       Blocks.DEEPSLATE_LAPIS_ORE,        7, 1.0f,   4,  0,  -128,   64, false, Where.ALL), // vanilla: bottom..64
            new Row("diamond",          Blocks.DIAMOND_ORE,     Blocks.DEEPSLATE_DIAMOND_ORE,       4, 0.5f,   3,  0,  -208,  -48, true,  Where.ALL), // vanilla: bottom-80..bottom+80; count 7 -> 3 (diamonds halved 2026-11-30)
            new Row("diamond_medium",   Blocks.DIAMOND_ORE,     Blocks.DEEPSLATE_DIAMOND_ORE,       8, 0.5f,   1,  0,  -128,  -68, false, Where.ALL), // vanilla: -64..-4; count 2 -> 1
            new Row("diamond_large",    Blocks.DIAMOND_ORE,     Blocks.DEEPSLATE_DIAMOND_ORE,     12, 0.7f,   0, 18,  -208,  -48, true,  Where.ALL), // vanilla: bottom-80..bottom+80; 1 in 9 -> 1 in 18 chunks
            new Row("diamond_buried",   Blocks.DIAMOND_ORE,     Blocks.DEEPSLATE_DIAMOND_ORE,       8, 1.0f,   2,  0,  -208,  -48, true,  Where.ALL), // vanilla: bottom-80..bottom+80; count 4 -> 2
            new Row("emerald",          Blocks.EMERALD_ORE,     Blocks.DEEPSLATE_EMERALD_ORE,      3, 0.0f, 100,  0,   -16,  480, true,  Where.MOUNTAINS),
    };

    // ---- keys ------------------------------------------------------------------------------------------------------
    private static ResourceKey<ConfiguredFeature<?, ?>> configuredKey(Row row) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID, "ore_" + row.name));
    }

    private static ResourceKey<PlacedFeature> placedKey(Row row) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID, "ore_" + row.name));
    }

    private static ResourceKey<BiomeModifier> modifierKey(Where where) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS,
                ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID, "ores_" + where.name().toLowerCase()));
    }

    // ---- datagen ---------------------------------------------------------------------------------------------------
    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        RuleTest stone = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        RuleTest deepslate = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);
        for (Row row : ROWS) {
            int size = Math.min(64, Math.round(row.size * VEIN_SIZE_MULT));
            OreConfiguration config = new OreConfiguration(List.of(
                    OreConfiguration.target(stone, row.stone.defaultBlockState()),
                    OreConfiguration.target(deepslate, row.deepslate.defaultBlockState())), size, row.air);
            context.register(configuredKey(row), new ConfiguredFeature<>(Feature.ORE, config));
        }
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        for (Row row : ROWS) {
            List<PlacementModifier> mods = new ArrayList<>();
            mods.add(row.rarity > 0 ? RarityFilter.onAverageOnceEvery(row.rarity) : CountPlacement.of(row.count));
            mods.add(InSquarePlacement.spread());
            VerticalAnchor lo = VerticalAnchor.absolute(row.minY), hi = VerticalAnchor.absolute(row.maxY);
            mods.add(row.triangle ? HeightRangePlacement.triangle(lo, hi) : HeightRangePlacement.uniform(lo, hi));
            mods.add(BiomeFilter.biome());
            context.register(placedKey(row), new PlacedFeature(configured.getOrThrow(configuredKey(row)), mods));
        }
    }

    public static void bootstrapModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        for (Where where : Where.values()) {
            List<net.minecraft.core.Holder<PlacedFeature>> features = new ArrayList<>();
            for (Row row : ROWS) if (row.where == where) features.add(placed.getOrThrow(placedKey(row)));
            if (features.isEmpty()) continue;
            HolderSet<Biome> in = switch (where) {
                case ALL -> biomes.getOrThrow(BiomeTags.IS_OVERWORLD);
                case BADLANDS -> biomes.getOrThrow(BiomeTags.IS_BADLANDS);
                // vanilla puts emeralds in the mountain and windswept hill biomes
                case MOUNTAINS -> HolderSet.direct(
                        biomes.getOrThrow(Biomes.WINDSWEPT_HILLS), biomes.getOrThrow(Biomes.WINDSWEPT_GRAVELLY_HILLS),
                        biomes.getOrThrow(Biomes.WINDSWEPT_FOREST), biomes.getOrThrow(Biomes.MEADOW),
                        biomes.getOrThrow(Biomes.CHERRY_GROVE), biomes.getOrThrow(Biomes.GROVE),
                        biomes.getOrThrow(Biomes.SNOWY_SLOPES), biomes.getOrThrow(Biomes.JAGGED_PEAKS),
                        biomes.getOrThrow(Biomes.FROZEN_PEAKS), biomes.getOrThrow(Biomes.STONY_PEAKS));
                case DRIPSTONE -> HolderSet.direct(biomes.getOrThrow(Biomes.DRIPSTONE_CAVES));
            };
            context.register(modifierKey(where), new BiomeModifiers.AddFeaturesBiomeModifier(
                    in, HolderSet.direct(features), GenerationStep.Decoration.UNDERGROUND_ORES));
        }
    }
}
