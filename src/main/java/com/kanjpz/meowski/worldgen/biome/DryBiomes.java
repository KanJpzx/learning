package com.kanjpz.meowski.worldgen.biome;

import com.kanjpz.meowski.worldgen.density.DryContinentMap;
import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

import java.util.Map;
import java.util.Set;

/**
 * The final say on Dry biomes (v7.1, the "mushroom technique"): runs LAST in the biome lookup, after the climate,
 * ElevationBiomes and FloodedLand, and asks the Dry continent itself ({@link DryContinentMap}), so nothing can leak:
 * <ul>
 *   <li><b>On a Dry continent:</b> only the slice's own family (savanna / desert / badlands). Ocean, river and beach
 *       stay; anything else (plains, forest, peaks...) becomes the slice's base biome.</li>
 *   <li><b>Off the continents:</b> savanna, desert and badlands biomes are never allowed; they become plains.</li>
 * </ul>
 */
public final class DryBiomes {

    private static final Set<ResourceKey<Biome>> SAVANNA = Set.of(
            Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA, Biomes.STONY_PEAKS);
    private static final Set<ResourceKey<Biome>> DESERT = Set.of(Biomes.DESERT);
    private static final Set<ResourceKey<Biome>> BADLANDS = Set.of(
            Biomes.BADLANDS, Biomes.WOODED_BADLANDS, Biomes.ERODED_BADLANDS);
    private static final Set<ResourceKey<Biome>> ALL_DRY = Set.of(
            Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA, Biomes.DESERT,
            Biomes.BADLANDS, Biomes.WOODED_BADLANDS, Biomes.ERODED_BADLANDS);

    /** Per quart column: the slice (0 badlands, 1 desert, 2 savanna) on a continent, or -1 off it. */
    private static final ThreadLocal<Long2IntLinkedOpenHashMap> CACHE =
            ThreadLocal.withInitial(() -> { Long2IntLinkedOpenHashMap m = new Long2IntLinkedOpenHashMap(); m.defaultReturnValue(-2); return m; });
    private static final int CACHE_SIZE = 2048;

    private DryBiomes() {
    }

    /** Slice here (0 badlands, 1 desert, 2 savanna), or -1 when this spot is not on a Dry continent. */
    public static int slice(int quartX, int quartZ) {
        // keyed with the world's salt too, so a cache never answers for a previously loaded world
        long key = (((long) quartX << 32) | (quartZ & 0xFFFFFFFFL)) ^ (DryContinentMap.activeSalt() * 0x9E3779B97F4A7C15L);
        Long2IntLinkedOpenHashMap cache = CACHE.get();
        int s = cache.get(key);
        if (s != -2) return s;
        double x = QuartPos.toBlock(quartX), z = QuartPos.toBlock(quartZ);
        int r = DryContinentMap.active("dry_x", x, z, -1.0) < 0.0 ? -1
                : DryContinentMap.sliceOf(DryContinentMap.active("humidity", x, z, 0.0));
        if (cache.size() >= CACHE_SIZE) cache.removeFirstInt();
        cache.put(key, r);
        return r;
    }

    public static Holder<Biome> apply(Holder<Biome> picked, int quartX, int quartZ, Map<ResourceKey<Biome>, Holder<Biome>> biomes) {
        ResourceKey<Biome> key = picked.unwrapKey().orElse(null);
        if (key == null) return picked;
        int slice = slice(quartX, quartZ);
        if (slice < 0) {
            if (!ALL_DRY.contains(key)) return picked;
            Holder<Biome> plains = biomes.get(Biomes.PLAINS);
            return plains != null ? plains : picked;
        }
        if (picked.is(BiomeTags.IS_OCEAN) || picked.is(BiomeTags.IS_RIVER) || picked.is(BiomeTags.IS_BEACH)) return picked;
        Set<ResourceKey<Biome>> family = slice == 0 ? BADLANDS : slice == 1 ? DESERT : SAVANNA;
        if (family.contains(key)) return picked;
        Holder<Biome> base = biomes.get(slice == 0 ? Biomes.BADLANDS : slice == 1 ? Biomes.DESERT : Biomes.SAVANNA);
        return base != null ? base : picked;
    }
}
