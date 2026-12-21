package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenAdminConsolePayload(BlockPos consolePos) implements CustomPacketPayload {

    public static final Type<OpenAdminConsolePayload> TYPE = new Type<>(MultiverseTVA.id("open_admin_console"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenAdminConsolePayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeBlockPos(p.consolePos()),
            buf -> new OpenAdminConsolePayload(buf.readBlockPos())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenAdminConsolePayload payload, IPayloadContext context) {
        net.minecraft.client.Minecraft.getInstance().setScreen(
                new com.tva.multiverse.client.gui.TvaAdminConsoleScreen(payload.consolePos()));
    }
}
