package com.kanjpz.meowski.datagen;

import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.item.ModItems;
import com.kanjpz.meowski.meowski;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, meowski.MOD_ID, existingFileHelper);
    }
    private ItemModelBuilder saplingItem(DeferredBlock<Block> item) {
        return withExistingParent(item.getId().getPath(),
                ResourceLocation.parse("item/generated")).texture("layer0",
                ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID, "block/" + item.getId().getPath()));

    }

    @Override
    protected void registerModels() {
        basicItem(ModBlocks.WILLOW_DOOR.get().asItem());
        withExistingParent(
                ModBlocks.WILLOW_TRAPDOOR.getId().getPath(),
                ResourceLocation.parse("block/template_orientable_trapdoor_bottom")
        )
                .texture(
                        "texture",
                        ResourceLocation.fromNamespaceAndPath(
                                meowski.MOD_ID,
                                "block/willow_trapdoor"
                        )
                );
        withExistingParent(ModBlocks.CATTAILS.getId().getPath(),
                ResourceLocation.parse("item/generated"))
                .texture("layer0",
                        ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID,
                                "item/cattails"));

        withExistingParent(ModBlocks.LILY_PADS.getId().getPath(),
                ResourceLocation.parse("item/generated"))
               .texture("layer0", ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID, "item/lily_pads_2d"));

        saplingItem(ModBlocks.WILLOW_SAPLING);

        // willow extras
        basicItem(ModItems.WILLOW_SIGN.get());
        basicItem(ModItems.WILLOW_HANGING_SIGN.get());
        basicItem(ModItems.WILLOW_BOAT.get());
        basicItem(ModItems.WILLOW_CHEST_BOAT.get());

        // swamp oak
        basicItem(ModBlocks.SWAMP_OAK_DOOR.get().asItem());
        withExistingParent(ModBlocks.SWAMP_OAK_TRAPDOOR.getId().getPath(),
                ResourceLocation.parse("block/template_orientable_trapdoor_bottom"))
                .texture("texture", ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID, "block/swamp_oak_trapdoor"));
        saplingItem(ModBlocks.SWAMP_OAK_SAPLING);
        basicItem(ModItems.SWAMP_OAK_SIGN.get());
        basicItem(ModItems.SWAMP_OAK_HANGING_SIGN.get());
        basicItem(ModItems.SWAMP_OAK_BOAT.get());
        basicItem(ModItems.SWAMP_OAK_CHEST_BOAT.get());
        // pine
        basicItem(ModBlocks.PINE_DOOR.get().asItem());
        withExistingParent(ModBlocks.PINE_TRAPDOOR.getId().getPath(),
                ResourceLocation.parse("block/template_orientable_trapdoor_bottom"))
                .texture("texture", ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID, "block/pine_trapdoor"));
        saplingItem(ModBlocks.PINE_SAPLING);
        saplingItem(ModBlocks.AUTUMN_OAK_SAPLING);
        basicItem(ModItems.PINE_SIGN.get());
        basicItem(ModItems.PINE_HANGING_SIGN.get());
        basicItem(ModItems.PINE_BOAT.get());
        basicItem(ModItems.PINE_CHEST_BOAT.get());
    }

}
