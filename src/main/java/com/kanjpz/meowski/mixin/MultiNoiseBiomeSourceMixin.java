package com.kanjpz.meowski.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Set;

/**
 * Removes biomes from world generation (WINDSWEPT FOREST and WINDSWEPT GRAVELLY HILLS). Wherever the overworld would
 * pick one of them, it picks the biome that fits that spot's climate next best instead, exactly as if the removed
 * biomes didn't exist. Works with any biome layout (vanilla or Terralith, which doesn't even have plain windswept
 * hills), because it searches this biome source's own biome list minus the removed ones.
 * <p>
 * NOTE: when Biolith is installed it picks overworld biomes itself (cancels getNoiseBiome at HEAD), so this never
 * runs. The real removal is then data/meowskis/biolith/biome_placement.json — keep both lists in sync.
 */
@Mixin(MultiNoiseBiomeSource.class)
public abstract class MultiNoiseBiomeSourceMixin {

    /** Biomes that never generate. */
    @Unique
    private static final Set<ResourceKey<Biome>> MEOWSKIS$REMOVED = Set.of(Biomes.WINDSWEPT_FOREST, Biomes.WINDSWEPT_GRAVELLY_HILLS);

    /** This biome source's climate → biome list without the removed biomes (built the first time it's needed). */
    @Unique
    private volatile Climate.ParameterList<Holder<Biome>> meowskis$withoutRemoved;

    /** Vanilla's (private) climate → biome list of this biome source. */
    @Shadow
    private Climate.ParameterList<Holder<Biome>> parameters() {
        throw new AssertionError("mixin shadow");
    }

    @Inject(method = "getNoiseBiome(Lnet/minecraft/world/level/biome/Climate$TargetPoint;)Lnet/minecraft/core/Holder;",
            at = @At("RETURN"), cancellable = true)
    private void meowskis$replaceRemovedBiomes(Climate.TargetPoint target, CallbackInfoReturnable<Holder<Biome>> cir) {
        if (!meowskis$isRemoved(cir.getReturnValue())) return;

        Climate.ParameterList<Holder<Biome>> list = meowskis$withoutRemoved;
        if (list == null) {
            List<Pair<Climate.ParameterPoint, Holder<Biome>>> kept = parameters().values().stream()
                    .filter(entry -> !meowskis$isRemoved(entry.getSecond()))
                    .toList();
            if (kept.isEmpty()) return; // nothing else to pick, leave it
            list = new Climate.ParameterList<>(kept);
            meowskis$withoutRemoved = list;
        }
        cir.setReturnValue(list.findValue(target));
    }

    @Unique
    private static boolean meowskis$isRemoved(Holder<Biome> biome) {
        for (ResourceKey<Biome> key : MEOWSKIS$REMOVED) {
            if (biome.is(key)) return true;
        }
        return false;
    }
}
