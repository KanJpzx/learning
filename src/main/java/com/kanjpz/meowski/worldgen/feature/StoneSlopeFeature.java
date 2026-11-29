package com.kanjpz.meowski.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * STONY SLOPES: steep slopes in non-snowy biomes lose their grass and dirt and become rock (stone, andesite,
 * cobblestone, mossy cobblestone).
 * <p>
 * Every column of every chunk is treated as a possible slope. In 4 passes:
 * <ol>
 *   <li><b>Steepness</b> of each column from the terrain height around it. It's the real slope in ANY direction
 *       (x and z together, so diagonal slopes count fully), measured 1 and 2 blocks away; the steeper one wins.</li>
 *   <li><b>Core rock</b>: steeper than {@link #STEEP} (~68°). The exact limit wobbles a little with a smooth noise,
 *       so the rock edge is ragged but in solid patches, never random single blocks.</li>
 *   <li><b>Spread</b>: slopes that are still fairly steep ({@link #CONTINUE}, ~50°) become rock too when core rock
 *       is within {@link #SPREAD} blocks. So a very steep cliff carries on into the less steep slope next to it.</li>
 *   <li><b>Fill holes</b>: a column with rock on at least {@link #FILL_NEIGHBOURS} of its 8 neighbours becomes rock,
 *       so no lonely dirt blocks are left in a rock face.</li>
 * </ol>
 * Rock = plain stone with chaotic blobs of andesite, cobblestone and mossy cobblestone ({@link RockBlobs}), and the
 * blobs carry on into the stone below the slope, so a cliff isn't just a thin coating.
 * <p>
 * Only the soil layer at the top is replaced: from the surface down to the first block that isn't soil
 * (#dirt: grass, dirt, coarse/rooted dirt, podzol, moss, mycelium, mud... plus gravel). It stops at stone or at a
 * cave, so cave floors and ceilings are never touched.
 * <p>
 * Skipped: snowy columns (the snow feature handles those), badlands (incl. wooded badlands), columns under water, and pits: spots that are much lower
 * than the ground on both sides (cave openings and ravines cut into the surface; their floors aren't slopes).
 * <p>
 * Runs in RAW_GENERATION, the very first feature step, so moss, dirt mixes, boulders, trees and plants all come
 * after it and simply don't grow on the rock.
 */
public class StoneSlopeFeature extends Feature<NoneFeatureConfiguration> {

    /** Blocks up per block across where slopes become core rock. 2.5 ≈ 68°, 2.0 ≈ 63°, 2.75 ≈ 70°, 3.0 ≈ 72°. */
    private static final double STEEP = 2.5;
    /** How much the core limit wobbles (ragged edge in patches). 0 = exact line. */
    private static final double EDGE_WOBBLE = 0.35;
    /** Slopes at least this steep turn to rock when core rock is nearby. 1.2 ≈ 50°, 1.0 = 45°. */
    private static final double CONTINUE = 1.2;
    /** How far (blocks) core rock reaches into nearby, less steep slopes. */
    private static final int SPREAD = 2;
    /** A column with rock on this many of its 8 neighbours becomes rock (fills holes). */
    private static final int FILL_NEIGHBOURS = 5;
    /** A spot this many blocks lower than the ground on BOTH sides is a pit (cave opening/ravine), not a slope. */
    private static final int PIT_DEPTH = 3;
    /** Deepest the soil layer gets replaced. */
    private static final int MAX_DEPTH = 8;
    /** How deep below a rocky slope's surface the stone gets rock blobs too (so it isn't just a coating). */
    private static final int ROCK_DEPTH = 16;

    /** Measuring reaches 2 blocks; spreading 2 more; hole filling 1 more → look this far outside the chunk. */
    private static final int REACH = 2;
    private static final int BORDER = REACH + SPREAD + 1;

    private static volatile long noiseSeed;
    private static volatile SimplexNoise noise;

    public StoneSlopeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        long seed = level.getSeed();
        SimplexNoise noise = noiseFor(level.getSeed());
        ChunkPos chunk = new ChunkPos(context.origin());
        int size = 16 + BORDER * 2;
        int startX = chunk.getMinBlockX() - BORDER, startZ = chunk.getMinBlockZ() - BORDER;

        // ground height of this chunk + BORDER blocks around it (terrain before any features)
        int[][] h = new int[size][size];
        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++)
                h[i][j] = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, startX + i, startZ + j) - 1;

        // 1 + 2: steepness and core rock
        double[][] steep = new double[size][size];
        boolean[][] core = new boolean[size][size];
        for (int i = REACH; i < size - REACH; i++) {
            for (int j = REACH; j < size - REACH; j++) {
                steep[i][j] = steepness(h, i, j);
                double limit = STEEP + EDGE_WOBBLE * noise.getValue((startX + i) / 7.0, (startZ + j) / 7.0);
                core[i][j] = steep[i][j] >= limit;
            }
        }

        // 3: spread into nearby slopes that are still fairly steep
        boolean[][] rock = new boolean[size][size];
        for (int i = REACH + SPREAD; i < size - REACH - SPREAD; i++) {
            for (int j = REACH + SPREAD; j < size - REACH - SPREAD; j++) {
                rock[i][j] = core[i][j] || (steep[i][j] >= CONTINUE && coreNearby(core, i, j));
            }
        }

        // 4: fill holes + place the rock (this chunk's columns only)
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean changed = false;
        for (int i = BORDER; i < BORDER + 16; i++) {
            for (int j = BORDER; j < BORDER + 16; j++) {
                if (!rock[i][j] && rockNeighbours(rock, i, j) < FILL_NEIGHBOURS) continue;

                int x = startX + i, z = startZ + j, top = h[i][j];
                if (level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1 != top) continue; // under water
                pos.set(x, top, z);
                if (SnowyGroundFeature.isSnowyClimate(level.getBiome(pos))) continue;
                if (level.getBiome(pos).is(net.minecraft.tags.BiomeTags.IS_BADLANDS)) continue; // badlands (incl. wooded) keep their own look

                // the soil layer becomes rock; below it the stone gets the same rock blobs, down to ROCK_DEPTH.
                // Stops at the first air/water/other block, so caves are never touched.
                int d = 0;
                for (; d < MAX_DEPTH; d++) {
                    pos.set(x, top - d, z);
                    if (!isSoil(level.getBlockState(pos))) break;
                    level.setBlock(pos, rock(seed, x, top - d, z), 2);
                    changed = true;
                }
                for (; d < ROCK_DEPTH; d++) {
                    pos.set(x, top - d, z);
                    if (!StonyShoreRockFeature.isPlainStone(level.getBlockState(pos))) break;
                    BlockState blob = RockBlobs.at(seed, x, top - d, z);
                    if (blob != null) level.setBlock(pos, blob, 2);
                }
            }
        }
        return changed;
    }

    /**
     * Blocks up per block across, in the steepest direction (x and z together). Measured 1 and 2 blocks away;
     * the steeper wins. Pits (lower than both sides) count as flat.
     */
    private static double steepness(int[][] h, int i, int j) {
        int here = h[i][j];
        if ((h[i - 1][j] - here >= PIT_DEPTH && h[i + 1][j] - here >= PIT_DEPTH)
                || (h[i][j - 1] - here >= PIT_DEPTH && h[i][j + 1] - here >= PIT_DEPTH)) {
            return 0;
        }
        double near = Math.hypot((h[i + 1][j] - h[i - 1][j]) / 2.0, (h[i][j + 1] - h[i][j - 1]) / 2.0);
        double far = Math.hypot((h[i + 2][j] - h[i - 2][j]) / 4.0, (h[i][j + 2] - h[i][j - 2]) / 4.0);
        return Math.max(near, far);
    }

    private static boolean coreNearby(boolean[][] core, int i, int j) {
        for (int a = -SPREAD; a <= SPREAD; a++)
            for (int b = -SPREAD; b <= SPREAD; b++)
                if (core[i + a][j + b] && a * a + b * b <= SPREAD * SPREAD + 1) return true;
        return false;
    }

    private static int rockNeighbours(boolean[][] rock, int i, int j) {
        int n = 0;
        for (int a = -1; a <= 1; a++)
            for (int b = -1; b <= 1; b++)
                if ((a != 0 || b != 0) && rock[i + a][j + b]) n++;
        return n;
    }

    private static boolean isSoil(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.GRAVEL);
    }

    /** Which rock: the shared chaotic blobs (andesite, cobblestone, mossy cobblestone), plain stone between them. */
    private static BlockState rock(long seed, int x, int y, int z) {
        BlockState blob = RockBlobs.at(seed, x, y, z);
        return blob != null ? blob : Blocks.STONE.defaultBlockState();
    }

    private static SimplexNoise noiseFor(long seed) {
        SimplexNoise n = noise;
        if (n == null || noiseSeed != seed) {
            n = new SimplexNoise(new LegacyRandomSource(seed ^ 0x570_4E5L));
            noise = n;
            noiseSeed = seed;
        }
        return n;
    }
}
