package com.tva.multiverse.items;

import com.tva.multiverse.Constants;
import com.tva.multiverse.network.ModPayloads;
import com.tva.multiverse.registry.ModDataComponents;
import com.tva.multiverse.roles.TvaRoleSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Общая логика обоих Темпадов: ПКМ открывает GUI (в 0.0.1 — заглушка-пакет). */
public abstract class TemPadBaseItem extends Item {

    protected TemPadBaseItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            TvaRoleSystem.TvaRole required = isInfinite()
                    ? TvaRoleSystem.TvaRole.HE_WHO_REMAINS
                    : TvaRoleSystem.TvaRole.HUNTER;
            if (!TvaRoleSystem.require(player, required)) {
                return InteractionResultHolder.fail(stack);
            }
            if (getEnergy(stack) <= 0) {
                player.sendSystemMessage(Component.literal("Темпад разряжен").withStyle(ChatFormatting.RED));
            } else {
                ModPayloads.sendOpenTemPad(player, isInfinite());
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String energy = isInfinite() ? "Бесконечный" : String.valueOf(getEnergy(stack));
        tooltip.add(Component.literal("Заряд: " + energy).withStyle(ChatFormatting.GRAY));
    }

    public abstract boolean isInfinite();

    public int getEnergy(ItemStack stack) {
        if (isInfinite()) {
            return Integer.MAX_VALUE;
        }
        return stack.getOrDefault(ModDataComponents.TEMPAD_ENERGY.get(), Constants.AGENT_TEMPAD_MAX_ENERGY);
    }

    /** @return false, если заряда недостаточно. */
    public boolean consumeEnergy(ItemStack stack, int amount) {
        if (isInfinite()) {
            return true;
        }
        int current = getEnergy(stack);
        if (current < amount) {
            return false;
        }
        stack.set(ModDataComponents.TEMPAD_ENERGY.get(), current - amount);
        return true;
    }

    public void recharge(ItemStack stack) {
        if (!isInfinite()) {
            stack.set(ModDataComponents.TEMPAD_ENERGY.get(), Constants.AGENT_TEMPAD_MAX_ENERGY);
        }
    }
}
