import java.nio.file.*;
import java.util.*;

/**
 * Generates Meowski's climate density functions (data/meowskis/worldgen/density_function/climate/*), the border
 * mountain functions (border/*) and the two Lithostitched wrappers that swap the climate in for
 * minecraft:overworld/temperature + vegetation.
 * Run: java tools/GenClimate.java src/main/resources/data/meowskis
 * <p>
 * Model v4 (tuned with the noise simulator, scratch Sim5.java):
 * <ul>
 *   <li>Base climate T / H: Tectonic's temperature / vegetation noise (single octave, scale 0.12, x1.9).</li>
 *   <li>Regions are decided by smooth "region coordinates" and a HARD cut at 0 (range_choice), so a region is one clean
 *       blob with a clean edge: no ramps, no half-pushed climate, no stray specks.
 *       <ul>
 *         <li>dry_x = A - base, tropical_x = -A - base (A = meowskis:aridity). They can never overlap.</li>
 *         <li>base = max(0.12, 0.4 - 0.4 T) + 3 max(0, -0.1 - T): no Dry / Tropical in cold climates, so there is
 *             always Mix between them and Frozen.</li>
 *         <li>wet_x = W + ... (W = meowskis:wetland), never within 0.15 of a Dry region.</li>
 *       </ul></li>
 *   <li>Inside a region the climate is SET to that group's cells, and the depth into the region is written into it
 *       (Dry: humidity -0.11 at the edge, drier deeper in; Tropical: humidity 0.31 at the edge, wetter deeper in), so
 *       ElevationBiomes can lay out savanna -> desert, sparse jungle -> jungle in rings.</li>
 *   <li>Outside the regions: temperature is capped below "hot" and warm spots are kept below "wet", so Dry, Tropical
 *       and Swamps only exist inside their regions.</li>
 *   <li>Border mountains: a range along every Dry / Tropical / Frozen edge, straddling it (half width 0.12 / 0.14
 *       inside, 0.09 / 0.12 outside), so Mix gets its half of every border range.</li>
 *   <li>Inland ranges (border/ranges): ~350-block-wide ridges winding for thousands of blocks along the zero line of
 *       meowskis:ranges, only where meowskis:range_mask is high (~14% of land), never in Swamps. Every group gets them.</li>
 *   <li>Outside the regions, hot is only capped where humidity is arid / dry, so the hot Mix cells exist again.</li>
 * </ul>
 */
public class GenClimate {
    /** v16d (2026-11-30): the game's climate rebuilt from plain vanilla parts, exactly the tree /climate logs
     *  (ShiftedNoise xz 0.067 of minecraft:temperature / vegetation, x 2.2 = run/config/tectonic.json's
     *  temperature / vegetation scale + multiplier). Reading tectonic:__constants/noise/* (a tectonic:config_noise)
     *  from inside our wrappers did NOT work: every terrain mask on dry_x (edge cap, desert squash, savanna cap) was
     *  dead, so Mix mountains (Y230-275, forest + snowy slopes) stood right at Dry edges with dry_x -0.01..-0.03.
     *  If tectonic.json's climate scale / multiplier ever change, change CLIMATE_SCALE / CLIMATE_MUL too. */
    // 2026-12-05 (user: Frozen 20k away, keep Frozen / Tropical / Dry within 10k): 0.067 / 2.2 -> 0.09 / 2.6, regions
    // ~75% of the old size; sim GroupReach (scratch climsim): typical distance Frozen ~1.9k, Tropical ~3.5k, Dry ~5.4k
    static final double CLIMATE_SCALE = 0.09, CLIMATE_MUL = 2.6;
    static final String T = climateNoise("minecraft:temperature"), H = climateNoise("minecraft:vegetation");

