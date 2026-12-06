package com.kanjpz.meowski.worldgen.biome;

import com.kanjpz.meowski.meowski;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.biome.OverworldBiomes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

/**
 * Meowski's own biomes (datagen writes them to data/meowskis/worldgen/biome).
 * <p>
 * Placement is NOT done here: {@link ElevationBiomes} swaps them in by height / patches, and
 * {@link MeowskiBiomeBuilder#addBiomes} lists them once at an unreachable climate point so the biome source knows them.
 */
public final class ModBiomes {

    /**
     * Pine forest: a taiga with pines instead of spruces. Same colours, plants, animals and structures as taiga (built
     * from vanilla's taiga); the trees come from biome modifiers (vanilla taiga trees are removed like everywhere).
     * It shares the HIGH zone with taiga in big patches.
     */
    public static final ResourceKey<Biome> PINE_FOREST = key("pine_forest");


    private ModBiomes() {
    }

    public static void bootstrap(BootstrapContext<Biome> context) {
        var placed = context.lookup(Registries.PLACED_FEATURE);
        var carvers = context.lookup(Registries.CONFIGURED_CARVER);
        context.register(PINE_FOREST, OverworldBiomes.taiga(placed, carvers, false));
    }

    private static ResourceKey<Biome> key(String name) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(meowski.MOD_ID, name));
    }
}
