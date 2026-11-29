import java.nio.file.*;
import java.util.*;

/**
 * Writes Lithostitched modifiers that replace Tectonic's temperature_index / vegetation_index with group-based values.
 * args: outputDir
 */
public class GenIndex {
    static final double R = 0.03; // half width of the smooth ramp at each band edge
    static final double[] T_EDGES = {-0.45, -0.2, -0.05, 0.2, 0.45};
    static final double[] H_EDGES = {-0.35, -0.1, 0.05, 0.2, 0.3};

    // rows: frozen, cold, cool, warm, hot, very hot ; cols: arid, dry, medium, damp, wet, very wet
    static final int[][] T_INDEX = {
            {1, 1, 1, 1, 1, 1},
            {2, 2, 2, 2, 2, 2},
            {2, 2, 2, 2, 2, 2},
            {3, 3, 3, 3, 4, 4},
            {5, 4, 3, 3, 3, 4},
            {5, 5, 3, 3, 3, 4},
    };
    static final int[][] V_INDEX = {
            {2, 2, 2, 2, 2, 2},
            {2, 2, 2, 2, 2, 2},
            {2, 2, 2, 2, 2, 2},
            {2, 2, 2, 2, 3, 3},
            {1, 1, 2, 2, 2, 5},
            {1, 1, 2, 2, 2, 5},
    };

    public static void main(String[] a) throws Exception {
        Path dir = Path.of(a[0]);
        Files.createDirectories(dir);
        write(dir.resolve("terrain_temperature_index.json"), "tectonic:noise/temperature_index", T_INDEX,
                "Tectonic picks terrain shapes from a temperature index (1-5). Meowski sets it per biome group instead of from raw temperature.");
        write(dir.resolve("terrain_vegetation_index.json"), "tectonic:noise/vegetation_index", V_INDEX,
                "Tectonic picks terrain shapes from a vegetation index (1-5). Meowski sets it per biome group instead of from raw humidity.");
    }

    static void write(Path file, String target, int[][] table, String comment) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"type\": \"lithostitched:wrap_density_function\",\n");
        sb.append("  \"target_function\": \"").append(target).append("\",\n");
        sb.append("  \"wrapper_function\": {\n    \"type\": \"minecraft:flat_cache\",\n    \"argument\": {\n      \"type\": \"minecraft:cache_2d\",\n      \"argument\": {\n        \"type\": \"minecraft:spline\",\n        \"spline\": ");
        sb.append(outer(table));
        sb.append("\n      }\n    }\n  }\n}\n");
        Files.writeString(file, sb.toString());
    }

    /** Spline over temperature; each row's value is a spline over humidity. */
    static String outer(int[][] table) {
        List<String[]> pts = new ArrayList<>(); // location, value
        for (int r = 0; r < table.length; r++) {
            double lo = r == 0 ? -1.0 : T_EDGES[r - 1];
            double hi = r == table.length - 1 ? 1.0 : T_EDGES[r];
            String v = inner(table[r]);
            if (r > 0) pts.add(new String[]{fmt(lo + R), v});
            if (r < table.length - 1) pts.add(new String[]{fmt(hi - R), v});
        }
        return spline("minecraft:overworld/temperature", merge(pts));
    }

    static String inner(int[] row) {
        List<String[]> pts = new ArrayList<>();
        for (int c = 0; c < row.length; c++) {
            double lo = c == 0 ? -1.0 : H_EDGES[c - 1];
            double hi = c == row.length - 1 ? 1.0 : H_EDGES[c];
            String v = String.valueOf(row[c]);
            if (c > 0) pts.add(new String[]{fmt(lo + R), v});
            if (c < row.length - 1) pts.add(new String[]{fmt(hi - R), v});
        }
        List<String[]> m = merge(pts);
        if (m.size() == 1) return m.get(0)[1];
        return spline("minecraft:overworld/vegetation", m);
    }

    /** Drops points that sit between two points with the same value (keeps the spline flat there). */
    static List<String[]> merge(List<String[]> pts) {
        List<String[]> out = new ArrayList<>();
        for (int i = 0; i < pts.size(); i++) {
            boolean samePrev = i > 0 && pts.get(i - 1)[1].equals(pts.get(i)[1]);
            boolean sameNext = i < pts.size() - 1 && pts.get(i + 1)[1].equals(pts.get(i)[1]);
            if (samePrev && sameNext) continue;
            out.add(pts.get(i));
        }
        // collapse runs where all values are equal
        if (out.stream().map(p -> p[1]).distinct().count() == 1) { List<String[]> one = new ArrayList<>(); one.add(out.get(0)); return one; }
        return out;
    }

    static String spline(String coord, List<String[]> pts) {
        StringBuilder sb = new StringBuilder("{\"coordinate\": \"" + coord + "\", \"points\": [");
        for (int i = 0; i < pts.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append("{\"location\": ").append(pts.get(i)[0]).append(", \"derivative\": 0, \"value\": ").append(pts.get(i)[1]).append("}");
        }
        return sb.append("]}").toString();
    }

    static String fmt(double d) {
        return String.format(Locale.ROOT, "%.3f", d);
    }
}
