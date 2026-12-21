package com.tva.multiverse.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.tva.multiverse.MultiverseTVA;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.UUID;

public final class ModDataComponents {

    private ModDataComponents() {
    }

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MultiverseTVA.MODID);

    /** 1. Заряд Темпада (целое число). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TEMPAD_ENERGY =
            DATA_COMPONENTS.register("tempad_energy", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    /** 2. Сохранённая точка телепортации Темпада (измерение + координаты). */
    public record TemPadTarget(ResourceLocation dimension, BlockPos pos) {
        public static final Codec<TemPadTarget> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("dimension").forGetter(TemPadTarget::dimension),
                BlockPos.CODEC.fieldOf("pos").forGetter(TemPadTarget::pos)
        ).apply(instance, TemPadTarget::new));

        public static final StreamCodec<ByteBuf, TemPadTarget> STREAM_CODEC = StreamCodec.composite(
                ResourceLocation.STREAM_CODEC, TemPadTarget::dimension,
                BlockPos.STREAM_CODEC, TemPadTarget::pos,
                TemPadTarget::new
        );
    }

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TemPadTarget>> TEMPAD_TARGET =
            DATA_COMPONENTS.register("tempad_target", () -> DataComponentType.<TemPadTarget>builder()
                    .persistent(TemPadTarget.CODEC)
                    .networkSynchronized(TemPadTarget.STREAM_CODEC)
                    .build());

    /** 3. Цель Трекера Варианта: UUID, имя, последнее известное измерение. */
    public record TrackerTarget(UUID playerUuid, String playerName, ResourceLocation lastDimension) {
        public static final Codec<TrackerTarget> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                UUIDUtil.CODEC.fieldOf("player_uuid").forGetter(TrackerTarget::playerUuid),
                Codec.STRING.fieldOf("player_name").forGetter(TrackerTarget::playerName),
                ResourceLocation.CODEC.fieldOf("last_dimension").forGetter(TrackerTarget::lastDimension)
        ).apply(instance, TrackerTarget::new));

        public static final StreamCodec<ByteBuf, TrackerTarget> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, TrackerTarget::playerUuid,
                ByteBufCodecs.STRING_UTF8, TrackerTarget::playerName,
                ResourceLocation.STREAM_CODEC, TrackerTarget::lastDimension,
                TrackerTarget::new
        );
    }

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TrackerTarget>> TRACKER_TARGET =
            DATA_COMPONENTS.register("tracker_target", () -> DataComponentType.<TrackerTarget>builder()
                    .persistent(TrackerTarget.CODEC)
                    .networkSynchronized(TrackerTarget.STREAM_CODEC)
                    .build());

    public static void register(IEventBus bus) {
        DATA_COMPONENTS.register(bus);
    }
}
