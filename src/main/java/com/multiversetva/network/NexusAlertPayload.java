package com.multiversetva.network;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.nexus.NexusEventType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Сервер → клиент: тревога УВИ о Событии Нексуса.
 *
 * <p>Отправляется всем игрокам в измерении {@code multiversetva:tva} и всем
 * агентам УВИ. Клиент ({@link ClientPayloadHandler}) играет звуковой сигнал
 * и выводит сообщение с ником Варианта, причиной и координатами.</p>
 */
public record NexusAlertPayload(NexusEventType type, String culpritName, String branchId, long packedPos)
        implements CustomPacketPayload {

    public static final Type<NexusAlertPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(MultiverseTvaMod.MODID, "nexus_alert"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NexusAlertPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.idMapper(i -> NexusEventType.VALUES[i], NexusEventType::ordinal), 0,
                    ByteBufCodecs.STRING_UTF8, 1,
                    ByteBufCodecs.STRING_UTF8, 2,
                    ByteBufCodecs.VAR_LONG, 3,
                    NexusAlertPayload::type, NexusAlertPayload::culpritName,
                    NexusAlertPayload::branchId, NexusAlertPayload::packedPos);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
