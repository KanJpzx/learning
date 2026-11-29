package com.kanjpz.meowski.worldgen.predicate;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicateType;

/**
 * Block predicate: "is it warm enough here that water doesn't freeze / snow doesn't fall?"
 * <p>
 * Checks the actual biome temperature at the exact position (height adjusted), so it catches
 * frozen rivers, Streams rivers flowing through cold biomes, and patches that spread over a
 * biome border — things a biome-list filter misses.
 * JSON: {@code {"type": "meowskis:not_freezing"}}
 */
public final class NotFreezingPredicate implements BlockPredicate {

    public static final NotFreezingPredicate INSTANCE = new NotFreezingPredicate();
    public static final MapCodec<NotFreezingPredicate> CODEC = MapCodec.unit(INSTANCE);

    private NotFreezingPredicate() {}

    @Override
    public boolean test(WorldGenLevel level, BlockPos pos) {
        return !level.getBiome(pos).value().coldEnoughToSnow(pos);
    }

    @Override
    public BlockPredicateType<?> type() {
        return ModBlockPredicates.NOT_FREEZING.get();
    }
}
