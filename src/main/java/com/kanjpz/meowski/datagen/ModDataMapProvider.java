package com.kanjpz.meowski.datagen;

import com.kanjpz.meowski.block.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.concurrent.CompletableFuture;

public class ModDataMapProvider extends DataMapProvider {
    protected ModDataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        // Composter: vanilla lists every sapling/leaf one by one (no tag), so ours must be added here.
        // Same chances as vanilla: saplings + leaves 30%, lily pad 65%.
        var compost = builder(NeoForgeDataMaps.COMPOSTABLES);
        for (ItemLike item : new ItemLike[]{
                ModBlocks.WILLOW_SAPLING.get(), ModBlocks.SWAMP_OAK_SAPLING.get(),
                ModBlocks.PINE_SAPLING.get(), ModBlocks.AUTUMN_OAK_SAPLING.get(),
                ModBlocks.WILLOW_LEAVES.get(), ModBlocks.SWAMP_OAK_LEAVES.get(),
                ModBlocks.PINE_LEAVES.get(), ModBlocks.AUTUMN_OAK_LEAVES.get()}) {
            compost.add(item.asItem().builtInRegistryHolder(), new Compostable(0.3f), false);
        }
        compost.add(ModBlocks.LILY_PADS.get().asItem().builtInRegistryHolder(), new Compostable(0.65f), false);
    }
}
