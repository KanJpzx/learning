package com.kanjpz.meowski.worldgen.density;

import com.kanjpz.meowski.meowski;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;


/** Density function wrapper round {@link DryContinentMap} (the Dry continents, v7); see there for the modes. */
public record DryContinent(String mode, DensityFunction input, DensityFunction.NoiseHolder noise, long salt)
        implements DensityFunction {

    public DryContinent(String mode, DensityFunction input, DensityFunction.NoiseHolder noise) {
        this(mode, input, noise, DryContinentMap.salt(noise::getValue)); // only a fallback, see compute()
    }

    /**
     * v7.2: the layout is seeded straight from the world seed when the server starts, NOT through the density
     * function noise wiring (in this modpack the wired copy never reached us, so terrain, climate and biomes used an
     * unseeded fallback and the biome step saw no continent at all). Terrain, climate, the biome step and /climate all
     * read this one active noise, so they always agree.
     */
    public static void activateForSeed(long seed) {
        net.minecraft.world.level.levelgen.synth.NormalNoise n = net.minecraft.world.level.levelgen.synth.NormalNoise.create(
                new net.minecraft.world.level.levelgen.XoroshiroRandomSource(seed).forkPositional()
                        .fromHashOf(meowski.MOD_ID + ":dry_continent"),
                new net.minecraft.world.level.levelgen.synth.NormalNoise.NoiseParameters(-7, 1.0, 0.5));
        DryContinentMap.Noise3 noise3 = n::getValue;
        long salt = DryContinentMap.salt(noise3);
        DryContinentMap.activate(noise3, salt);
        com.mojang.logging.LogUtils.getLogger().info("[meowski] Dry continents ACTIVE (seed {}), within 15k of 0,0:{}",
                seed, DryContinentMap.describe(salt, 15000));
    }

    public static final MapCodec<DryContinent> DATA_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("mode").forGetter(DryContinent::mode),
            DensityFunction.HOLDER_HELPER_CODEC.optionalFieldOf("input", DensityFunctions.zero()).forGetter(DryContinent::input),
            DensityFunction.NoiseHolder.CODEC.fieldOf("noise").forGetter(DryContinent::noise)
    ).apply(i, DryContinent::new));
    public static final KeyDispatchDataCodec<DryContinent> CODEC = KeyDispatchDataCodec.of(DATA_CODEC);

    public static final DeferredRegister<MapCodec<? extends DensityFunction>> TYPES =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, meowski.MOD_ID);

    static {
        TYPES.register("dry_continent", () -> DATA_CODEC);
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.server.ServerAboutToStartEvent e) ->
                        activateForSeed(e.getServer().getWorldData().worldGenOptions().seed()));
    }

    @Override
    public double compute(FunctionContext ctx) {
        double raw = mode.equals("land") ? input.compute(ctx) : 0.0;
        DryContinentMap.Noise3 active = DryContinentMap.activeNoise();
        return active != null
                ? DryContinentMap.evaluate(mode, raw, ctx.blockX(), ctx.blockZ(), active, DryContinentMap.activeSalt())
                : DryContinentMap.evaluate(mode, raw, ctx.blockX(), ctx.blockZ(), noise::getValue, salt);
    }

    // ---- DensityFunction plumbing ---------------------------------------------------------------------------------
    @Override
    public void fillArray(double[] array, ContextProvider provider) {
        provider.fillAllDirectly(array, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new DryContinent(mode, input.mapAll(visitor), visitor.visitNoise(noise)));
    }

    @Override
    public double minValue() {
        return mode.equals("land") ? Math.min(input.minValue(), DryContinentMap.MOAT_DEEP) : -1.0;
    }

    @Override
    public double maxValue() {
        return mode.equals("land") ? Math.max(input.maxValue(), DryContinentMap.LAND_MAX) : 1.0;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }
}
