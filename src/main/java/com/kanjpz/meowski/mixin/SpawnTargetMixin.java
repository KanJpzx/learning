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

    @Inject(method = "findSpawnPosition", at = @At("HEAD"), cancellable = true)
    private void meowskis$spawnOnContinent(CallbackInfoReturnable<BlockPos> cir) {
        Climate.Sampler self = (Climate.Sampler) (Object) this;
        if (self.spawnTarget().isEmpty()) return; // not the overworld
        for (int r = 0; r <= MEOWSKIS$SEARCH; r += MEOWSKIS$STEP) {
            int points = Math.max(1, (int) Math.round(2 * Math.PI * r / MEOWSKIS$STEP));
            for (int i = 0; i < points; i++) {
                double a = 2 * Math.PI * i / points;
                int x = (int) Math.round(r * Math.cos(a)), z = (int) Math.round(r * Math.sin(a));
                if (meowskis$onContinent(self, x, z)) {
                    cir.setReturnValue(new BlockPos(x, 0, z));
                    return;
                }
            }
        }
        cir.setReturnValue(Climate.findSpawnPosition(MEOWSKIS$INLAND, self));
    }

    @Unique
    private static boolean meowskis$onContinent(Climate.Sampler sampler, int x, int z) {
        double here = meowskis$ground(sampler, x, z);
        if (here < MEOWSKIS$SPAWN_MIN || here > MEOWSKIS$MAX_SPAWN) return false;
        // never on a Dry continent (v7): spawn in the normal world, the deserts are a trip away
        net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext at =
                new net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext(x, 0, z);
        if (com.kanjpz.meowski.worldgen.biome.MeowskiBiomeBuilder.groupAt((float) sampler.temperature().compute(at),
                (float) sampler.humidity().compute(at)) == com.kanjpz.meowski.worldgen.biome.MeowskiBiomeBuilder.DRY) return false;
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
