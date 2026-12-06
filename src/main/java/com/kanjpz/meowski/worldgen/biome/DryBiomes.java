package com.kanjpz.meowski.worldgen.biome;

import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

import java.util.Map;
import java.util.Set;

/**
 * The final say on Dry biomes. Runs LAST in the biome lookup, after the climate, ElevationBiomes and FloodedLand.
 * <ul>
 *   <li>Dry region = the hot + dry core of the game's (Tectonic's) climate: dry_x = min(T - DRY_T, DRY_H - H) > 0.
 *       Warm only, so nothing cold can be next to it; as big as the climate areas.</li>
 *   <li>v15g (user: badlands is its own thing, savanna + desert belong together): the very slow dry_kind noise makes a
 *       whole region a BADLANDS region (badlands, wooded badlands on its less dry side) or a SAVANNA-DESERT region
 *       (humidity below ARID_H: desert, else savanna / plateau / windswept by height).</li>
 *   <li>Outside a Dry region: savanna, desert and badlands biomes are never allowed; they become plains.</li>
 *   <li>Cave biomes, sea, rivers and beaches are never touched.</li>
 * </ul>
 * Must match tools/GenClimate.java (DRY_T, DRY_H, ARID_H, the dry_kind noise).
 */
public final class DryBiomes {

    /** slice(): 0 = a badlands region, 1 = the desert side of a savanna-desert region, 2 = its savanna side. */
    public static final int BADLANDS = 0, DESERT = 1, SAVANNA = 2;

    private static final Set<ResourceKey<Biome>> SAVANNA_FAMILY = Set.of(
            Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA, Biomes.STONY_PEAKS);
    private static final Set<ResourceKey<Biome>> DESERT_FAMILY = Set.of(Biomes.DESERT);
    /** No eroded badlands (user). */
    private static final Set<ResourceKey<Biome>> BADLANDS_FAMILY = Set.of(Biomes.BADLANDS, Biomes.WOODED_BADLANDS);
    private static final Set<ResourceKey<Biome>> UNDERGROUND = Set.of(Biomes.LUSH_CAVES, Biomes.DRIPSTONE_CAVES, Biomes.DEEP_DARK);
    private static final Set<ResourceKey<Biome>> ALL_DRY = Set.of(
            Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA, Biomes.DESERT,
            Biomes.BADLANDS, Biomes.WOODED_BADLANDS, Biomes.ERODED_BADLANDS);

    public static final double DRY_T = 0.35, DRY_H = -0.30, ARID_H = -0.5; // 2026-12-05: back to 0.35 / -0.3 (user: Dry too rare); keep in sync with GenClimate
    private static final ResourceKey<NormalNoise.NoiseParameters> KIND_NOISE = ResourceKey.create(Registries.NOISE,
            ResourceLocation.fromNamespaceAndPath("meowskis", "dry_kind"));

    /** The overworld's dry_kind noise (mixin/RandomStateMixin; depends only on the world seed + the key). */
    private static volatile NormalNoise kind;
    private static volatile boolean warned;

    /** Per quart column: see slice(); -1 = not in a Dry region. */
    private static final ThreadLocal<Long2IntLinkedOpenHashMap> CACHE =
            ThreadLocal.withInitial(() -> { Long2IntLinkedOpenHashMap m = new Long2IntLinkedOpenHashMap(); m.defaultReturnValue(-2); return m; });
    private static final int CACHE_SIZE = 2048;
    /** The cache belongs to one sampler (chunk generation uses a sampler per chunk; a new world never reuses one). */
    private static final ThreadLocal<Object[]> CACHE_OWNER = ThreadLocal.withInitial(() -> new Object[1]);

    private DryBiomes() {
    }

    public static void register(RandomState state) {
        try {
            kind = state.getOrCreateNoise(KIND_NOISE);
        } catch (Exception e) {
            // a RandomState without our noises (should not happen): keep the last one
        }
    }

    /** dry_x at this block (> 0 = in a Dry region), same formula as GenClimate climate/dry_x. */
    public static double dryX(int blockX, int blockZ, Climate.Sampler sampler) {
        DensityFunction.SinglePointContext at = new DensityFunction.SinglePointContext(blockX, 0, blockZ);
        return Math.min(sampler.temperature().compute(at) - DRY_T, DRY_H - sampler.humidity().compute(at));
    }

    /** BADLANDS / DESERT / SAVANNA (see above), or -1 when this spot is not in a Dry region. */
    public static int slice(int quartX, int quartZ, Climate.Sampler sampler) {
        Long2IntLinkedOpenHashMap cache = CACHE.get();
        Object[] owner = CACHE_OWNER.get();
        if (owner[0] != sampler) {
            cache.clear();
            owner[0] = sampler;
        }
        long key = ((long) quartX << 32) | (quartZ & 0xFFFFFFFFL);
        int s = cache.get(key);
        if (s != -2) return s;
        DensityFunction.SinglePointContext at = new DensityFunction.SinglePointContext(
                QuartPos.toBlock(quartX), 0, QuartPos.toBlock(quartZ));
        double t = sampler.temperature().compute(at), h = sampler.humidity().compute(at);
        int r;
        if (Math.min(t - DRY_T, DRY_H - h) <= 0) r = -1;
        else if (isBadlandsRegion(at.blockX(), at.blockZ())) r = BADLANDS;
        else r = h < ARID_H ? DESERT : SAVANNA;
        if (cache.size() >= CACHE_SIZE) cache.removeFirstInt();
        cache.put(key, r);
        return r;
    }

    /** dry_kind > 0 (GenClimate climate/badlands_kind ramps 0 .. KIND_EDGE; > 0 is its middle). */
    private static boolean isBadlandsRegion(int x, int z) {
        NormalNoise n = kind;
        if (n == null) {
            if (!warned) {
                warned = true;
                org.slf4j.LoggerFactory.getLogger("meowski").warn("DryBiomes: no overworld RandomState yet, no badlands regions");
            }
            return false;
        }
        return n.getValue(x, 0.0, z) > 0.0075;
    }

    public static Holder<Biome> apply(Holder<Biome> picked, int quartX, int quartZ, Climate.Sampler sampler,
                                      Map<ResourceKey<Biome>, Holder<Biome>> biomes) {
        ResourceKey<Biome> key = picked.unwrapKey().orElse(null);
        if (key == null) return picked;
        // never the cave biomes: this runs at EVERY height (turning them into badlands made "badlands at Y -100")
        if (UNDERGROUND.contains(key)) return picked;
        boolean dryBiome = ALL_DRY.contains(key);
        // sea stays sea (also mushroom islands)
        if (!dryBiome && (picked.is(BiomeTags.IS_OCEAN) || picked.is(BiomeTags.IS_RIVER) || picked.is(BiomeTags.IS_BEACH)
                || key == Biomes.MUSHROOM_FIELDS)) return picked;
        int slice = slice(quartX, quartZ, sampler);
        if (slice < 0) {
            if (!dryBiome) return picked;
            Holder<Biome> plains = biomes.get(Biomes.PLAINS);
            return plains != null ? plains : picked;
        }
        Set<ResourceKey<Biome>> family = slice == BADLANDS ? BADLANDS_FAMILY : slice == DESERT ? DESERT_FAMILY : SAVANNA_FAMILY;
        if (family.contains(key)) return picked;
        Holder<Biome> base = biomes.get(slice == BADLANDS ? Biomes.BADLANDS : slice == DESERT ? Biomes.DESERT : Biomes.SAVANNA);
        return base != null ? base : picked;
    }
}
