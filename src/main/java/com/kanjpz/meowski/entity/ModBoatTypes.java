package com.kanjpz.meowski.entity;

import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.item.ModItems;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.Supplier;

/**
 * Extra {@link Boat.Type} values, added by NeoForge's enum extension system
 * (see META-INF/enumextensions.json and "enumExtensions" in neoforge.mods.toml).
 * <p>
 * The type name "meowskis:willow" makes vanilla look for the textures at
 * assets/meowskis/textures/entity/boat/willow.png and .../chest_boat/willow.png,
 * and it registers the boat model layers automatically.
 * <p>
 * Everything is wrapped in lambdas on purpose: this class is loaded very early (when the
 * Boat.Type enum loads), before blocks/items exist, so nothing may be touched here directly.
 */
public final class ModBoatTypes {
    private ModBoatTypes() {}

    public static final EnumProxy<Boat.Type> WILLOW_PROXY = new EnumProxy<>(Boat.Type.class,
            (Supplier<Block>) () -> ModBlocks.WILLOW_PLANKS.get(),
            "meowskis:willow",
            (Supplier<Item>) () -> ModItems.WILLOW_BOAT.get(),
            (Supplier<Item>) () -> ModItems.WILLOW_CHEST_BOAT.get(),
            (Supplier<Item>) () -> Items.STICK,
            false);

    public static final EnumProxy<Boat.Type> SWAMP_OAK_PROXY = new EnumProxy<>(Boat.Type.class,
            (Supplier<Block>) () -> ModBlocks.SWAMP_OAK_PLANKS.get(),
            "meowskis:swamp_oak",
            (Supplier<Item>) () -> ModItems.SWAMP_OAK_BOAT.get(),
            (Supplier<Item>) () -> ModItems.SWAMP_OAK_CHEST_BOAT.get(),
            (Supplier<Item>) () -> Items.STICK,
            false);

    public static final EnumProxy<Boat.Type> PINE_PROXY = new EnumProxy<>(Boat.Type.class,
            (Supplier<Block>) () -> ModBlocks.PINE_PLANKS.get(),
            "meowskis:pine",
            (Supplier<Item>) () -> ModItems.PINE_BOAT.get(),
            (Supplier<Item>) () -> ModItems.PINE_CHEST_BOAT.get(),
            (Supplier<Item>) () -> Items.STICK,
            false);
}
