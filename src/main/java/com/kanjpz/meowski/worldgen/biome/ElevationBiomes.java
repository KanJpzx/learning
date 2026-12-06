package com.kanjpz.meowski.worldgen.biome;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.DensityFunction;

import java.util.Set;

/**
 * Altitude zones, like real mountains. The climate (temperature + humidity) still decides the GROUP and the grid
 * cell, but the real ground height decides the zone:
 * <pre>
 *   PEAK    (>= PEAK_MIN)    jagged / frozen peaks
 *   SNOW    (>= SNOW_MIN)    snowy slopes (drier) / grove (wetter)  - only up here, around the peaks
 *   ALPINE  (>= HIGH_MAX)    meadow (rarely cherry grove)           - above the tree line
 *   HIGH    (>= MID_MAX)     taiga, old growth taigas
 *   MID     (>= LOW_MAX)     birch / old growth birch, dark forest on slopes, taiga in the cold
 *   LOW                      plains, forest, flower forest, dark forest - never meadow
 * </pre>
 * Applies to Mix land, and to mountain biomes (slopes / peaks) the climate picked in Mix, Frozen and Tropical. Frozen,
 * Tropical and Dry are laid out in rings by depth into their region (edge -> core), Dry also by height. Swamps, oceans, rivers,
 * beaches and shores are never touched. Vanilla's terrain "slots" (erosion / continentalness) don't match Tectonic's
 * real heights, which made slopes appear randomly and forests sit on high ground; the height estimate is the smooth
 * terrain offset, so the zones follow the terrain's contour lines.
 */
public final class ElevationBiomes {

    public static final double LOW_MAX = 85.0;
    public static final double MID_MAX = 115.0;
    /** Tree line (taiga below, meadow above), snow line (slopes / grove) and peak line, for warm Mix. Colder rows
     *  shift them down ({@link #lineShift}). Set for mountains up to ~Y400: like real ranges, the tree line is ~40% up
     *  and snow ~60% up, so low ranges (Y200-280) stay green or get a little snow, big ones get real peaks. */
    public static final double HIGH_MAX = 165.0;
    public static final double SNOW_MIN = 215.0;
    public static final double PEAK_MIN = 300.0; // v16e (user: peaks consistently tall): was 260
    /** v16e: peaks also need the ~200-block average this close to the peak line, so only big tall mountains get them
     *  (a lone bump on a ~Y280 mountain is snowy slopes / grove, not a low frozen peak). */
    private static final double PEAK_BASE = 45.0;
    /** Wide-scale slope (rise per block over ~200 blocks) from which a mountain side counts as steep: forests give way
     *  to windswept hills / windswept forest. Only big mountain sides get this steep at that scale, never small hills. */
    private static final double STEEP = 0.55;
    /** Snowy slopes / grove / peaks need a real mountain: at least this wide-scale slope, or ground above the peak line.
     *  A high but flat cold plateau stays snowy plains / taiga / meadow. */
    private static final double MOUNTAIN_SLOPE = 0.3;
    /** A spot this many blocks above its ~200-block average is a summit (counts as real mountain). */
    private static final double SUMMIT = 20.0;
    /** Swamp regions: swamp / mangrove on low ground (below this), forest / dark forest on the higher ground. */
    private static final double SWAMP_MAX = 76.0;
    /** Swamp regions: humidity there is 0.21 + 0.6 x depth; below this (depth < 0.015) is the forest fringe. */
    private static final double SWAMP_FRINGE = 0.219;
    /** Plains-to-meadow corridors through the forest zones where patch3 is above this (~1/7 of the area). */
    private static final double MEADOW_CORRIDOR = 0.4;
    /** Lowland forests turn into dark forest where patch2 is above this (~1/4 of them, big patches). */
    private static final double DARK_FOREST_PATCH = 0.25;
    /** Stony shore needs at least this wide-scale slope (a rugged coast); flatter coast is beach / land. */
    private static final double STONY_SLOPE = 0.3;
    /** Stony shore only from the waterline up to this height: a thin rocky strip, not whole coastal hills. */
    private static final double STONY_MAX = 74.0;
    /** Stony shore ground below this is under water: it becomes the ocean instead. */
    private static final double STONY_UNDERWATER = 61.0;
    /** Flat coast at or above this height is land (e.g. the middle of a small island), lower is beach. */
    private static final double COAST_LAND = 67.0;
    /** How far (blocks, up or down) the zone lines wander, so zones form big clumps instead of rings round a mountain. */
    public static final double ZONE_WOBBLE = 28.0;
    /** How far (blocks) the slow step moves the forest / taiga / meadow lines up or down over big areas. */
    public static final double ZONE_STEP = 25.0;
    /** The taiga family (and windswept) needs ground at least this high on average (~200 blocks): the wobble + step
     *  could push the taiga line down onto ~85-100 high forest hills, giving small taiga / old growth spots in the
     *  lowland forest (v6.13). Old growth taiga needs real highland. */
    public static final double TAIGA_MIN = 105.0, OLD_GROWTH_MIN = 125.0;
    /** A flat (not real-mountain) spot this far above the snow line is snowy slopes / grove anyway (v6.21: a meadow
     *  sat at Y265-280 on a flat high plateau between peaks; the height estimate misses some of the real relief). */
    private static final double PLATEAU_SNOW = 20.0;
    public static final double SNOW_WOBBLE = 10.0;
    public static final double LOW_WOBBLE = 8.0;

