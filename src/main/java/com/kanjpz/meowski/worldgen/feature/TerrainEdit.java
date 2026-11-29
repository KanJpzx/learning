package com.kanjpz.meowski.worldgen.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Helpers for features that RESHAPE the ground (dunes, ponds): set a block AND update every heightmap the chunk has,
 * so the features placed after this one (cacti, boulders, grass...) find the new surface instead of the old one.
 */
final class TerrainEdit {
    private static final Heightmap.Types[] TYPES = Heightmap.Types.values();

    private TerrainEdit() {}

    static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 2);
        ChunkAccess chunk = level.getChunk(pos);
        for (Heightmap.Types type : TYPES) {
            if (chunk.hasPrimedHeightmap(type)) {
                chunk.getOrCreateHeightmapUnprimed(type).update(pos.getX() & 15, pos.getY(), pos.getZ() & 15, state);
            }
        }
    }

    /** Top solid (non-air, non-plant) block of a column, found by scanning down; doesn't trust stale heightmaps. */
    static int top(WorldGenLevel level, int x, int z) {
        int start = Math.max(level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z),
                level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z)) + 16;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, start, z);
        int min = level.getMinBuildHeight();
        while (pos.getY() > min) {
            BlockState s = level.getBlockState(pos);
            if (!s.isAir() && !s.canBeReplaced() && s.getFluidState().isEmpty()) return pos.getY();
            if (!s.getFluidState().isEmpty()) return pos.getY(); // water surface counts as "top" (callers check fluid)
            pos.move(0, -1, 0);
        }
        return min;
    }
}
