package com.kanjpz.meowski;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * /flyspeed <multiplier>  - set creative flight speed (1 = vanilla, max 20)
 * /flyspeed reset         - back to vanilla
 * /flyspeed               - show current multiplier
 *
 * The speed is stored in the player's abilities, so it is synced to the client
 * and saved with the player (survives relogging).
 */
public final class FlySpeedCommand {
    private static final float VANILLA_FLY_SPEED = 0.05f;

    private FlySpeedCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("flyspeed")
                .requires(src -> src.hasPermission(2))
                .executes(FlySpeedCommand::show)
                .then(Commands.literal("reset")
                        .executes(ctx -> set(ctx, 1.0f)))
                .then(Commands.argument("multiplier", FloatArgumentType.floatArg(0.1f, 20.0f))
                        .executes(ctx -> set(ctx, FloatArgumentType.getFloat(ctx, "multiplier")))));
    }

    private static int show(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        float mult = player.getAbilities().getFlyingSpeed() / VANILLA_FLY_SPEED;
        ctx.getSource().sendSuccess(() -> Component.literal(
                String.format("Flight speed: %.2fx", mult)), false);
        return 1;
    }

    private static int set(CommandContext<CommandSourceStack> ctx, float mult) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        player.getAbilities().setFlyingSpeed(VANILLA_FLY_SPEED * mult);
        player.onUpdateAbilities(); // syncs the new speed to the client
        ctx.getSource().sendSuccess(() -> Component.literal(
                String.format("Flight speed set to %.2fx", mult)), false);
        return 1;
    }
}
