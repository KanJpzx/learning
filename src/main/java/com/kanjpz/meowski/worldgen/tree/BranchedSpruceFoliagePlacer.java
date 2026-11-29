package com.kanjpz.meowski.worldgen.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

/**
 * Leaves for the three-section spruce / pine ({@link TwoSectionTrunkPlacer} with a cone height):
 * <ul>
 *   <li><b>Top:</b> the trunk's top attachment (marked by a radius offset of {@link #CONE_MARK} + cone height) gets
 *       vanilla's giant spruce leaves (MegaPineFoliagePlacer pattern) over the whole branch-free top section.</li>
 *   <li><b>Branch ends:</b> every other attachment gets a small leaf blob ({@code blob_radius}): a flat, rounded
 *       pad one layer thick around the branch tip, with a single leaf on top.</li>
 * </ul>
 */
public class BranchedSpruceFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<BranchedSpruceFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            foliagePlacerParts(instance)
                    .and(Codec.intRange(0, 3).fieldOf("blob_radius").forGetter(p -> p.blobRadius))
                    .apply(instance, BranchedSpruceFoliagePlacer::new));

    /** Attachments with a radius offset of at least this are the top cone; the rest is the cone's height. */
    public static final int CONE_MARK = 100;
    /** How far the cone widens from tip to bottom, on top of the foliage radius (2026-11-28: 4.5 -> 3.5, vanilla-like
     *  thickness; 4.5 looked too fat). */
    private static final float CONE_SPREAD = 3.5F;

    private final int blobRadius;

    /**
     * @param radius     widest radius of the top cone (a 2x2 trunk makes it one block wider by itself)
     * @param offset     how far above the trunk top the cone's tip sits
     * @param blobRadius radius of the leaf blobs on the branch ends (1 = 3x3 without corners)
     */
    public BranchedSpruceFoliagePlacer(IntProvider radius, IntProvider offset, int blobRadius) {
        super(radius, offset);
        this.blobRadius = blobRadius;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return ModTrunkPlacerTypes.BRANCHED_SPRUCE_FOLIAGE.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config,
                                 int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius,
                                 int offset) {
        boolean large = attachment.doubleTrunk();
        if (attachment.radiusOffset() >= CONE_MARK) {
            // like vanilla's giant spruce leaves (MegaPineFoliagePlacer) over the whole branch-free top section: the
            // radius grows from the tip down to CONE_SPREAD + foliageRadius, every other layer pokes out one ring
            // further. The whole cone sits `offset` blocks higher (fromTop is measured from the shifted tip).
            int cone = attachment.radiusOffset() - CONE_MARK;
            BlockPos top = attachment.pos();
            int tipY = top.getY() + offset;
            int previous = 0;
            for (int y = tipY - cone; y <= tipY; y++) {
                int fromTop = tipY - y;
                int r = (fromTop <= 0 ? 0 : foliageRadius) + Mth.floor((float) fromTop / (float) cone * CONE_SPREAD);
                int ring = fromTop > 0 && r == previous && (y & 1) == 0 ? r + 1 : r;
                coneRow(level, setter, random, config, new BlockPos(top.getX(), y, top.getZ()), ring, large);
                previous = r;
            }
        } else {
            // branch-end blob, like a jungle tree's branch: a rounded pad around the tip + a smaller layer on top,
            // both `offset` blocks higher (offset 1 = the pad sits level with the branch tip instead of under it)
            placeLeavesRow(level, setter, random, config, attachment.pos(), blobRadius, offset - 1, false);
            placeLeavesRow(level, setter, random, config, attachment.pos(), Math.max(0, blobRadius - 1), offset, false);
        }
    }

    /** One ring of the top, round like vanilla's giant spruce (MegaPineFoliagePlacer's shape). */
    private static void coneRow(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config,
                                BlockPos center, int range, boolean large) {
        int extra = large ? 1 : 0; // a 2x2 trunk's rings are one block wider on the + side
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -range; dx <= range + extra; dx++) {
            for (int dz = -range; dz <= range + extra; dz++) {
                int ax = large ? Math.min(Math.abs(dx), Math.abs(dx - 1)) : Math.abs(dx);
                int az = large ? Math.min(Math.abs(dz), Math.abs(dz - 1)) : Math.abs(dz);
                if (ax + az >= 9 || ax * ax + az * az > range * range) continue;
                pos.setWithOffset(center, dx, 0, dz);
                tryPlaceLeaf(level, setter, random, config, pos);
            }
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return 2; // not used: the cone's height comes from the trunk (attachment), blobs are fixed
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        // round rows: no corners (and the outer corners of bigger rows only sometimes)
        return range > 0 && localX == range && localZ == range && (range == 1 || random.nextInt(3) > 0);
    }
}
