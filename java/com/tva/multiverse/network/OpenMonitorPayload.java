package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Список активных ветвей для монитора УВИ (0.0.1 — вывод в чат). */
public record OpenMonitorPayload(String branches) implements CustomPacketPayload {

    public static final Type<OpenMonitorPayload> TYPE = new Type<>(MultiverseTVA.id("open_monitor"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenMonitorPayload> CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeUtf(payload.branches()),
            buf -> new OpenMonitorPayload(buf.readUtf())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenMonitorPayload payload, IPayloadContext context) {
        String list = payload.branches().isEmpty() ? "нет активных ветвей" : payload.branches().replace(';', '\n');
        context.player().sendSystemMessage(Component.literal("[Монитор УВИ] Активные ветви:\n" + list)
                .withStyle(ChatFormatting.AQUA));
    }
}
