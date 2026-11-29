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
    static final String T = "tectonic:__constants/noise/temperature", H = "tectonic:__constants/noise/vegetation";
    static final double WET_C = 0.18;
    /** Makes Dry rarer than Tropical (they share the aridity noise): ~7% of land instead of ~11%, nearest Dry typically
     *  ~2k away, 90% within ~3.7k (scratch Sim7, -Dds). */
    static final double DRY_SHIFT = 0.06;
    /** Badlands plateau / canyons fade in over this Dry depth range: a long, gentle rise out of the desert (the desert
     *  ends at 0.21, see ElevationBiomes), so the plateau climbs out of the sand instead of starting at a wall. */
    static final double BADLANDS_FROM = 0.12, BADLANDS_FULL = 0.30;
    /** How strongly the badlands ground is pulled to the plateau level (1 = perfectly flat tops). */
    static final double MESA_PULL = 0.85;
    /** Canyon floor level (offset units: -0.45 = ~Y70, just above sea level, so floors are dry valleys, not lakes). */
    static final double CANYON_FLOOR = -0.45;
    /** Side valleys reach this fraction of the way down to the floor. */
    static final double SIDE_DEPTH = 0.55;
    /** Desert flattening: inside Dry (from the savanna ring inward, fading out where the badlands plateau takes over)
     *  ground above DESERT_LEVEL (offset; -0.3 = ~Y90) is squashed by DESERT_SQUASH, so Tectonic's own mountains don't
     *  make giant sand mountains. Dunes / low ground below the level are untouched. */
    static final double DESERT_FROM = 0.03, DESERT_FULL = 0.08, DESERT_LEVEL = -0.3, DESERT_SQUASH = 0.8;
    /** v6.17 deeper big rivers (Create Aeronautics boats): Tectonic's river channels (ridges_folded near 0) are dug
     *  RIVER_DEEPEN deeper at the centre (offset units, 0.1 = ~13 blocks: bed ~Y51 -> ~Y38), fading out by
     *  RIVER_HALF (the channel edge, about where the water ends), so the banks stay. Only where the ground is already
     *  river-valley low (Tectonic offset at or below RIVER_LOW, fading out by RIVER_HIGH), so ridges under mountains
     *  (underground rivers) are not trenched, and only on land. */
    static final double RIVER_DEEPEN = 0.12, RIVER_HALF = 0.1, RIVER_LOW = -0.5, RIVER_HIGH = -0.4;
    /** v6.20: world 82 scan showed big Tectonic rivers (100+ wide, flat bed Y54) NOT deepened. Likely cause: the land
     *  mask needed raw_continents >= 0, but Tectonic land starts at ~-0.155 and big rivers widen out across that coastal
     *  lowland. Now only real sea (< RIVER_SEA) is excluded; the channel covers the whole flat bed (full depth to
     *  ridges 0.05, 0 at RIVER_HALF 0.1 = about the water edge); 0.12 = ~15 blocks (bed Y54 -> ~Y39). */
    static final double RIVER_SEA_FROM = -0.2, RIVER_SEA = -0.155;
    /** Inland ranges: ridge half width (in noise units). v6.16b: no on/off mask any more, ranges everywhere
     *  except Swamps / Dry (user: 800-2000 between ranges; the mask made 3k+ empty areas). */
    static final double RIDGE_W = 0.22;
    /** v6.16: range / pass noises are sampled at 1 / RANGE_SIZE (not SIZE). Scratch sim/Cross.java (narrowest lowland
     *  crossing between range cores; user wants 800-2000): median ~1.25k, ~74% within 800-2000, ~18% under, ~8% over; cores ~27% of land. */
    static final double RANGE_SIZE = 0.85;
    /** Mountain lift at full strength (offset units, 1 = 128 blocks): low ranges / normal ranges. */
    static final double LOW_LIFT = 0.75, HIGH_LIFT = 2.1; // v6.18: 1.9 -> 2.1 so tall ranges reach the new cap
    /** Highest terrain offset the lift may reach (v6.18: 2.05 -> 2.15 = ground ~Y403; jagged peak tips go ~15-20 above,
     *  so the highest summits reach ~Y420 (user: mountains up to ~420), still under max_y 448). */
    static final double MAX_OFFSET = 2.15;
    /** v6.15: how much bigger groups and mountain ranges are than the v6.14 layout (region / range noises are sampled
     *  at 1 / SIZE). Rings inside groups and border ranges grow with it, since they're measured in noise units. */
    static final double SIZE = 3.0;
    /** v7: round a Dry continent (DryContinent "warm" 1 -> 0) temperature and humidity get a floor rising to these:
     *  the moat is WARM ocean (hot row) and the coasts across it hot Mix. Both floors climb together, so the floor
     *  only passes "hot" (0.2) where humidity is already above "dry" (-0.1): never a Dry climate off the continents. */
    static final double WARM_T = 0.21, WARM_H = -0.09;
    static Path dir;

    public static void main(String[] a) throws Exception {
        Path root = Path.of(a[0]);
        Path noise = root.resolve("worldgen/noise");
        // aridity (Dry / Tropical regions) and wetland (Swamps): a weak second octave makes the region outlines a bit
        // irregular (natural, not round blobs) without making lots of small satellite areas (half strength since v6.11)
        Files.writeString(noise.resolve("aridity.json"), "{\n  \"firstOctave\": -12,\n  \"amplitudes\": [1.0, 0.3]\n}\n");
        Files.writeString(noise.resolve("wetland.json"), "{\n  \"firstOctave\": -12,\n  \"amplitudes\": [1.0, 0.1]\n}\n");
        // v7 Dry continents (meowskis:dry_continent, Java): coast / moat / cut wobble + the per-seed layout salt
        Files.writeString(noise.resolve("dry_continent.json"), "{\n  \"firstOctave\": -7,\n  \"amplitudes\": [1.0, 0.5]\n}\n");
        Files.writeString(noise.resolve("ranges.json"), "{\n  \"firstOctave\": -11,\n  \"amplitudes\": [1.0]\n}\n");
        Files.writeString(noise.resolve("range_mask.json"), "{\n  \"firstOctave\": -12,\n  \"amplitudes\": [1.0]\n}\n");
        Files.writeString(noise.resolve("ranges_frozen.json"), "{\n  \"firstOctave\": -11,\n  \"amplitudes\": [1.0]\n}\n");
        Files.writeString(noise.resolve("range_height.json"), "{\n  \"firstOctave\": -11,\n  \"amplitudes\": [1.0]\n}\n");
        Files.writeString(noise.resolve("range_pass.json"), "{\n  \"firstOctave\": -9,\n  \"amplitudes\": [1.0]\n}\n");
        for (String[] n : new String[][]{{"canyon_main", "-10", "[1.0, 0.45]"}, {"canyon_side", "-9", "[1.0, 0.3]"},
                {"canyon_width", "-10", "[1.0]"}, {"canyon_depth", "-10", "[1.0]"}, {"mesa_height", "-10", "[1.0]"}}) {
            Files.writeString(noise.resolve(n[0] + ".json"), "{\n  \"firstOctave\": " + n[1] + ",\n  \"amplitudes\": " + n[2] + "\n}\n");
        }

        // ---- climate -----------------------------------------------------------------------------------------
        dir = clean(root.resolve("worldgen/density_function/climate"));
        String A = big("meowskis:aridity"), W = big("meowskis:wetland");
        def("base", add(max(c(0.12), add(c(0.4), mul(-0.4, T))), mul(3, max(c(0), add(c(-0.1), mul(-1, T))))));
        // v7: Dry exists ONLY on its own continents (DryContinent.java): > 0 inside, ~blocks inland / 2000
        def("dry_x", dry("dry_x"));
        def("dry_humidity", dry("humidity")); // the pizza slice: savanna / desert / badlands humidity
        def("warm", dry("warm"));             // 1 round a Dry continent: the sea and coasts across it stay warm
        def("tropical_x", sub(mul(-1, A), ref("base")));
        def("wet_x", min(
                add(add(add(W, mul(0.4, T)), mul(-0.4, max(c(0), add(T, c(-0.1))))),
                        add(c(-WET_C), mul(-3, max(c(0), add(c(-0.15), mul(-1, T)))))),
                add(mul(-1, ref("dry_x")), c(-0.15))));
        String dx = ref("dry_x"), tx = ref("tropical_x"), wx = ref("wet_x");
        def("temperature", inside(dx, add(c(0.21), mul(1.5, dx)), max(add(c(-1.0), mul(WARM_T + 1.0, ref("warm"))),
                inside(tx, add(c(0.21), mul(1.5, tx)),
                        inside(wx, clamp(T, -0.04, 0.19),
                                // hot is only capped where it would be Dry (arid / dry humidity); hot + medium /
                                // damp / wet stays hot = the hot Mix cells, so warm land isn't one giant warm cell
                                range(H, -0.1, 10, T, min(T, c(0.19))))))));
        def("humidity", inside(dx, ref("dry_humidity"), max(add(c(-1.0), mul(WARM_H + 1.0, ref("warm"))),
                inside(tx, add(c(0.31), tx),
                        inside(wx, add(c(0.21), mul(0.6, wx)),
                                range(T, -0.05, 10, min(H, c(0.19)), H))))));

        // ---- mountain ranges ----------------------------------------------------------------------------------
        // v6.16: the border ranges along Dry / Tropical / Frozen edges were removed (meant to separate Dry from Mix,
        // never worked). Only the inland ranges are left.
        dir = clean(root.resolve("worldgen/density_function/border"));
        // inland ranges, in every group but Swamps: long winding ridges along the zero line of a slow noise,
        // everywhere (v6.16b: the on/off mask was removed so there are no huge empty areas)
        // Frozen (Scandinavian look): ranges are always switched on there, plus a second set of ridges
        String frozen = ramp(T, -0.45, -0.55);
        def("ranges", mul(edge(range("meowskis:ranges"), RIDGE_W, RIDGE_W),
                mul(ramp(wx, 0.0, -0.08), ramp(dx, -0.35, -0.5)))); // never in Swamps; v7.1: none within ~700-1000 of a Dry coast (moat)
        def("ranges_frozen", mul(edge(range("meowskis:ranges_frozen"), RIDGE_W, RIDGE_W), frozen));
        def("mountain", max(q("meowskis:border/ranges"), q("meowskis:border/ranges_frozen")));

        // ---- mountain lift: raises the ground inside the ranges directly (Tectonic's own response to the erosion
        // push alone gave only hills). lift = shape(strength) x height x passes x land, in offset units (1 = 128 blocks).
        //   shape:  gentle foothills, steep core (0 -> 0.15 at 0.35 -> 0.6 at 0.7 -> 1)
        //   height: per range, slow noise: low ranges +LOW_LIFT (~Y200-280), normal ranges +HIGH_LIFT (~Y380+)
        //   passes: along a range it dips to ~55% now and then (walkable passes between peak groups)
        //   land:   0 in the sea, so ranges don't stand up out of the ocean
        def("lift", mul(mul(mul(
                        spline(q("meowskis:border/mountain"), new double[][]{{0, 0, 0}, {0.35, 0.15, 0.85}, {0.7, 0.6, 1.4}, {1, 1, 1.0}}),
                        spline(range("meowskis:range_height"), new double[][]{{-0.3, LOW_LIFT}, {0.0, HIGH_LIFT}})),
                        spline(range("meowskis:range_pass"), new double[][]{{-0.35, 0.55}, {0.15, 1.0}})),
                ramp("tectonic:noise/raw_continents", -0.16, 0.0)));

        // ---- badlands canyons (v6.12, "Grand Canyon"): in the Dry core the ground is pulled up to a high plateau
        // (Y~140-170, a few broad levels) and one big winding canyon system is cut into it, down to a fixed floor just
        // above sea level (~Y70), so depth = plateau height above the floor, ~70-100 blocks. The walls are stepped:
        // cliff, bench, cliff, bench, slope, flat floor. Narrower side valleys branch off and go about halfway down.
        //   main: zero line of canyon_main (-10, ~1-2.5k between canyons), ~150-300 rim to rim, ~40 wide floor
        //   side: canyon_side (-9), ~80-120 wide, only in some areas (canyon_depth)
        // "canyons" = 0 on the plateau .. 1 on the floor; the terrain is blended between plateau and floor.
        // v7: by pizza slice (soft across the cuts), not by depth into the region
        def("badlands_mask", mul(dry("badlands"), ramp("tectonic:noise/raw_continents", -0.16, 0.0)));
        // desert flattening: savanna edge -> desert, fading out as the badlands plateau rises (that has its own shape)
        def("desert_mask", mul(dry("desert"), ramp("tectonic:noise/raw_continents", -0.16, 0.0)));
        def("mesa_top", spline(noise("meowskis:mesa_height"), new double[][]{
                {-0.5, 0.08}, {-0.25, 0.08}, {-0.05, 0.16}, {0.12, 0.16}, {0.3, 0.24}, {0.5, 0.24}, {0.65, 0.30}}));
        String mainN = mul(noise("meowskis:canyon_main"),
                spline(noise("meowskis:canyon_width"), new double[][]{{-0.4, 0.75}, {0.4, 1.3}}));
        String main = stepped(mainN, 0.12, 0.025);
        String side = mul(mul(c(SIDE_DEPTH), canyon(noise("meowskis:canyon_side"), 0.06, 0.012)),
                ramp(noise("meowskis:canyon_depth"), -0.15, 0.15));
        def("canyons", max(main, side));

        Path mod = root.resolve("lithostitched/worldgen_modifier");
        Files.writeString(mod.resolve("climate_temperature.json"), wrap("minecraft:overworld/temperature", "meowskis:climate/temperature"));
        Files.writeString(mod.resolve("climate_vegetation.json"), wrap("minecraft:overworld/vegetation", "meowskis:climate/humidity"));
        // offset' = max(offset, softcap(offset + lift)): never lowers natural terrain; the soft cap bends the top over
        // to MAX_OFFSET (~Y403 before jagged peaks), so tall ranges don't hit the build limit or get cut flat
        String marker = "{\"type\": \"lithostitched:wrapped_marker\"}";
        String lifted = add(marker, mul("meowskis:border/lift", "tectonic:blend_alpha"));
        String capped = "{\"type\": \"minecraft:spline\", \"spline\": {\"coordinate\": " + lifted + ", \"points\": ["
                + "{\"location\": -2.0, \"derivative\": 1, \"value\": -2.0}, "
                + "{\"location\": " + c(MAX_OFFSET - 0.5) + ", \"derivative\": 1, \"value\": " + c(MAX_OFFSET - 0.5) + "}, "
                + "{\"location\": " + c(MAX_OFFSET + 0.3) + ", \"derivative\": 0, \"value\": " + c(MAX_OFFSET) + "}]}}";
        Files.writeString(mod.resolve("mountain_lift.json"), "{\n  \"type\": \"lithostitched:wrap_density_function\",\n"
                + "  \"target_function\": \"tectonic:terrain_spline/offset/final\",\n  \"wrapper_function\": "
                + "{\"type\": \"minecraft:flat_cache\", \"argument\": {\"type\": \"minecraft:cache_2d\", \"argument\": "
                + river(badlands(desert(max(marker, capped)), marker), marker)
                + "}}\n}\n");
        // v7: the Dry continents shape the land itself: solid land inside, a warm-sea moat all round.
        // v7.1: this is the ONLY wrapper on raw_continents; the mountain push (+0.3 x border/mountain, was a separate
        // continents_shape.json) goes in first, so the moat is applied last and nothing can fill it back in.
        Files.writeString(mod.resolve("dry_continent_land.json"), "{\n  \"type\": \"lithostitched:wrap_density_function\",\n"
                + "  \"target_function\": \"tectonic:noise/raw_continents\",\n  \"wrapper_function\": "
                + "{\"type\": \"minecraft:flat_cache\", \"argument\": {\"type\": \"minecraft:cache_2d\", \"argument\": "
                + "{\"type\": \"meowskis:dry_continent\", \"mode\": \"land\", \"input\": " + add(marker, mul(0.3, "meowskis:border/mountain")) + ", \"noise\": \"meowskis:dry_continent\"}"
                + "}}\n}\n");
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

    /** A Dry continent value (see DryContinent.java modes). */
    static String dry(String mode) {
        return "{\"type\": \"meowskis:dry_continent\", \"mode\": \"" + mode + "\", \"noise\": \"meowskis:dry_continent\"}";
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
    static String badlands(String base, String marker) {
        String k = mul("meowskis:border/badlands_mask", "tectonic:blend_alpha");
        String top = add(base, mul(k, mul(MESA_PULL, sub("meowskis:border/mesa_top", marker))));
        return add(top, mul(mul(k, "meowskis:border/canyons"), sub(c(CANYON_FLOOR), top)));
    }
    /** Desert: everything above DESERT_LEVEL squashed (offset - k x squash x max(0, offset - level)). */
    /** Big rivers: dig the channel centre down (see RIVER_DEEPEN). */
    static String river(String base, String marker) {
        String channel = spline("tectonic:noise/continent/ridges_folded", new double[][]{{0, 1}, {RIVER_HALF * 0.5, 0.9, -6}, {RIVER_HALF, 0}});
        String k = mul(mul(mul(mul(channel, ramp(marker, RIVER_HIGH, RIVER_LOW)), ramp("tectonic:noise/raw_continents", RIVER_SEA_FROM, RIVER_SEA)), "tectonic:blend_alpha"),
                sub(c(1), "meowskis:border/badlands_mask")); // v7: no river trenches through the badlands plateau
        return sub(base, mul(c(RIVER_DEEPEN), k));
    }
    static String desert(String base) {
        String k = mul("meowskis:border/desert_mask", "tectonic:blend_alpha");
        return sub(base, mul(mul(k, c(DESERT_SQUASH)), max(c(0), sub(base, c(DESERT_LEVEL)))));
    }
    /** Stepped canyon cross-section: plateau (0) -> cliff -> bench -> cliff -> bench -> slope -> flat floor (1). */
    static String stepped(String n, double half, double floor) {
        double[][] w = {{1.0, 0}, {0.82, 0.33}, {0.64, 0.38}, {0.5, 0.7}, {0.34, 0.75}};
        java.util.List<double[]> pts = new java.util.ArrayList<>();
        for (double[] p : w) pts.add(new double[]{-p[0] * half, p[1]});
        pts.add(new double[]{-floor, 1});
        pts.add(new double[]{floor, 1});
        for (int i = w.length - 1; i >= 0; i--) pts.add(new double[]{w[i][0] * half, w[i][1]});
        return spline(n, pts.toArray(new double[0][]));
    }
    /** Canyon cross-section on a noise: 1 on the flat floor (|n| < floor), steep walls out to 0 at |n| = half. */
    static String canyon(String n, double half, double floor) {
        return spline(n, new double[][]{{-half, 0}, {-floor, 1}, {floor, 1}, {half, 0}});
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
