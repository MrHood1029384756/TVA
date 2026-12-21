package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.items.VariantTrackerItem;
import com.tva.multiverse.registry.ModDataComponents;
import com.tva.multiverse.roles.TvaRoleSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

/** Клиент -> сервер: записать цель и координаты в Трекер/Темпад в руке. */
public record BindTrackerPayload(UUID targetPlayerId, ResourceLocation targetDimension, BlockPos targetPos)
        implements CustomPacketPayload {

    public static final Type<BindTrackerPayload> TYPE = new Type<>(MultiverseTVA.id("bind_tracker"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BindTrackerPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeUUID(p.targetPlayerId);
                buf.writeResourceLocation(p.targetDimension);
                buf.writeBlockPos(p.targetPos);
            },
            buf -> new BindTrackerPayload(buf.readUUID(), buf.readResourceLocation(), buf.readBlockPos())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(BindTrackerPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!TvaRoleSystem.require(player, TvaRoleSystem.TvaRole.ANALYST)) {
                return;
            }
            ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
            boolean isTracker = stack.getItem() instanceof VariantTrackerItem;
            boolean isTemPad = stack.getItem() instanceof com.tva.multiverse.items.TemPadBaseItem;
            if (!isTracker && !isTemPad) {
                player.sendSystemMessage(Component.literal("[УВИ] Трекер должен быть в основной руке")
                        .withStyle(ChatFormatting.RED));
                return;
            }
            var targetPlayer = player.server.getPlayerList().getPlayer(payload.targetPlayerId());
            String targetName = targetPlayer == null ? "НЕИЗВЕСТНО"
                    : targetPlayer.getGameProfile().getName();
            stack.set(ModDataComponents.TRACKER_TARGET.get(), new ModDataComponents.TrackerTarget(
                    payload.targetPlayerId(), targetName, payload.targetDimension()));
            if (isTemPad) {
                stack.set(ModDataComponents.TEMPAD_TARGET.get(), new ModDataComponents.TemPadTarget(
                        payload.targetDimension(), payload.targetPos()));
            }
            player.sendSystemMessage(Component.literal("[УВИ] Цель записана на Трекер")
                    .withStyle(ChatFormatting.GOLD));
        });
    }
}
