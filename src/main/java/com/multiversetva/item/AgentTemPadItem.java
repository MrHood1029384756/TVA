package com.multiversetva.item;

import net.minecraft.world.item.Item;

/**
 * Темпад агента УВИ.
 *
 * <p>Имеет шкалу заряда: каждая временная дверь стоит {@link TemPadItem#DOOR_COST}.
 * GUI (список активных веток, координаты Событий Нексуса, кнопка «Открыть
 * Временную Дверь») добавляется на шаге 2.</p>
 */
public class AgentTemPadItem extends TemPadItem {

    public AgentTemPadItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isInfiniteEnergy() {
        return false;
    }
}
