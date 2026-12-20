package com.multiversetva.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

/**
 * Цель Трекера Варианта: привязанный игрок и его последняя известная позиция.
 * Хранится в ItemStack как Data Component.
 *
 * @param variantPlayerId UUID Варианта (строкой для Codec/NBT)
 * @param variantName     никнейм Варианта
 * @param dimension       измерение последней известной позиции
 * @param packedPos       последняя известная позиция (BlockPos.asLong())
 */
public record TrackedVariant(String variantPlayerId, String variantName, String dimension, long packedPos) {

    public static final Codec<TrackedVariant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("variant_player_id").forGetter(TrackedVariant::variantPlayerId),
            Codec.STRING.fieldOf("variant_name").forGetter(TrackedVariant::variantName),
            Codec.STRING.fieldOf("dimension").forGetter(TrackedVariant::dimension),
            Codec.LONG.fieldOf("packed_pos").forGetter(TrackedVariant::packedPos)
    ).apply(instance, TrackedVariant::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TrackedVariant> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, 0, TrackedVariant::variantPlayerId,
            ByteBufCodecs.STRING_UTF8, 1, TrackedVariant::variantName,
            ByteBufCodecs.STRING_UTF8, 2, TrackedVariant::dimension,
            ByteBufCodecs.VAR_LONG, 3, TrackedVariant::packedPos,
            TrackedVariant::new);

    public UUID uuid() {
        try {
            return UUID.fromString(variantPlayerId);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
