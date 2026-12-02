package com.kanjpz.meowski.mixin;

import com.kanjpz.meowski.worldgen.biome.DryBiomes;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hands the overworld's RandomState to DryBiomes, so the biome code reads the dry_kind noise with the world's seed,
 * exactly the noise the terrain JSON uses (a badlands region or a savanna-desert region). Only non-legacy settings
 * (the overworld): the Nether and End use the legacy random source, which would give a different noise. (Looking the
 * state up by sampler does not work: chunk generation passes a per-chunk cached sampler.)
 */
@Mixin(RandomState.class)
public abstract class RandomStateMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void meowskis$register(NoiseGeneratorSettings settings, HolderGetter<NormalNoise.NoiseParameters> noises,
                                   long seed, CallbackInfo ci) {
        if (settings.useLegacyRandomSource()) return;
        DryBiomes.register((RandomState) (Object) this);
    }
}