    // Inside a group: biomes in rings by how deep into the region a spot is (see tools/GenClimate.java)
    /** Frozen: snowy taiga within this much temperature of the edge, then snowy plains. */
    private static final double FROZEN_TAIGA_DEPTH = 0.1;
    /** Frozen: ice spikes only this deep (and only in rare patches). */
    private static final double FROZEN_SPIKES_DEPTH = 0.22;
    /** Tropical: sparse jungle ring at the edge, then jungle. */
    private static final double TROPICAL_SPARSE_DEPTH = 0.07;
    /** Tropical: bamboo jungle only this deep (and only in patches). */
    private static final double TROPICAL_BAMBOO_DEPTH = 0.12;
    /** v12 savanna: windswept savanna on the savanna mountains (ground at / above this Y, or steep high slopes),
     *  savanna plateau on the foothills / highlands (smoothed ground above SAVANNA_PLATEAU_Y) and in big patches. */
    private static final double SAVANNA_WINDSWEPT_Y = 140.0, SAVANNA_PLATEAU_Y = 112.0 /* v15h: savanna capped ~Y127-155 now */;
    /** v19c: wooded badlands only on the raised hilly zones of the plateau (GenClimate wooded_hills: ~Y150-180;
     *  the normal plateau stays under ~Y148). */
    private static final double WOODED_BADLANDS_Y = 152.0;
    /** v16c: desert only below this (smoothed ground; the spot itself may be up to 12 higher). Flat desert is ~Y82-95. */
    private static final double DESERT_MAX_Y = 100.0;
    /** v15 arid side: badlands where the ground (or its ~200-block average) reaches this Y (the plateau is ~Y160-195,
     *  the flattened desert ~Y90 at most), desert below. */
    private static final double BADLANDS_Y = 112.0; // v15e: plateau now ~Y129-142, flattened desert stays under ~95
    /** Dry core: wooded badlands where patch3 is above this (big patches, ~1/5); eroded badlands (spires) only where
     *  patch3 is below minus this (a few small patches, ~5%); the rest plain badlands. */
    private static final double WOODED_BADLANDS_PATCH = 0.35, ERODED_BADLANDS_PATCH = 0.4;
    /** v8 (simple, so the user can see them first): savanna plateau where patch2 is above this, windswept savanna where
     *  it is below minus WINDSWEPT_SAVANNA_PATCH (big patches, any height). */
    private static final double SAVANNA_PLATEAU_PATCH = 0.3, WINDSWEPT_SAVANNA_PATCH = 0.4;
    /** Badlands: ground this far below its ~200-block average is a canyon floor. */
    private static final double CANYON_FLOOR = 12.0;
    /** Swamps: mangrove swamp on the sea side of this continentalness (the coast), swamp further inland. */
    private static final double MANGROVE_COAST = 0.0;
    /** How far (continentalness) the mangrove / swamp line wanders, so it isn't a clean contour. */
    private static final double MANGROVE_WOBBLE = 0.06;
    /** Patch noise above this = a rare patch (~1/4 of the area). */
    private static final double PATCH_RARE = 0.3;

