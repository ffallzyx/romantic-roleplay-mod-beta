package com.roleplay.romantic;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;

public final class RomanticCommands {
    private RomanticCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("gandeng")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            RomanticManager.sendHandHoldRequest(
                                    ctx.getSource().getPlayerOrException(),
                                    EntityArgument.getPlayer(ctx, "target"));
                            return 1;
                        })));

        dispatcher.register(Commands.literal("terima")
                .executes(ctx -> {
                    RomanticManager.acceptRequest(ctx.getSource().getPlayerOrException());
                    return 1;
                }));

        dispatcher.register(Commands.literal("tolak")
                .executes(ctx -> {
                    RomanticManager.declineRequest(ctx.getSource().getPlayerOrException());
                    return 1;
                }));

        dispatcher.register(Commands.literal("lepas")
                .executes(ctx -> {
                    RomanticManager.releaseHandHold(ctx.getSource().getPlayerOrException(), true);
                    return 1;
                }));

        dispatcher.register(Commands.literal("peluk")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            RomanticManager.hugPlayer(
                                    ctx.getSource().getPlayerOrException(),
                                    EntityArgument.getPlayer(ctx, "target"));
                            return 1;
                        })));

        dispatcher.register(Commands.literal("pelukbelakang")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            RomanticManager.backHugPlayer(
                                    ctx.getSource().getPlayerOrException(),
                                    EntityArgument.getPlayer(ctx, "target"));
                            return 1;
                        })));

        dispatcher.register(Commands.literal("gendong")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            RomanticManager.piggybackPlayer(
                                    ctx.getSource().getPlayerOrException(),
                                    EntityArgument.getPlayer(ctx, "target"));
                            return 1;
                        })));

        dispatcher.register(Commands.literal("piggyback")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            RomanticManager.piggybackPlayer(
                                    ctx.getSource().getPlayerOrException(),
                                    EntityArgument.getPlayer(ctx, "target"));
                            return 1;
                        })));

        dispatcher.register(Commands.literal("turun")
                .executes(ctx -> {
                    RomanticManager.dismountPiggyback(ctx.getSource().getPlayerOrException());
                    return 1;
                }));

        dispatcher.register(Commands.literal("cium")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            RomanticManager.kissPlayer(
                                    ctx.getSource().getPlayerOrException(),
                                    EntityArgument.getPlayer(ctx, "target"));
                            return 1;
                        })));

        dispatcher.register(Commands.literal("kiss")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            RomanticManager.kissPlayer(
                                    ctx.getSource().getPlayerOrException(),
                                    EntityArgument.getPlayer(ctx, "target"));
                            return 1;
                        })));

        dispatcher.register(Commands.literal("elus")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            RomanticManager.headpatPlayer(
                                    ctx.getSource().getPlayerOrException(),
                                    EntityArgument.getPlayer(ctx, "target"));
                            return 1;
                        })));

        dispatcher.register(Commands.literal("tidurbersama")
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> {
                            RomanticManager.coSleepWithPlayer(
                                    ctx.getSource().getPlayerOrException(),
                                    EntityArgument.getPlayer(ctx, "target"));
                            return 1;
                        })));
    }
}
