package com.multiversetva.network;

import com.multiversetva.MultiverseTvaMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/**
 * Клиент → сервер: «Передать данные на Темпад/Трекер» из GUI проектора
 * линий времени. Сервер привязывает Трекер Варианта игрока к выбранной ветке.
 */
public record ProjectorTrackPayload(String branchId) implements CustomPacketPayload {

    public static final Type<ProjectorTrackPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(MultiverseTvaMod.MODID, "projector_track"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ProjectorTrackPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8, 0, ProjectorTrackPayload::branchId);

    public UUID branchUuid() {
        return UUID.fromString(branchId);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
