package com.kanjpz.meowski.worldgen;

import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.meowski;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformFloat;
import net.minecraft.util.valueproviders.UniformInt;
import com.kanjpz.meowski.worldgen.tree.BranchedSpruceFoliagePlacer;
import com.kanjpz.meowski.worldgen.tree.ChanceDecorator;
import com.kanjpz.meowski.worldgen.tree.EnglishOakTrunkPlacer;
import com.kanjpz.meowski.worldgen.tree.TwoSectionTrunkPlacer;
import net.minecraft.util.valueproviders.WeightedListInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.FeatureSize;
import net.minecraft.world.level.levelgen.feature.featuresize.ThreeLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.*;
import net.minecraft.world.level.levelgen.feature.rootplacers.AboveRootPlacement;
import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacement;
import net.minecraft.world.level.levelgen.feature.rootplacers.MangroveRootPlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.AlterGroundDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.CocoaDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.LeaveVineDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TrunkVineDecorator;
import net.minecraft.world.level.levelgen.feature.trunkplacers.*;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * PRESET TREES — one block per tree, ready for you to tune.
 * <p>
 * Every wood has two trees:
 * <ul>
 *   <li><b>single</b> — grows from 1 sapling (and is what worldgen mostly places)</li>
 *   <li><b>MEGA_…</b> — grows from 4 saplings in a 2x2 square. Use a 2x2 trunk placer
 *       (GiantTrunkPlacer, DarkOakTrunkPlacer, MegaJungleTrunkPlacer) or it grows from one corner only.</li>
 * </ul>
 * Saplings are tied to these in {@code ModTreeGrowers} (vanilla saplings too — none grow vanilla trees anymore).
 * Where each tree generates is in {@code ModPlacedFeatures} + {@code ModBiomeModifiers}.
 * <p>
 * Oak, birch, spruce (TAIGA_KEY), willow and swamp oak single trees still live in {@code ModConfiguredFeatures}.
 * After editing anything here: {@code ./gradlew runData}.
 * <p>
 * Cheat sheet — trunk placers (baseHeight, randA, randB = height is base + 0..randA + 0..randB):
 * Straight (plain pole), Fancy (big oak branches), Forking (acacia bend), Bending (azalea curve),
 * Giant (2x2 pole), DarkOak (2x2 with branches), MegaJungle (2x2 + side branches), Cherry (forked arcs),
 * UpwardsBranching (mangrove).
 * Foliage placers: Blob (round), Fancy (big oak clumps), Spruce / Pine / MegaPine (cones),
 * Acacia (flat), DarkOak (wide flat), Cherry (droopy), Jungle / MegaJungle, RandomSpread (mangrove).
 */
public class ModTreePresets {

    /** Share of mangroves that get vines hanging from the leaves. */
    private static final float MANGROVE_VINE_CHANCE = 0.3F;

    // ---------------- extra 2x2 trees for the woods that already have a single tree ----------------
    public static final ResourceKey<ConfiguredFeature<?, ?>> GIANT_SPRUCE = key("giant_spruce");

