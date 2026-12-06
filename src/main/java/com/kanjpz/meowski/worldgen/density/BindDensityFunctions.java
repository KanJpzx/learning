package com.kanjpz.meowski.worldgen.density;

import com.kanjpz.meowski.meowski;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * "Compute once, reuse" for density-function JSON (2026-12-05).
 * <pre>
 * {"type": "meowskis:bind", "value": X, "body": ... {"type": "meowskis:bound"} ... {"type": "meowskis:bound"} ...}
 * </pre>
 * {@code value} is computed ONCE per point; every {@code bound} inside {@code body} returns that number. Plain JSON has
 * no variables, so a formula that uses its input 4 times used to contain 4 full copies of it, and nesting such steps
 * multiplied the copies (mountain_lift ended up with 65 copies of Tectonic's whole terrain offset). Newer Lithostitched
 * (1.8.0+) made that blow up world creation (minutes + out of memory), so tools/GenClimate.java now writes binds.
 * <p>
 * Rules: a {@code bound} reads the NEAREST enclosing bind. Never put cache markers (flat_cache, cache_2d, cache_once,
 * interpolated) around anything that contains a {@code bound}: NoiseChunk fills those caches outside the bind. Caches
 * inside {@code value} are fine.
 */
public final class BindDensityFunctions {
    private BindDensityFunctions() {
    }

    public static final DeferredRegister<MapCodec<? extends DensityFunction>> TYPES =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, meowski.MOD_ID);

    static {
        TYPES.register("bind", () -> Bind.CODEC.codec());
        TYPES.register("bound", () -> Bound.CODEC.codec());
        TYPES.register("line_distance", () -> LineDistance.CODEC.codec());
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }

    /** Per-thread stack of bound values (binds can nest). */
    private static final class Stack {
        double[] values = new double[16];
        int size;

        void push(double v) {
            if (size == values.length) values = java.util.Arrays.copyOf(values, size * 2);
            values[size++] = v;
        }
    }

    private static final ThreadLocal<Stack> STACK = ThreadLocal.withInitial(Stack::new);

    public record Bind(DensityFunction value, DensityFunction body) implements DensityFunction {
        public static final KeyDispatchDataCodec<Bind> CODEC = KeyDispatchDataCodec.of(
                RecordCodecBuilder.mapCodec(i -> i.group(
                        DensityFunction.HOLDER_HELPER_CODEC.fieldOf("value").forGetter(Bind::value),
                        DensityFunction.HOLDER_HELPER_CODEC.fieldOf("body").forGetter(Bind::body)
                ).apply(i, Bind::new)));

        @Override
        public double compute(FunctionContext context) {
            double v = value.compute(context); // before pushing: binds inside value nest cleanly
            Stack stack = STACK.get();
            stack.push(v);
            try {
                return body.compute(context);
            } finally {
                stack.size--;
            }
        }

        @Override
        public void fillArray(double[] array, ContextProvider provider) {
            provider.fillAllDirectly(array, this); // point by point, so each point gets its own bound value
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new Bind(value.mapAll(visitor), body.mapAll(visitor)));
        }

        @Override
        public double minValue() {
            return body.minValue();
        }

        @Override
        public double maxValue() {
            return body.maxValue();
        }

        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return CODEC;
        }
    }

    public record Bound() implements DensityFunction {
        public static final Bound INSTANCE = new Bound();
        public static final KeyDispatchDataCodec<Bound> CODEC = KeyDispatchDataCodec.of(MapCodec.unit(INSTANCE));
        /** Wide but finite: vanilla uses ranges to skip work (e.g. max of non-overlapping inputs), never claim too little. */
        private static final double RANGE = 1.0e4;

        @Override
        public double compute(FunctionContext context) {
            Stack stack = STACK.get();
            if (stack.size == 0) {
                throw new IllegalStateException("meowskis:bound used outside a meowskis:bind (or under a cache marker)");
            }
            return stack.values[stack.size - 1];
        }

        @Override
        public void fillArray(double[] array, ContextProvider provider) {
            provider.fillAllDirectly(array, this);
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(this);
        }

        @Override
        public double minValue() {
            return -RANGE;
        }

        @Override
        public double maxValue() {
            return RANGE;
        }

        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return CODEC;
        }
    }

    /**
     * 2026-12-05: distance in BLOCKS to the zero line of a smooth 2D field: |v| / |gradient| (gradient from samples
     * step blocks away). Used on Tectonic's ridge noise so rivers can be shaped by real width (40-60 blocks) instead of
     * a noise threshold (whose width in blocks depends on how fast the noise changes there).
     */
    public record LineDistance(DensityFunction argument, double step) implements DensityFunction {
        public static final KeyDispatchDataCodec<LineDistance> CODEC = KeyDispatchDataCodec.of(
                RecordCodecBuilder.mapCodec(i -> i.group(
                        DensityFunction.HOLDER_HELPER_CODEC.fieldOf("argument").forGetter(LineDistance::argument),
                        com.mojang.serialization.Codec.DOUBLE.optionalFieldOf("step", 8.0).forGetter(LineDistance::step)
                ).apply(i, LineDistance::new)));

        /** Beyond this the answer is only "far" (FAR); the ring search goes this far out. */
        private static final double SEARCH = 96, FAR = 200;

        @Override
        public double compute(FunctionContext c) {
            // 1. quick estimate |v| / |gradient|: clearly far away -> stop (most of the world)
            // 2. otherwise search rings of growing radius (every step blocks) for a sign change of the field = the line;
            //    the gradient estimate alone jumps around where the line curves or two lines run close together
            int x = c.blockX(), y = c.blockY(), z = c.blockZ();
            double st = Math.max(1, step);
            double v = argument.compute(c);
            double gx = (at(x + 16, y, z) - at(x - 16, y, z)) / 32.0, gz = (at(x, y, z + 16) - at(x, y, z - 16)) / 32.0;
            double g = Math.sqrt(gx * gx + gz * gz);
            if (g > 1.0e-9 && Math.abs(v) / g > 2 * SEARCH) return FAR;
            boolean pos = v >= 0;
            double prev = 0;
            for (double r = st; r <= SEARCH; r += r < 6 * st ? st : 2 * st) { // fine near the line, coarser further out
                int n = Math.max(12, (int) Math.ceil(2 * Math.PI * r / 8.0));
                double nearest = Double.MAX_VALUE, bestA = 0;
                for (int i = 0; i < n; i++) {
                    double a = 2 * Math.PI * i / n;
                    double w = at((int) Math.round(x + r * Math.cos(a)), y, (int) Math.round(z + r * Math.sin(a)));
                    if ((w >= 0) != pos) {
                        // crossed between prev and r: linear guess along this ray
                        double d = prev + (r - prev) * Math.abs(v) / (Math.abs(v) + Math.abs(w) + 1.0e-12);
                        if (d < nearest) {
                            nearest = d;
                            bestA = a;
                        }
                    }
                }
                if (nearest != Double.MAX_VALUE) return refine(x, y, z, nearest, bestA, st);
                prev = r;
            }
            return FAR;
        }

        /**
         * v20b (2026-12-06, user: river banks had sharp corners): the ring search only knows the line to a few blocks and
         * in a few directions, so the distance came out in angular pieces. Starting from that guess, walk to the true
         * closest point: project onto the line (Newton step along the gradient), then slide along the line until the
         * offset to (x, z) is square to it. Falls back to the guess if this goes anywhere strange.
         */
        private double refine(int x, int y, int z, double guess, double a, double st) {
            double qx = x + guess * Math.cos(a), qz = z + guess * Math.sin(a);
            for (int it = 0; it < 3; it++) {
                int ix = (int) Math.round(qx), iz = (int) Math.round(qz);
                double gx = (at(ix + 4, y, iz) - at(ix - 4, y, iz)) / 8.0, gz = (at(ix, y, iz + 4) - at(ix, y, iz - 4)) / 8.0;
                double g2 = gx * gx + gz * gz;
                if (g2 < 1.0e-14) return guess;
                double v0 = at(ix, y, iz);
                // slide along the line (tangent t) so q - p is perpendicular to it
                double g = Math.sqrt(g2), tx = -gz / g, tz = gx / g;
                double along = (qx - x) * tx + (qz - z) * tz;
                qx -= along * tx;
                qz -= along * tz;
                // then back onto the line (linear value at the exact, non-integer point)
                double vq = v0 + gx * (qx - ix) + gz * (qz - iz);
                qx -= vq * gx / g2;
                qz -= vq * gz / g2;
            }
            double d = Math.sqrt((qx - x) * (qx - x) + (qz - z) * (qz - z));
            return Double.isFinite(d) && d <= guess + 2 * st ? d : guess;
        }

        private double at(int x, int y, int z) {
            return argument.compute(new SinglePointContext(x, y, z));
        }

        @Override
        public void fillArray(double[] array, ContextProvider provider) {
            provider.fillAllDirectly(array, this);
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            return visitor.apply(new LineDistance(argument.mapAll(visitor), step));
        }

        @Override
        public double minValue() {
            return 0;
        }

        @Override
        public double maxValue() {
            return FAR;
        }

        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return CODEC;
        }
    }
}
