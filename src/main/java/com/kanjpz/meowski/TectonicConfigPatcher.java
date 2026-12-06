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

public class TectonicConfigPatcher {

    // Add/adjust any key here — value is written exactly as-is into the JSON.
    // Sourced from your tuned tectonic.json (not the Midgard reference
    // screenshots). minor_version is deliberately excluded — Tectonic
    // manages that field itself for config migrations.
    // Caveat: this patches by key name only, not by section. If a future
    // Tectonic config version reuses the same key name in two different
    // sections with different intended values, only the first match in the
    // file gets patched - checked against the current schema, no collisions.
    private static final Map<String, String> DESIRED_VALUES = new LinkedHashMap<>();
    static {
        // biomes
        // 2026-11-22 smooth climate: single-octave noise (data/minecraft/worldgen/noise), 2x larger (scale 0.25 -> 0.12),
        // multiplier 1.9 restores the value spread so Frozen / Dry still get their share. Simulated in scratch climsim.
        // 2026-11-26: back to 0.25 (still single octave = smooth edges): at 0.12 there were only ~3 Frozen regions per
        // 17k x 17k blocks, so snow / jungle were often 6-9k away. At 0.25 every group is ~1-1.4k away (90%: under
        // 2.2-3k, worst ~4.6k), simulated in scratch climsim/Sim6.java.
        // 2026-11-27: bigger, more varied groups that are still close: scale 0.2, multiplier 2.2, plus a weak second
        // octave (0.3) in temperature / vegetation for irregular region shapes. Frozen ~17%, Dry ~11%, Tropical ~12%,
        // Swamps ~7%; each typically 1-1.8k away, 90% within ~2.7-3.8k (scratch climsim/Sim7.java).
        // 2026-11-27 v6.15: everything ~3x bigger (user: biomes felt too small / chaotic; groups may be further apart):
        // scale 0.2 -> 0.067. Region noises (GenClimate SIZE), patches (ZoneWobble) and continents scaled with it.
        // 2026-12-05: 0.067 / 2.2 -> 0.09 / 2.6 (user: keep Frozen / Tropical / Dry within 10k; regions ~75% of before).
        // KEEP IN SYNC with tools/GenClimate.java CLIMATE_SCALE / CLIMATE_MUL (dry_x etc. copy the climate).
        DESIRED_VALUES.put("temperature_multiplier", "2.6");
        DESIRED_VALUES.put("temperature_offset", "0.0");
        DESIRED_VALUES.put("temperature_scale", "0.09");
        DESIRED_VALUES.put("vegetation_multiplier", "2.6");
        DESIRED_VALUES.put("vegetation_offset", "0.0");
        DESIRED_VALUES.put("vegetation_scale", "0.09");

        // caves
        DESIRED_VALUES.put("carvers_enabled", "true");
        DESIRED_VALUES.put("cheese_additive", "0.27"); // 2026-11-30: back to 0.27 (0.2 tried 2026-11-29, user preferred the old caverns)
        DESIRED_VALUES.put("cheese_enabled", "true");
        DESIRED_VALUES.put("depth_cutoff_size", "0.1");
        DESIRED_VALUES.put("depth_cutoff_start", "0.1");
        DESIRED_VALUES.put("noodle_additive", "-0.075");
        DESIRED_VALUES.put("noodle_enabled", "false"); // 2026-11-29: no tiny noodle tunnels (fewer, bigger caves)
        DESIRED_VALUES.put("ore_fix", "true"); // 2026-11-29: spread ores over the deeper world (min_y -128)
        DESIRED_VALUES.put("spaghetti_enabled", "true");

        // continents
        DESIRED_VALUES.put("continents_scale", "0.15"); // unused: the continent noise is replaced by meowskis:continents (continents_noise.json)
        DESIRED_VALUES.put("erosion_scale", "0.18"); // thicker, smoother mountain ranges (was 0.25)
        DESIRED_VALUES.put("flat_terrain_skew", "0.3");
        DESIRED_VALUES.put("jungle_pillars", "true");
        DESIRED_VALUES.put("ocean_offset", "-0.8");
        DESIRED_VALUES.put("ridge_scale", "0.2"); // lower = wider rivers (2026-11-22: 0.25 -> 0.2)
        DESIRED_VALUES.put("river_ice", "false");
        DESIRED_VALUES.put("river_lanterns", "false");
        DESIRED_VALUES.put("rolling_hills", "false");
        DESIRED_VALUES.put("underground_rivers", "false"); // 2026-12-05: off. They follow the surface rivers and showed up as pillars / roofs whenever a river was not dug ~15 deeper; v20 rivers have a fixed shape instead

        // experimental
        DESIRED_VALUES.put("alternate_continents_scaling", "true");
        DESIRED_VALUES.put("alternate_erosion_scaling", "true");
        DESIRED_VALUES.put("improved_jungle_pillars", "true");

        // general
        DESIRED_VALUES.put("mod_enabled", "true");
        DESIRED_VALUES.put("snow_start_offset", "128");

        // global_terrain
        // 2026-11-22 height: peaks well above the clouds (Y 192). Mountains ~Y 280-320, lowlands barely change.
        DESIRED_VALUES.put("elevation_boost", "0.7");
        DESIRED_VALUES.put("lava_tunnels", "true");
        DESIRED_VALUES.put("max_y", "448");
        DESIRED_VALUES.put("min_y", "-128"); // 2026-11-29: 64 deeper for caves only; the surface does not move
        DESIRED_VALUES.put("ultrasmooth", "true");
        DESIRED_VALUES.put("vertical_scale", "1.25");

        // islands
        DESIRED_VALUES.put("enabled", "false");
        DESIRED_VALUES.put("noise_multiplier", "1.0");
        DESIRED_VALUES.put("noise_offset", "0.0");
        DESIRED_VALUES.put("noise_scale", "0.11");

        // oceans
        DESIRED_VALUES.put("deep_ocean_depth", "-0.5");
        DESIRED_VALUES.put("monument_offset", "-30");
        DESIRED_VALUES.put("ocean_depth", "-0.3");
        DESIRED_VALUES.put("remove_frozen_ocean_ice", "false");
    }

