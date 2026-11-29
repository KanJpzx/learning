package com.kanjpz.meowski.mixin;

import com.kanjpz.meowski.worldgen.GiantVeins;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Giant ore veins (2026-11-30): swaps vanilla's {@code OreVeinifier} (copper + iron only) for {@link GiantVeins}
 * (copper + iron exactly as vanilla, plus lapis, gold, coal, emerald and redstone; no diamond). Tectonic's
 * noise_settings keeps {@code ore_veins_enabled: true}, so this only replaces what gets built.
 * (Earlier the same day this mixin switched the giant veins off; the user then wanted them back, with more types.)
 */
@Mixin(NoiseChunk.class)
public abstract class NoiseChunkMixin {

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/OreVeinifier;create(Lnet/minecraft/world/level/levelgen/DensityFunction;Lnet/minecraft/world/level/levelgen/DensityFunction;Lnet/minecraft/world/level/levelgen/DensityFunction;Lnet/minecraft/world/level/levelgen/PositionalRandomFactory;)Lnet/minecraft/world/level/levelgen/NoiseChunk$BlockStateFiller;"))
    private NoiseChunk.BlockStateFiller meowskis$giantVeins(DensityFunction toggle, DensityFunction ridged, DensityFunction gap,
                                                            PositionalRandomFactory random, Operation<NoiseChunk.BlockStateFiller> original,
                                                            @Local(argsOnly = true) RandomState randomState) {
        return GiantVeins.create(randomState, random);
    }
}
