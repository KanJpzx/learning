package com.kanjpz.meowski.datagen;

import com.kanjpz.meowski.block.custom.SnowyPlant;
import com.kanjpz.meowski.block.custom.SnowyPlantBlock;
import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.meowski;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, meowski.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        catTailsBlock(ModBlocks.CATTAILS.get());

        logBlock(((RotatedPillarBlock) ModBlocks.WILLOW_LOG.get()));
        simpleBlockItem(ModBlocks.WILLOW_LOG.get(), models().getExistingFile(modLoc("block/willow_log")));

        axisBlock(((RotatedPillarBlock) ModBlocks.WILLOW_WOOD.get()), blockTexture(ModBlocks.WILLOW_LOG.get()), blockTexture(ModBlocks.WILLOW_LOG.get()));
        simpleBlockItem(ModBlocks.WILLOW_WOOD.get(), models().getExistingFile(modLoc("block/willow_wood")));

        logBlock(((RotatedPillarBlock) ModBlocks.STRIPPED_WILLOW_LOG.get()));
        simpleBlockItem(ModBlocks.STRIPPED_WILLOW_LOG.get(), models().getExistingFile(modLoc("block/stripped_willow_log")));

        axisBlock(((RotatedPillarBlock) ModBlocks.STRIPPED_WILLOW_WOOD.get()), blockTexture(ModBlocks.STRIPPED_WILLOW_LOG.get()), blockTexture(ModBlocks.STRIPPED_WILLOW_LOG.get()));
        simpleBlockItem(ModBlocks.STRIPPED_WILLOW_WOOD.get(), models().getExistingFile(modLoc("block/stripped_willow_wood")));

        simpleBlockWithItem(ModBlocks.WILLOW_PLANKS.get(), cubeAll(ModBlocks.WILLOW_PLANKS.get()));
        var willowPlanks = blockTexture(ModBlocks.WILLOW_PLANKS.get());


// STAIRS
        stairsBlock(
                ModBlocks.WILLOW_STAIRS.get(),
                willowPlanks
        );

        simpleBlockItem(
                ModBlocks.WILLOW_STAIRS.get(),
                models().getExistingFile(
                        modLoc("block/willow_stairs")
                )
        );


// SLAB
        slabBlock(
                ModBlocks.WILLOW_SLAB.get(),
                modLoc("block/willow_planks"),
                willowPlanks
        );

        simpleBlockItem(
                ModBlocks.WILLOW_SLAB.get(),
                models().getExistingFile(
                        modLoc("block/willow_slab")
                )
        );


// FENCE
        fenceBlock(
                ModBlocks.WILLOW_FENCE.get(),
                willowPlanks
        );

        simpleBlockItem(
                ModBlocks.WILLOW_FENCE.get(),
                models().fenceInventory(
                        "willow_fence_inventory",
                        willowPlanks
                )
        );


// FENCE GATE
        fenceGateBlock(
                ModBlocks.WILLOW_FENCE_GATE.get(),
                willowPlanks
        );

        simpleBlockItem(
                ModBlocks.WILLOW_FENCE_GATE.get(),
                models().getExistingFile(
                        modLoc("block/willow_fence_gate")
                )
        );


// PRESSURE PLATE
        pressurePlateBlock(
                ModBlocks.WILLOW_PRESSURE_PLATE.get(),
                willowPlanks
        );

        simpleBlockItem(
                ModBlocks.WILLOW_PRESSURE_PLATE.get(),
                models().getExistingFile(
                        modLoc("block/willow_pressure_plate")
                )
        );


// BUTTON
        buttonBlock(
                ModBlocks.WILLOW_BUTTON.get(),
                willowPlanks
        );

        simpleBlockItem(
                ModBlocks.WILLOW_BUTTON.get(),
                models().buttonInventory(
                        "willow_button_inventory",
                        willowPlanks
                )
        );

        trapdoorBlockWithRenderType(
                ModBlocks.WILLOW_TRAPDOOR.get(),
                modLoc("block/willow_trapdoor"),
                true,
                "cutout"
        );
