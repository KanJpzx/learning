package com.kanjpz.meowski.mixin;

import net.minecraft.server.commands.LocateCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * /locate biome searches up to 10,000 blocks instead of vanilla's 6,400 (the user's biomes and Dry continents are
 * big and far apart). Slower on a miss, which the user is fine with.
 */
@Mixin(LocateCommand.class)
public abstract class LocateCommandMixin {

    @ModifyConstant(method = "locateBiome", constant = @Constant(intValue = 6400))
    private static int meowskis$biomeSearchRadius(int vanilla) {
        return 10000;
    }
}
