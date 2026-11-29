package com.kanjpz.meowski.entity;

import com.kanjpz.meowski.meowski;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.animal.frog.Frog;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Vanilla picks a frog's color from the biome (swamp = orange, mangrove = warm, etc.). Here every NEW frog
 * (natural spawn, spawn egg, tadpole growing up) gets a random variant instead, so all colors show up everywhere.
 * Frogs loaded from a save keep the color they already have.
 */
@EventBusSubscriber(modid = meowski.MOD_ID)
public final class RandomFrogVariants {
    private RandomFrogVariants() {}

    @SubscribeEvent
    static void onJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof Frog frog)) return;

        BuiltInRegistries.FROG_VARIANT.getRandom(frog.getRandom()).ifPresent(frog::setVariant);
    }
}
