package com.kanjpz.meowski.worldgen;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * Giant ore veins (2026-11-30): vanilla's {@code OreVeinifier} with more vein types. Swapped in by
 * {@code mixin/NoiseChunkMixin}.
 * <p>
 * Vanilla has 2 types picked by the sign of one noise (positive = copper at Y 0..50, negative = iron at Y -60..-8), so
 * half the space at any height is unused. Copper and iron stay EXACTLY as vanilla (same noises, same spots); the new
 * types use the empty halves and new height bands, so they never take space from iron or copper. Diamonds have no
 * giant veins (user's choice).
 * <p>
 * Vanilla's vein noises only exist at Y -60..50 (a range_choice in the noise router), so this class samples the same
 * noises itself (same seeds, from the RandomState) at every height a vein type needs. Same math as vanilla otherwise:
 * veininess > 0.4 (softened near a band's edges), 70% of the vein solid, ridged noise makes it a ribbon, 10-30% of it
 * ore (scaled by {@code richness}), 2% of the ore a raw / storage block, the rest the filler rock.
 */
public final class GiantVeins {
    private GiantVeins() {
    }

    /**
     * @param positive  which side of the veininess noise picks this type (true = > 0)
     * @param rawBlock  rare block inside the vein (null = none)
     * @param richness  share of ore vs vanilla (1 = vanilla's 10-30%)
     */
    public record Type(String name, boolean positive, int minY, int maxY, Block stoneOre, Block deepslateOre,
                       Block rawBlock, Block filler, float richness) {
    }

    // ---------------------------------------------------------------------------------------------------------------
    // THE TABLE. Same sign + overlapping heights would clash: the first matching row wins.
    // ---------------------------------------------------------------------------------------------------------------
    public static final Type[] TYPES = {
            //       name        side   minY  maxY  stone ore             deepslate ore                     raw / storage block        filler                    richness
            new Type("copper",   true,     0,   50, Blocks.COPPER_ORE,   Blocks.COPPER_ORE,                Blocks.RAW_COPPER_BLOCK,   Blocks.GRANITE,           0.65f), // vanilla spots; 2026-11-29 ore share 1.0 -> 0.65 (user: copper too common)
            new Type("iron",     false,  -60,   -8, Blocks.DEEPSLATE_IRON_ORE, Blocks.DEEPSLATE_IRON_ORE,  Blocks.RAW_IRON_BLOCK,     Blocks.TUFF,              1.0f), // vanilla
            new Type("lapis",    false,    0,   50, Blocks.LAPIS_ORE,    Blocks.DEEPSLATE_LAPIS_ORE,       Blocks.LAPIS_BLOCK,        Blocks.DIORITE,           0.8f),
            new Type("gold",     true,   -60,   -8, Blocks.GOLD_ORE,     Blocks.DEEPSLATE_GOLD_ORE,        Blocks.RAW_GOLD_BLOCK,     Blocks.CALCITE,           0.8f),
            new Type("coal",     true,    56,  140, Blocks.COAL_ORE,     Blocks.DEEPSLATE_COAL_ORE,        Blocks.COAL_BLOCK,         Blocks.BLACKSTONE,        0.6f), // blackstone mix; 2026-11-29 ore share 1.0 -> 0.6 (user: coal too common)
            new Type("emerald",  false,  100,  220, Blocks.EMERALD_ORE,  Blocks.DEEPSLATE_EMERALD_ORE,     null,                      Blocks.CALCITE,           0.35f),
            new Type("redstone", false, -124,  -68, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE,    Blocks.REDSTONE_BLOCK,     Blocks.SMOOTH_BASALT,     0.9f),
    };

    /**
     * Vein count cut (2026-11-29, user: "decrease by 50%, kinda like diamonds"). A slow mask noise (~300-block blobs,
     * bigger than a vein) switches whole vein areas off, so about half the veins are gone but the ones left keep their
     * full size. 0.0 = keep ~50%; raise it to keep fewer, lower it (negative) to keep more.
     */
    public static final double MASK_KEEP_ABOVE = 0.0;
    private static final double MASK_SCALE = 0.1;

    /** Veins stay at least this many blocks under the (estimated, lowest nearby) ground surface. */
    private static final int SURFACE_MARGIN = 12;
    /** Below this the surface check is skipped (the ground is never that low; saves the lookup for deep veins). */
    private static final int MIN_SURFACE_Y = -40;

    /** Lowest estimated ground at this column and 4 blocks around it (catches cliff edges and steep slopes). */
    private static int groundBelow(NoiseChunk chunk, int x, int z) {
        int g = chunk.preliminarySurfaceLevel(x, z);
        g = Math.min(g, chunk.preliminarySurfaceLevel(x + 4, z));
        g = Math.min(g, chunk.preliminarySurfaceLevel(x - 4, z));
        g = Math.min(g, chunk.preliminarySurfaceLevel(x, z + 4));
        return Math.min(g, chunk.preliminarySurfaceLevel(x, z - 4));
    }

    private static final int MIN_Y, MAX_Y;

    static {
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (Type t : TYPES) {
            lo = Math.min(lo, t.minY);
            hi = Math.max(hi, t.maxY);
        }
        MIN_Y = lo;
        MAX_Y = hi;
    }

    /** Drop-in for {@code OreVeinifier.create}. */
    public static NoiseChunk.BlockStateFiller create(RandomState randomState, PositionalRandomFactory random) {
        NormalNoise veininess = randomState.getOrCreateNoise(Noises.ORE_VEININESS);
        NormalNoise veinA = randomState.getOrCreateNoise(Noises.ORE_VEIN_A);
        NormalNoise veinB = randomState.getOrCreateNoise(Noises.ORE_VEIN_B);
        NormalNoise gap = randomState.getOrCreateNoise(Noises.ORE_GAP);
        return ctx -> {
            int y = ctx.blockY();
            if (y < MIN_Y || y > MAX_Y) return null;
            int x = ctx.blockX(), z = ctx.blockZ();
            double toggle = veininess.getValue(x * 1.5, y * 1.5, z * 1.5);
            if (Math.abs(toggle) < 0.2) return null; // can't pass the 0.4 threshold even with the full edge softening
            Type type = null;
            boolean positive = toggle > 0.0;
            for (Type t : TYPES) {
                if (t.positive == positive && y >= t.minY && y <= t.maxY) {
                    type = t;
                    break;
                }
            }
            if (type == null) return null;
            if (gap.getValue(x * MASK_SCALE + 7777.0, y * MASK_SCALE, z * MASK_SCALE) <= MASK_KEEP_ABOVE) return null;
            double strength = Math.abs(toggle);
            int edge = Math.min(type.maxY - y, y - type.minY);
            if (strength + Mth.clampedMap(edge, 0.0, 20.0, -0.2, 0.0) < 0.4) return null;
            RandomSource r = random.at(x, y, z);
            if (r.nextFloat() > 0.7F) return null;
            // never at or near the ground surface: a vein block here is placed before the surface rules, so it
            // would stay as a bare blackstone / calcite "boulder" where the dirt / sand should be (coal goes to
            // Y140, emerald to Y220). Veins only fill the rock well below the ground.
            if (y > MIN_SURFACE_Y - SURFACE_MARGIN && ctx instanceof NoiseChunk chunk && y > groundBelow(chunk, x, z) - SURFACE_MARGIN) return null;
            double ridged = -0.08 + Math.max(Math.abs(veinA.getValue(x * 4.0, y * 4.0, z * 4.0)),
                    Math.abs(veinB.getValue(x * 4.0, y * 4.0, z * 4.0)));
            if (ridged >= 0.0) return null;
            double rich = Mth.clampedMap(strength, 0.4, 0.6, 0.1, 0.3) * type.richness;
            if (r.nextFloat() < rich && gap.getValue(x, y, z) > -0.3) {
                if (type.rawBlock != null && r.nextFloat() < 0.02F) return type.rawBlock.defaultBlockState();
                return (y < 0 ? type.deepslateOre : type.stoneOre).defaultBlockState();
            }
            return type.filler.defaultBlockState();
        };
    }
}
