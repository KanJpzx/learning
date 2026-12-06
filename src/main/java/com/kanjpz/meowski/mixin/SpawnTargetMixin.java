package com.kanjpz.meowski.mixin;

import com.kanjpz.meowski.worldgen.biome.FloodedLand;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Climate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * World spawn: always on a real continent, never on an island.
 * <p>
 * Climate values alone can't tell a continent from a decent-sized island (Tectonic's spawn target accepts anything
 * from the coast inland, and even "well inland" values happen on islands). So we look at the land itself: searching
 * outward from 0,0 in rings, a spot qualifies when the ground is dry land (and not up a mountain) there AND at 16
 * spots 256 and 512 blocks around it in every direction (2 of them may be a lake / bay), i.e. the land is at least
 * ~1000 blocks across all round.
 * The closest such spot to 0,0 wins. If none is found within the search radius, fall back to a climate search for
 * well-inland values.
 */
@Mixin(Climate.Sampler.class)
public abstract class SpawnTargetMixin {

    /** Around the spawn, ground at least this high counts as land (sea level is 63; flat lowland sits at 62-64). */
    @Unique
    private static final double MEOWSKIS$LAND = 62.0;
    /** The spawn spot itself must be at least this high (dry). */
    @Unique
    private static final double MEOWSKIS$SPAWN_MIN = 64.0;
    /** How many of the 16 surrounding checks may be water (a lake, a river, a bay). */
    @Unique
    private static final int MEOWSKIS$ALLOWED_WET = 2;
    /** The spawn spot itself shouldn't be up a mountain. */
    @Unique
    private static final double MEOWSKIS$MAX_SPAWN = 180.0;
    /** How far out (blocks) and in what steps the search goes. */
    @Unique
    private static final int MEOWSKIS$SEARCH = 6144, MEOWSKIS$STEP = 128;

    @Unique
    private static final List<Climate.ParameterPoint> MEOWSKIS$INLAND = List.of(
            point(Climate.Parameter.span(-1.0F, -0.16F)),
            point(Climate.Parameter.span(0.16F, 1.0F)));

    /** v15b (user: Dry must never be more than 10k away; 9k -> 10k on 2026-12-05 for all three groups): the spawn must have Dry land within this many blocks. Dry
     *  follows Tectonic's huge climate areas (and part of each lies on the sea), so without this the nearest Dry
     *  land was sometimes 15k+ away. */
    @Unique
    private static final int MEOWSKIS$DRY_REACH = 10000;
    /** 2026-12-05 (user: nearest Frozen was 20k away; keep Frozen, Tropical and Dry within 10k): Frozen and Tropical land
     *  must be within reach too. Those regions are big, so a coarser grid is enough (and the ground check is costly). */
    @Unique
    private static final int MEOWSKIS$GROUP_STEP = 512;
    /** Continentalness from which the biome builder places inland (non-coast) biomes. */
    @Unique
    private static final double MEOWSKIS$INLAND_C = -0.11;
    /** Dry land is sampled once, on this grid, out to MEOWSKIS$DRY_SCAN from 0,0. */
    @Unique
    private static final int MEOWSKIS$DRY_STEP = 256, MEOWSKIS$DRY_SCAN = 22000;
    /** Spawn candidates are searched out to here when a Dry-land rule is on. */
    @Unique
    private static final int MEOWSKIS$DRY_SEARCH = 12288;