    static String climateNoise(String noise) {
        return "{\"type\": \"minecraft:mul\", \"argument1\": " + c(CLIMATE_MUL) + ", \"argument2\": "
                + "{\"type\": \"minecraft:shifted_noise\", \"noise\": \"" + noise + "\", \"xz_scale\": " + c(CLIMATE_SCALE)
                + ", \"y_scale\": 0.0, \"shift_x\": \"minecraft:shift_x\", \"shift_y\": 0.0, \"shift_z\": \"minecraft:shift_z\"}}";
    }
    static final double WET_C = 0.18;
    /** Badlands plateau / canyons fade in over this Dry depth range: a long, gentle rise out of the desert (the desert
     *  ends at 0.21, see ElevationBiomes), so the plateau climbs out of the sand instead of starting at a wall. */
    static final double BADLANDS_FROM = 0.12, BADLANDS_FULL = 0.30;
    /** How strongly the badlands ground is pulled to the plateau level (1 = perfectly flat tops). */
    static final double MESA_HILLS = 0.05; // v15e: small bumps only (+-~5 blocks; was 0.25 = rolling hills)
    static final double MESA_PULL = 1.0; // v11: fully flat tops, Tectonic's mountains never stick out of the badlands
    /** Canyon floor level (offset units: -0.45 = ~Y70, just above sea level, so floors are dry valleys, not lakes). */
    /** v19b: a river through the badlands is at most this high (offset; -0.55 = ~Y57, 6 blocks of water). */
    static final double RIVER_BED = -0.55;
    static final double CANYON_FLOOR = -0.47; // v15e: ~Y67, just above the sea (water fills anything below Y63)
    /** Side valleys reach this fraction of the way down to the floor. */
    static final double SIDE_DEPTH = 0.75; // v12: branches go most of the way down
    /** Desert flattening: inside Dry (from the savanna ring inward, fading out where the badlands plateau takes over)
     *  ground above DESERT_LEVEL (offset; -0.3 = ~Y90) is squashed by DESERT_SQUASH, so Tectonic's own mountains don't
     *  make giant sand mountains. Dunes / low ground below the level are untouched. */
    // v15d (user: desert too high, not flat): level -0.3 -> -0.36 (~Y82), squash 0.8 -> 0.95: a Y300 mountain ends ~Y93
    static final double DESERT_FROM = 0.03, DESERT_FULL = 0.08, DESERT_LEVEL = -0.36, DESERT_SQUASH = 0.95;
    /** v6.17 deeper big rivers (Create Aeronautics boats): Tectonic's river channels (ridges_folded near 0) are dug
     *  RIVER_DEEPEN deeper at the centre (offset units, 0.1 = ~13 blocks: bed ~Y51 -> ~Y38), fading out by
     *  RIVER_HALF (the channel edge, about where the water ends), so the banks stay. Only where the ground is already
     *  river-valley low (Tectonic offset at or below RIVER_LOW, fading out by RIVER_HIGH), so ridges under mountains
     *  (underground rivers) are not trenched, and only on land. */
    // 2026-12-05: 0.07 was tried (user: rivers too deep) and REVERTED: Tectonic's underground rivers (water ~Y63, pillars +
    // roof) follow the same paths; only a ~15-block-deep surface river cuts through them, shallower ones left pillars,
    // roof bits and flooded tunnels under plains / forests / taiga along every river
    // v21 (2026-12-06): underground rivers are OFF now (TectonicConfigPatcher), so no 15-block trench is needed: 0.07 = ~9
    // blocks deeper in the middle, smooth up to the banks
    static final double RIVER_DEEPEN = 0.07, RIVER_HALF = 0.1, RIVER_LOW = -0.5, RIVER_HIGH = -0.4;
    /** v6.20: world 82 scan showed big Tectonic rivers (100+ wide, flat bed Y54) NOT deepened. Likely cause: the land
     *  mask needed raw_continents >= 0, but Tectonic land starts at ~-0.155 and big rivers widen out across that coastal
     *  lowland. Now only real sea (< RIVER_SEA) is excluded; the channel covers the whole flat bed (full depth to
     *  ridges 0.05, 0 at RIVER_HALF 0.1 = about the water edge); 0.12 = ~15 blocks (bed Y54 -> ~Y39). */
    // 2026-12-05: -0.26 was tried (river channels through the shelf for boats) and REVERTED the same day: it dug low
    // "rivers" along the coast band between beach and ocean
    static final double RIVER_SEA_FROM = -0.2, RIVER_SEA = -0.155;
    /** v20: river half widths in blocks (water edge is ~2-3 blocks further out: 40-60 wide water, measured) and the bed (offset; -0.6 = ~Y50, 13 blocks of water). */
    static final double RIVER_MIN_HALF = 20, RIVER_MAX_HALF = 26, RIVER_BED_CENTER = -0.6;
    static final double RIVER_SHAPE_LOW = -0.42, RIVER_SHAPE_HIGH = -0.3;
    /** Inland ranges: ridge half width (in noise units). v6.16b: no on/off mask any more, ranges everywhere
     *  except Swamps / Dry (user: 800-2000 between ranges; the mask made 3k+ empty areas). */
    static final double RIDGE_W = 0.22;
    /** v6.16: range / pass noises are sampled at 1 / RANGE_SIZE (not SIZE). Scratch sim/Cross.java (narrowest lowland
     *  crossing between range cores; user wants 800-2000): median ~1.25k, ~74% within 800-2000, ~18% under, ~8% over; cores ~27% of land. */
    static final double RANGE_SIZE = 0.85;
    /** Mountain lift at full strength (offset units, 1 = 128 blocks): low ranges / normal ranges. */
    static final double LOW_LIFT = 0.75, HIGH_LIFT = 2.35; // v6.18: 1.9 -> 2.1; v16 (2026-11-30, user: taller, max ~420): 2.35
    /** Highest terrain offset the lift may reach (v6.18: 2.05 -> 2.15 = ground ~Y403; jagged peak tips go ~15-20 above,
     *  so the highest summits reach ~Y420 (user: mountains up to ~420), still under max_y 448). */
    static final double MAX_OFFSET = 2.15;
    /** v6.15: how much bigger groups and mountain ranges are than the v6.14 layout (region / range noises are sampled
     *  at 1 / SIZE). Rings inside groups and border ranges grow with it, since they're measured in noise units. */
    static final double SIZE = 3.0;
    /** v13 (2026-11-29): the game's climate is Tectonic's own (our climate wrappers on minecraft:overworld/temperature
     *  and vegetation never took effect: /climate's function tree = Tectonic noise x 2.2 + 0 + 0 + 0). The user chose
     *  to keep it, so Dry simply follows it like every other group: Dry = the hot + dry core of the climate,
     *  dry_x = min(T - DRY_T, DRY_H - H) > 0 (T / H = Tectonic's climate constants, exactly what the biome code
     *  reads). The milder hot + dry edge is hot Mix. Hot + dry can't touch Frozen (temperature changes gradually).
     *  Sim (scratch drysim3/DrySim3, 3 seeds, 120k x 120k): 8.5% of the map, regions ~6.7k across (p10 1.8k,
     *  p90 12k), nearest Dry from a random spot p50 ~5.3k (p90 11k). dry_x: 0.1 = ~740 blocks. */
    static final double DRY_T = 0.35, DRY_H = -0.30; // 2026-12-05: back to 0.35 / -0.30 (user: Dry too rare, must be within 10k). Before: v15h (user: Dry a bit too common): was 0.35 / -0.3 (8.5 % of the map); sim DrySim3: 6.3 %, regions ~6.2k, nearest p50 ~6k
    /** v15 (user: "let them generate however they want, only shape them"): no forced zones. Inside a Dry region the
     *  climate picks the side: humidity below ARID_H = the arid side (desert / badlands), above = savanna. Sim
     *  (drysim3/DrySim5): arid side ~45 % of a region on average, 0-89 % per region (some regions all savanna).
     *  On the arid side: a badlands area (dry_kind > 0) is the Colorado plateau all over (buttes at its edges,
     *  plateau, canyons); a desert area is flat. Must match DryBiomes.ARID_H. */
    static final double ARID_H = -0.5;
    /** v15g (user: badlands is its own thing, savanna + desert belong together): the very slow dry_kind noise (-13)
     *  makes a whole Dry region a BADLANDS region (> 0: plateau + canyons all over, wooded badlands on its less dry
     *  side) or a SAVANNA-DESERT region (savanna side + flat desert). Must match DryBiomes (KIND_EDGE too). */
    static final double KIND_EDGE = 0.015; // v15f: sharp (0.12 on the slow -13 noise = 1-2k of flat "desert" round every badlands)
    /** Savanna keeps Tectonic's terrain, only its mountains are capped: above SAV_CAP_LEVEL (offset 0.55 = ~Y197)
     *  squashed by SAV_CAP_SQUASH, so they top out ~Y200-240 (user: savanna mountains max ~Y180-260). */
    static final double SAV_CAP_LEVEL = 0.0, SAV_CAP_SQUASH = 0.85; // v15h (user: savanna plateau became mountains): was 0.55 (~Y197) / 0.7; now ~Y127, a Y300 mountain ends ~Y153
    /** v15e: the cap in the strip just outside a Dry region (offset 0.2 = ~Y153). */
    static final double EDGE_LEVEL = 0.2, EDGE_SQUASH = 0.9;
    static Path dir;

