package com.multiversetva.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Регистрация сетевых payload'ов мода (PayloadRegistrar, версия протокола "1").
 */
public final class ModNetworking {

    public static void register(final PayloadRegistrar registrar) {
        // Сервер → клиент: тревога УВИ о Событии Нексуса
        registrar.playToClient(
                NexusAlertPayload.TYPE,
                NexusAlertPayload.STREAM_CODEC,
                ClientPayloadHandler::handleNexusAlert);

        // Сервер → клиент: синхронизация списка веток мультивселенной
        registrar.playToClient(
                SyncBranchesPayload.TYPE,
                SyncBranchesPayload.STREAM_CODEC,
                ClientPayloadHandler::handleSync);

        // Клиент → сервер: привязка Трекера из GUI проектора
        registrar.playToServer(
                ProjectorTrackPayload.TYPE,
                ProjectorTrackPayload.STREAM_CODEC,
                ServerPayloadHandler::handleTrack);

        // Следующие шаги: TemPadActionPayload (открытие двери), MonitorActionPayload
    }

    private ModNetworking() {
    }
}
