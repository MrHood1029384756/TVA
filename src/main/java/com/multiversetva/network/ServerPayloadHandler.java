package com.multiversetva.network;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Серверные обработчики payload'ов (клиент → сервер).
 */
public final class ServerPayloadHandler {

    /** «Передать данные на Темпад/Трекер» из GUI проектора линий времени. */
    public static void handleTrack(ProjectorTrackPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            var server = player.server;
            var branch = com.multiversetva.nexus.MultiverseManager.getData(server)
                    .getBranches().stream()
                    .filter(b -> b.branchId().equals(payload.branchUuid()))
                    .findFirst().orElse(null);
            if (branch == null) {
                player.displayClientMessage(Component.translatable(
                        "message.multiversetva.tracker.branch_gone"), true);
                return;
            }
            // Привязываем первый найденный Трекер Варианта в инвентаре
            var tracker = com.multiversetva.item.VariantTrackerItem.findTracker(player);
            if (tracker.isEmpty()) {
                player.displayClientMessage(Component.translatable(
                        "message.multiversetva.tracker.no_tracker"), false);
                return;
            }
            com.multiversetva.item.VariantTrackerItem.setTracked(tracker, new com.multiversetva.item.TrackedVariant(
                    branch.variantPlayerId(), branch.variantName(),
                    branch.lastSeenDimension(), branch.lastSeenPos().asLong()));
            player.displayClientMessage(Component.translatable(
                    "message.multiversetva.tracker.bound", branch.variantName()), false);
        });
    }

    private ServerPayloadHandler() {
    }
}