    private static final Set<ResourceKey<Biome>> MIX_LAND = Set.of(
            Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST,
            Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DARK_FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA,
            Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.MEADOW, Biomes.CHERRY_GROVE);
    private static final Set<ResourceKey<Biome>> MOUNTAIN = Set.of(
            Biomes.SNOWY_SLOPES, Biomes.GROVE, Biomes.JAGGED_PEAKS, Biomes.FROZEN_PEAKS, Biomes.STONY_PEAKS);
    private static final Set<ResourceKey<Biome>> FROZEN_LAND = Set.of(
            Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.ICE_SPIKES);
    private static final Set<ResourceKey<Biome>> TROPICAL_LAND = Set.of(
            Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE);
    private static final Set<ResourceKey<Biome>> SWAMP_LAND = Set.of(Biomes.SWAMP, Biomes.MANGROVE_SWAMP);
    private static final Set<ResourceKey<Biome>> DRY_LAND = Set.of(
            Biomes.DESERT, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA, Biomes.BADLANDS,
            Biomes.WOODED_BADLANDS, Biomes.ERODED_BADLANDS);

    /**
     * Mix cells: [temperature row][humidity column] ->
     * {low, mid, high, alpine, lowVariant, midVariant, highVariant, alpineVariant}; null = not a Mix cell.
     * Variants are used where weirdness >= 0 (big-scale variety).
     */
    @SuppressWarnings("unchecked")
    private static final ResourceKey<Biome>[][][] TABLE = new ResourceKey[6][6][];

    /** v16: warm-only cells by humidity column, used for hot Mix near a Dry region (dry_x > NEAR_DRY). */
    @SuppressWarnings("unchecked")
    private static final ResourceKey<Biome>[][] WARM = new ResourceKey[6][];

    /** v16: hot Mix uses WARM where dry_x is above this: the same ~1.1k strip as GenClimate's edge_mask, where the
     *  ground is capped at ~Y153 anyway. Further away hot mountains get the normal taiga / meadow bands. */
    private static final double NEAR_DRY = -0.15;

    static {
        ResourceKey<Biome> P = Biomes.PLAINS, SP = Biomes.SUNFLOWER_PLAINS, F = Biomes.FOREST, FF = Biomes.FLOWER_FOREST,
                B = Biomes.BIRCH_FOREST, OB = Biomes.OLD_GROWTH_BIRCH_FOREST, D = Biomes.DARK_FOREST, T = Biomes.TAIGA,
                OS = Biomes.OLD_GROWTH_SPRUCE_TAIGA, OP = Biomes.OLD_GROWTH_PINE_TAIGA, M = Biomes.MEADOW,
                C = Biomes.CHERRY_GROVE;
        //                 low mid high alpine | variants: low mid high alpine
        // cold (the high zone's taiga / pine forest / old growth taiga mix comes from taigaFamily, not from here)
        cell(1, 0, P, F, T, M, null, null, null, null);
        cell(1, 1, P, T, T, M, null, F, null, null);
        cell(1, 2, F, T, T, M, FF, null, null, null);
        cell(1, 3, F, T, T, M, null, null, null, null);
        cell(1, 4, F, T, T, M, T, null, null, null);
        cell(1, 5, F, T, T, M, T, null, null, null);
        // cool (cherry grove only as a rare alpine variant in the two driest cells)
        cell(2, 0, P, B, T, M, null, null, null, C);
        cell(2, 1, P, B, T, M, SP, OB, null, C);
        cell(2, 2, F, B, T, M, FF, OB, null, null);
        cell(2, 3, D, D, T, M, null, OB, null, null);
        cell(2, 4, D, D, T, M, null, null, null, null);
        cell(2, 5, D, D, T, M, null, null, null, null);
        // warm (wet columns are Swamps)
        cell(3, 0, P, B, T, M, SP, null, null, C);
        cell(3, 1, P, B, T, M, null, OB, null, null);
        cell(3, 2, F, B, T, M, null, null, null, null);
        cell(3, 3, F, B, T, M, FF, OB, null, null);
        // hot / very hot Mix (between Dry and Tropical)
        for (int t = 4; t <= 5; t++) {
            // v13: the hot + dry edge round a Dry region (hot + arid / dry, but not the Dry core) is open hot Mix
            // v16: back to the normal bands (taiga family high, meadow alpine); the warm-only rule (v15c) now lives
            // in WARM and is used only near Dry (see NEAR_DRY), not in all hot Mix
            cell(t, 0, P, P, T, M, SP, null, null, null);
            cell(t, 1, P, F, T, M, SP, null, null, null);
            cell(t, 2, P, F, T, M, SP, B, null, null);
            cell(t, 3, F, B, T, M, FF, null, null, null);
            cell(t, 4, F, F, T, M, FF, B, null, null);
        }
        // v16 warm-only cells (user: next to savanna only warm biomes, no meadow / pine / taiga): forest on the high
        // and alpine bands (the snow line still applies). Same columns as the hot rows.
        warm(0, P, P, F, F, SP, null, null, null);
        warm(1, P, F, F, F, SP, null, null, null);
        warm(2, P, F, F, F, SP, B, null, null);
        warm(3, F, B, F, F, FF, null, FF, null);
        warm(4, F, F, F, F, FF, B, FF, null);
    }

