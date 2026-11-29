package com.kanjpz.meowski.worldgen.feature;

import com.kanjpz.meowski.block.custom.SnowyPlant;
import com.kanjpz.meowski.block.custom.SnowyPlantBlock;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.neoforged.neoforge.common.Tags;

/**
 * Deep snow for EVERY snowy land biome (snowy plains, snowy taiga, ice spikes, grove, slopes, Terralith's snowy
 * biomes...), and stone snowy beaches.
 * <ul>
 *   <li><b>Open ground</b> (grass, podzol, dirt, snow...): the top becomes a snow block and the dirt under it becomes
 *       snow too (up to {@link #EXTRA_SNOW_DEPTH} more) → 5 blocks of snow.</li>
 *   <li><b>Ground with a plant on it</b>: the ground block stays (so the plant lives), the dirt below still turns to
 *       snow, and the plant gets snow layers inside it ({@link SnowyPlantBlock}). Tall grass / large ferns become their
 *       short versions so no tops float.</li>
 *   <li><b>Snow layers</b> follow a smooth noise → gentle little bumps/drifts of 1-{@link #MAX_LAYERS} layers.</li>
 *   <li><b>Snowy beaches</b>: sand/sandstone/gravel become stone.</li>
 * </ul>
 * Added to every overworld biome; it checks the biome per column, so it never touches non-snowy columns.
 * Runs in TOP_LAYER_MODIFICATION — after trees, plants and vanilla's snow layers.
 */
public class SnowyGroundFeature extends Feature<NoneFeatureConfiguration> {

    /** Snow blocks under the top block (replacing the dirt layer). */
    private static final int EXTRA_SNOW_DEPTH = 4;
    /** Highest snow layer count the drifts reach (8 = full block). */
    private static final int MAX_LAYERS = 4;
    /** Size of the drifts: bigger = wider, gentler bumps. */
    private static final double DRIFT_SCALE = 18.0;
    /** How deep the stone goes on snowy beaches. */
    private static final int BEACH_STONE_DEPTH = 6;
    /** Biomes colder than this count as snowy even without the c:is_snowy tag (vanilla snows below 0.15). */
    private static final float SNOWY_TEMPERATURE = 0.15F;

    private static volatile long noiseSeed;
    private static volatile SimplexNoise noise;

    public SnowyGroundFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        SimplexNoise drift = noiseFor(level.getSeed());
        ChunkPos chunk = new ChunkPos(context.origin());
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        boolean changed = false;

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = chunk.getMinBlockX() + dx;
                int z = chunk.getMinBlockZ() + dz;
                int layers = driftLayers(drift, x, z);

                int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                pos.set(x, top, z);
                Holder<Biome> biome = level.getBiome(pos);

                if (isSnowyBeach(biome)) {
                    changed |= stoneBeach(level, x, z, layers);
                    continue;
                }
                if (!isSnowyLand(biome)) continue;