// DOOR
        doorBlockWithRenderType(
                ModBlocks.WILLOW_DOOR.get(),
                modLoc("block/willow_door_bottom"),
                modLoc("block/willow_door_top"),
                "cutout"
        );


        simpleBlockWithItem(
                ModBlocks.WILLOW_LEAVES.get(),
                models()
                        .withExistingParent("willow_leaves",
                                mcLoc("block/leaves"))
                        .texture("all", mcLoc("block/mangrove_leaves"))); // vanilla texture: correct in Fast graphics too

        simpleBlockWithItem(ModBlocks.WILLOW_SAPLING.get(), models().cross("willow_sapling",
                blockTexture(ModBlocks.WILLOW_SAPLING.get())).renderType("cutout"));


        // ---------------- willow extras ----------------
        signBlock(ModBlocks.WILLOW_SIGN.get(), ModBlocks.WILLOW_WALL_SIGN.get(), blockTexture(ModBlocks.WILLOW_PLANKS.get()));
        hangingSignBlock(ModBlocks.WILLOW_HANGING_SIGN.get(), ModBlocks.WILLOW_WALL_HANGING_SIGN.get(),
                blockTexture(ModBlocks.STRIPPED_WILLOW_LOG.get()));
        pottedPlant(ModBlocks.POTTED_WILLOW_SAPLING.get(), "potted_willow_sapling", blockTexture(ModBlocks.WILLOW_SAPLING.get()));

        // ---------------- swamp oak ----------------
        woodSet("swamp_oak",
                (RotatedPillarBlock) ModBlocks.SWAMP_OAK_LOG.get(), (RotatedPillarBlock) ModBlocks.SWAMP_OAK_WOOD.get(),
                (RotatedPillarBlock) ModBlocks.STRIPPED_SWAMP_OAK_LOG.get(), (RotatedPillarBlock) ModBlocks.STRIPPED_SWAMP_OAK_WOOD.get(),
                ModBlocks.SWAMP_OAK_PLANKS.get(), ModBlocks.SWAMP_OAK_STAIRS.get(), ModBlocks.SWAMP_OAK_SLAB.get(),
                ModBlocks.SWAMP_OAK_FENCE.get(), ModBlocks.SWAMP_OAK_FENCE_GATE.get(),
                ModBlocks.SWAMP_OAK_DOOR.get(), ModBlocks.SWAMP_OAK_TRAPDOOR.get(),
                ModBlocks.SWAMP_OAK_PRESSURE_PLATE.get(), ModBlocks.SWAMP_OAK_BUTTON.get());

        simpleBlockWithItem(ModBlocks.SWAMP_OAK_LEAVES.get(),
                models().withExistingParent("swamp_oak_leaves", mcLoc("block/leaves"))
                        .texture("all", mcLoc("block/oak_leaves"))); // vanilla texture: correct in Fast graphics too
        simpleBlock(ModBlocks.SWAMP_OAK_SAPLING.get(),
                models().cross("swamp_oak_sapling", blockTexture(ModBlocks.SWAMP_OAK_SAPLING.get())).renderType("cutout"));
        pottedPlant(ModBlocks.POTTED_SWAMP_OAK_SAPLING.get(), "potted_swamp_oak_sapling", blockTexture(ModBlocks.SWAMP_OAK_SAPLING.get()));

        signBlock(ModBlocks.SWAMP_OAK_SIGN.get(), ModBlocks.SWAMP_OAK_WALL_SIGN.get(), blockTexture(ModBlocks.SWAMP_OAK_PLANKS.get()));
        hangingSignBlock(ModBlocks.SWAMP_OAK_HANGING_SIGN.get(), ModBlocks.SWAMP_OAK_WALL_HANGING_SIGN.get(),
                blockTexture(ModBlocks.STRIPPED_SWAMP_OAK_LOG.get()));
        // ---------------- pine ----------------
        woodSet("pine",
                (RotatedPillarBlock) ModBlocks.PINE_LOG.get(), (RotatedPillarBlock) ModBlocks.PINE_WOOD.get(),
                (RotatedPillarBlock) ModBlocks.STRIPPED_PINE_LOG.get(), (RotatedPillarBlock) ModBlocks.STRIPPED_PINE_WOOD.get(),
                ModBlocks.PINE_PLANKS.get(), ModBlocks.PINE_STAIRS.get(), ModBlocks.PINE_SLAB.get(),
                ModBlocks.PINE_FENCE.get(), ModBlocks.PINE_FENCE_GATE.get(),
                ModBlocks.PINE_DOOR.get(), ModBlocks.PINE_TRAPDOOR.get(),
                ModBlocks.PINE_PRESSURE_PLATE.get(), ModBlocks.PINE_BUTTON.get());

        // Leaves models set NO render_type (2026-12-05): vanilla then picks cutout_mipped in Fancy and solid + culled
        // in Fast graphics, like its own leaves. A forced cutout_mipped showed see-through, unculled leaves in Fast.
        // autumn oak leaves: vanilla oak leaf texture (tinted yellow by the block color in MeowskiClient)
        simpleBlockWithItem(ModBlocks.AUTUMN_OAK_LEAVES.get(),
                models().withExistingParent("autumn_oak_leaves", mcLoc("block/leaves"))
                        .texture("all", mcLoc("block/oak_leaves")));
        simpleBlock(ModBlocks.AUTUMN_OAK_SAPLING.get(),
                models().cross("autumn_oak_sapling", blockTexture(ModBlocks.AUTUMN_OAK_SAPLING.get())).renderType("cutout"));
        pottedPlant(ModBlocks.POTTED_AUTUMN_OAK_SAPLING.get(), "potted_autumn_oak_sapling", blockTexture(ModBlocks.AUTUMN_OAK_SAPLING.get()));
        simpleBlockWithItem(ModBlocks.PINE_LEAVES.get(),
                models().withExistingParent("pine_leaves", mcLoc("block/leaves"))
                        .texture("all", mcLoc("block/spruce_leaves"))); // vanilla texture: correct in Fast graphics too
        simpleBlock(ModBlocks.PINE_SAPLING.get(),
                models().cross("pine_sapling", blockTexture(ModBlocks.PINE_SAPLING.get())).renderType("cutout"));
        pottedPlant(ModBlocks.POTTED_PINE_SAPLING.get(), "potted_pine_sapling", blockTexture(ModBlocks.PINE_SAPLING.get()));

        signBlock(ModBlocks.PINE_SIGN.get(), ModBlocks.PINE_WALL_SIGN.get(), blockTexture(ModBlocks.PINE_PLANKS.get()));
        hangingSignBlock(ModBlocks.PINE_HANGING_SIGN.get(), ModBlocks.PINE_WALL_HANGING_SIGN.get(),
                blockTexture(ModBlocks.STRIPPED_PINE_LOG.get()));

        getVariantBuilder(ModBlocks.THICK_MOSS.get())
                .partialState()
                .setModels(
                        ConfiguredModel.builder()
                                .modelFile(cubeAll(ModBlocks.THICK_MOSS.get()))
                                .rotationY(0)
                                .nextModel()
                                .modelFile(cubeAll(ModBlocks.THICK_MOSS.get()))
                                .rotationY(90)
                                .nextModel()
                                .modelFile(cubeAll(ModBlocks.THICK_MOSS.get()))
                                .rotationY(180)
                                .nextModel()
                                .modelFile(cubeAll(ModBlocks.THICK_MOSS.get()))
                                .rotationY(270)
                                .build());

        simpleBlockWithItem(
                ModBlocks.THICK_MOSS_CARPET.get(),
                models().withExistingParent("thick_moss_carpet", mcLoc("block/carpet"))
                        .texture("wool", blockTexture(ModBlocks.THICK_MOSS.get())));

        simpleBlockItem(ModBlocks.THICK_MOSS.get(), cubeAll(ModBlocks.THICK_MOSS.get()));

        // fishing cage: placeholder cube-ish model (side + top textures), cutout so the bars can be see-through
        simpleBlockWithItem(ModBlocks.FISHING_CAGE.get(),
                models().cubeBottomTop("fishing_cage",
                                modLoc("block/fishing_cage_side"),
                                modLoc("block/fishing_cage_top"),
                                modLoc("block/fishing_cage_top"))
                        .renderType("cutout"));

        simpleBlockItem(
                ModBlocks.CATTAILS.get(),
                models().getExistingFile(
                        modLoc("block/cattails")));
        // lily pads: 4 random 90° rotations (picked per position, like vanilla lily pads) so they never all face one way.
        // Item model comes from ModItemModelProvider (lily_pads_2d), so no block item model here.
        ModelFile lilyPads = models().getExistingFile(modLoc("block/lily_pads"));
        getVariantBuilder(ModBlocks.LILY_PADS.get()).partialState().setModels(
                ConfiguredModel.builder().modelFile(lilyPads).rotationY(0)
                        .nextModel().modelFile(lilyPads).rotationY(90)
                        .nextModel().modelFile(lilyPads).rotationY(180)
                        .nextModel().modelFile(lilyPads).rotationY(270)
                        .build());

        // snow-logged plant: multipart = vanilla snow layer model (by layers) + a plant model (by plant + offset).
        // The plant models are cross models shifted to one of 25 spots (5x5 grid, 2px steps) so the plant keeps the
        // position vanilla gave it. Done purely in model JSON so it works with every renderer (Sodium etc.).
        var snowyPlant = getMultipartBuilder(ModBlocks.SNOWY_PLANT.get());
        for (int layers = 1; layers <= 8; layers++) {
            String vanilla = layers == 8 ? "block/snow_block" : "block/snow_height" + (layers * 2);
            ModelFile snow = models().withExistingParent("block/snowy_plant/snow_" + layers, mcLoc(vanilla)).renderType("cutout");
            snowyPlant.part().modelFile(snow).addModel().condition(SnowyPlantBlock.LAYERS, layers).end();
        }
        for (int offset = 0; offset < 25; offset++) {
            float dx = (offset / 5 - 2) * 2;
            float dz = (offset % 5 - 2) * 2;
            ModelFile cross = shiftedCross("cross_" + offset, dx, dz, false);
            ModelFile tintedCross = shiftedCross("tinted_cross_" + offset, dx, dz, true);
            for (SnowyPlant plant : SnowyPlant.values()) {
                String name = plant.getSerializedName();
                ModelFile model = models().getBuilder("block/snowy_plant/" + name + "_" + offset)
                        .parent(plant.isTinted() ? tintedCross : cross)
                        .texture("cross", mcLoc("block/" + name));
                snowyPlant.part().modelFile(model).addModel()
                        .condition(SnowyPlantBlock.PLANT, plant)
                        .condition(SnowyPlantBlock.OFFSET, offset).end();
            }
        }
    }

    /** Vanilla's cross model (two diagonal planes), moved dx/dz pixels sideways. Tinted = grass-colored (grass, fern). */
    private ModelFile shiftedCross(String name, float dx, float dz, boolean tinted) {
        var builder = models().getBuilder("block/snowy_plant/" + name)
                .ao(false)
                .renderType("cutout")
                .texture("particle", "#cross");
        // plane 1 (north/south faces) and plane 2 (east/west faces), both turned 45 degrees around the plant's center
        addCrossPlane(builder, new float[]{0.8F + dx, 0, 8 + dz}, new float[]{15.2F + dx, 16, 8 + dz},
                dx, dz, net.minecraft.core.Direction.NORTH, net.minecraft.core.Direction.SOUTH, tinted);
        addCrossPlane(builder, new float[]{8 + dx, 0, 0.8F + dz}, new float[]{8 + dx, 16, 15.2F + dz},
                dx, dz, net.minecraft.core.Direction.WEST, net.minecraft.core.Direction.EAST, tinted);
        return builder;
    }

    private void addCrossPlane(net.neoforged.neoforge.client.model.generators.BlockModelBuilder builder,
                               float[] from, float[] to, float dx, float dz,
                               net.minecraft.core.Direction faceA, net.minecraft.core.Direction faceB, boolean tinted) {
        var element = builder.element()
                .from(from[0], from[1], from[2]).to(to[0], to[1], to[2])
                .shade(false);
        element.rotation().origin(8 + dx, 8, 8 + dz).axis(net.minecraft.core.Direction.Axis.Y).angle(45).rescale(true).end();
        for (var dir : new net.minecraft.core.Direction[]{faceA, faceB}) {
            var face = element.face(dir).uvs(0, 0, 16, 16).texture("#cross");
            if (tinted) face.tintindex(0);
            face.end();
        }
        element.end();
    }

    /** Blockstates + block models + block item models for a whole wood set (texture names follow "<wood>_planks" etc.). */
    private void woodSet(String wood,
                         RotatedPillarBlock log, RotatedPillarBlock woodBlock,
                         RotatedPillarBlock strippedLog, RotatedPillarBlock strippedWood,
                         Block planks, StairBlock stairs, SlabBlock slab,
                         FenceBlock fence, FenceGateBlock gate,
                         DoorBlock door, TrapDoorBlock trapdoor,
                         PressurePlateBlock plate, ButtonBlock button) {
        ResourceLocation logTex = blockTexture(log);
        ResourceLocation strippedTex = blockTexture(strippedLog);
        ResourceLocation planksTex = blockTexture(planks);

        logBlock(log);
        itemFromBlockModel(log, wood + "_log");
        axisBlock(woodBlock, logTex, logTex);
        itemFromBlockModel(woodBlock, wood + "_wood");
        logBlock(strippedLog);
        itemFromBlockModel(strippedLog, "stripped_" + wood + "_log");
        axisBlock(strippedWood, strippedTex, strippedTex);
        itemFromBlockModel(strippedWood, "stripped_" + wood + "_wood");

        simpleBlockWithItem(planks, cubeAll(planks));
        stairsBlock(stairs, planksTex);
        itemFromBlockModel(stairs, wood + "_stairs");
        slabBlock(slab, planksTex, planksTex);
        itemFromBlockModel(slab, wood + "_slab");
        fenceBlock(fence, planksTex);
        simpleBlockItem(fence, models().fenceInventory(wood + "_fence_inventory", planksTex));
        fenceGateBlock(gate, planksTex);
        itemFromBlockModel(gate, wood + "_fence_gate");
        pressurePlateBlock(plate, planksTex);
        itemFromBlockModel(plate, wood + "_pressure_plate");
        buttonBlock(button, planksTex);
        simpleBlockItem(button, models().buttonInventory(wood + "_button_inventory", planksTex));
        trapdoorBlockWithRenderType(trapdoor, modLoc("block/" + wood + "_trapdoor"), true, "cutout");
        doorBlockWithRenderType(door, modLoc("block/" + wood + "_door_bottom"), modLoc("block/" + wood + "_door_top"), "cutout");
    }

    private void itemFromBlockModel(Block block, String modelName) {
        simpleBlockItem(block, models().getExistingFile(modLoc("block/" + modelName)));
    }

    private void pottedPlant(Block pot, String name, ResourceLocation plantTexture) {
        simpleBlock(pot, models().withExistingParent(name, mcLoc("block/flower_pot_cross"))
                .texture("plant", plantTexture)
                .renderType("cutout"));
    }

    private void catTailsBlock(Block block) {

        getVariantBuilder(block)
                .forAllStates(state -> {

                    DoubleBlockHalf half =
                            state.getValue(DoublePlantBlock.HALF);

                    // UPPER HALF:
                    // It is invisible, so rotation doesn't matter.
                    if (half == DoubleBlockHalf.UPPER) {

                        return ConfiguredModel.builder()
                                .modelFile(
                                        models().getExistingFile(
                                                modLoc("block/cattails_empty")
                                        )
                                )
                                .build();
                    }

                    // LOWER HALF:
                    // Give Minecraft 4 possible rotations.
                    // It picks one, making cattails look randomly rotated.
                    return ConfiguredModel.builder()

                            .modelFile(models().getExistingFile(modLoc("block/cattails")))
                            .rotationY(0)
                            .nextModel()
                            .modelFile(models().getExistingFile(modLoc("block/cattails")))
                            .rotationY(90)
                            .nextModel()
                            .modelFile(models().getExistingFile(modLoc("block/cattails")))
                            .rotationY(180)
                            .nextModel()
                            .modelFile(models().getExistingFile(modLoc("block/cattails")))
                            .rotationY(270)

                            .build();
                });
    }
}