    private static void warm(int h, ResourceKey<Biome> low, ResourceKey<Biome> mid, ResourceKey<Biome> high,
                             ResourceKey<Biome> alpine, ResourceKey<Biome> lowV, ResourceKey<Biome> midV,
                             ResourceKey<Biome> highV, ResourceKey<Biome> alpineV) {
        @SuppressWarnings("unchecked")
        ResourceKey<Biome>[] row = new ResourceKey[]{low, mid, high, alpine, lowV, midV, highV, alpineV};
        WARM[h] = row;
    }

    /**
     * @param variant cell variants (flower forest, old growth birch, ...): a slow patch noise, so they come in big
     *                areas instead of the small weirdness patches
     * @param smooth  ground height averaged over ~200 blocks
     * @param slope   wide-scale slope: height difference across that ~200-block ring per block
     */
    private record Column(int t, int h, float temperature, float humidity, float continentalness, boolean variant,
                          double surface, double smooth, double slope,
                          double wobble,
                          double patch, double patch2, double patch3, double patch4) {
    }

    private static final ThreadLocal<Long2ObjectLinkedOpenHashMap<Column>> CACHE =
            ThreadLocal.withInitial(Long2ObjectLinkedOpenHashMap::new);
    private static final int CACHE_SIZE = 1024;

    private ElevationBiomes() {
    }

    /** The altitude-zone biome for this spot, or null to keep the climate's pick. */
    public static ResourceKey<Biome> pick(Holder<Biome> picked, int quartX, int quartZ, Climate.Sampler sampler) {
        ResourceKey<Biome> key = picked.unwrapKey().orElse(null);
        if (key == null) return null;
        if (key == Biomes.STONY_SHORE) return stonyShore(quartX, quartZ, sampler);
        return pickKey(key, quartX, quartZ, sampler);
    }

    /**
     * Stony shore only where the coast is actually rugged (cliffs, rocky slopes). A flat low coast becomes a beach
     * (snowy beach in Frozen, sand in Dry), raised flat coast land (most of a small island) becomes the group's normal
     * land biome. (The climate gives stony shore to a whole coast band, so it used to cover most islands.)
     */
    private static ResourceKey<Biome> stonyShore(int quartX, int quartZ, Climate.Sampler sampler) {
        Column c = column(quartX, quartZ, sampler);
        // under water: the sea, not a drowned stony shore (FloodedLand leaves stony shores alone)
        if (c.surface < STONY_UNDERWATER) return FloodedLand.oceanFor(c.t);
        // rugged AND right at the waterline: keep the stony shore, as a thin rocky strip only. Rugged coast higher up
        // is the group's normal land (cliff tops are forest / mangrove / dark forest, not a huge stony shore)
        if (c.slope >= STONY_SLOPE && c.surface < STONY_MAX) return null;
        int group = group(c, quartX, quartZ, sampler);
        if (c.surface >= COAST_LAND || c.slope >= STONY_SLOPE) {
            ResourceKey<Biome> base = switch (group) {
                case MeowskiBiomeBuilder.FROZEN -> Biomes.SNOWY_PLAINS;
                case MeowskiBiomeBuilder.TROPICAL -> Biomes.JUNGLE;
                case MeowskiBiomeBuilder.DRY -> Biomes.DESERT;
                case MeowskiBiomeBuilder.SWAMPS -> Biomes.SWAMP;
                default -> Biomes.PLAINS;
            };
            ResourceKey<Biome> land = pickKey(base, quartX, quartZ, sampler);
            return land != null ? land : base;
        }
        return switch (group) {
            case MeowskiBiomeBuilder.FROZEN -> Biomes.SNOWY_BEACH;
            default -> Biomes.BEACH; // v7: sand beaches on the Dry continents too
        };
    }