                // terrain height from before trees were placed; scan a little around it to find the ground
                for (int y = top + 3; y >= top - 4; y--) {
                    pos.set(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    // walk down through air, snow layers, plants, FLOWERS (not "replaceable" like grass!), leaves, logs
                    boolean passThrough = state.getCollisionShape(level, pos).isEmpty()
                            || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS);
                    if (passThrough) continue;

                    changed |= convertColumn(level, pos.immutable(), random, layers);
                    break;
                }
            }
        }
        return changed;
    }

    // ---------------- which columns ----------------

    static boolean isSnowyClimate(Holder<Biome> biome) {
        return biome.is(Tags.Biomes.IS_SNOWY) || biome.value().getBaseTemperature() < SNOWY_TEMPERATURE;
    }

    private static boolean isSnowyLand(Holder<Biome> biome) {
        return isSnowyClimate(biome)
                && !biome.is(Tags.Biomes.IS_RIVER) && !biome.is(BiomeTags.IS_OCEAN) && !biome.is(BiomeTags.IS_BEACH);
    }

    private static boolean isSnowyBeach(Holder<Biome> biome) {
        return biome.is(Biomes.SNOWY_BEACH) || (biome.is(BiomeTags.IS_BEACH) && isSnowyClimate(biome));
    }

    // ---------------- snow drifts ----------------

    private static SimplexNoise noiseFor(long seed) {
        SimplexNoise n = noise;
        if (n == null || noiseSeed != seed) {
            n = new SimplexNoise(new LegacyRandomSource(seed ^ 0x5E0A_D41FL));
            noise = n;
            noiseSeed = seed;
        }
        return n;
    }

    /** 1..MAX_LAYERS, changing smoothly across the ground: big soft drifts + a little small-scale bumpiness. */
    private static int driftLayers(SimplexNoise drift, int x, int z) {
        double v = 0.75 * drift.getValue(x / DRIFT_SCALE, z / DRIFT_SCALE)
                + 0.25 * drift.getValue(x / (DRIFT_SCALE / 3), z / (DRIFT_SCALE / 3));   // roughly -1..1
        double t = Mth.clamp((v + 1.0) / 2.0, 0.0, 1.0);
        return 1 + (int) Math.round(t * (MAX_LAYERS - 1));
    }

    // ---------------- land ----------------

    private static boolean convertColumn(WorldGenLevel level, BlockPos ground, RandomSource random, int layers) {
        BlockState groundState = level.getBlockState(ground);
        BlockPos above = ground.above();

        // Mushrooms can't hold snow and pop off in daylight on the first block update, which used to leave
        // bare snowy grass (no plant, no snow layer). Clear them so the spot becomes normal snowy ground.
        if (level.getBlockState(above).getBlock() instanceof MushroomBlock) {
            level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
        }

        boolean plantOnTop = snowLogPlant(level, above, Math.max(1, layers - 1)); // plants a bit less buried
        BlockState aboveState = level.getBlockState(above);
        boolean openGround = aboveState.isAir() || aboveState.is(Blocks.SNOW);

        boolean soil = groundState.is(BlockTags.DIRT) || groundState.is(Blocks.SNOW_BLOCK);
        if (soil) {
            if (openGround) {
                level.setBlock(ground, Blocks.SNOW_BLOCK.defaultBlockState(), 2);
            } else if (groundState.hasProperty(BlockStateProperties.SNOWY)) {
                // something lives on it (snowy plant, berry bush, tree trunk...) → keep it, with snowy sides
                level.setBlock(ground, groundState.setValue(BlockStateProperties.SNOWY, true), 2);
            }
            // replace the dirt layer under it with snow
            for (int i = 1; i <= EXTRA_SNOW_DEPTH; i++) {
                BlockPos below = ground.below(i);
                BlockState b = level.getBlockState(below);
                if (b.is(Blocks.SNOW_BLOCK)) continue;
                if (!b.is(BlockTags.DIRT)) break; // reached stone/sand/etc.
                level.setBlock(below, Blocks.SNOW_BLOCK.defaultBlockState(), 2);
            }
        }

        // snow drift on top (also on stone/gravel peaks that vanilla already snowed on)
        boolean drift = false;
        if (aboveState.is(Blocks.SNOW) || (soil && aboveState.isAir())) {
            BlockState snow = Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layers);
            if (snow.canSurvive(level, above)) {
                level.setBlock(above, snow, 2);
                drift = true;
            }
        }
        return soil || plantOnTop || drift;
    }

    /** Turns the plant at {@code pos} into its snow-logged version. Returns false if there's nothing to snow-log. */
    private static boolean snowLogPlant(WorldGenLevel level, BlockPos pos, int layers) {
        BlockState state = level.getBlockState(pos);

        SnowyPlant plant;
        if (state.is(Blocks.TALL_GRASS) || state.is(Blocks.LARGE_FERN)) {
            // tall grass / large fern → short grass / fern, top half removed
            if (state.getValue(DoublePlantBlock.HALF) != DoubleBlockHalf.LOWER) return false;
            plant = state.is(Blocks.TALL_GRASS) ? SnowyPlant.SHORT_GRASS : SnowyPlant.FERN;
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 2);
        } else {
            plant = SnowyPlant.fromBlock(state.getBlock());
        }
        if (plant == null) return false;

        level.setBlock(pos, SnowyPlantBlock.of(plant, layers, pos), 2);
        return true;
    }

    // ---------------- snowy beaches → stone ----------------

    private static boolean stoneBeach(WorldGenLevel level, int x, int z, int layers) {
        // OCEAN_FLOOR so the shallow underwater part of the beach turns to stone too
        int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, floor, z);
        boolean changed = false;
        for (int i = 0; i < BEACH_STONE_DEPTH; i++, pos.move(0, -1, 0)) {
            BlockState s = level.getBlockState(pos);
            if (!(s.is(BlockTags.SAND) || s.is(Tags.Blocks.SANDSTONE_BLOCKS) || s.is(Blocks.GRAVEL))) break;
            level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
            changed = true;
        }
        // snow drift on the dry part
        BlockPos above = new BlockPos(x, floor + 1, z);
        if (changed && level.getBlockState(above).is(Blocks.SNOW)) {
            level.setBlock(above, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, layers), 2);
        }
        return changed;
    }
}