    @Inject(method = "findSpawnPosition", at = @At("HEAD"), cancellable = true)
    private void meowskis$spawnOnContinent(CallbackInfoReturnable<BlockPos> cir) {
        Climate.Sampler self = (Climate.Sampler) (Object) this;
        if (self.spawnTarget().isEmpty()) return; // not the overworld
        // Dry land near 0,0, as {x, z} lists: badlands regions, desert, and any Dry land
        List<int[]> badlands = new java.util.ArrayList<>(), desert = new java.util.ArrayList<>(), anyDry = new java.util.ArrayList<>();
        for (int x = -MEOWSKIS$DRY_SCAN; x <= MEOWSKIS$DRY_SCAN; x += MEOWSKIS$DRY_STEP) {
            for (int z = -MEOWSKIS$DRY_SCAN; z <= MEOWSKIS$DRY_SCAN; z += MEOWSKIS$DRY_STEP) {
                if ((long) x * x + (long) z * z > (long) MEOWSKIS$DRY_SCAN * MEOWSKIS$DRY_SCAN) continue;
                int side = com.kanjpz.meowski.worldgen.biome.DryBiomes.slice(QuartPos.fromBlock(x), QuartPos.fromBlock(z), self);
                if (side < 0 || meowskis$ground(self, x, z) < MEOWSKIS$SPAWN_MIN) continue;
                anyDry.add(new int[]{x, z});
                if (side == com.kanjpz.meowski.worldgen.biome.DryBiomes.BADLANDS) badlands.add(new int[]{x, z});
                if (side == com.kanjpz.meowski.worldgen.biome.DryBiomes.DESERT) desert.add(new int[]{x, z});
            }
        }
        // Frozen and Tropical land near 0,0 (climate first: it is cheap; the ground only for those spots)
        List<int[]> frozen = new java.util.ArrayList<>(), tropical = new java.util.ArrayList<>();
        for (int x = -MEOWSKIS$DRY_SCAN; x <= MEOWSKIS$DRY_SCAN; x += MEOWSKIS$GROUP_STEP) {
            for (int z = -MEOWSKIS$DRY_SCAN; z <= MEOWSKIS$DRY_SCAN; z += MEOWSKIS$GROUP_STEP) {
                if ((long) x * x + (long) z * z > (long) MEOWSKIS$DRY_SCAN * MEOWSKIS$DRY_SCAN) continue;
                net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext at =
                        new net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext(x, 0, z);
                int group = com.kanjpz.meowski.worldgen.biome.MeowskiBiomeBuilder.groupAt(
                        (float) self.temperature().compute(at), (float) self.humidity().compute(at));
                boolean frozenHere = group == com.kanjpz.meowski.worldgen.biome.MeowskiBiomeBuilder.FROZEN;
                if (!frozenHere && group != com.kanjpz.meowski.worldgen.biome.MeowskiBiomeBuilder.TROPICAL) continue;
                // land check by continentalness (inland > -0.11, as in MeowskiBiomeBuilder): far cheaper than the
                // ground height, which made world creation ~90 s slower with this many spots
                if (self.continentalness().compute(at) < MEOWSKIS$INLAND_C) continue;
                (frozenHere ? frozen : tropical).add(new int[]{x, z});
            }
        }
        // best first: everything within reach (badlands AND desert AND Frozen AND Tropical), then any Dry + Frozen +
        // Tropical, then drop one group at a time, then the old Dry-only rules, then the plain continent rule
        List<List<List<int[]>>> tries = List.of(
                List.of(badlands, desert, frozen, tropical), List.of(anyDry, frozen, tropical),
                List.of(anyDry, frozen), List.of(anyDry, tropical), List.of(frozen, tropical),
                List.of(badlands, desert), List.of(badlands), List.of(desert), List.of(anyDry));
        for (List<List<int[]>> need : tries) {
            if (need.stream().anyMatch(List::isEmpty)) continue;
            BlockPos p = meowskis$search(self, need, MEOWSKIS$DRY_SEARCH);
            if (p != null) {
                com.kanjpz.meowski.meowski.LOGGER.info("Meowskis spawn at {} {} (rule {} of {}: {} groups within {} blocks)",
                        p.getX(), p.getZ(), tries.indexOf(need) + 1, tries.size(), need.size(), MEOWSKIS$DRY_REACH);
                cir.setReturnValue(p);
                return;
            }
        }
        BlockPos p = meowskis$search(self, null, MEOWSKIS$SEARCH);
        cir.setReturnValue(p != null ? p : Climate.findSpawnPosition(MEOWSKIS$INLAND, self));
    }

    /** Closest good continent spot to 0,0 (rings outward); with need != null it also needs land of every listed kind
     *  within reach. */
    @Unique
    private static BlockPos meowskis$search(Climate.Sampler sampler, List<List<int[]>> need, int search) {
        for (int r = 0; r <= search; r += MEOWSKIS$STEP) {
            int points = Math.max(1, (int) Math.round(2 * Math.PI * r / MEOWSKIS$STEP));
            for (int i = 0; i < points; i++) {
                double a = 2 * Math.PI * i / points;
                int x = (int) Math.round(r * Math.cos(a)), z = (int) Math.round(r * Math.sin(a));
                if (!meowskis$onContinent(sampler, x, z)) continue;
                if (need == null || need.stream().allMatch(l -> meowskis$near(l, x, z))) return new BlockPos(x, 0, z);
            }
        }
        return null;
    }

    @Unique
    private static boolean meowskis$near(List<int[]> dry, int x, int z) {
        long reach2 = (long) MEOWSKIS$DRY_REACH * MEOWSKIS$DRY_REACH;
        for (int[] d : dry) {
            long dx = d[0] - x, dz = d[1] - z;
            if (dx * dx + dz * dz <= reach2) return true;
        }
        return false;
    }

    @Unique
    private static boolean meowskis$onContinent(Climate.Sampler sampler, int x, int z) {
        double here = meowskis$ground(sampler, x, z);
        if (here < MEOWSKIS$SPAWN_MIN || here > MEOWSKIS$MAX_SPAWN) return false;
        // never in a Dry region: spawn in the normal world, the deserts are a trip away
        if (com.kanjpz.meowski.worldgen.biome.DryBiomes.slice(QuartPos.fromBlock(x), QuartPos.fromBlock(z), sampler) >= 0) return false;
        int wet = 0;
        for (int radius = 256; radius <= 512; radius += 256) {
            int d = (int) Math.round(radius * 0.7071);
            int[][] around = {{radius, 0}, {-radius, 0}, {0, radius}, {0, -radius}, {d, d}, {d, -d}, {-d, d}, {-d, -d}};
            for (int[] o : around) {
                if (meowskis$ground(sampler, x + o[0], z + o[1]) < MEOWSKIS$LAND && ++wet > MEOWSKIS$ALLOWED_WET) return false;
            }
        }
        return true;
    }

    @Unique
    private static double meowskis$ground(Climate.Sampler sampler, int x, int z) {
        return FloodedLand.estimatedSurface(QuartPos.fromBlock(x), QuartPos.fromBlock(z), sampler);
    }

    @Unique
    private static Climate.ParameterPoint point(Climate.Parameter weirdness) {
        Climate.Parameter full = Climate.Parameter.span(-1.0F, 1.0F);
        return Climate.parameters(full, full, Climate.Parameter.span(0.2F, 1.0F), full, Climate.Parameter.point(0.0F),
                weirdness, 0.0F);
    }
}
