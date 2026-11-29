package com.kanjpz.meowski.worldgen.density;

import java.util.concurrent.ConcurrentHashMap;

/**
 * The Dry continents (v7, 2026-11-28): savanna, desert and badlands live ONLY on their own continents, separated from
 * everything else by a warm sea, like mushroom islands.
 * <ul>
 *   <li><b>Layout:</b> one continent per ~11k-block grid cell (centre jittered, any two at least {@link #MIN_DIST}
 *       apart, centre to centre), 2-4k across ({@link #R_MIN} .. {@link #R_MAX} radius, wobbly coast). The first one is
 *       always 4-6k from spawn (0,0).</li>
 *   <li><b>Pizza:</b> each continent is cut into 3 slices round its centre: badlands 40%, desert 30%, savanna 30%,
 *       turned to a random angle per continent, with wobbly cuts.</li>
 *   <li><b>Moat:</b> 300-600 blocks of ocean all round (continentalness held in the shallow-ocean range, so no
 *       Tectonic islands), then back to normal terrain.</li>
 * </ul>
 * Modes (what {@link #evaluate} returns):
 * <ul>
 *   <li>{@code land}: the wrapped raw continentalness ({@code input}), forced to land inside and to sea in the moat</li>
 *   <li>{@code dry_x}: region coordinate, &gt; 0 inside a continent (≈ blocks inland / 2000), &lt; 0 outside</li>
 *   <li>{@code humidity}: the slice's climate humidity inside (savanna / desert / badlands, all arid), 0 outside</li>
 *   <li>{@code badlands}, {@code desert}: 0..1 slice weight (soft across the cuts), 0 outside</li>
 *   <li>{@code warm}: 1 near a continent (the moat and the coasts across it), fading to 0 further out</li>
 * </ul>
 * Seeded through {@code noise}: the layout salt is read from the seeded noise, so every world seed differs, and the
 * terrain and the biome climate (both wired from the same noise) always agree.
 */
public final class DryContinentMap {
    private DryContinentMap() {
    }

    // ---- layout ---------------------------------------------------------------------------------------------------
    /** Grid cell size and how far a centre may sit off its cell centre. */
    public static final double CELL = 11000.0, JITTER = 2000.0;
    /** Two continents' centres are never closer than this (the lower-priority one is dropped). */
    public static final double MIN_DIST = 9500.0;
    /** Continent radius (before the coast wobble): 2-4k across. */
    public static final double R_MIN = 1000.0, R_MAX = 2000.0;
    /** The coast wanders this share of the radius in and out. */
    public static final double COAST_WOBBLE = 0.2;
    /** The first continent's centre: this far from spawn plus 1.1 x its radius (its coast ~4-4.5k from spawn). */
    public static final double FIRST_DIST = 4500.0;
    /** Slices (fractions of the full circle): badlands, then desert, then savanna. */
    public static final double BADLANDS_END = 0.4, DESERT_END = 0.7;
    /** How far the slice cuts wander (x pi radians x noise; ~±10-20°, a few hundred blocks out at the coast). */
    public static final double CUT_WOBBLE = 0.12;
    /** Terrain blend across a cut (blocks, each side). */
    public static final double CUT_BLEND = 200.0;
    /** Climate humidity for each slice (all in the arid band, < -0.35). */
    public static final double SAVANNA_H = -0.42, DESERT_H = -0.6, BADLANDS_H = -0.85;

    // ---- terrain shape (raw continentalness) ----------------------------------------------------------------------
    /** Inland: continentalness held in this range (solid land, no seas or islands inside). */
    public static final double LAND_MIN = 0.08, LAND_MAX = 0.3;
    /** Land falls to the coast over this many blocks inside the coastline. */
    public static final double SHORE = 500.0;
    /** Continentalness at the coastline (Tectonic's land starts ~-0.155) and in the moat (shallow ocean; Tectonic
     *  islands only appear below -0.5). */
    public static final double COAST_C = -0.17, MOAT_C = -0.3, MOAT_DEEP = -0.45;
    /** Moat width range (blocks) and the fade back to normal terrain after it. */
    public static final double MOAT_MIN = 300.0, MOAT_MAX = 600.0, MOAT_FADE = 300.0;
    /** Warm coasts: full warmth this far past the moat, none beyond WARM_END. */
    public static final double WARM_FULL = 1500.0, WARM_END = 3000.0;

    private static final double FAR = 1.0e6;

    /** Any 3D noise (the seeded NoiseHolder in game; a stand-in in the offline simulator). */
    public interface Noise3 {
        double get(double x, double y, double z);
    }

    /** The whole calculation, free of Minecraft plumbing (raw = the wrapped continentalness, used by "land" only). */
    public static double evaluate(String mode, double raw, double x, double z, Noise3 noise) {
        return evaluate(mode, raw, x, z, noise, salt(noise));
    }