    private static ResourceKey<Biome> pickKey(ResourceKey<Biome> key, int quartX, int quartZ, Climate.Sampler sampler) {
        boolean mountain = MOUNTAIN.contains(key);
        if (!mountain && !MIX_LAND.contains(key) && !FROZEN_LAND.contains(key) && !TROPICAL_LAND.contains(key)
                && !SWAMP_LAND.contains(key)
                && !DRY_LAND.contains(key)) return null;

        Column c = column(quartX, quartZ, sampler);
        int group = group(c, quartX, quartZ, sampler);
        double shift = lineShift(group, c.t);
        double y = c.surface + SNOW_WOBBLE * c.wobble;          // snow + peak lines: small wobble
        // birch / taiga / meadow lines: wobble (clumps) + a slow step: over big areas a whole zone sits a bit lower or
        // higher, so e.g. the forest reaches further up a mountain on one side and the taiga steps down on another
        double yz = c.smooth + ZONE_WOBBLE * c.wobble + ZONE_STEP * c.patch4;
        double yl = c.smooth + LOW_WOBBLE * c.wobble;           // lowland line: small wobble
        // a real mountain: steep at the wide scale, or high on average, or this spot is itself above the peak line, or
        // it is a summit standing well above its surroundings (a peak top: its ring is all lower, so slope and average
        // alone missed it and the top of jagged peaks turned into meadow)
        boolean realMountain = c.slope >= MOUNTAIN_SLOPE || c.smooth >= PEAK_MIN + shift || c.surface >= PEAK_MIN + shift
                || c.surface - c.smooth >= SUMMIT;
        boolean steep = c.slope >= STEEP && c.smooth >= LOW_MAX;

        switch (group) {
            case MeowskiBiomeBuilder.MIX -> {
                // v13: DRY_LAND too: the hot + dry edge outside a Dry core gets Dry biomes from the climate grid; here it
                // becomes hot Mix (table rows t 4-5, h 0-1)
                if (!mountain && !MIX_LAND.contains(key) && !DRY_LAND.contains(key)) return null;
                if (realMountain && y >= PEAK_MIN + shift && c.smooth >= PEAK_MIN + shift - PEAK_BASE) return peak(c);
                // above the snow line + a margin it is snow even where flat: a high plateau between peaks must not be meadow
                if (y >= SNOW_MIN + shift + (realMountain ? 0.0 : PLATEAU_SNOW)) return slope(c);
                ResourceKey<Biome>[] cell = TABLE[c.t][c.h];
                if (cell == null) return null;
                int band = yl < LOW_MAX ? 0 : yz < MID_MAX ? 1 : yz < HIGH_MAX + shift ? 2 : 3;
                if (band == 2 && c.smooth < TAIGA_MIN) band = 1; // too low for the taiga family: forest zone
                // v16: warm-only (no taiga / pine / meadow / windswept) just for hot Mix next to a Dry region.
                // 2026-12-05 (user: normal forest grew way above the pine / spruce forests, ~Y240-270 near Dry): only
                // the low and mid bands. Mountains near Dry do get that high, and WARM had forest on the high and
                // alpine bands, so forest sat above taiga. Higher up now: taiga family -> meadow -> snow as everywhere.
                boolean warmOnly = band <= 1 && c.t >= 4 && WARM[c.h] != null && DryBiomes.dryX(
                        QuartPos.toBlock(quartX), QuartPos.toBlock(quartZ), sampler) > NEAR_DRY;
                if (warmOnly) cell = WARM[c.h];
                // steep mountain sides up in the taiga / meadow heights: no normal forest can hold on there →
                // windswept forest (taiga height, in patches) and windswept hills, one family with the meadow above.
                // Lower down (birch / forest heights) steep ground keeps its normal biome.
                if (steep && band >= 2 && !warmOnly) {
                    return band == 2 && c.patch3 > -0.2 ? Biomes.WINDSWEPT_FOREST : Biomes.WINDSWEPT_HILLS;
                }
                // open corridors: where the lowland is plains, now and then (big patches) the forest zone above it
                // stays open too, so plains run up and meet the meadow above (plains → plains → meadow → meadow)
                if (c.patch3 > MEADOW_CORRIDOR && (band == 1 || band == 2)
                        && (cell[0] == Biomes.PLAINS || cell[0] == Biomes.SUNFLOWER_PLAINS)) {
                    return band == 1 || warmOnly ? cell[0] : Biomes.MEADOW; // v16: near Dry stays plains, no meadow
                }
                ResourceKey<Biome> variant = c.variant ? cell[band + 4] : null;
                ResourceKey<Biome> result = variant != null ? variant : cell[band];
                // middle zone: birch and normal forest share it in big patches instead of birch everywhere
                if (band == 1 && c.patch > 0 && (result == Biomes.BIRCH_FOREST || result == Biomes.OLD_GROWTH_BIRCH_FOREST)) {
                    return Biomes.FOREST;
                }
                // high zone: one taiga family (taiga, pine forest, old growth taiga) in big patches
                if (band == 2 && result == Biomes.TAIGA) return taigaFamily(c);
                // lowland forest family: dark forest in big patches inside the lowland forests (cool to hot rows), not
                // only in the cool damp cells (that land is mostly high, so it ended up only on low islands / coasts)
                if (band == 0 && c.t >= 2 && c.patch2 > DARK_FOREST_PATCH
                        && (result == Biomes.FOREST || result == Biomes.FLOWER_FOREST)) return Biomes.DARK_FOREST;
                return result;
            }
            case MeowskiBiomeBuilder.SWAMPS -> {
                if (!mountain && !SWAMP_LAND.contains(key) && !MIX_LAND.contains(key)) return null;
                if (realMountain && y >= PEAK_MIN + shift && c.smooth >= PEAK_MIN + shift - PEAK_BASE) return peak(c);
                // above the snow line + a margin it is snow even where flat: a high plateau between peaks must not be meadow
                if (y >= SNOW_MIN + shift + (realMountain ? 0.0 : PLATEAU_SNOW)) return slope(c);
                // forest fringe: the thin outer edge of every swamp region (depth into it, written into humidity) is
                // forest / dark forest. Gives swamps a natural wooded edge and turns the 30-50-block swamp specks that
                // form where a swamp region's edge meets the Dry gap or a Tropical edge into part of that forest.
                boolean fringe = c.humidity < SWAMP_FRINGE;
                // the region decides, not the terrain slot: all its low ground is swamp (mangroves along the sea,
                // swamp inland), its higher ground forest / dark forest in big patches, taiga on real highlands
                if (yl < SWAMP_MAX && !fringe) {
                    double coast = c.continentalness + MANGROVE_WOBBLE * c.patch;
                    return coast < MANGROVE_COAST ? Biomes.MANGROVE_SWAMP : Biomes.SWAMP;
                }
                if (yz >= HIGH_MAX + shift) return Biomes.MEADOW;
                if (yz >= MID_MAX && c.smooth >= TAIGA_MIN) return taigaFamily(c);
                return c.patch > 0 ? Biomes.DARK_FOREST : Biomes.FOREST;
            }
            case MeowskiBiomeBuilder.FROZEN -> {
                if (!mountain && !FROZEN_LAND.contains(key)) return null;
                if (realMountain && y >= PEAK_MIN + shift && c.smooth >= PEAK_MIN + shift - PEAK_BASE) return peak(c);
                if (realMountain && y >= SNOW_MIN + shift) return slope(c);
                if (steep) return Biomes.SNOWY_SLOPES; // big steep cold mountain sides
                // rings by depth into the cold: snowy taiga at the edge, snowy plains inside, ice spikes deep inside
                double depth = -0.45 - c.temperature;
                if (depth < FROZEN_TAIGA_DEPTH) return Biomes.SNOWY_TAIGA;
                if (depth > FROZEN_SPIKES_DEPTH && c.patch > PATCH_RARE) return Biomes.ICE_SPIKES;
                return Biomes.SNOWY_PLAINS;
            }
            case MeowskiBiomeBuilder.TROPICAL -> {
                if (!mountain && !TROPICAL_LAND.contains(key)) return null;
                if (realMountain && y >= PEAK_MIN + shift && c.smooth >= PEAK_MIN + shift - PEAK_BASE) return peak(c);
                // rings by depth into the region (written into humidity): sparse jungle at the edge, jungle inside,
                // bamboo jungle patches deep inside
                double depth = c.humidity - 0.31;
                if (depth < TROPICAL_SPARSE_DEPTH) return Biomes.SPARSE_JUNGLE;
                if (depth > TROPICAL_BAMBOO_DEPTH && c.patch > PATCH_RARE) return Biomes.BAMBOO_JUNGLE;
                return Biomes.JUNGLE;
            }
            case MeowskiBiomeBuilder.DRY -> {
                // v15g: the region kind + the climate pick the family (DryBiomes.slice), the real ground the biome:
                //   badlands region: badlands everywhere (plateau, buttes, canyon floors, the floor round the buttes);
                //     wooded badlands on the plateau tops of its less dry side (humidity above ARID_H)
                //   savanna-desert region, desert side: desert (flat)
                //   savanna-desert region, savanna side: savanna; savanna plateau on highland (smoothed >= Y115);
                //     windswept savanna on the mountains (>= Y155) and steep high slopes
                int side = DryBiomes.slice(quartX, quartZ, sampler);
                if (side == DryBiomes.BADLANDS) {
                    // v19c (user: wooded badlands everywhere on top felt unnatural): only on the raised hills
                    if (c.surface >= WOODED_BADLANDS_Y) return Biomes.WOODED_BADLANDS;
                    return Biomes.BADLANDS;
                }
                // v16c (user: desert mostly flat, never up mountains): desert only on low ground; raised ground on the
                // desert side becomes the savanna family below (savanna / plateau / windswept by height)
                if (side == DryBiomes.DESERT && c.smooth < DESERT_MAX_Y && c.surface < DESERT_MAX_Y + 12) return Biomes.DESERT;
                if (c.surface >= SAVANNA_WINDSWEPT_Y || (steep && c.smooth >= SAVANNA_PLATEAU_Y)) return Biomes.WINDSWEPT_SAVANNA;
                if (c.smooth >= SAVANNA_PLATEAU_Y) return Biomes.SAVANNA_PLATEAU;
                return Biomes.SAVANNA;
            }
            default -> {
                return null;
            }
        }
    }

