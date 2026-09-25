package com.kanjpz.meowski;

import com.kanjpz.meowski.block.ModBlocks;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.world.level.FoliageColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = meowski.MOD_ID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = meowski.MOD_ID, value = Dist.CLIENT)
public class MeowskiClient {
    public MeowskiClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // tell the sign renderer where our sign textures are (textures/entity/signs/<wood>.png)
        event.enqueueWork(() -> {
            Sheets.addWoodType(ModBlocks.WILLOW_WOOD_TYPE);
            Sheets.addWoodType(ModBlocks.SWAMP_OAK_WOOD_TYPE);
            Sheets.addWoodType(ModBlocks.PINE_WOOD_TYPE);
        });
    }
    /** Pine leaves: spruce's evergreen is 0x619961 (cool blue-green); pines are a bit greener and warmer. */
    private static final int PINE_LEAVES_COLOR = 0x5E9E45;

    /** Leaves in the inventory/hand get the default foliage green instead of grey. */
    @SubscribeEvent
    static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> FoliageColor.getDefaultColor(),
                ModBlocks.WILLOW_LEAVES.get(), ModBlocks.SWAMP_OAK_LEAVES.get());
        event.register((stack, tintIndex) -> PINE_LEAVES_COLOR, ModBlocks.PINE_LEAVES.get());
        com.kanjpz.meowski.client.NoiseLeafColors.onItemColors(event); // cherry + autumn oak leaves
    }

    @SubscribeEvent
    static void registerBlockColors(RegisterColorHandlersEvent.Block event) {

        event.register(
                (state, level, pos, tintIndex) -> {

                    if (level == null || pos == null) {
                        return FoliageColor.getDefaultColor();
                    }

                    return BiomeColors.getAverageFoliageColor(
                            level,
                            pos
                    );
                },

                ModBlocks.WILLOW_LEAVES.get(),
                ModBlocks.SWAMP_OAK_LEAVES.get()
        );

        // pine leaves: a fixed colour (doesn't change per biome), a bit greener / warmer than spruce's blue-green
        event.register((state, level, pos, tintIndex) -> pos == net.minecraft.core.BlockPos.ZERO
                        ? com.kanjpz.meowski.client.NoiseLeafColors.JOURNEYMAP_PROBE : PINE_LEAVES_COLOR, // see JOURNEYMAP_PROBE
                ModBlocks.PINE_LEAVES.get());

        // noise-zoned leaves: cherry (whites/pinks) + autumn oak (red/orange/yellow), see client/NoiseLeafColors
        com.kanjpz.meowski.client.NoiseLeafColors.onBlockColors(event);

        // snow-logged grass/fern: grass color on the plant (the snow model has no tint, flowers have no tint)
        event.register(
                (state, level, pos, tintIndex) -> {
                    if (level == null || pos == null) return net.minecraft.world.level.GrassColor.getDefaultColor();
                    return BiomeColors.getAverageGrassColor(level, pos);
                },
                ModBlocks.SNOWY_PLANT.get());
    }
}
