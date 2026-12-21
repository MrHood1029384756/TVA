package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * ПКМ по проектору: открыть карту мультивселенной.
 * В 0.1.0 данные приходят через SyncBranchesPayload; здесь выводится сводка в чат,
 * полноценный Screen-интерфейс появляется в 0.2.0.
 */
public record OpenProjectorPayload(int branchCount) implements CustomPacketPayload {

    public static final Type<OpenProjectorPayload> TYPE = new Type<>(MultiverseTVA.id("open_projector"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenProjectorPayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeVarInt(payload.branchCount()),
            buf -> new OpenProjectorPayload(buf.readVarInt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenProjectorPayload payload, IPayloadContext context) {
        net.minecraft.client.Minecraft.getInstance().setScreen(
                new com.tva.multiverse.client.gui.TimelineProjectorScreen());
    }
}
