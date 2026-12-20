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

        // Шаг 2: клиент → сервер TemPadActionPayload (открытие двери, телепортация)
        // Шаг 3: клиент → сервер MonitorActionPayload (копирование координат, прун)
    }

    private ModNetworking() {
    }
}
