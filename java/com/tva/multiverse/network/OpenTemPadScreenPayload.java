package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Открыть GUI Темпада (в 0.0.1 — сообщение-заглушка). */
public record OpenTemPadScreenPayload(boolean infinite) implements CustomPacketPayload {

    public static final Type<OpenTemPadScreenPayload> TYPE = new Type<>(MultiverseTVA.id("open_tempad"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenTemPadScreenPayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeBoolean(payload.infinite()),
            buf -> new OpenTemPadScreenPayload(buf.readBoolean())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenTemPadScreenPayload payload, IPayloadContext context) {
        net.minecraft.client.Minecraft.getInstance().setScreen(
                payload.infinite()
                        ? new com.tva.multiverse.client.gui.HeWhoRemainsTemPadScreen()
                        : new com.tva.multiverse.client.gui.AgentTemPadScreen());
    }
}