    /** v12b: the group here; Dry comes from DryBiomes (the dry_region noise), not from the climate cell, and a
     *  climate cell that says Dry outside a Dry region counts as Mix. */
    private static int group(Column c, int quartX, int quartZ, Climate.Sampler sampler) {
        if (DryBiomes.slice(quartX, quartZ, sampler) >= 0) return MeowskiBiomeBuilder.DRY;
        int g = MeowskiBiomeBuilder.group(c.t, c.h);
        return g == MeowskiBiomeBuilder.DRY ? MeowskiBiomeBuilder.MIX : g;
    }

    /** How far the tree / snow / peak lines sit below warm Mix's: lower in the cold, a bit higher in the heat. */
    private static double lineShift(int group, int t) {
        if (group == MeowskiBiomeBuilder.FROZEN) return -45.0;
        return switch (t) {
            case 0, 1 -> -25.0; // cold
            case 2 -> -10.0;    // cool
            case 3 -> 0.0;      // warm
            default -> 10.0;    // hot
        };
    }

    /**
     * The high forest zone's family, in big patches: pine forest, taiga, and old growth taiga (spruce in the damp /
     * wet columns, pine in the drier ones). Old growth only ever appears here, next to its family, never as a small
     * patch inside a normal forest.
     */
    private static ResourceKey<Biome> taigaFamily(Column c) {
        if (c.patch2 > 0.15) return ModBiomes.PINE_FOREST;
        if (c.patch2 < -0.3 && c.smooth >= OLD_GROWTH_MIN) return c.h >= 3 ? Biomes.OLD_GROWTH_SPRUCE_TAIGA : Biomes.OLD_GROWTH_PINE_TAIGA;
        return Biomes.TAIGA;
    }

