package com.multiversetva.item;

import net.minecraft.world.item.Item;

/**
 * Темпад Того, Кто Остаётся (He Who Remains).
 *
 * <p>Уникальный предмет без рецепта крафта (только креатив или {@code /give}):
 * <ul>
 *   <li>бесконечный заряд — энергия никогда не тратится;</li>
 *   <li>телепортация куда угодно, включая закрытые зоны УВИ и Цитадель (шаг 2+);</li>
 *   <li>кнопка «Стереть ветку» (Prune Timeline) прямо из GUI (шаг 5);</li>
 *   <li>управление временем ветки: заморозка/перемотка тиков (шаг 5).</li>
 * </ul>
 */
public class HeWhoRemainsTemPadItem extends TemPadItem {

    public HeWhoRemainsTemPadItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isInfiniteEnergy() {
        return true;
    }

    @Override
    public boolean isAgentTemPad() {
        return false; // расширенные функции Того, Кто Остаётся
    }
}