    /** Same, with the layout salt already worked out ({@link #salt}, once per wired density function). */
    public static double evaluate(String mode, double raw, double x, double z, Noise3 noise, long salt) {
        Layout layout = layout(salt);
        Site site = null;
        double s = FAR;
        double wobble = noise.get(x / 4.0, 11.0, z / 4.0);
        for (Site c : layout.near(x, z)) {
            double d = Math.hypot(x - c.x, z - c.z);
            double cs = d - c.r * (1.0 + COAST_WOBBLE * wobble);
            if (cs < s) { s = cs; site = c; }
        }
        switch (mode) {
            case "land" -> {
                if (site == null) return raw;
                return land(raw, s, moat(noise, x, z));
            }
            case "dry_x" -> {
                return site == null ? -1.0 : clamp(-s / 2000.0, -1.0, 1.0);
            }
            case "warm" -> {
                if (site == null) return 0.0;
                double past = s - moat(noise, x, z);
                return 1.0 - smooth((past - WARM_FULL) / (WARM_END - WARM_FULL));
            }
            default -> {
                if (site == null || s >= 0) return 0.0;
                double f = slice(noise, site, x, z);
                if (mode.equals("humidity")) return f < BADLANDS_END ? BADLANDS_H : f < DESERT_END ? DESERT_H : SAVANNA_H;
                double arc = Math.hypot(x - site.x, z - site.z) * Math.PI * 2.0; // blocks per full turn here
                double from = mode.equals("badlands") ? 0.0 : BADLANDS_END, to = mode.equals("badlands") ? BADLANDS_END : DESERT_END;
                // signed distance (blocks) into the slice: positive inside, measured to the nearer cut
                double in = Math.min(wrap(f - from), wrap(to - f)) * arc;
                if (f < from || f >= to) in = -Math.min(wrap(from - f), wrap(f - to)) * arc;
                return smooth((in + CUT_BLEND) / (2.0 * CUT_BLEND));
            }
        }
    }

    /** Raw continentalness inside / around a continent (s = blocks past the coast, negative inland). */
    private static double land(double raw, double s, double moat) {
        double inland = clamp(raw, LAND_MIN, LAND_MAX);
        if (s <= -SHORE) return inland;
        if (s <= 0) return lerp(smooth((s + SHORE) / SHORE), inland, COAST_C);
        double sea = clamp(raw, MOAT_DEEP, MOAT_C);
        if (s <= 120) return lerp(smooth(s / 120.0), COAST_C, sea);
        if (s <= moat) return sea;
        if (s <= moat + MOAT_FADE) return lerp(smooth((s - moat) / MOAT_FADE), sea, raw);
        return raw;
    }

    private static double moat(Noise3 noise, double x, double z) {
        return MOAT_MIN + (MOAT_MAX - MOAT_MIN) * clamp(0.5 + 0.7 * noise.get(x / 3.0, 29.0, z / 3.0), 0, 1);
    }

    /** Where round the centre this spot is: 0..1, badlands from 0, desert from BADLANDS_END, savanna from DESERT_END. */
    private static double slice(Noise3 noise, Site c, double x, double z) {
        double a = Math.atan2(z - c.z, x - c.x) + c.rot + CUT_WOBBLE * noise.get(x / 6.0, 47.0, z / 6.0) * Math.PI;
        double f = a / (Math.PI * 2.0);
        return f - Math.floor(f);
    }

    private static double wrap(double f) {
        return f - Math.floor(f);
    }

