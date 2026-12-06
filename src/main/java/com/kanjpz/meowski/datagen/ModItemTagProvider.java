package com.kanjpz.meowski.datagen;

import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.item.ModItems;
import com.kanjpz.meowski.meowski;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {
    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                              CompletableFuture<TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, meowski.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        this.tag(ItemTags.LOGS_THAT_BURN)
                .add(ModBlocks.WILLOW_LOG.get().asItem())
                .add(ModBlocks.WILLOW_WOOD.get().asItem())
                .add(ModBlocks.STRIPPED_WILLOW_WOOD.get().asItem())
                .add(ModBlocks.STRIPPED_WILLOW_LOG.get().asItem());

        this.tag(ItemTags.PLANKS)
                .add(ModBlocks.WILLOW_PLANKS.get().asItem());

        this.tag(ItemTags.FLOWERS)
                .add(ModBlocks.THICK_MOSS.get().asItem())
                .add(ModBlocks.LILY_PADS.get().asItem());

        this.tag(ItemTags.WOODEN_STAIRS)
                .add(ModBlocks.WILLOW_STAIRS.get().asItem());

        this.tag(ItemTags.WOODEN_SLABS)
                .add(ModBlocks.WILLOW_SLAB.get().asItem());

        this.tag(ItemTags.WOODEN_FENCES)
                .add(ModBlocks.WILLOW_FENCE.get().asItem());

        this.tag(ItemTags.FENCE_GATES)
                .add(ModBlocks.WILLOW_FENCE_GATE.get().asItem());

        this.tag(ItemTags.WOODEN_DOORS)
                .add(ModBlocks.WILLOW_DOOR.get().asItem());

        this.tag(ItemTags.WOODEN_TRAPDOORS)
                .add(ModBlocks.WILLOW_TRAPDOOR.get().asItem());

        this.tag(ItemTags.WOODEN_PRESSURE_PLATES)
                .add(ModBlocks.WILLOW_PRESSURE_PLATE.get().asItem());

        this.tag(ItemTags.WOODEN_BUTTONS)
                .add(ModBlocks.WILLOW_BUTTON.get().asItem());

        this.tag(ItemTags.SAPLINGS)
                .add(ModBlocks.WILLOW_SAPLING.get().asItem());

        // ---------------- signs & boats (willow + swamp oak) ----------------
        this.tag(ItemTags.SIGNS).add(ModItems.WILLOW_SIGN.get(), ModItems.SWAMP_OAK_SIGN.get(), ModItems.PINE_SIGN.get());
        this.tag(ItemTags.HANGING_SIGNS).add(ModItems.WILLOW_HANGING_SIGN.get(), ModItems.SWAMP_OAK_HANGING_SIGN.get(), ModItems.PINE_HANGING_SIGN.get());
        this.tag(ItemTags.BOATS).add(ModItems.WILLOW_BOAT.get(), ModItems.SWAMP_OAK_BOAT.get(), ModItems.PINE_BOAT.get());
        this.tag(ItemTags.CHEST_BOATS).add(ModItems.WILLOW_CHEST_BOAT.get(), ModItems.SWAMP_OAK_CHEST_BOAT.get(), ModItems.PINE_CHEST_BOAT.get());

        // ---------------- swamp oak ----------------
        this.tag(ItemTags.LOGS_THAT_BURN).add(
                ModBlocks.SWAMP_OAK_LOG.get().asItem(), ModBlocks.SWAMP_OAK_WOOD.get().asItem(),
                ModBlocks.STRIPPED_SWAMP_OAK_LOG.get().asItem(), ModBlocks.STRIPPED_SWAMP_OAK_WOOD.get().asItem());
        this.tag(ItemTags.PLANKS).add(ModBlocks.SWAMP_OAK_PLANKS.get().asItem());
        this.tag(ItemTags.WOODEN_STAIRS).add(ModBlocks.SWAMP_OAK_STAIRS.get().asItem());
        this.tag(ItemTags.WOODEN_SLABS).add(ModBlocks.SWAMP_OAK_SLAB.get().asItem());
        this.tag(ItemTags.WOODEN_FENCES).add(ModBlocks.SWAMP_OAK_FENCE.get().asItem());
        this.tag(ItemTags.FENCE_GATES).add(ModBlocks.SWAMP_OAK_FENCE_GATE.get().asItem());
        this.tag(ItemTags.WOODEN_DOORS).add(ModBlocks.SWAMP_OAK_DOOR.get().asItem());
        this.tag(ItemTags.WOODEN_TRAPDOORS).add(ModBlocks.SWAMP_OAK_TRAPDOOR.get().asItem());
        this.tag(ItemTags.WOODEN_PRESSURE_PLATES).add(ModBlocks.SWAMP_OAK_PRESSURE_PLATE.get().asItem());
        this.tag(ItemTags.WOODEN_BUTTONS).add(ModBlocks.SWAMP_OAK_BUTTON.get().asItem());
        this.tag(ItemTags.SAPLINGS).add(ModBlocks.SWAMP_OAK_SAPLING.get().asItem());
        this.tag(ItemTags.LEAVES).add(ModBlocks.SWAMP_OAK_LEAVES.get().asItem());
        // ---------------- pine ----------------
        this.tag(ItemTags.LOGS_THAT_BURN).add(
                ModBlocks.PINE_LOG.get().asItem(), ModBlocks.PINE_WOOD.get().asItem(),
                ModBlocks.STRIPPED_PINE_LOG.get().asItem(), ModBlocks.STRIPPED_PINE_WOOD.get().asItem());
        this.tag(ItemTags.PLANKS).add(ModBlocks.PINE_PLANKS.get().asItem());
        this.tag(ItemTags.WOODEN_STAIRS).add(ModBlocks.PINE_STAIRS.get().asItem());
        this.tag(ItemTags.WOODEN_SLABS).add(ModBlocks.PINE_SLAB.get().asItem());
        this.tag(ItemTags.WOODEN_FENCES).add(ModBlocks.PINE_FENCE.get().asItem());
        this.tag(ItemTags.FENCE_GATES).add(ModBlocks.PINE_FENCE_GATE.get().asItem());
        this.tag(ItemTags.WOODEN_DOORS).add(ModBlocks.PINE_DOOR.get().asItem());
        this.tag(ItemTags.WOODEN_TRAPDOORS).add(ModBlocks.PINE_TRAPDOOR.get().asItem());
        this.tag(ItemTags.WOODEN_PRESSURE_PLATES).add(ModBlocks.PINE_PRESSURE_PLATE.get().asItem());
        this.tag(ItemTags.WOODEN_BUTTONS).add(ModBlocks.PINE_BUTTON.get().asItem());
        this.tag(ItemTags.SAPLINGS).add(ModBlocks.PINE_SAPLING.get().asItem());
        this.tag(ItemTags.SAPLINGS).add(ModBlocks.AUTUMN_OAK_SAPLING.get().asItem());
        this.tag(ItemTags.LEAVES).add(ModBlocks.PINE_LEAVES.get().asItem());
        this.tag(ItemTags.LEAVES).add(ModBlocks.AUTUMN_OAK_LEAVES.get().asItem());
        this.tag(ItemTags.LEAVES).add(ModBlocks.WILLOW_LEAVES.get().asItem());
    }
}
