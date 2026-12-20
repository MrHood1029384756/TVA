package com.multiversetva.event;

import com.multiversetva.event.NexusEventHandler;
import com.multiversetva.nexus.MultiverseManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Серверные события модуля мультивселенной: тик менеджера
 * (нестабильность, синхронизация, следы Трекера), синхронизация при входе
 * игрока и очистка счётчиков при выходе.
 */
public final class MultiverseTickHandler {

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MultiverseManager.tick(event.getServer());
    }

    /** При входе игрок сразу получает актуальный список веток. */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            MultiverseManager.syncAll(player.server);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        // Очистка счётчика кристаллов Энда
        NexusEventHandler.clearCrystalTracker(event.getEntity().getUUID());
    }

    private MultiverseTickHandler() {
    }
}
