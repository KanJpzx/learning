package com.kanjpz.meowski.mixin;

import com.kanjpz.meowski.worldgen.biome.MeowskiBiomeBuilder;
import com.mojang.datafixers.util.Pair;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

/**
 * Replaces the vanilla overworld biome layout with Meowski's grouped layout ({@link MeowskiBiomeBuilder}).
 * This is the list the "minecraft:overworld" biome preset is built from, so Biolith, /locate and structures all use it.
 */
@Mixin(OverworldBiomeBuilder.class)
public abstract class OverworldBiomeBuilderMixin {

    @Inject(method = "addBiomes", at = @At("HEAD"), cancellable = true)
    private void meowskis$groupedLayout(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, CallbackInfo ci) {
        MeowskiBiomeBuilder.addBiomes(out);
        ci.cancel();
    }
}
