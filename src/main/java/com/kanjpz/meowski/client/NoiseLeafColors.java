package com.kanjpz.meowski.client;

import com.kanjpz.meowski.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * CLIENT ONLY: leaf tint based on the block's world position.
 * <p>
 * Layered simplex noise (3 octaves + a little domain warping) splits the world into organic ZONES, one per palette
 * color (no circles/stripes/grids). Inside a zone the color is solid; where two zones meet, the colors blend over
 * {@link #BLEND_BLOCKS} blocks. The blend width is measured in real blocks (from the noise slope), so it stays the
 * same no matter how big the patches are.
 * <p>
 * Palette order matters: zones only touch their neighbors in the list (red ↔ orange ↔ yellow), and the MIDDLE
 * colors show up the most, the first and last ones the least.
 * <p>
 * The leaf model needs a grayscale texture with "tintindex": 0 (block/leaves already has that).
 * To add another block: one {@link #register} line in {@link #setup()}.
 */
public final class NoiseLeafColors {

    // ===================== CHERRY LEAVES — tweak here =====================
    /** Patch size: bigger = larger color areas, further apart. */
    public static final double CHERRY_SCALE = 22.0;
    public static final int[] CHERRY_COLORS = {
            0xF7CEDC, // soft pinkish white (never pure white)
            0xF0AFC8, // normal cherry pink (most common, in the middle)
            0xEBA0BE, // slightly deeper pink
    };

    // ===================== AUTUMN OAK LEAVES — tweak here =====================
    /** Smaller patches than cherry, so one tree crown shows a few colors. */
    public static final double AUTUMN_SCALE = 9.0;
    public static final int[] AUTUMN_COLORS = {
            0xE8321E, // red
            0xF27A12, // orange
            0xE4A331, // golden (the original autumn color, also the item color)
            0xF5C21C, // yellow
    };

    // ===================== shared look =====================
    /** How many blocks a color change takes. 1 = hard edge, 3 = short soft blend, 6+ = very smooth. */
    private static final double BLEND_BLOCKS = 3.0;
    /** Higher = the first/last colors of a palette show up more often. */
    private static final double CONTRAST = 1.6;
    /** How irregular the zone shapes are. 0 = round blobs, ~1 = swirly. */
    private static final double WARP = 0.6;

    private record Entry(int[] colors, double scale) {}

    private static final Map<Block, Entry> ENTRIES = new LinkedHashMap<>();
    private static final SimplexNoise NOISE = new SimplexNoise(new LegacyRandomSource(0x5EED_C4E77L));

    private NoiseLeafColors() {}

    /** Which blocks get the effect. */
    private static void setup() {
        register(Blocks.CHERRY_LEAVES, CHERRY_SCALE, CHERRY_COLORS);
        register(ModBlocks.AUTUMN_OAK_LEAVES.get(), AUTUMN_SCALE, AUTUMN_COLORS);
    }

    /** Give a block noise zones of these colors (2 or more). scale = rough patch size in blocks. */
    public static void register(Block block, double scale, int... colors) {
        ENTRIES.put(block, new Entry(colors, scale));
    }

    /** Two-color shortcut: light ↔ dark. */
    public static void register(Block block, int lightColor, int darkColor, double scale) {
        register(block, scale, lightColor, darkColor);
    }

    /**
     * JourneyMap marks a leaves block as "foliage" (and then paints it with the biome's green, ignoring us) when its
     * colour handler returns a colour at the constant {@code BlockPos.ZERO}. Answering -1 ("no tint") for exactly that
     * constant object makes JourneyMap treat our leaves like cherry leaves: it asks us for the real colour at the real
     * position, so the map shows the autumn / cherry colours. The game itself never passes that constant object.
     */
    public static final int JOURNEYMAP_PROBE = -1;

    public static void onBlockColors(RegisterColorHandlersEvent.Block event) {
        setup();
        ENTRIES.forEach((block, e) -> event.register((state, level, pos, tintIndex) ->
                pos == BlockPos.ZERO ? JOURNEYMAP_PROBE : pos == null ? itemColor(e) : color(pos, e), block));
    }

    /** Inventory/hand: one fixed color, the middle of the palette. */
    public static void onItemColors(RegisterColorHandlersEvent.Item event) {
        ENTRIES.forEach((block, e) -> event.register((stack, tintIndex) -> itemColor(e), block));
    }

    private static int itemColor(Entry e) {
        return e.colors[e.colors.length / 2];
    }

    private static int color(BlockPos pos, Entry e) {
        double x = pos.getX(), y = pos.getY(), z = pos.getZ();
        double t = value(x, y, z, e.scale);

        // noise slope per block → turns "distance to a zone edge" from noise units into blocks
        double gx = value(x + 1, y, z, e.scale) - t;
        double gy = value(x, y + 1, z, e.scale) - t;
        double gz = value(x, y, z + 1, e.scale) - t;
        double slope = Math.sqrt(gx * gx + gy * gy + gz * gz) + 1e-6;

        // walk the zone edges in order: past an edge = that edge's color, near it = blended over BLEND_BLOCKS
        int[] colors = e.colors;
        int n = colors.length;
        int c = colors[0];
        for (int k = 1; k < n; k++) {
            double edge = (double) k / n;
            double blocksPastEdge = (t - edge) / slope;
            double s = Mth.clamp(0.5 + blocksPastEdge / BLEND_BLOCKS, 0.0, 1.0);
            s = s * s * (3 - 2 * s); // smoothstep
            c = mix(c, colors[k], s);
        }
        return c;
    }

    /** 0..1 noise value at a position. */
    private static double value(double bx, double by, double bz, double scale) {
        double x = bx / scale, y = by / scale, z = bz / scale;

        // domain warp: nudge the sample point with another, offset noise so blobs lose their round shape
        double wx = x + WARP * NOISE.getValue(x + 31.7, y, z);
        double wz = z + WARP * NOISE.getValue(x, y + 57.3, z - 12.1);

        // 3 octaves: big soft shapes + smaller detail on top
        double v = NOISE.getValue(wx, y, wz)
                + 0.5 * NOISE.getValue(wx * 2 + 100, y * 2, wz * 2)
                + 0.25 * NOISE.getValue(wx * 4 - 200, y * 4, wz * 4);
        v /= 1.75; // back to about -1..1

        return Mth.clamp(0.5 + 0.5 * v * CONTRAST, 0.0, 1.0);
    }

    /** Linear blend between two RGB colors, t=0 → a, t=1 → b. */
    private static int mix(int a, int b, double t) {
        int r = (int) Mth.lerp(t, (a >> 16) & 255, (b >> 16) & 255);
        int g = (int) Mth.lerp(t, (a >> 8) & 255, (b >> 8) & 255);
        int bl = (int) Mth.lerp(t, a & 255, b & 255);
        return (r << 16) | (g << 8) | bl;
    }
}