    public static void applyDesiredSettings() {
        Path configPath = FMLPaths.CONFIGDIR.get().resolve("tectonic.json");

        if (!Files.exists(configPath)) {
            // Tectonic hasn't written its config yet — shouldn't happen if
            // ordering="AFTER" is set correctly, but bail out safely if it does.
            System.out.println("[Meowskis] tectonic.json not found yet, skipping config patch.");
            return;
        }

        try {
            String content = Files.readString(configPath, StandardCharsets.UTF_8);
            boolean changed = false;

            for (Map.Entry<String, String> entry : DESIRED_VALUES.entrySet()) {
                String key = entry.getKey();
                String newValue = entry.getValue();

                // Matches:  "key": <value>,   or   "key": <value>  (no trailing comma, e.g. last field in a block)
                Pattern pattern = Pattern.compile(
                        "(\"" + Pattern.quote(key) + "\"\\s*:\\s*)([^,\\n\\r]+)"
                );
                Matcher matcher = pattern.matcher(content);

                if (matcher.find()) {
                    String currentValue = matcher.group(2).trim();
                    // Preserve a trailing comma if the original had one.
                    String replacement = matcher.group(1) + newValue
                            + (currentValue.endsWith(",") ? "," : "");
                    String updated = matcher.replaceFirst(Matcher.quoteReplacement(replacement));
                    if (!updated.equals(content)) {
                        content = updated;
                        changed = true;
                    }
                } else {
                    System.out.println("[Meowskis] Could not find tectonic key '" + key + "' to patch — skipping.");
                }
            }

            if (changed) {
                Files.writeString(configPath, content, StandardCharsets.UTF_8);
                System.out.println("[Meowskis] Applied Meowskis terrain defaults to tectonic.json.");
                reloadTectonicConfig();
            }

        } catch (IOException e) {
            System.out.println("[Meowskis] Failed to patch tectonic.json: " + e.getMessage());
        }
    }

    /**
     * Tectonic reads tectonic.json into memory when it starts, which is BEFORE we patch it (we load after
     * Tectonic). Without this, a fresh install would play its first session on Tectonic's defaults.
     * Reflection, so a Tectonic update that renames this only skips the reload instead of crashing.
     */
    private static void reloadTectonicConfig() {
        try {
            Object holder = Class.forName("dev.worldgen.tectonic.Tectonic").getField("CONFIG").get(null);
            holder.getClass().getMethod("load").invoke(holder);
            System.out.println("[Meowskis] Reloaded Tectonic config.");
        } catch (Throwable t) {
            System.out.println("[Meowskis] Could not reload Tectonic config (applies next launch): " + t);
        }
    }
}