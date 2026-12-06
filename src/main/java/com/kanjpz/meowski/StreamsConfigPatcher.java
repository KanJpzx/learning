package com.kanjpz.meowski;

import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Same idea as {@link TectonicConfigPatcher}, for Streams Reflowing: writes our tuned river settings into
 * config/streamsreflowing.properties (plain key=value). Values are the ones tested in the dev run (2026-12-04).
 * <p>
 * Runs at mod construction AND right before a world/server starts: on a brand-new install Streams may not have
 * written its file yet when we are constructed; by world start it has, and Streams re-reads the file when it
 * changes. Most of these settings only affect newly generated land.
 * <p>
 * Every key in the file is set, so players get exactly the dev-run setup.
 */
public class StreamsConfigPatcher {

    private static final Map<String, String> DESIRED_VALUES = new LinkedHashMap<>();
    static {
        // ---- planning ----
        DESIRED_VALUES.put("generateStreams", "true");
        DESIRED_VALUES.put("generateLakes", "true");
        DESIRED_VALUES.put("terrainAccuracyLevel", "MEDIUM");
        DESIRED_VALUES.put("watershedSize", "BLOCKS_768");
        DESIRED_VALUES.put("riverDrainageSize", "1");
        DESIRED_VALUES.put("terrainFit", "-1");
        DESIRED_VALUES.put("adaptiveGridRead", "true");
        DESIRED_VALUES.put("fastTerrainEstimate", "true");
        DESIRED_VALUES.put("legacyStreamShaping", "false");

        // ---- where streams may go ----
        DESIRED_VALUES.put("streamDimensions", "minecraft:overworld");
        DESIRED_VALUES.put("outletBiomes", "#minecraft:is_river,#minecraft:is_ocean,#c:is_swamp,#c:is_wet");
        DESIRED_VALUES.put("connectNearbyWater", "false");
        DESIRED_VALUES.put("connectRadius", "-1");

        // ---- how many, how long, how they branch ----
        DESIRED_VALUES.put("wetnessMultiplier", "1.0");
        DESIRED_VALUES.put("wetnessDryFloor", "0.02"); // default 0.1: almost no streams in dry climates
        DESIRED_VALUES.put("growDensity", "0.75");
        DESIRED_VALUES.put("minStreamLength", "50");
        DESIRED_VALUES.put("minLengthScope", "2");
        DESIRED_VALUES.put("lakeMinArea", "1024.0");
        DESIRED_VALUES.put("lakeMaxArea", "0.0");

        // ---- width, depth, winding ----
        DESIRED_VALUES.put("widthScale", "1.3");
        DESIRED_VALUES.put("baseWidth", "0.4");
        DESIRED_VALUES.put("maxWidth", "22.0");
        DESIRED_VALUES.put("meanderStrength", "1.2");
        DESIRED_VALUES.put("streamDepth", "0.35"); // 2026-12-05: 0.45 -> 0.35 (user: rivers a bit less deep). Streams only: Tectonic's big rivers stay RIVER_DEEPEN 0.12 (shallower exposes its underground rivers). Default 0.24
        DESIRED_VALUES.put("widthFollowsSlope", "0.5");
        DESIRED_VALUES.put("widthFollowsClimate", "0.5");
        DESIRED_VALUES.put("widthVariation", "0.5");
        DESIRED_VALUES.put("depthFollowsTerrain", "0.5");
        DESIRED_VALUES.put("bendAsymmetry", "0.5");
        DESIRED_VALUES.put("channelBars", "0.5");
        DESIRED_VALUES.put("deltaMouths", "0.5");
        DESIRED_VALUES.put("containmentBerm", "true");
        DESIRED_VALUES.put("bankNoise", "0.21");

        // ---- banks, plants, scenery ----
        DESIRED_VALUES.put("customBanks", "true");
        DESIRED_VALUES.put("allWaterBanks", "1");
        DESIRED_VALUES.put("bankFeatures", "3");
        DESIRED_VALUES.put("vegetation", "1");
        DESIRED_VALUES.put("allWaterFlora", "1");
        DESIRED_VALUES.put("floraRadius", "5");
        DESIRED_VALUES.put("bankGrassPercent", "20");
        DESIRED_VALUES.put("biomeBoostPercent", "4");
        DESIRED_VALUES.put("underwaterFlora", "3");
        DESIRED_VALUES.put("underwaterFloraPercent", "15");

        // ---- river biome marking ----
        DESIRED_VALUES.put("rebiomeStreams", "1");
        DESIRED_VALUES.put("rebiomeLakes", "1");

        // ---- water behaviour (currents, boats, mobs) ----
        DESIRED_VALUES.put("vanillaWaterFlow", "true");
        DESIRED_VALUES.put("flowVanillaRivers", "true");
        DESIRED_VALUES.put("riverSeamAgreement", "true");
        DESIRED_VALUES.put("spillOverWater", "true");
        DESIRED_VALUES.put("spillOnStreamsOnly", "true");
        DESIRED_VALUES.put("boatsFloatOnFlowingWater", "true");
        DESIRED_VALUES.put("waterMobsIgnoreFlow", "true");
        // 2026-12-04: very weak, slow currents so rivers barely affect swimming / boating.
        // Push values: 1.0 = vanilla flowing-water push, 0 = none (applies to ALL flowing water).
        DESIRED_VALUES.put("itemDriftSpeed", "0.4"); // blocks per second (was 1.5)
        DESIRED_VALUES.put("playerPush", "0.25");    // was 1.2
        DESIRED_VALUES.put("boatPush", "0.25");      // was 2.0
        DESIRED_VALUES.put("mobPush", "0.25");       // was 1.2
        DESIRED_VALUES.put("vesselDriftSpeed", "7.5"); // Sable physics vessels, blocks per second (was 30.0)
        DESIRED_VALUES.put("mobsHoldInCurrent", "");
        DESIRED_VALUES.put("mobsDriftInCurrent", "");

        // ---- where streams may go / compat (rest) ----
        DESIRED_VALUES.put("streamBiomeBlacklist", "terralith:yellowstone,terrestria:caldera,biomeswevegone:crag_gardens");
        DESIRED_VALUES.put("reterraforgedCompat", "true");
        DESIRED_VALUES.put("biomeBoostBlacklist", "");
        DESIRED_VALUES.put("underwaterFloraBiomeBlacklist", "");
        DESIRED_VALUES.put("alignReadPoints", "true");

        // ---- other mods' water ----
        DESIRED_VALUES.put("physicsModWater", "1");
        DESIRED_VALUES.put("bakedFluidWhenFlowingFluids", "true");
        DESIRED_VALUES.put("forceBakedFluid", "false");

        // ---- performance, multiplayer, misc ----
        DESIRED_VALUES.put("offloadRegionBuilds", "false");
        DESIRED_VALUES.put("helpPrepareRegions", "true");
        DESIRED_VALUES.put("helpRegionsAtOnce", "3");
        DESIRED_VALUES.put("fastChunkLoading", "true");
        DESIRED_VALUES.put("welcomeMessage", "true");
        DESIRED_VALUES.put("wands", "true");
        DESIRED_VALUES.put("serverStreamParticles", "true");
    }

