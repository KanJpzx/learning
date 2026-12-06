package com.kanjpz.meowski.datagen;

import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.meowski;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends BlockTagsProvider {
    public ModBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, meowski.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        //tag(BlockTags.MINEABLE_WITH_PICKAXE)
                //.add(ModBlocks.RUBY_ORE.get());
        this.tag(BlockTags.LOGS_THAT_BURN)
                .add(ModBlocks.WILLOW_LOG.get())
                .add(ModBlocks.WILLOW_WOOD.get())
                .add(ModBlocks.STRIPPED_WILLOW_WOOD.get())
                .add(ModBlocks.STRIPPED_WILLOW_LOG.get());
        this.tag(BlockTags.MINEABLE_WITH_HOE)
                .add(ModBlocks.THICK_MOSS.get())
                .add(ModBlocks.THICK_MOSS_CARPET.get()); // like vanilla moss carpet

        // counts as dirt → grass, flowers, ferns, saplings, sweet berries etc. can grow on it
        // (and because vanilla #moss_replaceable includes #dirt, both mosses can spread over it)
        this.tag(BlockTags.DIRT)
                .add(ModBlocks.THICK_MOSS.get());

        // snow-logged plants: shovel mines them fast, and #snow makes the grass block under them use its snowy sides
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(ModBlocks.SNOWY_PLANT.get());
        this.tag(BlockTags.SNOW)
                .add(ModBlocks.SNOWY_PLANT.get());

        this.tag(BlockTags.PLANKS)
                .add(ModBlocks.WILLOW_PLANKS.get());

        this.tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.FISHING_CAGE.get());

        this.tag(BlockTags.WOODEN_STAIRS)
                .add(ModBlocks.WILLOW_STAIRS.get());

        this.tag(BlockTags.WOODEN_SLABS)
                .add(ModBlocks.WILLOW_SLAB.get());

        this.tag(BlockTags.WOODEN_FENCES)
                .add(ModBlocks.WILLOW_FENCE.get());

        this.tag(BlockTags.FENCE_GATES)
                .add(ModBlocks.WILLOW_FENCE_GATE.get());

        this.tag(BlockTags.WOODEN_DOORS)
                .add(ModBlocks.WILLOW_DOOR.get());

        this.tag(BlockTags.WOODEN_TRAPDOORS)
                .add(ModBlocks.WILLOW_TRAPDOOR.get());

        this.tag(BlockTags.WOODEN_PRESSURE_PLATES)
                .add(ModBlocks.WILLOW_PRESSURE_PLATE.get());

        this.tag(BlockTags.WOODEN_BUTTONS)
                .add(ModBlocks.WILLOW_BUTTON.get());

        this.tag(BlockTags.SAPLINGS)
                .add(ModBlocks.WILLOW_SAPLING.get());

        this.tag(BlockTags.LEAVES)
                .add(ModBlocks.WILLOW_LEAVES.get());

        this.tag(BlockTags.MINEABLE_WITH_AXE)
                .add(
                        ModBlocks.WILLOW_LOG.get(),
                        ModBlocks.WILLOW_WOOD.get(),
                        ModBlocks.STRIPPED_WILLOW_LOG.get(),
                        ModBlocks.STRIPPED_WILLOW_WOOD.get(),
                        ModBlocks.WILLOW_PLANKS.get(),
                        ModBlocks.WILLOW_STAIRS.get(),
                        ModBlocks.WILLOW_SLAB.get(),
                        ModBlocks.WILLOW_FENCE.get(),
                        ModBlocks.WILLOW_FENCE_GATE.get(),
                        ModBlocks.WILLOW_DOOR.get(),
                        ModBlocks.WILLOW_TRAPDOOR.get(),
                        ModBlocks.WILLOW_PRESSURE_PLATE.get(),
                        ModBlocks.WILLOW_BUTTON.get()
                );

        // ---------------- signs & pots (willow + swamp oak) ----------------
        this.tag(BlockTags.STANDING_SIGNS).add(ModBlocks.WILLOW_SIGN.get(), ModBlocks.SWAMP_OAK_SIGN.get(), ModBlocks.PINE_SIGN.get());
        this.tag(BlockTags.WALL_SIGNS).add(ModBlocks.WILLOW_WALL_SIGN.get(), ModBlocks.SWAMP_OAK_WALL_SIGN.get(), ModBlocks.PINE_WALL_SIGN.get());
        this.tag(BlockTags.CEILING_HANGING_SIGNS).add(ModBlocks.WILLOW_HANGING_SIGN.get(), ModBlocks.SWAMP_OAK_HANGING_SIGN.get(), ModBlocks.PINE_HANGING_SIGN.get());
        this.tag(BlockTags.WALL_HANGING_SIGNS).add(ModBlocks.WILLOW_WALL_HANGING_SIGN.get(), ModBlocks.SWAMP_OAK_WALL_HANGING_SIGN.get(), ModBlocks.PINE_WALL_HANGING_SIGN.get());
        this.tag(BlockTags.FLOWER_POTS).add(ModBlocks.POTTED_WILLOW_SAPLING.get(), ModBlocks.POTTED_SWAMP_OAK_SAPLING.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(
                ModBlocks.WILLOW_SIGN.get(), ModBlocks.WILLOW_WALL_SIGN.get(),
                ModBlocks.WILLOW_HANGING_SIGN.get(), ModBlocks.WILLOW_WALL_HANGING_SIGN.get());

        // ---------------- swamp oak ----------------
        this.tag(BlockTags.LOGS_THAT_BURN).add(
                ModBlocks.SWAMP_OAK_LOG.get(), ModBlocks.SWAMP_OAK_WOOD.get(),
                ModBlocks.STRIPPED_SWAMP_OAK_LOG.get(), ModBlocks.STRIPPED_SWAMP_OAK_WOOD.get());
        this.tag(BlockTags.PLANKS).add(ModBlocks.SWAMP_OAK_PLANKS.get());
        this.tag(BlockTags.WOODEN_STAIRS).add(ModBlocks.SWAMP_OAK_STAIRS.get());
        this.tag(BlockTags.WOODEN_SLABS).add(ModBlocks.SWAMP_OAK_SLAB.get());
        this.tag(BlockTags.WOODEN_FENCES).add(ModBlocks.SWAMP_OAK_FENCE.get());
        this.tag(BlockTags.FENCE_GATES).add(ModBlocks.SWAMP_OAK_FENCE_GATE.get());
        this.tag(BlockTags.WOODEN_DOORS).add(ModBlocks.SWAMP_OAK_DOOR.get());
        this.tag(BlockTags.WOODEN_TRAPDOORS).add(ModBlocks.SWAMP_OAK_TRAPDOOR.get());
        this.tag(BlockTags.WOODEN_PRESSURE_PLATES).add(ModBlocks.SWAMP_OAK_PRESSURE_PLATE.get());
        this.tag(BlockTags.WOODEN_BUTTONS).add(ModBlocks.SWAMP_OAK_BUTTON.get());
        this.tag(BlockTags.SAPLINGS).add(ModBlocks.SWAMP_OAK_SAPLING.get());
        this.tag(BlockTags.LEAVES).add(ModBlocks.SWAMP_OAK_LEAVES.get());
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.SWAMP_OAK_LEAVES.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(
                ModBlocks.SWAMP_OAK_LOG.get(), ModBlocks.SWAMP_OAK_WOOD.get(),
                ModBlocks.STRIPPED_SWAMP_OAK_LOG.get(), ModBlocks.STRIPPED_SWAMP_OAK_WOOD.get(),
                ModBlocks.SWAMP_OAK_PLANKS.get(), ModBlocks.SWAMP_OAK_STAIRS.get(), ModBlocks.SWAMP_OAK_SLAB.get(),
                ModBlocks.SWAMP_OAK_FENCE.get(), ModBlocks.SWAMP_OAK_FENCE_GATE.get(),
                ModBlocks.SWAMP_OAK_DOOR.get(), ModBlocks.SWAMP_OAK_TRAPDOOR.get(),
                ModBlocks.SWAMP_OAK_PRESSURE_PLATE.get(), ModBlocks.SWAMP_OAK_BUTTON.get(),
                ModBlocks.SWAMP_OAK_SIGN.get(), ModBlocks.SWAMP_OAK_WALL_SIGN.get(),
                ModBlocks.SWAMP_OAK_HANGING_SIGN.get(), ModBlocks.SWAMP_OAK_WALL_HANGING_SIGN.get());
        // ---------------- pine ----------------
        this.tag(BlockTags.LOGS_THAT_BURN).add(
                ModBlocks.PINE_LOG.get(), ModBlocks.PINE_WOOD.get(),
                ModBlocks.STRIPPED_PINE_LOG.get(), ModBlocks.STRIPPED_PINE_WOOD.get());
        this.tag(BlockTags.PLANKS).add(ModBlocks.PINE_PLANKS.get());
        this.tag(BlockTags.WOODEN_STAIRS).add(ModBlocks.PINE_STAIRS.get());
        this.tag(BlockTags.WOODEN_SLABS).add(ModBlocks.PINE_SLAB.get());
        this.tag(BlockTags.WOODEN_FENCES).add(ModBlocks.PINE_FENCE.get());
        this.tag(BlockTags.FENCE_GATES).add(ModBlocks.PINE_FENCE_GATE.get());
        this.tag(BlockTags.WOODEN_DOORS).add(ModBlocks.PINE_DOOR.get());
        this.tag(BlockTags.WOODEN_TRAPDOORS).add(ModBlocks.PINE_TRAPDOOR.get());
        this.tag(BlockTags.WOODEN_PRESSURE_PLATES).add(ModBlocks.PINE_PRESSURE_PLATE.get());
        this.tag(BlockTags.WOODEN_BUTTONS).add(ModBlocks.PINE_BUTTON.get());
        this.tag(BlockTags.SAPLINGS).add(ModBlocks.PINE_SAPLING.get());
        this.tag(BlockTags.SAPLINGS).add(ModBlocks.AUTUMN_OAK_SAPLING.get());
        this.tag(BlockTags.FLOWER_POTS).add(ModBlocks.POTTED_AUTUMN_OAK_SAPLING.get());
        this.tag(BlockTags.LEAVES).add(ModBlocks.PINE_LEAVES.get());
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.PINE_LEAVES.get());
        this.tag(BlockTags.LEAVES).add(ModBlocks.AUTUMN_OAK_LEAVES.get());
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.AUTUMN_OAK_LEAVES.get());
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.WILLOW_LEAVES.get());
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(
                ModBlocks.PINE_LOG.get(), ModBlocks.PINE_WOOD.get(),
                ModBlocks.STRIPPED_PINE_LOG.get(), ModBlocks.STRIPPED_PINE_WOOD.get(),
                ModBlocks.PINE_PLANKS.get(), ModBlocks.PINE_STAIRS.get(), ModBlocks.PINE_SLAB.get(),
                ModBlocks.PINE_FENCE.get(), ModBlocks.PINE_FENCE_GATE.get(),
                ModBlocks.PINE_DOOR.get(), ModBlocks.PINE_TRAPDOOR.get(),
                ModBlocks.PINE_PRESSURE_PLATE.get(), ModBlocks.PINE_BUTTON.get(),
                ModBlocks.PINE_SIGN.get(), ModBlocks.PINE_WALL_SIGN.get(),
                ModBlocks.PINE_HANGING_SIGN.get(), ModBlocks.PINE_WALL_HANGING_SIGN.get());
    }
}
