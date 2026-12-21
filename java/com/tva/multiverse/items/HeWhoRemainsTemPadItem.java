package com.tva.multiverse.items;

import net.minecraft.world.item.Item;

/**
 * Темпад Того, Кто Остаётся.
 * Нет рецепта: только креативный вкладка и /give.
 * Бесконечный заряд; в 0.0.2 — мгновенная телепортация, Prune и управление временем.
 */
public final class HeWhoRemainsTemPadItem extends TemPadBaseItem {

    public HeWhoRemainsTemPadItem() {
        super(new Item.Properties().stacksTo(1).fireResistant());
    }

    @Override
    public boolean isInfinite() {
        return true;
    }
}
