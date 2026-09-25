package com.kanjpz.meowski.item;

import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.meowski;
import com.kanjpz.meowski.entity.ModBoatTypes;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(meowski.MOD_ID);

    public static final DeferredItem<Item> BLUE_BERRIES = ITEMS.register("blue_berries",
            () -> new ItemNameBlockItem(ModBlocks.BLUE_BERRY_BUSH.get(), new Item.Properties().food(ModFoodProperties.BLUE_BERRIES)));

    public static final DeferredItem<Item> LILY_PADS =
            ITEMS.register(
                    "lily_pads",
                    () -> new PlaceOnWaterBlockItem(
                            ModBlocks.LILY_PADS.get(),
                            new Item.Properties()
                    )
            );

    // ---------------- signs & boats ----------------

    public static final DeferredItem<Item> WILLOW_SIGN = ITEMS.register("willow_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), ModBlocks.WILLOW_SIGN.get(), ModBlocks.WILLOW_WALL_SIGN.get()));
    public static final DeferredItem<Item> WILLOW_HANGING_SIGN = ITEMS.register("willow_hanging_sign",
            () -> new HangingSignItem(ModBlocks.WILLOW_HANGING_SIGN.get(), ModBlocks.WILLOW_WALL_HANGING_SIGN.get(),
                    new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> WILLOW_BOAT = ITEMS.register("willow_boat",
            () -> new BoatItem(false, ModBoatTypes.WILLOW_PROXY.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> WILLOW_CHEST_BOAT = ITEMS.register("willow_chest_boat",
            () -> new BoatItem(true, ModBoatTypes.WILLOW_PROXY.getValue(), new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> SWAMP_OAK_SIGN = ITEMS.register("swamp_oak_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), ModBlocks.SWAMP_OAK_SIGN.get(), ModBlocks.SWAMP_OAK_WALL_SIGN.get()));
    public static final DeferredItem<Item> SWAMP_OAK_HANGING_SIGN = ITEMS.register("swamp_oak_hanging_sign",
            () -> new HangingSignItem(ModBlocks.SWAMP_OAK_HANGING_SIGN.get(), ModBlocks.SWAMP_OAK_WALL_HANGING_SIGN.get(),
                    new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> SWAMP_OAK_BOAT = ITEMS.register("swamp_oak_boat",
            () -> new BoatItem(false, ModBoatTypes.SWAMP_OAK_PROXY.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> SWAMP_OAK_CHEST_BOAT = ITEMS.register("swamp_oak_chest_boat",
            () -> new BoatItem(true, ModBoatTypes.SWAMP_OAK_PROXY.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> PINE_SIGN = ITEMS.register("pine_sign",
            () -> new SignItem(new Item.Properties().stacksTo(16), ModBlocks.PINE_SIGN.get(), ModBlocks.PINE_WALL_SIGN.get()));
    public static final DeferredItem<Item> PINE_HANGING_SIGN = ITEMS.register("pine_hanging_sign",
            () -> new HangingSignItem(ModBlocks.PINE_HANGING_SIGN.get(), ModBlocks.PINE_WALL_HANGING_SIGN.get(),
                    new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> PINE_BOAT = ITEMS.register("pine_boat",
            () -> new BoatItem(false, ModBoatTypes.PINE_PROXY.getValue(), new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> PINE_CHEST_BOAT = ITEMS.register("pine_chest_boat",
            () -> new BoatItem(true, ModBoatTypes.PINE_PROXY.getValue(), new Item.Properties().stacksTo(1)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
