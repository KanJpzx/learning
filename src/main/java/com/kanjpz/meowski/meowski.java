package com.kanjpz.meowski;

import com.kanjpz.meowski.block.ModBlocks;
import com.kanjpz.meowski.item.ModCreativeModeTabs;
import com.kanjpz.meowski.item.ModItems;
import com.kanjpz.meowski.worldgen.ModBiomeModifiers;
import com.kanjpz.meowski.worldgen.feature.ModFeatures;
import com.kanjpz.meowski.worldgen.predicate.ModBlockPredicates;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(meowski.MOD_ID)
public class meowski {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "meowskis";

    public static final Logger LOGGER = LogUtils.getLogger();

    public meowski(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        TectonicConfigPatcher.applyDesiredSettings();

        modEventBus.addListener(this::commonSetup);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);
        // right-click a plant with a snow layer → snow-logged plant
        NeoForge.EVENT_BUS.addListener(com.kanjpz.meowski.block.custom.SnowyPlantBlock::onRightClickBlock);

        ModCreativeModeTabs.register(modEventBus);

        //for items of some kind I don't even know
        ModBiomeModifiers.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModFeatures.register(modEventBus);
        ModBlockPredicates.register(modEventBus);
        com.kanjpz.meowski.worldgen.tree.ModTrunkPlacerTypes.register(modEventBus);
        com.kanjpz.meowski.worldgen.density.DryContinent.register(modEventBus);
        XrayCommand.init(); // /xray: operator-only ore x-ray (ghost glow blocks, announced to everyone)

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::addSignsToBlockEntityTypes);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // let saplings be put into flower pots
        event.enqueueWork(() -> {
            FlowerPotBlock pot = (FlowerPotBlock) Blocks.FLOWER_POT;
            pot.addPlant(ModBlocks.WILLOW_SAPLING.getId(), ModBlocks.POTTED_WILLOW_SAPLING);
            pot.addPlant(ModBlocks.SWAMP_OAK_SAPLING.getId(), ModBlocks.POTTED_SWAMP_OAK_SAPLING);
            pot.addPlant(ModBlocks.PINE_SAPLING.getId(), ModBlocks.POTTED_PINE_SAPLING);

            // vanilla saplings grow our trees (single + 2x2 mega) instead of vanilla ones
            com.kanjpz.meowski.worldgen.tree.ModTreeGrowers.useOurGrowersForVanillaSaplings();
        });
    }

    /**
     * Our sign blocks use the VANILLA sign block entities (and so the vanilla sign renderer).
     * Vanilla only accepts its own blocks for those, so we add ours to the allowed list.
     */
    private void addSignsToBlockEntityTypes(BlockEntityTypeAddBlocksEvent event) {
        event.modify(BlockEntityType.SIGN,
                ModBlocks.WILLOW_SIGN.get(), ModBlocks.WILLOW_WALL_SIGN.get(),
                ModBlocks.SWAMP_OAK_SIGN.get(), ModBlocks.SWAMP_OAK_WALL_SIGN.get(),
                ModBlocks.PINE_SIGN.get(), ModBlocks.PINE_WALL_SIGN.get());
        event.modify(BlockEntityType.HANGING_SIGN,
                ModBlocks.WILLOW_HANGING_SIGN.get(), ModBlocks.WILLOW_WALL_HANGING_SIGN.get(),
                ModBlocks.SWAMP_OAK_HANGING_SIGN.get(), ModBlocks.SWAMP_OAK_WALL_HANGING_SIGN.get(),
                ModBlocks.PINE_HANGING_SIGN.get(), ModBlocks.PINE_WALL_HANGING_SIGN.get());
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModItems.BLUE_BERRIES);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }
    // ADD THIS RIGHT HERE, after onServerStarting's closing brace:
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        ClimateDebugCommand.register(event.getDispatcher());
        XrayCommand.register(event.getDispatcher());
    }
}
