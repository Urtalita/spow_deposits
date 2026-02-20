package com.Portality.spow_deposits;

import com.Portality.spow_deposits.AntiXray.NetworkHandler;
import com.Portality.spow_deposits.AntiXray.RunXrayCheckPacket;
import com.Portality.spow_deposits.deposits.DepositCommandData;
import com.Portality.spow_deposits.locator.DepositStorage;
import com.Portality.spow_deposits.deposits.SpawnDepositHandler;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.command.EnumArgument;

public class Command {
    public static LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("deposit")
            .requires(source -> source.hasPermission(2)) // Set permission level (optional)
            .then(Commands.literal("spawn")
                    .then(Commands.argument("value", IntegerArgumentType.integer(1, Integer.MAX_VALUE)) // Example of adding an argument
                            .executes(context -> {
                                int value = IntegerArgumentType.getInteger(context, "value");

                                SpawnDepositHandler.isActive = true;
                                SpawnDepositHandler.value = value;
                                SpawnDepositHandler.player = context.getSource().getPlayer();
                                SpawnDepositHandler.undoMode = false;
                                context.getSource().sendSuccess(() -> Component.literal("spawning deposit"), false);
                                return value;
                            })
                    )
            )
            .then(Commands.literal("rate")
                    .then(Commands.argument("rate", IntegerArgumentType.integer(1, Integer.MAX_VALUE))
                            .executes(context -> {
                                int value = IntegerArgumentType.getInteger(context, "rate");
                                SpawnDepositHandler.rate = value;
                                context.getSource().sendSuccess(() -> Component.literal("set rate to: " + value), false);

                                DepositCommandData data = DepositCommandData.get(context.getSource().getLevel());
                                data.setDirty();
                                return value;
                            }))
            )
            .then(Commands.literal("size")
                    .then(Commands.argument("size", IntegerArgumentType.integer(1, 55))
                            .executes(context -> {
                                int value = IntegerArgumentType.getInteger(context, "size");
                                SpawnDepositHandler.size = value;
                                context.getSource().sendSuccess(() -> Component.literal("set size to: " + value), false);

                                DepositCommandData data = DepositCommandData.get(context.getSource().getLevel());
                                data.setDirty();
                                return value;
                            }))
            ).then(Commands.literal("undo")
                    .executes(context -> {
                        SpawnDepositHandler.isActive = true;
                        SpawnDepositHandler.player = context.getSource().getPlayer();
                        SpawnDepositHandler.undoMode = true;
                        DepositStorage.removeDeposit();

                        context.getSource().sendSuccess(() -> Component.literal("undoing"), false);
                        return 0;
                    })
            ).then(Commands.literal("rawOreBlocksPresent")
                    .then(Commands.argument("rawOreBlocksPresent", IntegerArgumentType.integer(1, 100))
                            .executes(context -> {
                                int value = IntegerArgumentType.getInteger(context, "rawOreBlocksPresent");
                                SpawnDepositHandler.FBPrecent = value;
                                context.getSource().sendSuccess(() -> Component.literal("set rawOreBlocksPresent to: " + value), false);

                                DepositCommandData data = DepositCommandData.get(context.getSource().getLevel());
                                data.setDirty();
                                return value;
                            }))
            ).then(Commands.literal("type")
                    .then(Commands.argument("type", EnumArgument.enumArgument(OreTypes.class))
                            .executes(context -> {
                                OreTypes value = context.getArgument("type", OreTypes.class);
                                SpawnDepositHandler.type = value;
                                context.getSource().sendSuccess(() -> Component.literal("type changed"), false);

                                DepositCommandData data = DepositCommandData.get(context.getSource().getLevel());
                                data.setDirty();
                                return 0;
                            })))
            .then(Commands.literal("shape")
                    .then(Commands.argument("shape", EnumArgument.enumArgument(ShapeTypes.class))
                            .executes(context -> {
                                ShapeTypes value = context.getArgument("shape", ShapeTypes.class);
                                SpawnDepositHandler.shape = value;
                                context.getSource().sendSuccess(() -> Component.literal("shape changed"), false);

                                DepositCommandData data = DepositCommandData.get(context.getSource().getLevel());
                                data.setDirty();
                                return 0;
                            })))
            .executes(context -> {
                context.getSource().sendFailure(Component.literal("Usage: /deposit spawn <value>"));
                return 0;
            });

    public static LiteralArgumentBuilder<CommandSourceStack> antiXray = Commands.literal("checkForXray")
                    .then(Commands.argument("player", EntityArgument.player())
                            .executes(context -> {
                                ServerPlayer value = EntityArgument.getPlayer(context, "player");

                                NetworkHandler.INSTANCE.send(
                                        PacketDistributor.PLAYER.with(() -> (net.minecraft.server.level.ServerPlayer) value),
                                        new RunXrayCheckPacket()
                                );
                                return 0;
                            })
            )
            .executes(context -> {
                context.getSource().sendFailure(Component.literal("/checkForXray <player>"));
                return 0;
            });

    public static LiteralArgumentBuilder<CommandSourceStack> antiXray2 = Commands.literal("checkEveryoneForXray")
            .then(Commands.argument("player", EntityArgument.player())
                    .executes(context -> {
                        NetworkHandler.INSTANCE.send(
                                PacketDistributor.ALL.noArg(),
                                new RunXrayCheckPacket()
                        );
                        return 0;
                    })).executes(context -> {
                        context.getSource().sendFailure(Component.literal("/checkEveryoneForXray"));
                        return 0;
                    });
}
