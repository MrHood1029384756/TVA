package com.multiversetva.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Трекер Варианта — ручной прибор агента УВИ (радар/компас).
 *
 * <p>Привязывается к Варианту: из GUI проектора линий времени («Передать
 * данные на Темпад/Трекер») или командой {@code /tva track <player>}.
 * Пока Трекер в руке (или в слоте левой руки), на HUD отображаются целевое
 * измерение, дистанция и стрелка направления; в пределах 50 блоков сервер
 * подсвечивает Варианта оранжевыми временными следами (только держателю).</p>
 *
 * <p>ПКМ — статус цели; Shift+ПКМ — отвязать.</p>
 */
public class VariantTrackerItem extends Item {

    public VariantTrackerItem(Properties properties) {
        super(properties);
    }

    // ------------------------------------------------------------------
    // Работа с целью (Data Component)
    // ------------------------------------------------------------------

    public static TrackedVariant getTracked(ItemStack stack) {
        return stack.get(com.multiversetva.registry.ModDataComponents.TRACKED_VARIANT.get());
    }

    /** Цель Трекера в руках игрока (основная/левая рука), либо null. */
    public static TrackedVariant getTracked(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            TrackedVariant tracked = getTracked(player.getItemInHand(hand));
            if (tracked != null) {
                return tracked;
            }
        }
        return null;
    }

    public static void setTracked(ItemStack stack, TrackedVariant tracked) {
        stack.set(com.multiversetva.registry.ModDataComponents.TRACKED_VARIANT.get(), tracked);
    }

    public static void clearTracked(ItemStack stack) {
        stack.remove(com.multiversetva.registry.ModDataComponents.TRACKED_VARIANT.get());
    }

    /** Первый Трекер в инвентаре игрока (основная рука → левая → инвентарь). */
    public static ItemStack findTracker(Player player) {
        if (player.getMainHandItem().getItem() instanceof VariantTrackerItem) {
            return player.getMainHandItem();
        }
        if (player.getOffhandItem().getItem() instanceof VariantTrackerItem) {
            return player.getOffhandItem();
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof VariantTrackerItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /** Обновляет последнюю известную позицию цели (используется командой /tva track). */
    public static ItemStack bindToPlayer(Player agent, ServerPlayer variant) {
        ItemStack tracker = findTracker(agent);
        if (tracker.isEmpty()) {
            return ItemStack.EMPTY;
        }
        setTracked(tracker, new TrackedVariant(
                variant.getStringUUID(),
                variant.getGameProfile().getName(),
                variant.level().dimension().location().toString(),
                variant.blockPosition().asLong()));
        return tracker;
    }

    // ------------------------------------------------------------------
    // Взаимодействие
    // ------------------------------------------------------------------

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            if (player.isShiftKeyDown()) {
                // Shift + ПКМ — отвязать цель
                clearTracked(stack);
                player.displayClientMessage(Component.translatable(
                        "message.multiversetva.tracker.cleared"), true);
            } else {
                TrackedVariant tracked = getTracked(stack);
                if (tracked == null) {
                    player.displayClientMessage(Component.translatable(
                            "message.multiversetva.tracker.no_target"), true);
                } else {
                    // Свежие данные берём из клиентского кэша на HUD; здесь — последняя привязка
                    BlockPos pos = BlockPos.of(tracked.packedPos());
                    player.displayClientMessage(Component.translatable(
                            "message.multiversetva.tracker.status",
                            tracked.variantName(), tracked.dimension(),
                            pos.getX(), pos.getY(), pos.getZ()), false);
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return getTracked(stack) != null;
    }
}