    public static void main(String[] a) throws Exception {
        Path root = Path.of(a[0]);
        Path noise = root.resolve("worldgen/noise");
        // wetland: only used by wet_x (no inland ranges in the wet regions); aridity / dry_region are gone (v13)
        Files.deleteIfExists(noise.resolve("aridity.json"));
        Files.deleteIfExists(noise.resolve("dry_region.json"));
        Files.writeString(noise.resolve("wetland.json"), "{\n  \"firstOctave\": -12,\n  \"amplitudes\": [1.0, 0.1]\n}\n");
        // Dry biome split noise (the v7 / v8 continent noises are gone)
        Files.deleteIfExists(noise.resolve("dry_continent.json"));
        Files.deleteIfExists(noise.resolve("dry_land.json"));
        Files.deleteIfExists(noise.resolve("dry_hills.json"));
        // v12: areas up to ~1200 blocks (was -8: ~300-600); the region noise is Dry's own now
        // v15: no zone noises any more (the climate + the ground decide)
        for (String old : new String[]{"dry_split", "dry_wobble", "dry_bias", "savanna_mtn", "savanna_ridge"})
            Files.deleteIfExists(noise.resolve(old + ".json"));
        Files.writeString(noise.resolve("buttes.json"), "{\n  \"firstOctave\": -7,\n  \"amplitudes\": [1.0, 0.5]\n}\n");
        Files.writeString(noise.resolve("mesa_hills.json"), "{\n  \"firstOctave\": -8,\n  \"amplitudes\": [1.0, 0.5, 0.25]\n}\n");
        Files.writeString(noise.resolve("dry_kind.json"), "{\n  \"firstOctave\": -13,\n  \"amplitudes\": [1.0]\n}\n");
        Files.writeString(noise.resolve("ranges.json"), "{\n  \"firstOctave\": -11,\n  \"amplitudes\": [1.0]\n}\n");
        Files.writeString(noise.resolve("range_mask.json"), "{\n  \"firstOctave\": -12,\n  \"amplitudes\": [1.0]\n}\n");
        Files.writeString(noise.resolve("ranges_frozen.json"), "{\n  \"firstOctave\": -11,\n  \"amplitudes\": [1.0]\n}\n");
        Files.writeString(noise.resolve("range_height.json"), "{\n  \"firstOctave\": -11,\n  \"amplitudes\": [1.0]\n}\n");
        Files.writeString(noise.resolve("range_pass.json"), "{\n  \"firstOctave\": -9,\n  \"amplitudes\": [1.0]\n}\n");
        // v12: denser, narrower canyons (main -9: every ~250-400 blocks, ~100 rim to rim; side -8: ~30 wide branches)
        for (String[] n : new String[][]{{"canyon_main", "-9", "[1.0, 0.45]"}, {"canyon_side", "-8", "[1.0, 0.3]"},
                {"canyon_width", "-9", "[1.0, 0.5]"} /* v19c: -10 -> -9, width changes every few hundred blocks */, {"canyon_depth", "-10", "[1.0]"}, {"mesa_height", "-10", "[1.0]"},
                // v19b badlands: small gullies off the side canyons, open basins (Monument-Valley floors with buttes)
                {"canyon_gully", "-7", "[1.0, 0.3]"}, {"canyon_basin", "-9", "[1.0, 0.4]"},
                // v19c: raised hilly zones on the plateau, where wooded badlands grows (ElevationBiomes WOODED_BADLANDS_Y)
                {"wooded_hills", "-9", "[1.0, 0.3]"},
                // v20: river width (40-60 blocks), changes slowly along a river
                {"river_width", "-9", "[1.0]"}}) {
            Files.writeString(noise.resolve(n[0] + ".json"), "{\n  \"firstOctave\": " + n[1] + ",\n  \"amplitudes\": " + n[2] + "\n}\n");
        }

        // ---- climate -----------------------------------------------------------------------------------------
        dir = clean(root.resolve("worldgen/density_function/climate"));
        String W = big("meowskis:wetland");
        // v13: Dry = the hot + dry core of the game's (Tectonic's) climate; DryBiomes.dryX computes the same in Java
        def("dry_x", min(sub(T, c(DRY_T)), sub(c(DRY_H), H)));
        // v15: the arid side of a Dry region (desert / badlands), 1 = arid .. 0 = savanna, soft over +-0.05 humidity
        def("arid", ramp(H, ARID_H + 0.05, ARID_H - 0.05));
        // v15g: 1 = a badlands region, 0 = a savanna-desert region (sharp)
        def("badlands_kind", ramp(noise("meowskis:dry_kind"), 0.0, KIND_EDGE));
        // wet_x: only for the inland ranges (none in wet lowland); unchanged from before
        def("wet_x", min(
                add(add(add(W, mul(0.4, T)), mul(-0.4, max(c(0), add(T, c(-0.1))))),
                        add(c(-WET_C), mul(-3, max(c(0), add(c(-0.15), mul(-1, T)))))),
                add(mul(-1, ref("dry_x")), c(-0.15))));
        String dx = ref("dry_x"), wx = ref("wet_x");

        // ---- mountain ranges ----------------------------------------------------------------------------------
        // v6.16: the border ranges along Dry / Tropical / Frozen edges were removed (meant to separate Dry from Mix,
        // never worked). Only the inland ranges are left.
        dir = clean(root.resolve("worldgen/density_function/border"));
        // inland ranges, in every group but Swamps: long winding ridges along the zero line of a slow noise,
        // everywhere (v6.16b: the on/off mask was removed so there are no huge empty areas)
        // Frozen (Scandinavian look): ranges are always switched on there, plus a second set of ridges
        String frozen = ramp(T, -0.45, -0.55);
        def("ranges", mul(edge(range("meowskis:ranges"), RIDGE_W, RIDGE_W),
                // never in Swamps or Dry (v11: a range ends well before a Dry edge, so Dry never sits on a range's slope)
                // v15c: ranges end ~1-2k before a Dry region (a range slope used to reach into it: savanna / badlands on mountains)
                mul(ramp(wx, 0.0, -0.08), ramp(dx, -0.12, -0.25))));
        def("ranges_frozen", mul(edge(range("meowskis:ranges_frozen"), RIDGE_W, RIDGE_W), frozen));
        def("mountain", max(q("meowskis:border/ranges"), q("meowskis:border/ranges_frozen")));

        // ---- mountain lift: raises the ground inside the ranges directly (Tectonic's own response to the erosion
        // push alone gave only hills). lift = shape(strength) x height x passes x land, in offset units (1 = 128 blocks).
        //   shape:  gentle foothills, steep core (0 -> 0.15 at 0.35 -> 0.6 at 0.7 -> 1)
        //   height: per range, slow noise: low ranges +LOW_LIFT (~Y200-280), normal ranges +HIGH_LIFT (~Y380+)
        //   passes: along a range it dips to ~55% now and then (walkable passes between peak groups)
        //   land:   0 in the sea, so ranges don't stand up out of the ocean
        def("lift", mul(mul(mul(
                        // v16e (user: peaks consistently tall): the core reaches full height sooner (was 0.6 at 0.7)
                        spline(q("meowskis:border/mountain"), new double[][]{{0, 0, 0}, {0.35, 0.18, 1.0}, {0.62, 0.75, 1.6}, {0.85, 1, 0.3}, {1, 1, 0}}),
                        spline(range("meowskis:range_height"), new double[][]{{-0.3, LOW_LIFT}, {0.0, HIGH_LIFT}})),
                        spline(range("meowskis:range_pass"), new double[][]{{-0.35, 0.72}, {0.15, 1.0}})), // v16e: passes dip to 72% (was 55%)
                ramp("tectonic:noise/raw_continents", -0.16, 0.0)));

        // ---- badlands canyons (v6.12, "Grand Canyon"): in the Dry core the ground is pulled up to a high plateau
        // (Y~140-170, a few broad levels) and one big winding canyon system is cut into it, down to a fixed floor just
        // above sea level (~Y70), so depth = plateau height above the floor, ~70-100 blocks. The walls are stepped:
        // cliff, bench, cliff, bench, slope, flat floor. Narrower side valleys branch off and go about halfway down.
        //   main: zero line of canyon_main (-10, ~1-2.5k between canyons), ~150-300 rim to rim, ~40 wide floor
        //   side: canyon_side (-9), ~80-120 wide, only in some areas (canyon_depth)
        // "canyons" = 0 on the plateau .. 1 on the floor; the terrain is blended between plateau and floor.
        // by Dry area (dry_split, soft across the cuts), not by depth into the region
        // v11: the plateau starts just inside the Dry edge; savanna / desert flattening already a bit before it, so the
        // edge of a Dry region is never a mountain
        // v15d: flattening is full already at the region edge (was half there: desert on half-flattened hills)
        String onDry = ramp(ref("dry_x"), 0.0, 0.06), onDryFlat = ramp(ref("dry_x"), -0.04, 0.0);
        String landOk = ramp("tectonic:noise/raw_continents", -0.16, 0.0);
        // v15 (climate + ground decide, nothing forced):
        //   arid side (humidity below ARID_H): flat desert on low ground; where Tectonic's own ground is raised, the
        //     Colorado badlands plateau (the plateau / butte step is in badlands(), it needs the raw ground = marker)
        //   savanna side: Tectonic's terrain, only its mountains capped (~Y200-240)
        String arid = ref("arid");
        // v15c: the badlands plateau = a whole badlands area (arid side AND dry_kind > 0), on land. edge = 0 at its
        // border (towards a desert area, the savanna side or the region's edge) .. 1 inside; raw = 1.6 edge - 0.4 +
        // 0.45 buttes, steep step at 0.5: a strip of scattered buttes at the border, then the full plateau.
        // v15f: all three switches sharp (they were 1-2k / ~450 / ~300 blocks wide: badlands shrank to the middle
        // where all three were full, the rest became flat desert). Now plateau almost to the edge, butte strip ~50-150.
        // v15g: a badlands region is plateau on BOTH sides (no humidity switch any more)
        // v19b (2026-12-05, user: finding badlands is like hitting a wall): the edge ramps are wide again (dry_x 0.06 =
        // ~440 blocks, dry_kind 0.05) and the mask is a staircase (three terraces with scattered buttes), so the ground
        // climbs to the plateau in steps over a few hundred blocks instead of one cliff
        String edge = min(ramp(noise("meowskis:dry_kind"), 0.0, 0.05),
                ramp(ref("dry_x"), 0.0, 0.06));
        String raw = add(add(mul(1.3, edge), c(-0.25)), mul(0.3, noise("meowskis:buttes")));
        def("badlands_mask", mul(spline(raw, new double[][]{{0.12, 0}, {0.24, 0.3}, {0.36, 0.34},
                {0.5, 0.62}, {0.62, 0.66}, {0.78, 1}}), landOk));
        // desert flattening on the whole arid side (the low desert, and the floor round the buttes / under the plateau)
        // v15d: full strength already where the desert begins (humidity -0.5; the soft "arid" ramp was only half there)
        // v15e: no land mask (flattening only lowers, so it is safe at the coast; with the mask, coastal mountains
        // stayed tall and became "badlands mountains")
        // v15g: + the whole badlands region (its floor round the buttes; the plateau is pulled up after this)
        def("desert_mask", mul(onDryFlat, max(ramp(H, ARID_H + 0.06, ARID_H), ref("badlands_kind"))));
        // savanna side: mountain cap
        def("savanna_mask", mul(mul(onDryFlat, sub(c(1), arid)), sub(c(1), ref("badlands_kind"))));
        // v15e: Mix bends down to Dry: in a ~1.1k strip outside every Dry region the ground is capped, from no cap
        // (dry_x -0.15) to ~Y153 at the edge, so Dry never sits against a wall of Mix mountains
        def("edge_mask", ramp(ref("dry_x"), -0.15, -0.02));
        // v11: taller mesa (Y~160-195; canyon floors stay at ~Y70, above the sea, so canyons are ~90-125 deep and dry)
        // v14b: + rolling hills on the tops (mesa_hills -8, +-~15-20 blocks), so the plateau is tall hilly ground, not a sheet
        def("mesa_top", add(spline(noise("meowskis:mesa_height"), new double[][]{
                // v15e (user: plateau at a fixed height, canyons ~70 deep): a few broad levels ~Y129-142
                {-0.5, 0.02}, {-0.25, 0.02}, {-0.05, 0.06}, {0.12, 0.06}, {0.3, 0.1}, {0.5, 0.1}, {0.65, 0.12}}),
                add(mul(MESA_HILLS, noise("meowskis:mesa_hills")),
                        // v19c (user: wooded badlands everywhere on a flat top): in some areas (~1/4) the plateau rises
                        // into rolling hills, ~+20 blocks +-13; wooded badlands grows only up there
                        mul(spline(noise("meowskis:wooded_hills"), new double[][]{{0.2, 0}, {0.42, 1}}),
                                add(c(0.16), mul(0.1, noise("meowskis:mesa_hills")))))));
        // v19c (user: canyons ~20 wider, width random): the width factor varies much more (x0.5 = twice as wide,
        // x1.4 = narrower) and changes along a canyon (canyon_width -9)
        String widthF = spline(noise("meowskis:canyon_width"), new double[][]{{-0.45, 0.5}, {0.0, 0.85}, {0.45, 1.4}});
        String mainN = mul(noise("meowskis:canyon_main"), widthF);
        // v12: main canyons ~100 rim to rim (half 0.09 on the -9 noise), ~25 wide floor
        // v19c: floor half 0.02 -> 0.036 (~25 -> ~45 wide floor), rim 0.09 -> 0.11
        String main = stepped(mainN, 0.11, 0.036);
        // v12 branches: side canyons only near a main canyon, shallower the further out (tree-like branching)
        // v19b (user: canyons are just lines, never branching): side canyons reach much further from the main ones
        // (full depth near, still ~half depth far away), small gullies branch off the side canyons, and open basins
        // (wide flat floors with stepped rims and buttes left standing in them) give the canyon land some space
        String near = spline(abs(mainN), new double[][]{{0.15, 1}, {0.6, 0.45}});
        String sideN = mul(noise("meowskis:canyon_side"), widthF);
        String side = mul(mul(c(SIDE_DEPTH), canyon(sideN, 0.075, 0.022)), near); // v19c: wider (was 0.06 / 0.012)
        String gully = mul(mul(c(0.45), canyon(noise("meowskis:canyon_gully"), 0.06, 0.008)),
                spline(abs(sideN), new double[][]{{0.06, 1}, {0.3, 0}}));
        String basin = mul(spline(noise("meowskis:canyon_basin"), new double[][]{
                        {0.22, 0}, {0.28, 0.33}, {0.34, 0.38}, {0.4, 0.72}, {0.44, 0.76}, {0.5, 1}}),
                spline(noise("meowskis:buttes"), new double[][]{{0.45, 1}, {0.55, 0}})); // buttes stand in the basins
        def("canyons", max(max(main, side), max(gully, basin)));

        Path mod = root.resolve("lithostitched/worldgen_modifier");
        // v13: the climate wrappers never took effect and the climate stays Tectonic's: remove them
        Files.deleteIfExists(mod.resolve("climate_temperature.json"));
        Files.deleteIfExists(mod.resolve("climate_vegetation.json"));
        // offset' = max(offset, softcap(offset + lift)): never lowers natural terrain; the soft cap bends the top over
        // to MAX_OFFSET (~Y403 before jagged peaks), so tall ranges don't hit the build limit or get cut flat
        String marker = "{\"type\": \"lithostitched:wrapped_marker\"}";
        String lifted = add(BOUND, mul("meowskis:border/lift", "tectonic:blend_alpha")); // BOUND = the original offset (see below)
        String capped = "{\"type\": \"minecraft:spline\", \"spline\": {\"coordinate\": " + lifted + ", \"points\": ["
                + "{\"location\": -2.0, \"derivative\": 1, \"value\": -2.0}, "
                + "{\"location\": " + c(MAX_OFFSET - 0.5) + ", \"derivative\": 1, \"value\": " + c(MAX_OFFSET - 0.5) + "}, "
                + "{\"location\": " + c(MAX_OFFSET + 0.6) + ", \"derivative\": 0, \"value\": " + c(MAX_OFFSET) + "}]}}"; // v16: +0.3 -> +0.6, gentler bend so the higher lift rounds over instead of going flat
        Files.writeString(mod.resolve("mountain_lift.json"), "{\n  \"type\": \"lithostitched:wrap_density_function\",\n"
                + "  \"target_function\": \"tectonic:terrain_spline/offset/final\",\n  \"wrapper_function\": "
                + "{\"type\": \"minecraft:flat_cache\", \"argument\": {\"type\": \"minecraft:cache_2d\", \"argument\": "
                // 2026-12-05: beach() (v17 D-day slope) removed (user: it made oceans shallow for far too long); Tectonic's own coasts
                + river(badlands(desert(flatten(flatten(bind(marker, m -> max(m, capped)), "meowskis:border/edge_mask", EDGE_LEVEL, EDGE_SQUASH),
                        "meowskis:border/savanna_mask", SAV_CAP_LEVEL, SAV_CAP_SQUASH))), marker)
                + "}}\n}\n");
        // v9: continents_noise.json (the Mix continents) is hand-written again and not touched here; the v7 / v8 Dry
        // land wrapper is gone
        Files.deleteIfExists(mod.resolve("dry_continent_land.json"));
        System.out.println("climate + border functions written");
    }

