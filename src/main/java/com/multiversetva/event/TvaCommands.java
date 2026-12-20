package com.multiversetva.event;

import com.mojang.brigadier.CommandDispatcher;
import com.multiversetva.item.VariantTrackerItem;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Команды УВИ: {@code /tva track <player>} — привязать Трекер Варианта
 * к игроку-нарушителю; {@code /tva untrack} — отвязать.
 */
public final class TvaCommands {

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("tva")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("track")
                        .then(Commands.argument("player", net.minecraft.commands.arguments.EntityArgument.player())
                                .executes(context -> {
                                    ServerPlayer agent = context.getSource().getPlayerOrException();
                                    ServerPlayer variant = net.minecraft.commands.arguments.EntityArgument.getPlayer(
                                            context, "player");

                                    ItemStack tracker = VariantTrackerItem.bindToPlayer(agent, variant);
                                    if (tracker.isEmpty()) {
                                        agent.displayClientMessage(Component.translatable(
                                                "message.multiversetva.tracker.no_tracker"), false);
                                        return 0;
                                    }
                                    agent.displayClientMessage(Component.translatable(
                                            "message.multiversetva.tracker.bound",
                                            variant.getGameProfile().getName()), false);
                                    return 1;
                                })))
                .then(Commands.literal("untrack")
                        .executes(context -> {
                            ServerPlayer agent = context.getSource().getPlayerOrException();
                            ItemStack tracker = VariantTrackerItem.findTracker(agent);
                            if (tracker.isEmpty()) {
                                agent.displayClientMessage(Component.translatable(
                                        "message.multiversetva.tracker.no_tracker"), false);
                                return 0;
                            }
                            VariantTrackerItem.clearTracked(tracker);
                            agent.displayClientMessage(Component.translatable(
                                    "message.multiversetva.tracker.cleared"), false);
                            return 1;
                        })));
    }

    private TvaCommands() {
    }
}
