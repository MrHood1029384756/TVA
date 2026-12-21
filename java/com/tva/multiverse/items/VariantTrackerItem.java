package com.tva.multiverse.items;

import com.tva.multiverse.Constants;
import com.tva.multiverse.registry.ModAttachments;
import com.tva.multiverse.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Трекер Варианта: ПКМ привязывает к ближайшему Варианту в радиусе 64 блоков. */
public final class VariantTrackerItem extends Item {

    public static final double BIND_RADIUS = 64.0;

    public VariantTrackerItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && level.getServer() != null) {
            if (!com.tva.multiverse.roles.TvaRoleSystem.require(player,
                    com.tva.multiverse.roles.TvaRoleSystem.TvaRole.HUNTER)) {
                return InteractionResultHolder.fail(stack);
            }
            ServerPlayer target = null;
            double best = BIND_RADIUS * BIND_RADIUS;
            for (ServerPlayer candidate : level.getServer().getPlayerList().getPlayers()) {
                if (candidate.level() != level || !ModAttachments.get(candidate).isVariant()) {
                    continue;
                }
                double dist = candidate.distanceToSqr(player);
                if (dist < best) {
                    best = dist;
                    target = candidate;
                }
            }

            if (target != null) {
                stack.set(ModDataComponents.TRACKER_TARGET.get(), new ModDataComponents.TrackerTarget(
                        target.getUUID(), target.getGameProfile().getName(), level.dimension().location()));
                player.sendSystemMessage(Component.literal("Трекер настроен на Варианта: "
                        + target.getGameProfile().getName()).withStyle(ChatFormatting.GOLD));
            } else {
                stack.remove(ModDataComponents.TRACKER_TARGET.get());
                player.sendSystemMessage(Component.literal("Вариантов в радиусе "
                        + (int) BIND_RADIUS + " блоков нет — цель сброшена").withStyle(ChatFormatting.GRAY));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
