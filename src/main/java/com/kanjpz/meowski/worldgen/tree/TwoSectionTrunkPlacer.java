package com.kanjpz.meowski.worldgen.tree;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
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
 * Two-section trunk (giant spruce, giant pine, jungle trees):
 * <pre>
 *        ^  leaf clump on top
 *   B  -|-  trunk keeps going, with short branches sticking out (leaf clump on every branch end)
 *      -|-
 *       |
 *   A   |   bare trunk, no branches
 *       |
 * </pre>
 * Settings (all in {@code ModTreePresets}):
 * <ul>
 *   <li><b>base_height / height_rand_a / height_rand_b</b>: section A (bare) height = base + 0..a + 0..b.</li>
 *   <li><b>branched_height</b>: section B height (the part with branches), on top of A.</li>
 *   <li><b>trunk_width</b>: 1 = 1x1, 2 = 2x2.</li>
 *   <li><b>branches_per_layer</b>: branches per block of section B. 0.5 = every other layer, 1.5 = one, sometimes two.</li>
 *   <li><b>branch_length</b>: how many blocks branches stick out of the trunk (at the bottom of section B).</li>
 *   <li><b>branch_rise</b>: climb per block outward. Negative = droops down, 0 = flat, 1 = 45 degrees.</li>
 *   <li><b>fork_chance</b>: 0-1, chance a branch splits in two (fork arm is 2..max branch_length long).</li>
 *   <li><b>branch_gap</b> (optional, default 0): if above 0, never two branches at the same height; each branch is
 *       branch_gap or branch_gap+1 blocks above the previous one
 *       (branches_per_layer is then ignored).</li>
 *   <li><b>cone_height</b> (optional, default 0): a third section C on top with no branches, wrapped in one big
 *       spruce cone of leaves (needs {@link BranchedSpruceFoliagePlacer}). Giant spruce / pine, our spruce and pine.</li>
 *   <li><b>branch_taper</b>: 0-1, how much shorter branches get towards the top. 0 = all the same,
 *       0.8 = top branches are tiny (cone / Christmas tree shape).</li>
 * </ul>
 */
