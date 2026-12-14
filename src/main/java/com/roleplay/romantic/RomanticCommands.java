package com.roleplay.romantic;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

public final class RomanticCommands {
    private RomanticCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // /gandeng <pemain>
        dispatcher.register(Commands.literal("gandeng")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer sender = ctx.getSource().getPlayerOrException();
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                            RomanticManager.sendHandHoldRequest(sender, target);
                            return 1;
                        })));

        // /terima
        dispatcher.register(Commands.literal("terima")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    RomanticManager.acceptRequest(player);
                    return 1;
                }));

        // /tolak
        dispatcher.register(Commands.literal("tolak")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    RomanticManager.declineRequest(player);
                    return 1;
                }));

        // /lepas
        dispatcher.register(Commands.literal("lepas")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    RomanticManager.releaseHandHold(player, true);
                    return 1;
                }));

        // /peluk <pemain>
        dispatcher.register(Commands.literal("peluk")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer sender = ctx.getSource().getPlayerOrException();
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                            RomanticManager.hugPlayer(sender, target);
                            return 1;
                        })));

        // /elus <pemain>
        dispatcher.register(Commands.literal("elus")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer sender = ctx.getSource().getPlayerOrException();
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                            RomanticManager.headpatPlayer(sender, target);
                            return 1;
                        })));

        // /tidurbersama <pemain>
        dispatcher.register(Commands.literal("tidurbersama")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            ServerPlayer sender = ctx.getSource().getPlayerOrException();
                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                            RomanticManager.coSleepWithPlayer(sender, target);
                            return 1;
                        })));
    }
}