    static Path clean(Path d) throws Exception {
        Files.createDirectories(d);
        try (var s = Files.list(d)) { for (Path p : s.toList()) Files.delete(p); }
        return d;
    }

    // ---- tiny JSON density-function builders --------------------------------------------------------------------
    static void def(String name, String fn) throws Exception {
        Files.writeString(dir.resolve(name + ".json"),
                "{\"type\": \"minecraft:flat_cache\", \"argument\": {\"type\": \"minecraft:cache_2d\", \"argument\": " + fn + "}}\n");
    }

    static String ref(String name) { return q("meowskis:climate/" + name); }
    static String q(String s) { return s.startsWith("{") || s.startsWith("\"") || isNum(s) ? s : "\"" + s + "\""; }
    static boolean isNum(String s) { try { Double.parseDouble(s); return true; } catch (Exception e) { return false; } }
    static String c(double v) { return String.format(Locale.ROOT, "%s", v); }
    static String two(String type, String x, String y) {
        return "{\"type\": \"minecraft:" + type + "\", \"argument1\": " + q(x) + ", \"argument2\": " + q(y) + "}";
    }
    static String add(String x, String y) { return two("add", x, y); }
    static String mul(String x, String y) { return two("mul", x, y); }
    static String mul(double k, String y) { return two("mul", c(k), y); }
    static String min(String x, String y) { return two("min", x, y); }
    static String max(String x, String y) { return two("max", x, y); }
    static String sub(String x, String y) { return add(x, mul(-1, y)); }
    /** "The value of the nearest enclosing bind" (meowskis:bound, see BindDensityFunctions). */
    static final String BOUND = "{\"type\": \"meowskis:bound\"}";
    /** Computes value ONCE, then body(BOUND). Use whenever a step needs its input more than once: plain JSON would
     *  copy the whole input tree each time, and nested steps multiply the copies (mountain_lift had 65). Never wrap
     *  anything containing BOUND in a cache marker. */
    static String bind(String value, java.util.function.Function<String, String> body) {
        return "{\"type\": \"meowskis:bind\", \"value\": " + q(value) + ", \"body\": " + q(body.apply(BOUND)) + "}";
    }
    static String clamp(String x, double lo, double hi) {
        return max(c(lo), min(x, c(hi))); // (minecraft:clamp can't take a reference as input)
    }
    /** in [lo, hi) -> a, else b */
    static String range(String input, double lo, double hi, String a, String b) {
        return "{\"type\": \"minecraft:range_choice\", \"input\": " + q(input) + ", \"min_inclusive\": " + c(lo)
                + ", \"max_exclusive\": " + c(hi) + ", \"when_in_range\": " + q(a) + ", \"when_out_of_range\": " + q(b) + "}";
    }
    /** region coordinate >= 0 (inside) -> a, else b */
    static String inside(String coord, String a, String b) { return range(coord, 0, 1000, a, b); }
    /** Mountain strength along a region edge: 1 on the edge, 0 at -out (outside) and +in (inside), smooth. */
    static String edge(String coord, double out, double in) {
        return "{\"type\": \"minecraft:spline\", \"spline\": {\"coordinate\": " + q(coord) + ", \"points\": ["
                + "{\"location\": " + c(-out) + ", \"derivative\": 0, \"value\": 0}, "
                + "{\"location\": 0.0, \"derivative\": 0, \"value\": 1}, "
                + "{\"location\": " + c(in) + ", \"derivative\": 0, \"value\": 0}]}}";
    }
    /** Smooth step: 0 at x = from, 1 at x = to (either direction), flat outside. */
    static String ramp(String coord, double from, double to) {
        return "{\"type\": \"minecraft:spline\", \"spline\": {\"coordinate\": " + q(coord) + ", \"points\": ["
                + "{\"location\": " + c(Math.min(from, to)) + ", \"derivative\": 0, \"value\": " + (from < to ? 0 : 1) + "}, "
                + "{\"location\": " + c(Math.max(from, to)) + ", \"derivative\": 0, \"value\": " + (from < to ? 1 : 0) + "}]}}";
    }
    /** Badlands on top of the (lifted) terrain: top = base pulled toward the plateau, then blended down to the canyon
     *  floor by the canyon shape; all scaled by the badlands mask (and Tectonic's blend). */
    static String badlands(String base) {
        // v15c: badlands_mask is the plateau itself (whole badlands areas, buttes at their edges; see main())
        String k = mul("meowskis:border/badlands_mask", "tectonic:blend_alpha");
        // pulled from the ground as it is now (v10: after the Dry land lift; the raw offset there is the sea floor)
        // v19b (2026-12-05, user: badlands must always bow to rivers): along Tectonic's rivers (ridges_folded near 0,
        // the same line the river biome uses) the plateau opens into a wide stepped river canyon down to the floor,
        // and the channel itself goes down to Tectonic's own river bed (at most RIVER_BED), so a river always flows
        // (v20 used a distance in blocks here; v21 is back on the noise)
        // v21: back on Tectonic's river noise (ridges_folded; ~0.06 = the water edge), no distance measuring
        String rel = "tectonic:noise/continent/ridges_folded";
        String valley = smooth(rel, new double[][]{{0.07, 1}, {0.12, 0.75}, {0.17, 0.7}, {0.26, 0.38}, {0.3, 0.33}, {0.4, 0}});
        String core = smooth(rel, new double[][]{{0.03, 1}, {0.07, 0}});
        // result = kc x min(b, RIVER_BED) + (1 - kc) x (plateau with canyons cut in); BOUND is single-level, so b is
        // only used outside the inner bind (a bind's value is computed before its own push)
        String kc = mul(k, core);
        return bind(base, b -> add(mul(kc, min(b, c(RIVER_BED))), mul(sub(c(1), kc),
                bind(add(b, mul(k, mul(MESA_PULL, sub("meowskis:border/mesa_top", b)))),
                        top -> add(top, mul(mul(k, max("meowskis:border/canyons", valley)), sub(c(CANYON_FLOOR), top)))))));
    }
    static String abs(String x) { return "{\"type\": \"minecraft:abs\", \"argument\": " + q(x) + "}"; }
    /** Everything above level squashed inside a mask (offset - k x squash x max(0, offset - level)). */
    static String flatten(String base, String mask, double level, double squash) {
        String k = mul(mask, "tectonic:blend_alpha");
        return bind(base, b -> sub(b, mul(mul(k, c(squash)), max(c(0), sub(b, c(level))))));
    }
    /** Desert: everything above DESERT_LEVEL squashed (offset - k x squash x max(0, offset - level)). */
    /** Big rivers: dig the channel centre down (see RIVER_DEEPEN). */
    static String river(String base, String marker) {
        // v21 (2026-12-06, user: v20 rivers too chaotic / sharp, "let Tectonic generate the rivers"): no more distance
        // measuring. Tectonic makes the river (its valley along the ridge noise zero line, which is smooth: curves of
        // 300+ blocks); we only dig its channel a bit deeper for boats, as a smooth function of the same noise, so the
        // shape follows Tectonic's river exactly. Same mask: lowland, on land, not badlands (own canyon), new chunks.
        String folded = "tectonic:noise/continent/ridges_folded";
        String k = mul(mul(mul(ramp(marker, RIVER_HIGH, RIVER_LOW), ramp("tectonic:noise/raw_continents", RIVER_SEA_FROM, RIVER_SEA)), "tectonic:blend_alpha"),
                sub(c(1), "meowskis:border/badlands_mask"));
        String deep = smooth(folded, new double[][]{{0, RIVER_DEEPEN}, {RIVER_HALF * 0.5, RIVER_DEEPEN * 0.7}, {RIVER_HALF, 0}});
        return sub(base, mul(k, deep));
    }
    /** v17 (2026-12-02, user: "beaches slope down smoothly into the ocean, like D-day"): Tectonic's coast drops from
     *  land to a Y~45 shelf inside a thin continentalness band (-0.195 .. -0.155), so shores are steps / walls. Clamp the
     *  offset between two smooth ramps on raw_continents (offset -0.5 = sea level, 128 blocks per 1.0):
     *  CEILING: land near the sea can't be higher than a gentle beach ramp (Y61 under water, waterline at C -0.17,
     *    Y67 / Y71 / Y80 / Y95 further in), released (no cap) by C 0.2 so inland mountains are untouched.
     *  FLOOR: the sea bed can't drop faster than a gentle shelf (Y59 at C -0.19 down to Y36 at -0.33), released past
     *    -0.38 (deep ocean) and inland past -0.10 (so low land behind the beach, river mouths and swamps keep their
     *    own height). Both fade with blend_alpha (old chunks). Only one copy of base (it is a huge tree). */
    static String beach(String base) {
        String C = "tectonic:noise/raw_continents";
        String loose = mul(c(10), sub(c(1), "tectonic:blend_alpha"));
        String ceil = spline(C, new double[][]{
                {-0.46, 4}, {-0.42, -0.52}, {-0.19, -0.52},
                // 2026-12-05 (user: shelf good, only the beach a bit steeper): land part rises faster from the waterline:
                // Y67 at C -0.14 (was 66), Y71 at -0.11 (was 69), Y79 at -0.06 (was 76); waterline and inland unchanged
                {-0.17, -0.497, 0.9}, {-0.14, -0.472, 0.95}, {-0.11, -0.44, 1.15},
                {-0.06, -0.375, 1.6}, {0.0, -0.28, 3.0}, {0.1, 0.2, 6.0}, {0.2, 4}});
        // v17b (2026-12-02, user: flatter, reaching further out to sea): shallows stay Y61-58 longer, shelf reaches
        // Y38 at C -0.43 (was Y36 at -0.33), released past -0.48
        // v17b (restored 2026-12-05 after v18 / v18b; user: the long shelf was good)
        // v19 (2026-12-05) REVERTED the same day: a short shelf + drop-off + a ceiling capping the whole sea down to
        // C -1.0 (deep floor Y25-31) broke rivers, biomes and flattened continents / mountains. raw_continents is NOT
        // only low at sea: do not cap the offset below C -0.46 again.
        String floor = spline(C, new double[][]{
                {-0.48, -3}, {-0.43, -0.695, 0.9}, {-0.38, -0.648, 0.85}, {-0.33, -0.609, 0.8},
                {-0.28, -0.570, 0.75}, {-0.23, -0.539, 0.6}, {-0.19, -0.522, 0.4}, {-0.15, -0.505, 0.3}, {-0.10, -3}});
        return max(sub(floor, loose), min(base, add(ceil, loose)));
    }
    static String desert(String base) {
        String k = mul("meowskis:border/desert_mask", "tectonic:blend_alpha");
        return bind(base, b -> sub(b, mul(mul(k, c(DESERT_SQUASH)), max(c(0), sub(b, c(DESERT_LEVEL))))));
    }
    /** Stepped canyon cross-section: plateau (0) -> cliff -> bench -> cliff -> bench -> slope -> flat floor (1). */
    static String stepped(String n, double half, double floor) {
        // v20b (user: canyon edges are sharp cuts): a rounded shoulder (1.15 .. 0.95) before the first cliff, and
        // smooth slopes (no flat tangent at every point), the benches are kept
        double[][] w = {{1.15, 0}, {0.95, 0.1}, {0.8, 0.34}, {0.64, 0.4}, {0.5, 0.7}, {0.34, 0.76}};
        java.util.List<double[]> pts = new java.util.ArrayList<>();
        for (double[] p : w) pts.add(new double[]{-p[0] * half, p[1]});
        pts.add(new double[]{-floor, 1});
        pts.add(new double[]{floor, 1});
        for (int i = w.length - 1; i >= 0; i--) pts.add(new double[]{w[i][0] * half, w[i][1]});
        return smooth(n, pts.toArray(new double[0][]));
    }
    /** Canyon cross-section on a noise: 1 on the flat floor (|n| < floor), steep walls out to 0 at |n| = half.
     *  v20b: rounded rim (a shoulder from 1.2 x half down to 0.15 at 0.9 x half). */
    static String canyon(String n, double half, double floor) {
        double sh = 1.2 * half, s = 0.9 * half;
        return smooth(n, new double[][]{{-sh, 0}, {-s, 0.15}, {-floor, 1}, {floor, 1}, {s, 0.15}, {sh, 0}});
    }

