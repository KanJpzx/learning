package com.kanjpz.meowski.item;

import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.meowski;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, meowski.MOD_ID);

    public static final Supplier<CreativeModeTab> MEOWSKI_ITEMS_TAB = CREATIVE_MODE_TAB.register("meowski_items_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.BLUE_BERRIES.get()))
                    .title(Component.translatable("creativetab.meowski.meowski_items"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModItems.BLUE_BERRIES.get());

                        output.accept(ModBlocks.WILLOW_LOG.get());
                        output.accept(ModBlocks.WILLOW_WOOD.get());
                        output.accept(ModBlocks.STRIPPED_WILLOW_LOG.get());
                        output.accept(ModBlocks.STRIPPED_WILLOW_WOOD.get());
                        output.accept(ModBlocks.WILLOW_PLANKS.get());
                        output.accept(ModBlocks.WILLOW_SAPLING.get());
                        output.accept(ModBlocks.WILLOW_LEAVES.get());
                        output.accept(ModBlocks.THICK_MOSS.get());
                        output.accept(ModBlocks.LILY_PADS.get());
                        output.accept(ModBlocks.CATTAILS.get());
                        output.accept(ModBlocks.WILLOW_STAIRS.get());
                        output.accept(ModBlocks.WILLOW_SLAB.get());

                        output.accept(ModBlocks.WILLOW_FENCE.get());
                        output.accept(ModBlocks.WILLOW_FENCE_GATE.get());

                        output.accept(ModBlocks.WILLOW_DOOR.get());
                        output.accept(ModBlocks.WILLOW_TRAPDOOR.get());

                        output.accept(ModBlocks.WILLOW_PRESSURE_PLATE.get());
                        output.accept(ModBlocks.WILLOW_BUTTON.get());
                        output.accept(ModItems.WILLOW_SIGN.get());
                        output.accept(ModItems.WILLOW_HANGING_SIGN.get());
                        output.accept(ModItems.WILLOW_BOAT.get());
                        output.accept(ModItems.WILLOW_CHEST_BOAT.get());

                        output.accept(ModBlocks.SWAMP_OAK_LOG.get());
                        output.accept(ModBlocks.SWAMP_OAK_WOOD.get());
                        output.accept(ModBlocks.STRIPPED_SWAMP_OAK_LOG.get());
                        output.accept(ModBlocks.STRIPPED_SWAMP_OAK_WOOD.get());
                        output.accept(ModBlocks.SWAMP_OAK_PLANKS.get());
                        output.accept(ModBlocks.SWAMP_OAK_LEAVES.get());
                        output.accept(ModBlocks.SWAMP_OAK_SAPLING.get());
                        output.accept(ModBlocks.SWAMP_OAK_STAIRS.get());
                        output.accept(ModBlocks.SWAMP_OAK_SLAB.get());
                        output.accept(ModBlocks.SWAMP_OAK_FENCE.get());
                        output.accept(ModBlocks.SWAMP_OAK_FENCE_GATE.get());
                        output.accept(ModBlocks.SWAMP_OAK_DOOR.get());
                        output.accept(ModBlocks.SWAMP_OAK_TRAPDOOR.get());
                        output.accept(ModBlocks.SWAMP_OAK_PRESSURE_PLATE.get());
                        output.accept(ModBlocks.SWAMP_OAK_BUTTON.get());
                        output.accept(ModItems.SWAMP_OAK_SIGN.get());
                        output.accept(ModItems.SWAMP_OAK_HANGING_SIGN.get());
                        output.accept(ModItems.SWAMP_OAK_BOAT.get());
                        output.accept(ModItems.SWAMP_OAK_CHEST_BOAT.get());
                        output.accept(ModBlocks.PINE_LOG.get());
                        output.accept(ModBlocks.PINE_WOOD.get());
                        output.accept(ModBlocks.STRIPPED_PINE_LOG.get());
                        output.accept(ModBlocks.STRIPPED_PINE_WOOD.get());
                        output.accept(ModBlocks.PINE_PLANKS.get());
                        output.accept(ModBlocks.PINE_LEAVES.get());
                        output.accept(ModBlocks.AUTUMN_OAK_LEAVES.get());
                        output.accept(ModBlocks.PINE_SAPLING.get());
                        output.accept(ModBlocks.PINE_STAIRS.get());
                        output.accept(ModBlocks.PINE_SLAB.get());
                        output.accept(ModBlocks.PINE_FENCE.get());
                        output.accept(ModBlocks.PINE_FENCE_GATE.get());
                        output.accept(ModBlocks.PINE_DOOR.get());
                        output.accept(ModBlocks.PINE_TRAPDOOR.get());
                        output.accept(ModBlocks.PINE_PRESSURE_PLATE.get());
                        output.accept(ModBlocks.PINE_BUTTON.get());
                        output.accept(ModItems.PINE_SIGN.get());
                        output.accept(ModItems.PINE_HANGING_SIGN.get());
                        output.accept(ModItems.PINE_BOAT.get());
                        output.accept(ModItems.PINE_CHEST_BOAT.get());
                    }).build());


    public static void register(IEventBus EventBus) {
        CREATIVE_MODE_TAB.register(EventBus);
    }
}