public class TwoSectionTrunkPlacer extends LimbTrunkPlacer {
    public static final MapCodec<TwoSectionTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.intRange(0, 32).fieldOf("base_height").forGetter(p -> p.baseHeight),
                    Codec.intRange(0, 24).fieldOf("height_rand_a").forGetter(p -> p.heightRandA),
                    Codec.intRange(0, 24).fieldOf("height_rand_b").forGetter(p -> p.heightRandB),
                    IntProvider.codec(0, 48).fieldOf("branched_height").forGetter(p -> p.branchedHeight),
                    IntProvider.codec(1, 2).fieldOf("trunk_width").forGetter(p -> p.trunkWidth),
                    Codec.floatRange(0.0F, 4.0F).fieldOf("branches_per_layer").forGetter(p -> p.branchesPerLayer),
                    IntProvider.codec(1, 16).fieldOf("branch_length").forGetter(p -> p.branchLength),
                    FloatProvider.codec(-2.0F, 4.0F).fieldOf("branch_rise").forGetter(p -> p.branchRise),
                    Codec.floatRange(0.0F, 1.0F).fieldOf("branch_taper").forGetter(p -> p.branchTaper),
                    Codec.floatRange(0.0F, 1.0F).fieldOf("fork_chance").forGetter(p -> p.forkChance),
                    Codec.intRange(0, 16).optionalFieldOf("branch_gap", 0).forGetter(p -> p.branchGap),
                    Codec.intRange(0, 8).optionalFieldOf("crown_branches", 0).forGetter(p -> p.crownBranches),
                    IntProvider.codec(1, 16).optionalFieldOf("crown_branch_length", ConstantInt.of(3)).forGetter(p -> p.crownBranchLength),
                    Codec.intRange(-2, 4).optionalFieldOf("crown_size", 0).forGetter(p -> p.crownSize),
                    IntProvider.codec(0, 32).optionalFieldOf("cone_height", ConstantInt.of(0)).forGetter(p -> p.coneHeight)
            ).apply(instance, TwoSectionTrunkPlacer::new));

    /** Branches here are straighter than English oak limbs. */
    private static final double WIGGLE = 0.15;
    /** Golden angle: each layer's branches turn this much from the layer below, so they never stack up. */
    private static final double LAYER_TURN = 2.39996;

    private final IntProvider branchedHeight;
    private final IntProvider trunkWidth;
    private final float branchesPerLayer;
    private final IntProvider branchLength;
    private final FloatProvider branchRise;
    private final float branchTaper;
    private final float forkChance;
    private final int branchGap;
    private final int crownBranches;
    private final IntProvider crownBranchLength;
    private final int crownSize;
    private final IntProvider coneHeight;

    public TwoSectionTrunkPlacer(int baseHeight, int heightRandA, int heightRandB,
                                 IntProvider branchedHeight, IntProvider trunkWidth, float branchesPerLayer,
                                 IntProvider branchLength, FloatProvider branchRise, float branchTaper, float forkChance) {
        this(baseHeight, heightRandA, heightRandB, branchedHeight, trunkWidth, branchesPerLayer,
                branchLength, branchRise, branchTaper, forkChance, 0, 0, ConstantInt.of(3), 0, ConstantInt.of(0));
    }

    /**
     * @param branchGap         0 = normal; above 0 = one branch per height, this many (+0..1) blocks apart
     * @param crownBranches     branches spreading out from the very top, under the top leaf clump (dark oak style)
     * @param crownBranchLength how far those top branches reach
     * @param crownSize         extra radius of the top leaf clump (+1 = one block wider all around)
     */
    public TwoSectionTrunkPlacer(int baseHeight, int heightRandA, int heightRandB,
                                 IntProvider branchedHeight, IntProvider trunkWidth, float branchesPerLayer,
                                 IntProvider branchLength, FloatProvider branchRise, float branchTaper, float forkChance,
                                 int branchGap, int crownBranches, IntProvider crownBranchLength, int crownSize) {
        this(baseHeight, heightRandA, heightRandB, branchedHeight, trunkWidth, branchesPerLayer, branchLength, branchRise,
                branchTaper, forkChance, branchGap, crownBranches, crownBranchLength, crownSize, ConstantInt.of(0));
    }

    /**
     * @param coneHeight above 0: a third section C on top of B, this tall, with NO branches, wrapped in one big leaf
     *                   cone ({@link BranchedSpruceFoliagePlacer}): spruce / pine. 0 = no section C (jungle etc.)
     */
    public TwoSectionTrunkPlacer(int baseHeight, int heightRandA, int heightRandB,
                                 IntProvider branchedHeight, IntProvider trunkWidth, float branchesPerLayer,
                                 IntProvider branchLength, FloatProvider branchRise, float branchTaper, float forkChance,
                                 int branchGap, int crownBranches, IntProvider crownBranchLength, int crownSize,
                                 IntProvider coneHeight) {
        super(baseHeight, heightRandA, heightRandB);
        this.branchGap = branchGap;
        this.crownBranches = crownBranches;
        this.crownBranchLength = crownBranchLength;
        this.crownSize = crownSize;
        this.coneHeight = coneHeight;
        this.branchedHeight = branchedHeight;
        this.trunkWidth = trunkWidth;
        this.branchesPerLayer = branchesPerLayer;
        this.branchLength = branchLength;
        this.branchRise = branchRise;
        this.branchTaper = branchTaper;
        this.forkChance = forkChance;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTrunkPlacerTypes.TWO_SECTION.get();
    }

    /** {@code height} is section A (base + rand a + rand b); section B is added on top. */
    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter,
                                                            RandomSource random, int height, BlockPos origin, TreeConfiguration config) {
        List<FoliagePlacer.FoliageAttachment> foliage = Lists.newArrayList();
        int width = trunkWidth.sample(random);
        int sectionB = branchedHeight.sample(random);
        int sectionC = coneHeight.sample(random); // 0 = none
        int total = height + sectionB + sectionC;

        // A + B trunk, then the leaf clump on the very top
        placeTrunk(level, blockSetter, random, config, origin, width, 0, total);
        foliage.add(new FoliagePlacer.FoliageAttachment(origin.above(total),
                sectionC > 0 ? BranchedSpruceFoliagePlacer.CONE_MARK + sectionC : crownSize, width == 2));

        double centerX = trunkCenter(origin.getX(), width);
        double centerZ = trunkCenter(origin.getZ(), width);
        double angle = random.nextDouble() * Math.PI * 2;
        Trunk trunk = Trunk.of(origin, width);

        // crown: branches fanning out from just under the top, each with its own leaf clump (wide dark-oak-like top)
        double crownAngle = random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < crownBranches; i++) {
            double a = crownAngle + i * (Math.PI * 2 / crownBranches) + (random.nextDouble() - 0.5) * 0.5;
            double y = origin.getY() + total - 2 + 0.5;
            growLimb(level, blockSetter, random, config, foliage, centerX, y, centerZ,
                    a, 0.3 + random.nextDouble() * 0.4, crownBranchLength.sample(random), WIGGLE, 0.05,
                    0, crownBranchLength.getMaxValue(), trunk);
        }

        int nextBranchLayer = 0;
        for (int layer = 0; layer < sectionB; layer++) {
            angle += LAYER_TURN;
            int count;
            if (branchGap > 0) {
                // spaced mode: at most one branch per height, then branchGap (+0..1) blocks up to the next one
                if (layer < nextBranchLayer) continue;
                count = 1;
                nextBranchLayer = layer + branchGap + random.nextInt(2);
            } else {
                count = (int) branchesPerLayer + (random.nextFloat() < branchesPerLayer % 1 ? 1 : 0);
            }
            double progress = (double) layer / sectionB; // 0 at the bottom of B, ~1 at the top
            for (int i = 0; i < count; i++) {
                double branchAngle = angle + i * (Math.PI * 2 / count) + (random.nextDouble() - 0.5) * 0.6;
                int length = Math.max(1, (int) Math.round(branchLength.sample(random) * (1 - branchTaper * progress)));
                // starts in the trunk middle; steps inside the trunk do not count toward the length
                double y = origin.getY() + height + layer + 0.5;
                growLimb(level, blockSetter, random, config, foliage, centerX, y, centerZ,
                        branchAngle, branchRise.sample(random), length, WIGGLE, 0,
                        forkChance, branchLength.getMaxValue(), trunk);
            }
        }
        return foliage;
    }
}