    /** Debug line for /climate: the values the zone choice uses here. */
    public static String debug(int quartX, int quartZ, Climate.Sampler sampler) {
        Column c = column(quartX, quartZ, sampler);
        return String.format(java.util.Locale.ROOT, "smoothY=%.0f slope=%.2f%s%s", c.smooth, c.slope,
                c.slope >= STEEP && c.smooth >= LOW_MAX ? " STEEP" : "",
                c.slope >= MOUNTAIN_SLOPE ? " mountain" : "");
    }

    private static ResourceKey<Biome> peak(Column c) {
        return c.variant ? Biomes.FROZEN_PEAKS : Biomes.JAGGED_PEAKS;
    }

    /** Snow zone: snowy slopes, with grove (snowy spruce forest) in big patches, more of it where it's wetter. */
    private static ResourceKey<Biome> slope(Column c) {
        return c.patch2 > (c.h >= 3 ? -0.15 : 0.25) ? Biomes.GROVE : Biomes.SNOWY_SLOPES;
    }

    private static Column column(int quartX, int quartZ, Climate.Sampler sampler) {
        long key = ((long) quartX << 32) | (quartZ & 0xFFFFFFFFL);
        Long2ObjectLinkedOpenHashMap<Column> cache = CACHE.get();
        Column c = cache.get(key);
        if (c != null) return c;

        DensityFunction.SinglePointContext at = new DensityFunction.SinglePointContext(
                QuartPos.toBlock(quartX), 0, QuartPos.toBlock(quartZ));
        float temperature = (float) sampler.temperature().compute(at);
        float humidity = (float) sampler.humidity().compute(at);
        float continentalness = (float) sampler.continentalness().compute(at);
        int bx = QuartPos.toBlock(quartX), bz = QuartPos.toBlock(quartZ);
        boolean variant = ZoneWobble.patch(bx - 40_000, bz + 40_000, sampler) >= 0.0;
        double surface = FloodedLand.estimatedSurface(quartX, quartZ, sampler);
        double wobble = ZoneWobble.at(bx, bz, sampler);
        double patch = ZoneWobble.patch(bx, bz, sampler);
        double patch2 = ZoneWobble.patch(bx + 40_000, bz - 40_000, sampler);
        double patch3 = ZoneWobble.patch(bx + 80_000, bz + 80_000, sampler);
        double patch4 = ZoneWobble.patch(bx - 80_000, bz - 80_000, sampler);
        double[] ring = smooth(quartX, quartZ, surface, sampler);
        c = new Column(MeowskiBiomeBuilder.temperatureIndex(temperature), MeowskiBiomeBuilder.humidityIndex(humidity),
                temperature, humidity, continentalness,
                variant, surface, ring[0], ring[1], wobble, patch, patch2, patch3, patch4);
        if (cache.size() >= CACHE_SIZE) cache.removeFirst();
        cache.put(key, c);
        return c;
    }