    public static void applyDesiredSettings() {
        Path configPath = FMLPaths.CONFIGDIR.get().resolve("streamsreflowing.properties");
        if (!Files.exists(configPath)) {
            System.out.println("[Meowskis] streamsreflowing.properties not found yet, will retry at world start.");
            return;
        }
        try {
            String content = Files.readString(configPath, StandardCharsets.UTF_8);
            String original = content;
            for (Map.Entry<String, String> e : DESIRED_VALUES.entrySet()) {
                Pattern p = Pattern.compile("(?m)^(" + Pattern.quote(e.getKey()) + "\\s*=).*$");
                Matcher m = p.matcher(content);
                if (m.find()) {
                    content = m.replaceFirst(Matcher.quoteReplacement(m.group(1) + e.getValue()));
                } else {
                    System.out.println("[Meowskis] Could not find streams key '" + e.getKey() + "' to patch — skipping.");
                }
            }
            if (!content.equals(original)) {
                Files.writeString(configPath, content, StandardCharsets.UTF_8);
                System.out.println("[Meowskis] Applied Meowskis river defaults to streamsreflowing.properties.");
            }
        } catch (IOException e) {
            System.out.println("[Meowskis] Failed to patch streamsreflowing.properties: " + e.getMessage());
        }
    }
}
