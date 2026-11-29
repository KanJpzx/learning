package com.kanjpz.meowski.mixin;

import com.kanjpz.meowski.worldgen.biome.ModBiomes;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.biome.BiomeData;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minecraft rebuilds its built-in (vanilla) registries at startup to validate them, and datagen does too. Our overworld
 * biome list (MeowskiBiomeBuilder) names our own biomes, so that built-in biome registry must know them as well, or
 * startup fails with "Unreferenced key: meowskis:pine_forest". The real world still loads our biomes from the data
 * files (data/meowskis/worldgen/biome); this only satisfies the built-in check.
 */
@Mixin(BiomeData.class)
public abstract class BiomeDataMixin {

    @Inject(method = "bootstrap", at = @At("TAIL"))
    private static void meowskis$addOurBiomes(BootstrapContext<Biome> context, CallbackInfo ci) {
        ModBiomes.bootstrap(context);
    }
}
