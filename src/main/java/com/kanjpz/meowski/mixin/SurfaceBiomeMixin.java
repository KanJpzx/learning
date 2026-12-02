package com.kanjpz.meowski.mixin;

import com.kanjpz.meowski.worldgen.biome.ElevationBiomes;
import com.kanjpz.meowski.worldgen.biome.FloodedLand;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.HashMap;
import java.util.Map;

/**
 * Overworld only. After the climate picks a biome:
 * <ol>
 *   <li>Mix land biomes are re-picked by real ground height ({@link ElevationBiomes}).</li>
 *   <li>Land biomes on ground that ends up below sea level become river ({@link FloodedLand}).</li>
 * </ol>
 * @WrapMethod wraps the whole lookup, Biolith's biome picking included, so /locate and structures see the same biome.
 */
@Mixin(MultiNoiseBiomeSource.class)
public abstract class SurfaceBiomeMixin {

    @Unique
    private volatile boolean meowskis$looked;
    /** All biomes of this source by key; null outside the overworld. */
    @Unique
    private Map<ResourceKey<Biome>, Holder<Biome>> meowskis$biomes;

    @WrapMethod(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;")
    private Holder<Biome> meowskis$surfaceBiome(int x, int y, int z, Climate.Sampler sampler, Operation<Holder<Biome>> original) {
        Holder<Biome> picked = original.call(x, y, z, sampler);
        if (!meowskis$looked) meowskis$lookUp();
        Map<ResourceKey<Biome>, Holder<Biome>> biomes = meowskis$biomes;
        if (biomes == null) return picked;

        ResourceKey<Biome> byHeight = ElevationBiomes.pick(picked, x, z, sampler);
        if (byHeight != null) {
            Holder<Biome> h = biomes.get(byHeight);
            if (h != null) picked = h;
        }
        picked = FloodedLand.fix(picked, x, z, sampler, biomes);
        // last word: the Dry regions decide where savanna / desert / badlands may be (nothing runs after this)
        return com.kanjpz.meowski.worldgen.biome.DryBiomes.apply(picked, x, z, sampler, biomes);
    }

    @Unique
    private void meowskis$lookUp() {
        Map<ResourceKey<Biome>, Holder<Biome>> map = new HashMap<>();
        for (Holder<Biome> b : ((BiomeSource) (Object) this).possibleBiomes()) {
            b.unwrapKey().ifPresent(k -> map.put(k, b));
        }
        meowskis$biomes = map.containsKey(Biomes.PLAINS) && map.containsKey(Biomes.RIVER) ? map : null;
        meowskis$looked = true;
    }
}
