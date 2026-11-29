package com.kanjpz.meowski.worldgen.tree;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * English oak trunk (used by dark oak only): a straight 1x1 or 2x2 trunk, with long crooked limbs that come off
 * its upper part and spread out in every direction. Some limbs climb steeply, some reach out almost sideways,
 * and some fork. Every limb end (and the trunk top) gets a leaf clump from the tree's foliage placer.
 * <p>
 * Settings (all in {@code ModTreePresets}):
 * <ul>
 *   <li><b>base_height / height_rand_a / height_rand_b</b>: trunk height = base + 0..a + 0..b.</li>
 *   <li><b>trunk_width</b>: 1 = 1x1, 2 = 2x2 (an IntProvider, so {@code UniformInt.of(1, 2)} mixes both).</li>
 *   <li><b>branch_count</b>: how many main limbs.</li>
 *   <li><b>branch_length</b>: how many blocks each limb sticks out of the trunk. Fork arms are 2..max of this too.</li>
 *   <li><b>branch_start</b>: 0-1, how far up the trunk the lowest limb can start (0.4 = from 40% of the height).</li>
 *   <li><b>branch_rise</b>: how much a limb climbs per block outward. 0 = flat sideways, 1 = 45 degrees,
 *       2 = steep. A random value is picked for each limb, so use a range such as {@code UniformFloat.of(0.2F, 1.2F)}.</li>
 *   <li><b>fork_chance</b>: 0-1, the chance that a limb splits in two somewhere along it.</li>
 * </ul>
 */
public class EnglishOakTrunkPlacer extends LimbTrunkPlacer {
    public static final MapCodec<EnglishOakTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    // same fields as vanilla's trunkPlacerParts (written out: its helper can only add 5 more fields)
                    Codec.intRange(0, 32).fieldOf("base_height").forGetter(p -> p.baseHeight),
                    Codec.intRange(0, 24).fieldOf("height_rand_a").forGetter(p -> p.heightRandA),
                    Codec.intRange(0, 24).fieldOf("height_rand_b").forGetter(p -> p.heightRandB),
                    IntProvider.codec(1, 2).fieldOf("trunk_width").forGetter(p -> p.trunkWidth),
                    IntProvider.codec(0, 16).fieldOf("branch_count").forGetter(p -> p.branchCount),
                    IntProvider.codec(1, 24).fieldOf("branch_length").forGetter(p -> p.branchLength),
                    Codec.floatRange(0.0F, 1.0F).fieldOf("branch_start").forGetter(p -> p.branchStart),
                    FloatProvider.codec(-1.0F, 4.0F).fieldOf("branch_rise").forGetter(p -> p.branchRise),
                    Codec.floatRange(0.0F, 1.0F).fieldOf("fork_chance").forGetter(p -> p.forkChance)
            ).apply(instance, EnglishOakTrunkPlacer::new));

    /** How much a limb's direction wanders per step (radians). */
    private static final double WIGGLE = 0.35;
    /** Limbs slowly level out as they grow. */
    private static final double LEVEL_OUT = 0.01;

    private final IntProvider trunkWidth;
    private final IntProvider branchCount;
    private final IntProvider branchLength;
    private final float branchStart;
    private final FloatProvider branchRise;
    private final float forkChance;

    public EnglishOakTrunkPlacer(int baseHeight, int heightRandA, int heightRandB,
                                 IntProvider trunkWidth, IntProvider branchCount, IntProvider branchLength,
                                 float branchStart, FloatProvider branchRise, float forkChance) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkWidth = trunkWidth;
        this.branchCount = branchCount;
        this.branchLength = branchLength;
        this.branchStart = branchStart;
        this.branchRise = branchRise;
        this.forkChance = forkChance;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTrunkPlacerTypes.ENGLISH_OAK.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter,
                                                            RandomSource random, int height, BlockPos origin, TreeConfiguration config) {
        List<FoliagePlacer.FoliageAttachment> foliage = Lists.newArrayList();
        int width = trunkWidth.sample(random);

        placeTrunk(level, blockSetter, random, config, origin, width, 0, height);
        foliage.add(new FoliagePlacer.FoliageAttachment(origin.above(height), 0, width == 2));

        double centerX = trunkCenter(origin.getX(), width);
        double centerZ = trunkCenter(origin.getZ(), width);
        int lowest = Mth.clamp(Mth.floor(height * branchStart), 1, height - 1);
        int count = branchCount.sample(random);
        double startAngle = random.nextDouble() * Math.PI * 2;

        for (int i = 0; i < count; i++) {
            // spread the limbs around the trunk evenly, with some randomness so it doesn't look like a star
            double angle = startAngle + i * (Math.PI * 2 / count) + (random.nextDouble() - 0.5) * (Math.PI / count);
            int startY = origin.getY() + lowest + random.nextInt(height - lowest);
            growLimb(level, blockSetter, random, config, foliage, centerX, startY + 0.5, centerZ,
                    angle, branchRise.sample(random), branchLength.sample(random), WIGGLE, LEVEL_OUT,
                    forkChance, branchLength.getMaxValue(), Trunk.of(origin, width));
        }
        return foliage;
    }
}
