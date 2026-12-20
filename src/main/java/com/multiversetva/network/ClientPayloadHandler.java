package com.multiversetva.network;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Клиентские обработчики payload'ов мода.
 */
public final class ClientPayloadHandler {

    /**
     * Тревога УВИ о Событии Нексуса: звуковой сигнал + сообщение в чат
     * с ником Варианта, причиной, id ветки и координатами.
     */
    public static void handleNexusAlert(NexusAlertPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null) {
                return;
            }

            BlockPos pos = BlockPos.of(payload.packedPos());
            minecraft.player.displayClientMessage(Component.translatable(
                    "message.multiversetva.nexus_alert",
                    payload.type().getReason(),
                    payload.culpritName(),
                    payload.branchId(),
                    pos.getX(), pos.getY(), pos.getZ()), false);

            // Звуковой сигнал тревоги
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                    SoundEvents.NOTE_BLOCK_BELL.value(), 0.55F));
        });
    }

    /**
     * Полная синхронизация списка активных веток мультивселенной.
     * Обновляет {@link ClientMultiverseCache} (голограмма, GUI, HUD Трекера).
     */
    public static void handleSync(SyncBranchesPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientMultiverseCache.update(payload.branches()));
    }

    private ClientPayloadHandler() {
    }
}