    /** How far around (in quarts, 24 = 96 blocks) the ground height is averaged for the zone lines. */
    private static final int SMOOTH_RADIUS = 24;

    /**
     * The ground height averaged over ~200 blocks (this spot + 8 spots on a ring 96 blocks out). The forest / taiga /
     * meadow lines use this, so a small steep hill doesn't get cut into plains, birch, taiga and meadow: only real
     * uplands and mountain flanks (which lift the average too) change zone. On an even slope the average is the same
     * as the real height, so mountains still get their zones.
     */
    private static double[] smooth(int quartX, int quartZ, double surface, Climate.Sampler sampler) {
        double sum = surface;
        int r = SMOOTH_RADIUS, d = (int) Math.round(SMOOTH_RADIUS * 0.7071);
        int[][] ring = {{r, 0}, {-r, 0}, {0, r}, {0, -r}, {d, d}, {d, -d}, {-d, d}, {-d, -d}};
        double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE; // ring only: a summit itself isn't a "steep side"
        for (int[] o : ring) {
            double s = FloodedLand.estimatedSurface(quartX + o[0], quartZ + o[1], sampler);
            sum += s;
            // the sea floor counts as sea level: a coast dropping into the ocean is not a "steep mountain side"
            double land = Math.max(s, 63.0);
            lo = Math.min(lo, land);
            hi = Math.max(hi, land);
        }
        // slope: height difference across the ring (192 blocks wide); max - min, so it doesn't matter which way it faces
        return new double[]{sum / 9.0, (hi - lo) / (2.0 * QuartPos.toBlock(SMOOTH_RADIUS))};
    }

    private static void cell(int t, int h, ResourceKey<Biome> low, ResourceKey<Biome> mid, ResourceKey<Biome> high,
                             ResourceKey<Biome> alpine, ResourceKey<Biome> lowV, ResourceKey<Biome> midV,
                             ResourceKey<Biome> highV, ResourceKey<Biome> alpineV) {
        @SuppressWarnings("unchecked")
        ResourceKey<Biome>[] row = new ResourceKey[]{low, mid, high, alpine, lowV, midV, highV, alpineV};
        TABLE[t][h] = row;
    }
}
