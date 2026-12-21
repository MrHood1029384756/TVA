package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Единая регистрация всех пакетов мода. */
@EventBusSubscriber(modid = MultiverseTVA.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class ModNetworking {

    private ModNetworking() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(MultiverseTVA.MODID);

        registrar.playToClient(NexusAlertPayload.TYPE, NexusAlertPayload.CODEC, NexusAlertPayload::handle);
        registrar.playToClient(OpenTemPadScreenPayload.TYPE, OpenTemPadScreenPayload.CODEC,
                OpenTemPadScreenPayload::handle);
        registrar.playToClient(OpenMonitorPayload.TYPE, OpenMonitorPayload.CODEC, OpenMonitorPayload::handle);
        registrar.playToClient(SyncBranchesPayload.TYPE, SyncBranchesPayload.CODEC, SyncBranchesPayload::handle);
        registrar.playToClient(OpenProjectorPayload.TYPE, OpenProjectorPayload.CODEC, OpenProjectorPayload::handle);
        registrar.playToClient(OpenAdminConsolePayload.TYPE, OpenAdminConsolePayload.CODEC,
                OpenAdminConsolePayload::handle);

        registrar.playToServer(OpenTimeDoorPayload.TYPE, OpenTimeDoorPayload.CODEC, OpenTimeDoorPayload::handle);
        registrar.playToServer(PruneBranchPayload.TYPE, PruneBranchPayload.CODEC, PruneBranchPayload::handle);
        registrar.playToServer(BindTrackerPayload.TYPE, BindTrackerPayload.CODEC, BindTrackerPayload::handle);
        registrar.playToServer(TvaAdminActionPayload.TYPE, TvaAdminActionPayload.CODEC, TvaAdminActionPayload::handle);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    public static void sendTo(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToAll(CustomPacketPayload payload) {
        PacketDistributor.sendToAllPlayers(payload);
    }
}
