package com.multiversetva.item;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.registry.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Базовый Темпад.
 *
 * <p>Хранит шкалу заряда (Data Component {@code TEMPAD_ENERGY}), умеет тратить
 * энергию на открытие временной двери. На шаге 2 метод {@link #use} будет
 * открывать {@code TemPadScreen} (список веток, координаты Нексуса, кнопка
 * «Открыть Временную Дверь»); сейчас — заготовка с проверкой энергии.</p>
 */
public abstract class TemPadItem extends Item {

    /** Максимальный заряд Темпада агента. */
    public static final int MAX_ENERGY = 1000;
    /** Стоимость открытия одной временной двери. */
    public static final int DOOR_COST = 100;

    public TemPadItem(Properties properties) {
        super(properties);
    }

    /** Темпад Того, Кто Остаётся возвращает true: энергия не тратится. */
    public abstract boolean isInfiniteEnergy();

    /** Является ли Темпад агентским (ограниченные функции). */
    public boolean isAgentTemPad() {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide) {
            if (!isInfiniteEnergy() && getEnergy(stack) < DOOR_COST) {
                player.displayClientMessage(Component.translatable(
                        "message.multiversetva.tempad.no_energy"), true);
                return InteractionResultHolder.fail(stack);
            }

            // ШАГ 2: здесь откроется TemPadScreen (список веток, Нексусы, «Открыть Дверь»).
            // Урезанный агентский Темпад не имеет доступа к Цитадели / закрытым зонам УВИ.
            player.displayClientMessage(Component.translatable(
                    "message.multiversetva.tempad.gui_todo", getEnergy(stack)), false);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    // ------------------------------------------------------------------
    // Работа с зарядом (Data Component)
    // ------------------------------------------------------------------

    /** Текущий заряд; отсутствие компонента означает полный заряд нового предмета. */
    public static int getEnergy(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.TEMPAD_ENERGY.get(), MAX_ENERGY);
    }

    public static void setEnergy(ItemStack stack, int energy) {
        stack.set(ModDataComponents.TEMPAD_ENERGY.get(),
                Math.max(0, Math.min(MAX_ENERGY, energy)));
    }

    /** Списывает стоимость двери. Возвращает false, если энергии не хватает. */
    public static boolean tryConsumeEnergy(ItemStack stack, int amount, boolean infinite) {
        if (infinite) {
            return true;
        }
        int energy = getEnergy(stack);
        if (energy < amount) {
            return false;
        }
        setEnergy(stack, energy - amount);
        return true;
    }

    /** Шкала заряда для тултипа (furnace fuel-стиль). */
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !isInfiniteEnergy();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getEnergy(stack) / MAX_ENERGY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFF8C00; // оранжевый цвет временной двери
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MultiverseTvaMod.MODID, path);
    }
}
