package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.List;

public final class ModPayloads {

    private ModPayloads() {
    }

    public static final PayloadRegistrar REGISTRAR = new PayloadRegistrar(MultiverseTVA.MODID);

    /** Регистрация перенесена в ModNetworking (RegisterPayloadHandlersEvent). */
    public static void register() {
        // no-op
    }

    public static void sendTo(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToAll(CustomPacketPayload payload) {
        PacketDistributor.sendToAllPlayers(payload);
    }

    public static void sendOpenTemPad(Player player, boolean infinite) {
        if (player instanceof ServerPlayer serverPlayer) {
            sendTo(serverPlayer, new OpenTemPadScreenPayload(infinite));
        }
    }

    public static void sendOpenMonitor(ServerPlayer player, List<String> branches) {
        sendTo(player, new OpenMonitorPayload(String.join(";", branches)));
    }

    public static void sendOpenProjector(ServerPlayer player, int branchCount) {
        sendTo(player, new OpenProjectorPayload(branchCount));
    }
}
