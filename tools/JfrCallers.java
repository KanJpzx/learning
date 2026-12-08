import jdk.jfr.consumer.*;

import java.nio.file.Path;
import java.util.*;

/**
 * 2026-12-08: profile summary for the worldgen benchmark (tools/bench.ps1 writes bench-results/&lt;label&gt;.jfr).
 * 1. share of CPU samples per "owner" = the first frame of a mod (meowski / tectonic / streams / lithostitched /
 *    biolith) on the stack, else the vanilla stage (noise fill, surface, features, biomes, carvers, lighting...).
 * 2. for the given hot methods: the callers that lead to them.
 * Run: java tools/JfrCallers.java bench-results/step0.jfr [method-substring ...]
 */
public class JfrCallers {
    public static void main(String[] a) throws Exception {
        List<String> targets = Arrays.asList(a).subList(1, a.length);
        Map<String, Integer> owner = new HashMap<>();
        Map<String, Map<String, Integer>> callers = new HashMap<>();
        int total = 0;
        try (RecordingFile rf = new RecordingFile(Path.of(a[0]))) {
            while (rf.hasMoreEvents()) {
                RecordedEvent e = rf.readEvent();
                if (!e.getEventType().getName().equals("jdk.ExecutionSample")) continue;
                RecordedStackTrace st = e.getStackTrace();
                if (st == null) continue;
                List<RecordedFrame> fr = st.getFrames();
                total++;
                owner.merge(owner(fr), 1, Integer::sum);
                for (String t : targets) {
                    for (int i = 0; i < fr.size(); i++) {
                        if (!name(fr.get(i)).contains(t)) continue;
                        StringBuilder sb = new StringBuilder();
                        int added = 0;
                        for (int k = i + 1; k < fr.size() && added < 6; k++) {
                            String n = name(fr.get(k));
                            if (n.startsWith("java.") || n.contains("DensityFunctions$") || n.contains("lambda$")) continue;
                            sb.append(added == 0 ? "" : " <- ").append(n);
                            added++;
                        }
                        callers.computeIfAbsent(t, x -> new HashMap<>()).merge(sb.toString(), 1, Integer::sum);
                        break;
                    }
                }
            }
        }
        System.out.println("samples: " + total);
        print("by owner", owner, total, 25);
        for (String t : targets) print("callers of " + t, callers.getOrDefault(t, Map.of()), total, 12);
    }

    static String name(RecordedFrame f) {
        RecordedMethod m = f.getMethod();
        return m == null ? "?" : m.getType().getName() + "." + m.getName();
    }

    static final String[][] STAGES = {
            {"meowski", "MOD meowskis"}, {"dev.worldgen.tectonic", "MOD tectonic"}, {"streamsreflowing", "MOD streams"},
            {"lithostitched", "MOD lithostitched"}, {"biolith", "MOD biolith"},
            {"NoiseBasedChunkGenerator.doFill", "vanilla noise fill (terrain shape)"},
            {"NoiseBasedChunkGenerator.buildSurface", "vanilla surface rules"},
            {"NoiseBasedChunkGenerator.applyCarvers", "vanilla carvers"},
            {"ChunkGenerator.applyBiomeDecoration", "vanilla features (ores, trees...)"},
            {"NoiseBasedChunkGenerator.doCreateBiomes", "vanilla biomes"},
            {"ChunkGenerator.createStructures", "vanilla structure starts"},
            {"ChunkGenerator.createReferences", "vanilla structure refs"},
            {"lighting", "lighting"}, {"LightEngine", "lighting"}, {"ChunkSerializer", "saving"},
            {"RegionFile", "saving"}, {"NbtIo", "saving"},
    };

    static String owner(List<RecordedFrame> fr) {
        // the deepest (closest to the hot frame) mod frame wins; else the outermost vanilla stage
        for (RecordedFrame f : fr) {
            String n = name(f);
            for (int s = 0; s < 5; s++) if (n.contains(STAGES[s][0])) return s == 0 ? "MOD meowskis: " + n.replace("com.kanjpz.meowski.", "") : STAGES[s][1];
        }
        for (RecordedFrame f : fr) {
            String n = name(f);
            for (int s = 5; s < STAGES.length; s++) if (n.contains(STAGES[s][0])) return STAGES[s][1];
        }
        return "other (" + (fr.isEmpty() ? "?" : name(fr.get(0))) + ")";
    }

    static void print(String title, Map<String, Integer> m, int total, int max) {
        System.out.println("\n== " + title);
        m.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(max)
                .forEach(e -> System.out.printf("%6.2f%%  %s%n", 100.0 * e.getValue() / total, e.getKey()));
    }
}