    /** Smooth spline through {location, value[, derivative]} points (flat tangent if none given). */
    static String spline(String coord, double[][] pts) {
        StringBuilder sb = new StringBuilder("{\"type\": \"minecraft:spline\", \"spline\": {\"coordinate\": " + q(coord) + ", \"points\": [");
        for (int i = 0; i < pts.length; i++) {
            if (i > 0) sb.append(", ");
            double d = pts[i].length > 2 ? pts[i][2] : 0;
            sb.append("{\"location\": ").append(c(pts[i][0])).append(", \"derivative\": ").append(c(d)).append(", \"value\": ").append(c(pts[i][1])).append("}");
        }
        return sb.append("]}}").toString();
    }
    /** v20b: spline with monotone slopes at the inner points (no flat tangent = no little step at every point); a
     *  point between a rise and a fall (or next to a flat part) stays flat. Ends are flat. */
    static String smooth(String coord, double[][] pts) {
        double[][] out = new double[pts.length][];
        for (int i = 0; i < pts.length; i++) {
            double d = 0;
            if (i > 0 && i < pts.length - 1) {
                double s0 = (pts[i][1] - pts[i - 1][1]) / (pts[i][0] - pts[i - 1][0]);
                double s1 = (pts[i + 1][1] - pts[i][1]) / (pts[i + 1][0] - pts[i][0]);
                if (s0 * s1 > 0) d = 2 / (1 / s0 + 1 / s1); // harmonic mean: never overshoots
            }
            out[i] = new double[]{pts[i][0], pts[i][1], d};
        }
        return spline(coord, out);
    }
    /** A region / range noise, sampled SIZE times bigger. */
    static String big(String id) {
        return "{\"type\": \"minecraft:noise\", \"noise\": \"" + id + "\", \"xz_scale\": " + c(1.0 / SIZE) + ", \"y_scale\": 0.0}";
    }
    /** A mountain range noise, sampled RANGE_SIZE times bigger. */
    static String range(String id) {
        return "{\"type\": \"minecraft:noise\", \"noise\": \"" + id + "\", \"xz_scale\": " + c(1.0 / RANGE_SIZE) + ", \"y_scale\": 0.0}";
    }
    static String noise(String id) {
        return "{\"type\": \"minecraft:noise\", \"noise\": \"" + id + "\", \"xz_scale\": 1.0, \"y_scale\": 0.0}";
    }
    static String wrap(String target, String with) {
        return "{\n  \"type\": \"lithostitched:wrap_density_function\",\n  \"target_function\": \"" + target
                + "\",\n  \"wrapper_function\": \"" + with + "\"\n}\n";
    }
}
