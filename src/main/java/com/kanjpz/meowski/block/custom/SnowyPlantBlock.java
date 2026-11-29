package com.kanjpz.meowski.block.custom;

import com.kanjpz.meowski.block.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * "Snow-logged" plant, like Bedrock: a plant (grass, fern, flower) with 1-8 snow layers inside it.
 * <ul>
 *   <li>Right-click a plant with a snow layer → it becomes this block; right-click again → one more layer.</li>
 *   <li>Melts back into the plain plant next to strong light (same rule as vanilla snow).</li>
 *   <li>Breaking it drops the plant's normal drops, plus snowballs if you use a shovel.</li>
 * </ul>
 * Drawn with a multipart blockstate: vanilla snow layer model + the vanilla plant model.
 */
public class SnowyPlantBlock extends Block {
    public static final MapCodec<SnowyPlantBlock> CODEC = simpleCodec(SnowyPlantBlock::new);

    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS; // 1-8, same as vanilla snow
    public static final EnumProperty<SnowyPlant> PLANT = EnumProperty.create("plant", SnowyPlant.class);
    /**
     * Where the plant sits inside the block, so it keeps the spot it had as a plain plant (vanilla shifts
     * flowers/grass a bit per position). 5x5 grid: index = xStep * 5 + zStep, steps of 2 pixels, 12 = centered.
     * The models for each offset are made by datagen (ModBlockStateProvider).
     */
    public static final IntegerProperty OFFSET = IntegerProperty.create("offset", 0, 24);
    public static final int CENTER = 12;

    private static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[9];
    static {
        SHAPE_BY_LAYER[0] = Shapes.empty();
        for (int i = 1; i <= 8; i++) SHAPE_BY_LAYER[i] = Block.box(0, 0, 0, 16, i * 2, 16);
    }

    public SnowyPlantBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LAYERS, 1).setValue(PLANT, SnowyPlant.SHORT_GRASS).setValue(OFFSET, CENTER));
    }

    @Override
    public MapCodec<SnowyPlantBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYERS, PLANT, OFFSET);
    }

    /** The snowy version of the plant at {@code pos} — keeps the plant at the same spot it had before. */
    public static BlockState of(SnowyPlant plant, int layers, BlockPos pos) {
        return ModBlocks.SNOWY_PLANT.get().defaultBlockState()
                .setValue(PLANT, plant).setValue(LAYERS, layers).setValue(OFFSET, offsetIndex(plant, pos));
    }

    /** Vanilla's offset for this plant at this position, rounded to our 5x5 grid. */
    public static int offsetIndex(SnowyPlant plant, BlockPos pos) {
        Vec3 offset = plant.block().defaultBlockState().getOffset(EmptyBlockGetter.INSTANCE, pos);
        return step(offset.x) * 5 + step(offset.z);
    }

    /** -0.25..0.25 block → 0..4 */
    private static int step(double v) {
        return Mth.clamp((int) Math.round((v + 0.25) / 0.125), 0, 4);
    }

    /** The plain plant inside. */
    public static BlockState plantState(BlockState state) {
        return state.getValue(PLANT).block().defaultBlockState();
    }

    // ---------------- shape (same as vanilla snow layers) ----------------

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS)];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS) - 1];
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS)];
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS)];
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(LAYERS) == 8 ? 0.2F : 1.0F;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return type == PathComputationType.LAND && state.getValue(LAYERS) < 5;
    }

    // ---------------- survival / melting ----------------

    /** Lives wherever the plant itself could live (grass block, dirt, podzol, thick moss...). */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return plantState(state).canSurvive(level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBrightness(LightLayer.BLOCK, pos) > 11) {
            level.setBlockAndUpdate(pos, plantState(state)); // snow melts, plant stays
        }
    }

    /** Layer 1 can be replaced like grass (so you can still place blocks there) — but not by more snow. */
    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return state.getValue(LAYERS) == 1 && !context.getItemInHand().is(Items.SNOW);
    }

    // ---------------- adding more snow ----------------

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Items.SNOW) && state.getValue(LAYERS) < 8) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(LAYERS, state.getValue(LAYERS) + 1), Block.UPDATE_ALL);
                playSnowSound(level, pos, player);
                if (!player.getAbilities().instabuild) stack.shrink(1);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** Right-clicking a plain plant with a snow layer snow-logs it instead of replacing it. Registered in the mod constructor. */
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.SNOW)) return;

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        SnowyPlant plant = SnowyPlant.fromBlock(level.getBlockState(pos).getBlock());
        if (plant == null) return;

        BlockState snowy = of(plant, 1, pos);
        if (!snowy.canSurvive(level, pos)) return;

        if (!level.isClientSide) {
            level.setBlock(pos, snowy, Block.UPDATE_ALL);
            playSnowSound(level, pos, event.getEntity());
            if (!event.getEntity().getAbilities().instabuild) stack.shrink(1);
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
    }

    private static void playSnowSound(Level level, BlockPos pos, Player player) {
        SoundType sound = SoundType.SNOW;
        level.playSound(null, pos, sound.getPlaceSound(), SoundSource.BLOCKS,
                (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
    }

    // ---------------- drops / pick block ----------------

    /** Plant drops (grass needs shears, like normal) + snowballs when mined with a shovel. */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>(plantState(state).getDrops(params));

        BlockState snow = Blocks.SNOW.defaultBlockState().setValue(LAYERS, state.getValue(LAYERS));
        ItemStack tool = params.getOptionalParameter(LootContextParams.TOOL);
        if (tool != null && tool.isCorrectToolForDrops(snow)) {
            drops.addAll(snow.getDrops(params));
        }
        return drops;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(state.getValue(PLANT).block());
    }
}
