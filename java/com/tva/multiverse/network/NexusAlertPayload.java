package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.tva.multiverse.registry.ModSoundEvents;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Уведомление УВИ: звук + сообщение с ником Варианта, причиной и координатами. */
public record NexusAlertPayload(
        String variantName,
        String reason,
        String branchId,
        int x,
        int y,
        int z
) implements CustomPacketPayload {

    public static final Type<NexusAlertPayload> TYPE = new Type<>(MultiverseTVA.id("nexus_alert"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NexusAlertPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, NexusAlertPayload::variantName,
            ByteBufCodecs.STRING_UTF8, NexusAlertPayload::reason,
            ByteBufCodecs.STRING_UTF8, NexusAlertPayload::branchId,
            ByteBufCodecs.VAR_INT, NexusAlertPayload::x,
            ByteBufCodecs.VAR_INT, NexusAlertPayload::y,
            ByteBufCodecs.VAR_INT, NexusAlertPayload::z,
            NexusAlertPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(NexusAlertPayload payload, IPayloadContext context) {
        Player player = context.player();
        player.playSound(ModSoundEvents.NEXUS_ALARM.get(), 0.7F, 1.0F);
        player.sendSystemMessage(Component.literal("[УВИ] Вариант: " + payload.variantName
                        + " | Причина: " + payload.reason
                        + " | Ветка: " + payload.branchId
                        + " | @" + payload.x + ", " + payload.y + ", " + payload.z)
                .withStyle(ChatFormatting.GOLD));
        // 0.0.2: вывести в HUD через OverlayMessage в client-пакете.
    }
}
