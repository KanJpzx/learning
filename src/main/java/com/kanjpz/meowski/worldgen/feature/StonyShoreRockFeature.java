package com.kanjpz.meowski.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * STONY SHORE ROCK, in two passes (once per chunk, biome checked per column so it stops at the stony shore's edge):
 * <ol>
 *   <li><b>Bumps:</b> the shore's terrain is flat, so stone is piled on top in smooth low humps (up to ~2 blocks)
 *       ({@link #bump}) on dry ground. Faded out near the biome edge so it doesn't end in a wall.</li>
 *   <li><b>Rock blobs:</b> fills the stone with chaotic blobs of andesite, cobblestone and mossy cobblestone
 *       ({@link RockBlobs}), from the (new) surface down {@link #DEPTH} blocks. Not a surface coating: the blobs go
 *       deep, so cliffs, overhangs and anything you dig into look the same.</li>
 * </ol>
 */
public class StonyShoreRockFeature extends Feature<NoneFeatureConfiguration> {

    /** How deep below the surface stone gets blobs. */
    private static final int DEPTH = 32;
    /** Max height of the humps (blocks). */
    private static final double HUMP = 1.8;
    /** Only dry ground gets humps (no rocks standing in the water). */
    private static final int SEA_LEVEL = 63;

    private static volatile long seed;
    private static volatile SimplexNoise[] noises;

    public StonyShoreRockFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        long worldSeed = level.getSeed();
        ChunkPos chunk = new ChunkPos(context.origin());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean changed = false;

        for (int x = chunk.getMinBlockX(); x <= chunk.getMaxBlockX(); x++) {
            for (int z = chunk.getMinBlockZ(); z <= chunk.getMaxBlockZ(); z++) {
                int top = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
                if (!isShore(level, pos, x, top, z)) continue;

                // 1. bumps on top
                int h = (int) Math.round(bump(worldSeed, x, z) * edgeFade(level, pos, x, top, z));
                if (h > 0 && top >= SEA_LEVEL - 1
                        && isGround(level.getBlockState(pos.set(x, top, z)))) {
                    for (int y = top + 1; y <= top + h; y++) {
                        pos.set(x, y, z);
                        BlockState s = level.getBlockState(pos);
                        if (!s.isAir() && !s.is(Blocks.WATER)) break;
                        level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
                    }
                    top += h;
                    changed = true;
                }

                // 2. rock blobs inside
                for (int y = top; y > top - DEPTH && y > level.getMinBuildHeight(); y--) {
                    pos.set(x, y, z);
                    if (!isPlainStone(level.getBlockState(pos))) continue; // caves, ores, gravel... stay
                    BlockState blob = RockBlobs.at(worldSeed, x, y, z);
                    if (blob != null) {
                        level.setBlock(pos, blob, 2);
                        changed = true;
                    }
                }
            }
        }
        return changed;
    }

    /**
     * Bump height (blocks) here: smooth, low rounded humps ~30 blocks across (two slow octaves, no fine noise, so no
     * pillars or spikes), 0 in the dips between them.
     */
    private static double bump(long worldSeed, int x, int z) {
        SimplexNoise[] n = noisesFor(worldSeed);
        double hump = 0.75 * n[0].getValue(x / 26.0, z / 26.0) + 0.25 * n[1].getValue(x / 13.0, z / 13.0);
        return Math.max(0.0, hump + 0.15) / 1.15 * HUMP;
    }

    /** 1 deep in the stony shore, down to 0 where it meets another biome (checks 4 spots 5 blocks away). */
    private static double edgeFade(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z) {
        int inside = 0;
        if (isShore(level, pos, x + 5, y, z)) inside++;
        if (isShore(level, pos, x - 5, y, z)) inside++;
        if (isShore(level, pos, x, y, z + 5)) inside++;
        if (isShore(level, pos, x, y, z - 5)) inside++;
        return inside / 4.0;
    }

    private static boolean isShore(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z) {
        return level.getBiome(pos.set(x, y, z)).is(Biomes.STONY_SHORE);
    }

    /** Ground a hump can sit on: any stone, cobble or gravel (so humps don't skip columns and leave pillars). */
    private static boolean isGround(BlockState state) {
        return isPlainStone(state) || state.is(Blocks.GRAVEL) || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.MOSSY_COBBLESTONE) || state.is(Blocks.DEEPSLATE);
    }

    /** Only the plain stones get replaced (no ores, no deepslate). */
    static boolean isPlainStone(BlockState state) {
        return state.is(Blocks.STONE) || state.is(Blocks.ANDESITE) || state.is(Blocks.GRANITE)
                || state.is(Blocks.DIORITE) || state.is(Blocks.TUFF);
    }

    private static SimplexNoise[] noisesFor(long worldSeed) {
        SimplexNoise[] n = noises;
        if (n == null || seed != worldSeed) {
            n = new SimplexNoise[] {
                    new SimplexNoise(new LegacyRandomSource(worldSeed ^ 0x5_70E1L)),
                    new SimplexNoise(new LegacyRandomSource(worldSeed ^ 0xB_0B5L)),
                    new SimplexNoise(new LegacyRandomSource(worldSeed ^ 0x0_C4A9L))};
            noises = n;
            seed = worldSeed;
        }
        return n;
    }
}
