package com.kanjpz.meowski.worldgen.tree;

import com.kanjpz.meowski.meowski;
import com.kanjpz.meowski.worldgen.ModConfiguredFeatures;
import com.kanjpz.meowski.worldgen.ModTreePresets;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Optional;

/**
 * What every sapling grows into: a single tree (1 sapling) and a mega tree (4 saplings in a 2x2); null = no 2x2 tree. Only spruce, jungle, dark oak, acacia and pine have one (like vanilla + pine).
 * <p>
 * Vanilla saplings are switched over to these in {@link #useOurGrowersForVanillaSaplings()} — so no
 * sapling in the game grows a vanilla tree anymore. The trees themselves are in {@code ModTreePresets}
 * (and oak/birch/spruce/willow/swamp oak singles in {@code ModConfiguredFeatures}).
 */
public class ModTreeGrowers {

    // ---------------- our woods ----------------
    public static final TreeGrower WILLOW = grower("willow", null, ModConfiguredFeatures.WILLOW_KEY, null);
    public static final TreeGrower SWAMP_OAK = grower("swamp_oak", null, ModConfiguredFeatures.SWAMP_OAK_KEY, null);
    public static final TreeGrower AUTUMN_OAK = grower("autumn_oak", null, ModConfiguredFeatures.AUTUMN_OAK_KEY, null);
    public static final TreeGrower PINE = grower("pine", ModTreePresets.MEGA_PINE, ModTreePresets.PINE, null);

    // ---------------- vanilla woods ----------------
    // the last value = the tree used when the sapling is near flowers (bee nest version), like vanilla
    public static final TreeGrower OAK = grower("oak", null, ModConfiguredFeatures.OAK_KEY, ModConfiguredFeatures.OAK_BEES_KEY);
    public static final TreeGrower BIRCH = grower("birch", null, ModConfiguredFeatures.BIRCH_KEY, ModConfiguredFeatures.BIRCH_BEES_KEY);
    public static final TreeGrower SPRUCE = grower("spruce", ModTreePresets.GIANT_SPRUCE, ModConfiguredFeatures.TAIGA_KEY, null);
    public static final TreeGrower JUNGLE = grower("jungle", ModTreePresets.MEGA_JUNGLE, ModTreePresets.JUNGLE, null);
    public static final TreeGrower ACACIA = grower("acacia", ModTreePresets.MEGA_ACACIA, ModTreePresets.ACACIA, null); // 4 saplings = 2x2 acacia
    public static final TreeGrower DARK_OAK = grower("dark_oak", ModTreePresets.MEGA_DARK_OAK, ModTreePresets.MEGA_DARK_OAK, null); // always the giant one
    public static final TreeGrower CHERRY = grower("cherry", null, ModTreePresets.CHERRY, null);
    // propagules grow the ROOTLESS mangrove, so player bases don't get overgrown by roots
    public static final TreeGrower MANGROVE = grower("mangrove", null, ModTreePresets.MANGROVE_ROOTLESS, null);

    /**
     * Swaps the grower inside every vanilla sapling (the field is made writable by
     * META-INF/accesstransformer.cfg). Called once from common setup.
     */
    public static void useOurGrowersForVanillaSaplings() {
        set(Blocks.OAK_SAPLING, OAK);
        set(Blocks.BIRCH_SAPLING, BIRCH);
        set(Blocks.SPRUCE_SAPLING, SPRUCE);
        set(Blocks.JUNGLE_SAPLING, JUNGLE);
        set(Blocks.ACACIA_SAPLING, ACACIA);
        set(Blocks.DARK_OAK_SAPLING, DARK_OAK);
        set(Blocks.CHERRY_SAPLING, CHERRY);
        set(Blocks.MANGROVE_PROPAGULE, MANGROVE); // propagules are saplings too
    }

    private static void set(Block sapling, TreeGrower grower) {
        ((SaplingBlock) sapling).treeGrower = grower;
    }

    private static TreeGrower grower(String name, ResourceKey<ConfiguredFeature<?, ?>> mega,
                                     ResourceKey<ConfiguredFeature<?, ?>> single,
                                     ResourceKey<ConfiguredFeature<?, ?>> nearFlowers) {
        return new TreeGrower(meowski.MOD_ID + ":" + name,
                Optional.ofNullable(mega), Optional.of(single), Optional.ofNullable(nearFlowers));
    }
}