    // ---------------- new woods ----------------
    public static final ResourceKey<ConfiguredFeature<?, ?>> JUNGLE = key("jungle");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_JUNGLE = key("mega_jungle");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ACACIA = key("acacia");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_ACACIA = key("mega_acacia");
    public static final ResourceKey<ConfiguredFeature<?, ?>> DARK_OAK = key("dark_oak");          // English oak
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_DARK_OAK = key("mega_dark_oak");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHERRY = key("cherry");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE = key("mangrove");
    /** Same mangrove without the root system (less lag; propagules grow this one so bases don't get overgrown). */
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_ROOTLESS = key("mangrove_rootless");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PINE = key("pine");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MEGA_PINE = key("mega_pine");

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);

        // ===================== SPRUCE (2x2) — giant spruce =====================
        // 2026-11-28b: NO branches any more: a bare log 7-8, then the cone (13-17) on top. ~20-25 tall (was ~28-33).
        // Cone radius 0 + spread (1 block thinner than before). Leaves sit 1 block higher (offset 1).
        // Turns the ground around it to podzol.
        register(context, GIANT_SPRUCE, tree(Blocks.SPRUCE_LOG,
                spruceTrunk(7, ConstantInt.of(0), 2, ConstantInt.of(1), UniformInt.of(13, 17), 4),
                Blocks.SPRUCE_LEAVES,
                new BranchedSpruceFoliagePlacer(ConstantInt.of(0), ConstantInt.of(1), 1),
                new TwoLayersFeatureSize(1, 1, 2))
                .decorators(List.of(new AlterGroundDecorator(BlockStateProvider.simple(Blocks.PODZOL)))));

        // ===================== JUNGLE =====================
        // 1x1: same shape as our oak tree (fancy trunk + the oak's leaf clumps), in jungle wood/leaves
        register(context, JUNGLE, tree(Blocks.JUNGLE_LOG,
                new FancyTrunkPlacer(12, 5, 3),
                Blocks.JUNGLE_LEAVES,
                oakLeaves(),
                new TwoLayersFeatureSize(0, 0, 0))
                .decorators(List.of(new CocoaDecorator(0.2F), TrunkVineDecorator.INSTANCE, // vines on the trunk only
                        new com.kanjpz.meowski.worldgen.tree.SporeBlossomDecorator(0.08F)))); // ~1 in 12 trees: spore blossom under a branch

        // 2x2 jungle giant: tall bare trunk (A), then a part (B) with single 1-2 block branches, each 5-6 blocks
        // above the last one and on a different side, each with a full oak leaf clump (a bit overgrown).
        // Top: a bigger oak clump with 4 branches fanning out under it, each with its own clump (dark oak style).
        register(context, MEGA_JUNGLE, tree(Blocks.JUNGLE_LOG,
                new TwoSectionTrunkPlacer(10, 4, 4,
                        UniformInt.of(12, 16),       // branched part: room for ~3 branches
                        ConstantInt.of(2),
                        1.0F,                        // (ignored when branch_gap > 0)
                        UniformInt.of(1, 2),         // branch length
                        UniformFloat.of(0.0F, 0.4F), // mostly sideways
                        0.0F,
                        0.0F,                        // no forks
                        5,                           // branch_gap: blocks between branches (+0..1)
                        4,                           // crown_branches: branches fanning out at the top
                        UniformInt.of(3, 4),         // crown_branch_length
                        1),                          // crown_size: top clump 1 block wider
                Blocks.JUNGLE_LEAVES,
                oakLeaves(),
                new TwoLayersFeatureSize(1, 0, 1))
                .decorators(List.of(TrunkVineDecorator.INSTANCE, // vines on the trunk only
                        new com.kanjpz.meowski.worldgen.tree.SporeBlossomDecorator(0.08F)))); // ~1 in 12 trees: spore blossom under a branch

        // ===================== ACACIA =====================
        register(context, ACACIA, tree(Blocks.ACACIA_LOG,
                new ForkingTrunkPlacer(5, 2, 2),
                Blocks.ACACIA_LEAVES,
                new AcaciaFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0)),
                new TwoLayersFeatureSize(1, 0, 2)));

        // 2x2 savanna giant: built like the veteran dark oak (thick 2x2 trunk + crooked limbs), but acacia-shaped:
        // a shorter trunk, a few limbs that climb out steeply from the top part, and a flat acacia leaf pad on
        // every limb end, so the crown is a wide flat umbrella.
        register(context, MEGA_ACACIA, tree(Blocks.ACACIA_LOG,
                new EnglishOakTrunkPlacer(5, 2, 1,
                        ConstantInt.of(2),
                        UniformInt.of(3, 5), UniformInt.of(1, 2), // short stubby limbs (were 3-5)
                        0.55F,                           // limbs only on the upper part of the trunk
                        UniformFloat.of(0.6F, 1.4F),     // climbing out at roughly 30-55°
                        0.5F),
                Blocks.ACACIA_LEAVES,
                new AcaciaFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0)),
                new TwoLayersFeatureSize(1, 1, 2)));

        // ===================== DARK OAK — English oak =====================
        // English oak: short THICK (always 2x2) trunk, crooked limbs spreading out in every direction, with the same
        // leaf shape as our oak (CherryFoliagePlacer clumps on every limb end).
        // EnglishOakTrunkPlacer(base height, rand a, rand b,      → trunk height = base + 0..a + 0..b
        //                       trunk width,                      → 2 = 2x2 (dark oak is always thick)
        //                       branch count, branch length,      → how many limbs, blocks each limb sticks out
        //                                                           (a limb + its fork never reach past max + 1)
        //                       branch start,                     → 0-1: lowest limb starts at this part of the trunk
        //                       branch rise,                      → climb per block outward: 0 flat, 1 = 45°, 2 steep
        //                       fork chance)                      → 0-1: chance a limb splits in two
        register(context, DARK_OAK, tree(Blocks.DARK_OAK_LOG,
                new EnglishOakTrunkPlacer(5, 2, 1,
                        ConstantInt.of(2),
                        UniformInt.of(5, 7), UniformInt.of(3, 5),
                        0.4F,
                        UniformFloat.of(0.1F, 1.0F),
                        0.8F),
                Blocks.DARK_OAK_LEAVES,
                oakLeaves(),
                new TwoLayersFeatureSize(1, 1, 2)));

        // old veteran English oak: the ONLY dark oak in the world and from saplings. Taller trunk, more limbs
        register(context, MEGA_DARK_OAK, tree(Blocks.DARK_OAK_LOG,
                new EnglishOakTrunkPlacer(7, 3, 2,
                        ConstantInt.of(2),
                        UniformInt.of(7, 9), UniformInt.of(3, 4), // limbs 3-4 (was 4-5)
                        0.35F,
                        UniformFloat.of(0.0F, 0.9F),
                        0.9F),
                Blocks.DARK_OAK_LEAVES,
                oakLeaves(),
                new TwoLayersFeatureSize(1, 1, 2)));

        // ===================== CHERRY =====================
        // same shape as our birch (ModConfiguredFeatures.birchTree): fancy trunk 11-15 tall + round cherry-style canopy
        register(context, CHERRY, tree(Blocks.CHERRY_LOG,
                new FancyTrunkPlacer(11, 3, 1),
                Blocks.CHERRY_LEAVES,
                new CherryFoliagePlacer(ConstantInt.of(4), ConstantInt.of(2), ConstantInt.of(4), 0.45F, 0.65F, 0.1F, 0.25F),
                new TwoLayersFeatureSize(0, 0, 0)));

        // ===================== MANGROVE =====================
        // vanilla mangrove roots (mud → muddy roots, moss carpet on top), but ABOVE the roots it's our oak tree:
        // the oak's fancy trunk with branches + the oak leaf blobs, in mangrove wood/leaves
        register(context, MANGROVE, mangrove(blocks, new FancyTrunkPlacer(12, 5, 3), oakLeaves(), true));
        register(context, MANGROVE_ROOTLESS, mangrove(blocks, new FancyTrunkPlacer(12, 5, 3), oakLeaves(), false));

        // ===================== PINE =====================
        // exactly our spruce (ModConfiguredFeatures.TAIGA_KEY): straight trunk 15-19 with the full spruce cone,
        // just pine wood / leaves.
        register(context, PINE, tree(ModBlocks.PINE_LOG.get(),
                new StraightTrunkPlacer(15, 3, 1),
                ModBlocks.PINE_LEAVES.get(),
                new SpruceFoliagePlacer(ConstantInt.of(3), ConstantInt.of(3), UniformInt.of(4, 7)),
                new TwoLayersFeatureSize(0, 0, 0)));

        // giant pine (2x2) for old growth pine taigas: same as the giant spruce (no branches, ~20-25 tall).
        register(context, MEGA_PINE, tree(ModBlocks.PINE_LOG.get(),
                spruceTrunk(7, ConstantInt.of(0), 2, ConstantInt.of(1), UniformInt.of(13, 17), 4),
                ModBlocks.PINE_LEAVES.get(),
                new BranchedSpruceFoliagePlacer(ConstantInt.of(0), ConstantInt.of(1), 1),
                new TwoLayersFeatureSize(1, 1, 2))
                .decorators(List.of(new AlterGroundDecorator(BlockStateProvider.simple(Blocks.PODZOL)))));
    }

    // ---------------- helpers ----------------


    /**
     * Giant spruce / pine trunk in three sections: A bare (base .. base+1), B with short branches (one every branchGap ..
     * branchGap+1 blocks, turning round the trunk, a bit shorter higher up, each with a small leaf blob), C the branch-free top that
     * {@link BranchedSpruceFoliagePlacer} wraps in the big pointy cone.
     */
    public static TwoSectionTrunkPlacer spruceTrunk(int bare, IntProvider branched, int width, IntProvider branchLength,
                                                    IntProvider top, int branchGap) {
        return new TwoSectionTrunkPlacer(bare, 1, 0,
                branched,
                ConstantInt.of(width),
                1.0F,                           // (ignored: branch_gap > 0)
                branchLength,
                UniformFloat.of(-0.15F, 0.15F), // about flat, some droop a little
                0.3F,                           // a bit shorter towards the top
                0.0F,                           // no forks
                branchGap,                      // branch_gap: one branch every branchGap .. branchGap+1 blocks
                0, ConstantInt.of(3), 0,        // no crown branches
                top);                           // cone_height: the branch-free top
    }
    /** Same leaf shape as our oak (ModConfiguredFeatures.oakTree). */
    private static FoliagePlacer oakLeaves() {
        return new CherryFoliagePlacer(ConstantInt.of(4), ConstantInt.of(2), ConstantInt.of(4), 0.45F, 0.65F, 0.3F, 0.45F);
    }

    private static TreeConfiguration.TreeConfigurationBuilder tree(Block log, TrunkPlacer trunk,
                                                                   Block leaves, FoliagePlacer foliage, FeatureSize size) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(log), trunk, BlockStateProvider.simple(leaves), foliage, size)
                .ignoreVines();
    }

    private static TreeConfiguration.TreeConfigurationBuilder mangrove(HolderGetter<Block> blocks, TrunkPlacer trunk,
                                                                       FoliagePlacer foliage, boolean roots) {
        if (!roots) {
            return new TreeConfiguration.TreeConfigurationBuilder(
                    BlockStateProvider.simple(Blocks.MANGROVE_LOG), trunk,
                    BlockStateProvider.simple(Blocks.MANGROVE_LEAVES), foliage,
                    new TwoLayersFeatureSize(2, 0, 2))
                    .dirt(BlockStateProvider.simple(Blocks.MUD))
                    .decorators(List.of(new ChanceDecorator(MANGROVE_VINE_CHANCE, new LeaveVineDecorator(0.125F))))
                    .ignoreVines();
        }
        return mangroveRooted(blocks, trunk, foliage);
    }

    private static TreeConfiguration.TreeConfigurationBuilder mangroveRooted(HolderGetter<Block> blocks, TrunkPlacer trunk,
                                                                       FoliagePlacer foliage) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.MANGROVE_LOG),
                trunk,
                BlockStateProvider.simple(Blocks.MANGROVE_LEAVES),
                foliage,
                Optional.of(new MangroveRootPlacer(UniformInt.of(1, 3), BlockStateProvider.simple(Blocks.MANGROVE_ROOTS),
                        Optional.of(new AboveRootPlacement(BlockStateProvider.simple(Blocks.MOSS_CARPET), 0.5F)),
                        new MangroveRootPlacement(blocks.getOrThrow(BlockTags.MANGROVE_ROOTS_CAN_GROW_THROUGH),
                                HolderSet.direct(Block::builtInRegistryHolder, Blocks.MUD, Blocks.MUDDY_MANGROVE_ROOTS),
                                BlockStateProvider.simple(Blocks.MUDDY_MANGROVE_ROOTS), 8, 15, 0.2F))),
                new TwoLayersFeatureSize(2, 0, 2))
                .dirt(BlockStateProvider.simple(Blocks.MANGROVE_ROOTS)) // the block under the trunk sits in the roots: roots, not dirt
                .decorators(List.of(new ChanceDecorator(MANGROVE_VINE_CHANCE, new LeaveVineDecorator(0.125F))))
                .ignoreVines();
    }

    private static void register(BootstrapContext<ConfiguredFeature<?, ?>> context,
                                 ResourceKey<ConfiguredFeature<?, ?>> key, TreeConfiguration.TreeConfigurationBuilder builder) {
        context.register(key, new ConfiguredFeature<>(Feature.TREE, builder.build()));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID, name));
    }
}
