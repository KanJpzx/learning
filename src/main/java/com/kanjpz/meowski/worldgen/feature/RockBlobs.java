package com.kanjpz.meowski.worldgen.feature;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Chaotic 3D blobs of andesite, cobblestone and mossy cobblestone inside stone. Shared by the stony shore
 * ({@link StonyShoreRockFeature}) and the stone slopes ({@link StoneSlopeFeature}), so both look the same.
 * <p>
 * It's all noise, so blobs are lumpy round patches (not single random blocks), they go just as deep as they go
 * wide, and they continue seamlessly across chunk borders. One blob = one block type (a second, slower noise picks
 * which), so neighbouring blobs differ.
 */
public final class RockBlobs {

    /** Blob size: bigger = bigger blobs. Horizontal and vertical (a bit flatter than round). */
    private static final double SIZE_H = 7.0, SIZE_V = 5.0;
    /** How lumpy/chaotic the blob edges are (0 = smooth spheres). */
    private static final double CHAOS = 0.35;
    /** Noise above this = inside a blob. Lower = more and bigger blobs (0.25 ≈ a third of the stone). */
    private static final double THRESHOLD = 0.25;

    private static volatile long seed;
    private static volatile SimplexNoise[] noises;

    private RockBlobs() {}

    /** The blob block at this spot, or null if it's not inside a blob (keep the stone there). */
    public static BlockState at(long worldSeed, int x, int y, int z) {
        SimplexNoise[] n = noisesFor(worldSeed);
        double shape = n[0].getValue(x / SIZE_H, y / SIZE_V, z / SIZE_H)
                + CHAOS * n[1].getValue(x / 2.5, y / 2.5, z / 2.5); // rough, lumpy edges
        if (shape < THRESHOLD) return null;

        // which rock: changes slowly, so each blob is (almost always) one block type
        double type = n[2].getValue(x / 20.0, y / 14.0, z / 20.0);
        if (type < -0.25) return Blocks.ANDESITE.defaultBlockState();
        if (type < 0.3) return Blocks.COBBLESTONE.defaultBlockState();
        return Blocks.MOSSY_COBBLESTONE.defaultBlockState();
    }

    private static SimplexNoise[] noisesFor(long worldSeed) {
        SimplexNoise[] n = noises;
        if (n == null || seed != worldSeed) {
            n = new SimplexNoise[] {
                    new SimplexNoise(new LegacyRandomSource(worldSeed ^ 0x8_10B5L)),
                    new SimplexNoise(new LegacyRandomSource(worldSeed ^ 0xC4A05L)),
                    new SimplexNoise(new LegacyRandomSource(worldSeed ^ 0x7_19E5L))};
            noises = n;
            seed = worldSeed;
        }
        return n;
    }
}