    private static double smooth(double t) {
        t = clamp(t, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    // ---- the one authority (v7.1, "mushroom technique") -------------------------------------------------------------
    // The world's wired DryContinent registers its noise + salt here, so the final biome step (DryBiomes) and /climate
    // ask exactly the same question the terrain and climate do: "is this a Dry continent, and which slice?"
    private static volatile Noise3 activeNoise;
    private static volatile long activeSalt;

    /** Called when a world starts (from its seed; the last one wins).
     *  Returns true the first time this salt becomes active (so the caller can log it once). */
    public static boolean activate(Noise3 noise, long salt) {
        boolean fresh = activeNoise == null || activeSalt != salt;
        activeSalt = salt;
        activeNoise = noise;
        return fresh;
    }

    /** The live continents within {@code range} blocks of 0,0 for this salt, nearest first (for the log). */
    public static String describe(long salt, double range) {
        Layout l = layout(salt);
        int n = (int) Math.ceil(range / CELL) + 1;
        java.util.List<Site> found = new java.util.ArrayList<>();
        for (int i = -n; i <= n; i++) for (int j = -n; j <= n; j++) {
            Site s = l.live(i, j);
            if (s != null && Math.hypot(s.x, s.z) <= range) found.add(s);
        }
        found.sort(java.util.Comparator.comparingDouble(s -> Math.hypot(s.x, s.z)));
        StringBuilder b = new StringBuilder();
        for (Site s : found) b.append(String.format(" [centre %d %d, ~%d across]", Math.round(s.x), Math.round(s.z), Math.round(2 * s.r)));
        return b.length() == 0 ? " none" : b.toString();
    }

    /** The active world's noise, or null before a world is started. */
    public static Noise3 activeNoise() {
        return activeNoise;
    }

    /** The active world's layout salt (changes when another world is loaded). */
    public static long activeSalt() {
        return activeSalt;
    }

    /** The value of a mode for the active world, or {@code fallback} before any world is loaded. */
    public static double active(String mode, double x, double z, double fallback) {
        Noise3 n = activeNoise;
        return n == null ? fallback : evaluate(mode, 0.0, x, z, n, activeSalt);
    }

    /** Slice at a spot on a continent: 0 badlands, 1 desert, 2 savanna (from the "humidity" mode value). */
    public static int sliceOf(double humidity) {
        return humidity < (BADLANDS_H + DESERT_H) / 2 ? 0 : humidity < (DESERT_H + SAVANNA_H) / 2 ? 1 : 2;
    }

    // ---- sites ----------------------------------------------------------------------------------------------------
    record Site(double x, double z, double r, double rot, long priority) {
    }

    private static final ConcurrentHashMap<Long, Layout> LAYOUTS = new ConcurrentHashMap<>();

    /** The layout salt comes from the seeded noise: same seed -> same layout, in the terrain and the climate alike. */
    public static long salt(Noise3 noise) {
        return Double.doubleToLongBits(noise.get(1234.5, 0.0, -987.25))
                ^ Long.rotateLeft(Double.doubleToLongBits(noise.get(-555.75, 3.0, 777.5)), 29);
    }

    private static Layout layout(long salt) {
        Layout l = LAYOUTS.get(salt);
        if (l == null) {
            if (LAYOUTS.size() > 16) LAYOUTS.clear();
            l = LAYOUTS.computeIfAbsent(salt, Layout::new);
        }
        return l;
    }

    public static final class Layout {
        private final long salt;
        private final ConcurrentHashMap<Long, Site[]> alive = new ConcurrentHashMap<>();
        private static final Site[] NONE = new Site[0];

        Layout(long salt) {
            this.salt = salt;
        }

        /** The live continents that can reach this spot (3x3 cells round it). */
        Site[] near(double x, double z) {
            int i = (int) Math.floor(x / CELL + 0.5), j = (int) Math.floor(z / CELL + 0.5);
            long key = ((long) i << 32) ^ (j & 0xFFFFFFFFL);
            Site[] r = alive.get(key);
            if (r != null) return r;
            java.util.List<Site> list = new java.util.ArrayList<>(2);
            for (int di = -1; di <= 1; di++) {
                for (int dj = -1; dj <= 1; dj++) {
                    Site s = live(i + di, j + dj);
                    if (s != null) list.add(s);
                }
            }
            r = list.isEmpty() ? NONE : list.toArray(NONE);
            if (alive.size() > 4096) alive.clear();
            alive.put(key, r);
            return r;
        }

        /** The cell's continent, or null when a higher-priority neighbour is too close. */
        private Site live(int i, int j) {
            Site s = site(i, j);
            for (int di = -1; di <= 1; di++) {
                for (int dj = -1; dj <= 1; dj++) {
                    if (di == 0 && dj == 0) continue;
                    Site o = site(i + di, j + dj);
                    if (o.priority > s.priority && Math.hypot(o.x - s.x, o.z - s.z) < MIN_DIST) return null;
                }
            }
            return s;
        }

        private Site site(int i, int j) {
            double u1 = unit(i, j, 1), u2 = unit(i, j, 2), u3 = unit(i, j, 3), u4 = unit(i, j, 4);
            double r = R_MIN + (R_MAX - R_MIN) * u3;
            double rot = u4 * Math.PI * 2.0;
            if (i == 0 && j == 0) {
                // the first continent: always 4-6k from spawn, and it wins every distance check
                double a = u1 * Math.PI * 2.0, d = FIRST_DIST + 1.1 * r;
                return new Site(Math.cos(a) * d, Math.sin(a) * d, r, rot, Long.MAX_VALUE);
            }
            return new Site(i * CELL + (u1 * 2.0 - 1.0) * JITTER, j * CELL + (u2 * 2.0 - 1.0) * JITTER, r, rot,
                    mix(salt, i, j, 5) >>> 1);
        }

        private double unit(int i, int j, int k) {
            return (mix(salt, i, j, k) >>> 11) * 0x1.0p-53;
        }

        private static long mix(long salt, int i, int j, int k) {
            long h = salt ^ (i * 0x9E3779B97F4A7C15L) ^ (j * 0xC2B2AE3D27D4EB4FL) ^ (k * 0x165667B19E3779F9L);
            h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
            h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
            return h ^ (h >>> 31);
        }
    }

    private static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : v > hi ? hi : v;
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }
}
