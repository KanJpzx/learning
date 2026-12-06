package com.kanjpz.meowski.block;

import com.kanjpz.meowski.block.custom.*;
import com.kanjpz.meowski.item.ModItems;
import com.kanjpz.meowski.meowski;
import com.kanjpz.meowski.worldgen.tree.ModTreeGrowers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;

import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.function.Supplier;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
        DeferredRegister.createBlocks(meowski.MOD_ID);

    public static final BlockSetType WILLOW_BLOCK_SET_TYPE =
            BlockSetType.register(
                    new BlockSetType(meowski.MOD_ID + ":willow")
            );

    public static final WoodType WILLOW_WOOD_TYPE =
            WoodType.register(
                    new WoodType(
                            meowski.MOD_ID + ":willow",
                            WILLOW_BLOCK_SET_TYPE
                    )
            );


    //public static final DeferredBlock<LilyPadsBlock> LILY_PADS =
            //BLOCKS.register("lily_pads",
                   // () -> new LilyPadsBlock(
                            //BlockBehaviour.Properties
                                 //   .ofFullCopy(Blocks.LILY_PAD)
                                 //   .noCollission()
                   // ));
    public static final DeferredBlock<ThickMossBlock> THICK_MOSS =
            registerBlock(
                    "thick_moss",
                    () -> new ThickMossBlock(
                            BlockBehaviour.Properties
                                    .ofFullCopy(Blocks.MOSS_BLOCK)
                                    .sound(SoundType.MOSS)
                                    .speedFactor(0.65F)));

    public static final DeferredBlock<ThickMossCarpetBlock> THICK_MOSS_CARPET =
            registerBlock(
                    "thick_moss_carpet",
                    () -> new ThickMossCarpetBlock(
                            BlockBehaviour.Properties
                                    .ofFullCopy(Blocks.MOSS_CARPET)
                                    .noCollission()
                                    .noOcclusion()));

    public static final DeferredBlock<CatTailsBlock> CATTAILS =
            registerBlock(
                    "cattails",
                    () -> new CatTailsBlock(
                            BlockBehaviour.Properties
                                    .ofFullCopy(Blocks.TALL_SEAGRASS)
                                    .noCollission()

                    ));


    public static final DeferredBlock<LilyPads> LILY_PADS =
            BLOCKS.register(
                    "lily_pads",
                    () -> new LilyPads(
                            BlockBehaviour.Properties
                                    .ofFullCopy(Blocks.LILY_PAD)
                                    .noCollission()
                    )
            );
    // Snow-logged grass/ferns/flowers (no item — made by worldgen or by right-clicking a plant with snow)
    public static final DeferredBlock<SnowyPlantBlock> SNOWY_PLANT =
            BLOCKS.register(
                    "snowy_plant",
                    () -> new SnowyPlantBlock(
                            BlockBehaviour.Properties.of()
                                    .mapColor(net.minecraft.world.level.material.MapColor.SNOW)
                                    .strength(0.1F)
                                    .sound(SoundType.SNOW)
                                    .randomTicks()
                                    .noOcclusion()
                                    .isViewBlocking((state, level, pos) -> state.getValue(SnowyPlantBlock.LAYERS) >= 8)
                                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                                    .noLootTable())); // drops come from SnowyPlantBlock#getDrops

    public static final DeferredBlock<Block> WILLOW_LOG = registerBlock("willow_log",
        () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)));
    public static final DeferredBlock<Block> WILLOW_WOOD = registerBlock("willow_wood",
            () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)));
    public static final DeferredBlock<Block> STRIPPED_WILLOW_LOG = registerBlock("stripped_willow_log",
            () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG)));
    public static final DeferredBlock<Block> STRIPPED_WILLOW_WOOD = registerBlock("stripped_willow_wood",
            () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD)));



    public static final DeferredBlock<SlabBlock> WILLOW_SLAB =
            registerBlock(
                    "willow_slab",
                    () -> new SlabBlock(
                            BlockBehaviour.Properties.ofFullCopy(
                                    Blocks.OAK_SLAB
                            )
                    )
            );


    public static final DeferredBlock<FenceBlock> WILLOW_FENCE =
            registerBlock(
                    "willow_fence",
                    () -> new FenceBlock(
                            BlockBehaviour.Properties.ofFullCopy(
                                    Blocks.OAK_FENCE
                            )
                    )
            );


    public static final DeferredBlock<FenceGateBlock> WILLOW_FENCE_GATE =
            registerBlock(
                    "willow_fence_gate",
                    () -> new FenceGateBlock(
                            WILLOW_WOOD_TYPE,
                            BlockBehaviour.Properties.ofFullCopy(
                                    Blocks.OAK_FENCE_GATE
                            )
                    )
            );


    public static final DeferredBlock<DoorBlock> WILLOW_DOOR =
            registerBlock(
                    "willow_door",
                    () -> new DoorBlock(
                            WILLOW_BLOCK_SET_TYPE,
                            BlockBehaviour.Properties.ofFullCopy(
                                    Blocks.OAK_DOOR
                            )
                    )
            );


    public static final DeferredBlock<TrapDoorBlock> WILLOW_TRAPDOOR =
            registerBlock(
                    "willow_trapdoor",
                    () -> new TrapDoorBlock(
                            WILLOW_BLOCK_SET_TYPE,
                            BlockBehaviour.Properties.ofFullCopy(
                                    Blocks.OAK_TRAPDOOR
                            )
                    )
            );


    public static final DeferredBlock<PressurePlateBlock> WILLOW_PRESSURE_PLATE =
            registerBlock(
                    "willow_pressure_plate",
                    () -> new PressurePlateBlock(
                            WILLOW_BLOCK_SET_TYPE,
                            BlockBehaviour.Properties.ofFullCopy(
                                    Blocks.OAK_PRESSURE_PLATE
                            )
                    )
            );


    public static final DeferredBlock<ButtonBlock> WILLOW_BUTTON =
            registerBlock(
                    "willow_button",
                    () -> new ButtonBlock(
                            WILLOW_BLOCK_SET_TYPE,
                            30,
                            BlockBehaviour.Properties.ofFullCopy(
                                    Blocks.OAK_BUTTON
                            )
                    )
            );

    public static final DeferredBlock<Block> WILLOW_PLANKS =
            registerBlock(
                    "willow_planks",
                    () -> new Block(
                            BlockBehaviour.Properties.ofFullCopy(
                                    Blocks.OAK_PLANKS
                            )
                    ) {
                        @Override
                        public boolean isFlammable(
                                BlockState state,
                                BlockGetter level,
                                BlockPos pos,
                                Direction direction
                        ) {
                            return true;
                        }

                        @Override
                        public int getFlammability(
                                BlockState state,
                                BlockGetter level,
                                BlockPos pos,
                                Direction direction
                        ) {
                            return 20;
                        }

                        @Override
                        public int getFireSpreadSpeed(
                                BlockState state,
                                BlockGetter level,
                                BlockPos pos,
                                Direction direction
                        ) {
                            return 5;
                        }
                    }
            );

    public static final DeferredBlock<StairBlock> WILLOW_STAIRS =
            registerBlock(
                    "willow_stairs",
                    () -> new StairBlock(
                            WILLOW_PLANKS.get().defaultBlockState(),
                            BlockBehaviour.Properties.ofFullCopy(
                                    Blocks.OAK_STAIRS
                            )
                    ) {}
            );

    public static final DeferredBlock<Block> WILLOW_LEAVES = registerBlock("willow_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)) {
                @Override
                public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
                    return true;
                }

                @Override
                public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
                    return 60;
                }

                @Override
                public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
                    return 30;
                }
            });

    public static final DeferredBlock<Block> WILLOW_SAPLING = registerBlock("willow_sapling",
            () -> new SaplingBlock(ModTreeGrowers.WILLOW, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));






    // ---------------- willow: the parts that were missing ----------------
    // Signs have no BlockItem of their own — the SignItem / HangingSignItem in ModItems places them.
    // Wall variants use dropsLike(...) so they drop the willow sign item (not an oak sign).

    public static final DeferredBlock<Block> POTTED_WILLOW_SAPLING = BLOCKS.register("potted_willow_sapling",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, WILLOW_SAPLING,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_OAK_SAPLING)));

    public static final DeferredBlock<StandingSignBlock> WILLOW_SIGN = BLOCKS.register("willow_sign",
            () -> new StandingSignBlock(WILLOW_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SIGN)));
    public static final DeferredBlock<WallSignBlock> WILLOW_WALL_SIGN = BLOCKS.register("willow_wall_sign",
            () -> new WallSignBlock(WILLOW_WOOD_TYPE,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_SIGN).dropsLike(WILLOW_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> WILLOW_HANGING_SIGN = BLOCKS.register("willow_hanging_sign",
            () -> new CeilingHangingSignBlock(WILLOW_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_HANGING_SIGN)));
    public static final DeferredBlock<WallHangingSignBlock> WILLOW_WALL_HANGING_SIGN = BLOCKS.register("willow_wall_hanging_sign",
            () -> new WallHangingSignBlock(WILLOW_WOOD_TYPE,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_HANGING_SIGN).dropsLike(WILLOW_HANGING_SIGN.get())));

    // ---------------- swamp oak: full wood set ----------------

    public static final BlockSetType SWAMP_OAK_BLOCK_SET_TYPE =
            BlockSetType.register(new BlockSetType(meowski.MOD_ID + ":swamp_oak"));
    public static final WoodType SWAMP_OAK_WOOD_TYPE =
            WoodType.register(new WoodType(meowski.MOD_ID + ":swamp_oak", SWAMP_OAK_BLOCK_SET_TYPE));

    public static final DeferredBlock<Block> SWAMP_OAK_LOG = registerBlock("swamp_oak_log",
            () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)));
    public static final DeferredBlock<Block> SWAMP_OAK_WOOD = registerBlock("swamp_oak_wood",
            () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)));
    public static final DeferredBlock<Block> STRIPPED_SWAMP_OAK_LOG = registerBlock("stripped_swamp_oak_log",
            () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG)));
    public static final DeferredBlock<Block> STRIPPED_SWAMP_OAK_WOOD = registerBlock("stripped_swamp_oak_wood",
            () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD)));

    public static final DeferredBlock<Block> SWAMP_OAK_PLANKS = registerBlock("swamp_oak_planks",
            () -> new ModFlammableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)));
    public static final DeferredBlock<StairBlock> SWAMP_OAK_STAIRS = registerBlock("swamp_oak_stairs",
            () -> new StairBlock(SWAMP_OAK_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)));
    public static final DeferredBlock<SlabBlock> SWAMP_OAK_SLAB = registerBlock("swamp_oak_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)));
    public static final DeferredBlock<FenceBlock> SWAMP_OAK_FENCE = registerBlock("swamp_oak_fence",
            () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)));
    public static final DeferredBlock<FenceGateBlock> SWAMP_OAK_FENCE_GATE = registerBlock("swamp_oak_fence_gate",
            () -> new FenceGateBlock(SWAMP_OAK_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE)));
    public static final DeferredBlock<DoorBlock> SWAMP_OAK_DOOR = registerBlock("swamp_oak_door",
            () -> new DoorBlock(SWAMP_OAK_BLOCK_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)));
    public static final DeferredBlock<TrapDoorBlock> SWAMP_OAK_TRAPDOOR = registerBlock("swamp_oak_trapdoor",
            () -> new TrapDoorBlock(SWAMP_OAK_BLOCK_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR)));
    public static final DeferredBlock<PressurePlateBlock> SWAMP_OAK_PRESSURE_PLATE = registerBlock("swamp_oak_pressure_plate",
            () -> new PressurePlateBlock(SWAMP_OAK_BLOCK_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PRESSURE_PLATE)));
    public static final DeferredBlock<ButtonBlock> SWAMP_OAK_BUTTON = registerBlock("swamp_oak_button",
            () -> new ButtonBlock(SWAMP_OAK_BLOCK_SET_TYPE, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_BUTTON)));

    public static final DeferredBlock<Block> SWAMP_OAK_LEAVES = registerBlock("swamp_oak_leaves",
            () -> new ModLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)));
    public static final DeferredBlock<Block> SWAMP_OAK_SAPLING = registerBlock("swamp_oak_sapling",
            () -> new SaplingBlock(ModTreeGrowers.SWAMP_OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_SWAMP_OAK_SAPLING = BLOCKS.register("potted_swamp_oak_sapling",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, SWAMP_OAK_SAPLING,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_OAK_SAPLING)));

    public static final DeferredBlock<StandingSignBlock> SWAMP_OAK_SIGN = BLOCKS.register("swamp_oak_sign",
            () -> new StandingSignBlock(SWAMP_OAK_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SIGN)));
    public static final DeferredBlock<WallSignBlock> SWAMP_OAK_WALL_SIGN = BLOCKS.register("swamp_oak_wall_sign",
            () -> new WallSignBlock(SWAMP_OAK_WOOD_TYPE,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_SIGN).dropsLike(SWAMP_OAK_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> SWAMP_OAK_HANGING_SIGN = BLOCKS.register("swamp_oak_hanging_sign",
            () -> new CeilingHangingSignBlock(SWAMP_OAK_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_HANGING_SIGN)));
    public static final DeferredBlock<WallHangingSignBlock> SWAMP_OAK_WALL_HANGING_SIGN = BLOCKS.register("swamp_oak_wall_hanging_sign",
            () -> new WallHangingSignBlock(SWAMP_OAK_WOOD_TYPE,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_HANGING_SIGN).dropsLike(SWAMP_OAK_HANGING_SIGN.get())));
    // ---------------- pine: full wood set ----------------

    public static final BlockSetType PINE_BLOCK_SET_TYPE =
            BlockSetType.register(new BlockSetType(meowski.MOD_ID + ":pine"));
    public static final WoodType PINE_WOOD_TYPE =
            WoodType.register(new WoodType(meowski.MOD_ID + ":pine", PINE_BLOCK_SET_TYPE));

    public static final DeferredBlock<Block> PINE_LOG = registerBlock("pine_log",
            () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)));
    public static final DeferredBlock<Block> PINE_WOOD = registerBlock("pine_wood",
            () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)));
    public static final DeferredBlock<Block> STRIPPED_PINE_LOG = registerBlock("stripped_pine_log",
            () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG)));
    public static final DeferredBlock<Block> STRIPPED_PINE_WOOD = registerBlock("stripped_pine_wood",
            () -> new ModFlammableRotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD)));

    public static final DeferredBlock<Block> PINE_PLANKS = registerBlock("pine_planks",
            () -> new ModFlammableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)));
    public static final DeferredBlock<StairBlock> PINE_STAIRS = registerBlock("pine_stairs",
            () -> new StairBlock(PINE_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)));
    public static final DeferredBlock<SlabBlock> PINE_SLAB = registerBlock("pine_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)));
    public static final DeferredBlock<FenceBlock> PINE_FENCE = registerBlock("pine_fence",
            () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)));
    public static final DeferredBlock<FenceGateBlock> PINE_FENCE_GATE = registerBlock("pine_fence_gate",
            () -> new FenceGateBlock(PINE_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE)));
    public static final DeferredBlock<DoorBlock> PINE_DOOR = registerBlock("pine_door",
            () -> new DoorBlock(PINE_BLOCK_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)));
    public static final DeferredBlock<TrapDoorBlock> PINE_TRAPDOOR = registerBlock("pine_trapdoor",
            () -> new TrapDoorBlock(PINE_BLOCK_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR)));
    public static final DeferredBlock<PressurePlateBlock> PINE_PRESSURE_PLATE = registerBlock("pine_pressure_plate",
            () -> new PressurePlateBlock(PINE_BLOCK_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PRESSURE_PLATE)));
    public static final DeferredBlock<ButtonBlock> PINE_BUTTON = registerBlock("pine_button",
            () -> new ButtonBlock(PINE_BLOCK_SET_TYPE, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_BUTTON)));

    public static final DeferredBlock<Block> PINE_LEAVES = registerBlock("pine_leaves",
            () -> new ModLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)));

    // yellow autumn oak leaves (vanilla oak leaf texture, fixed golden tint in MeowskiClient)
    public static final DeferredBlock<Block> AUTUMN_OAK_LEAVES = registerBlock("autumn_oak_leaves",
            () -> new ModLeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)));
    // autumn oak sapling: grows the autumn oak (oak logs + autumn leaves); dropped by autumn oak leaves
    public static final DeferredBlock<Block> AUTUMN_OAK_SAPLING = registerBlock("autumn_oak_sapling",
            () -> new SaplingBlock(ModTreeGrowers.AUTUMN_OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_AUTUMN_OAK_SAPLING = BLOCKS.register("potted_autumn_oak_sapling",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, AUTUMN_OAK_SAPLING,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_OAK_SAPLING)));
    public static final DeferredBlock<Block> PINE_SAPLING = registerBlock("pine_sapling",
            () -> new SaplingBlock(ModTreeGrowers.PINE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
    public static final DeferredBlock<Block> POTTED_PINE_SAPLING = BLOCKS.register("potted_pine_sapling",
            () -> new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, PINE_SAPLING,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POTTED_OAK_SAPLING)));

    public static final DeferredBlock<StandingSignBlock> PINE_SIGN = BLOCKS.register("pine_sign",
            () -> new StandingSignBlock(PINE_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SIGN)));
    public static final DeferredBlock<WallSignBlock> PINE_WALL_SIGN = BLOCKS.register("pine_wall_sign",
            () -> new WallSignBlock(PINE_WOOD_TYPE,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_SIGN).dropsLike(PINE_SIGN.get())));
    public static final DeferredBlock<CeilingHangingSignBlock> PINE_HANGING_SIGN = BLOCKS.register("pine_hanging_sign",
            () -> new CeilingHangingSignBlock(PINE_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_HANGING_SIGN)));
    public static final DeferredBlock<WallHangingSignBlock> PINE_WALL_HANGING_SIGN = BLOCKS.register("pine_wall_hanging_sign",
            () -> new WallHangingSignBlock(PINE_WOOD_TYPE,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_HANGING_SIGN).dropsLike(PINE_HANGING_SIGN.get())));

    public static final DeferredBlock<FishingCageBlock> FISHING_CAGE = registerBlock("fishing_cage",
            () -> new FishingCageBlock(BlockBehaviour.Properties.of()
                    .strength(1.5F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .ignitedByLava()));

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        registerBlocksItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlocksItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }

}
