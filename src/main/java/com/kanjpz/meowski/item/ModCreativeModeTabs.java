package com.kanjpz.meowski.item;

import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.meowski;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, meowski.MOD_ID);

    /**
     * Ordered like vanilla: each wood set together (log → wood → stripped → planks → building blocks
     * → redstone → signs → boats → leaves → sapling), then the loose nature blocks at the end.
     */
    public static final Supplier<CreativeModeTab> MEOWSKI_ITEMS_TAB = CREATIVE_MODE_TAB.register("meowski_items_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModBlocks.AUTUMN_OAK_SAPLING.get()))
                    .title(Component.translatable("creativetab.meowski.meowski_items"))
                    .displayItems((params, output) -> {
                        // ---------------- willow ----------------
                        add(output,
                                ModBlocks.WILLOW_LOG.get(), ModBlocks.WILLOW_WOOD.get(),
                                ModBlocks.STRIPPED_WILLOW_LOG.get(), ModBlocks.STRIPPED_WILLOW_WOOD.get(),
                                ModBlocks.WILLOW_PLANKS.get(), ModBlocks.WILLOW_STAIRS.get(), ModBlocks.WILLOW_SLAB.get(),
                                ModBlocks.WILLOW_FENCE.get(), ModBlocks.WILLOW_FENCE_GATE.get(),
                                ModBlocks.WILLOW_DOOR.get(), ModBlocks.WILLOW_TRAPDOOR.get(),
                                ModBlocks.WILLOW_PRESSURE_PLATE.get(), ModBlocks.WILLOW_BUTTON.get(),
                                ModItems.WILLOW_SIGN.get(), ModItems.WILLOW_HANGING_SIGN.get(),
                                ModItems.WILLOW_BOAT.get(), ModItems.WILLOW_CHEST_BOAT.get(),
                                ModBlocks.WILLOW_LEAVES.get(), ModBlocks.WILLOW_SAPLING.get());

                        // ---------------- swamp oak ----------------
                        add(output,
                                ModBlocks.SWAMP_OAK_LOG.get(), ModBlocks.SWAMP_OAK_WOOD.get(),
                                ModBlocks.STRIPPED_SWAMP_OAK_LOG.get(), ModBlocks.STRIPPED_SWAMP_OAK_WOOD.get(),
                                ModBlocks.SWAMP_OAK_PLANKS.get(), ModBlocks.SWAMP_OAK_STAIRS.get(), ModBlocks.SWAMP_OAK_SLAB.get(),
                                ModBlocks.SWAMP_OAK_FENCE.get(), ModBlocks.SWAMP_OAK_FENCE_GATE.get(),
                                ModBlocks.SWAMP_OAK_DOOR.get(), ModBlocks.SWAMP_OAK_TRAPDOOR.get(),
                                ModBlocks.SWAMP_OAK_PRESSURE_PLATE.get(), ModBlocks.SWAMP_OAK_BUTTON.get(),
                                ModItems.SWAMP_OAK_SIGN.get(), ModItems.SWAMP_OAK_HANGING_SIGN.get(),
                                ModItems.SWAMP_OAK_BOAT.get(), ModItems.SWAMP_OAK_CHEST_BOAT.get(),
                                ModBlocks.SWAMP_OAK_LEAVES.get(), ModBlocks.SWAMP_OAK_SAPLING.get());

                        // ---------------- pine ----------------
                        add(output,
                                ModBlocks.PINE_LOG.get(), ModBlocks.PINE_WOOD.get(),
                                ModBlocks.STRIPPED_PINE_LOG.get(), ModBlocks.STRIPPED_PINE_WOOD.get(),
                                ModBlocks.PINE_PLANKS.get(), ModBlocks.PINE_STAIRS.get(), ModBlocks.PINE_SLAB.get(),
                                ModBlocks.PINE_FENCE.get(), ModBlocks.PINE_FENCE_GATE.get(),
                                ModBlocks.PINE_DOOR.get(), ModBlocks.PINE_TRAPDOOR.get(),
                                ModBlocks.PINE_PRESSURE_PLATE.get(), ModBlocks.PINE_BUTTON.get(),
                                ModItems.PINE_SIGN.get(), ModItems.PINE_HANGING_SIGN.get(),
                                ModItems.PINE_BOAT.get(), ModItems.PINE_CHEST_BOAT.get(),
                                ModBlocks.PINE_LEAVES.get(), ModBlocks.PINE_SAPLING.get());

                        // ---------------- autumn oak (oak wood, own leaves + sapling) ----------------
                        add(output, ModBlocks.AUTUMN_OAK_LEAVES.get(), ModBlocks.AUTUMN_OAK_SAPLING.get());

                        // ---------------- nature & misc ----------------
                        add(output,
                                ModBlocks.THICK_MOSS.get(), ModBlocks.THICK_MOSS_CARPET.get(),
                                ModBlocks.LILY_PADS.get(), ModBlocks.CATTAILS.get(),
                                ModBlocks.FISHING_CAGE.get());
                    }).build());

    private static void add(CreativeModeTab.Output output, ItemLike... items) {
        for (ItemLike item : items) output.accept(item);
    }

    public static void register(IEventBus EventBus) {
        CREATIVE_MODE_TAB.register(EventBus);
    }
}
