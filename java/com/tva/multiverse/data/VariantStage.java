package com.tva.multiverse.data;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Стадия виртуального прохождения игры Вариантом. */
public enum VariantStage {
    WOOD_AGE(0.05F, "Добыл дерево и скрафтил верстак",
            Items.WOODEN_SWORD, Items.LEATHER_CHESTPLATE, false, false),
    STONE_AGE(0.10F, "Спустился в шахту за камнем и железом",
            Items.STONE_SWORD, Items.IRON_CHESTPLATE, false, false),
    DIAMOND_AGE(0.20F, "Нашёл алмазы и собрал алмазную броню",
            Items.DIAMOND_SWORD, Items.DIAMOND_CHESTPLATE, false, false),
    NETHER_EXPEDITION(0.35F, "Построил портал и вошёл в Незер",
            Items.DIAMOND_SWORD, Items.DIAMOND_CHESTPLATE, true, false),
    STRONGHOLD_SEARCH(0.60F, "Скрафтил Очи Края и нашёл Крепость",
            Items.NETHERITE_SWORD, Items.NETHERITE_CHESTPLATE, true, false),
    END_CONQUEROR(1.50F, "Убил Дракона Края (КРИТИЧЕСКАЯ АНОМАЛИЯ)",
            Items.NETHERITE_SWORD, Items.NETHERITE_CHESTPLATE, false, true);

    private final float instabilityRate;
    private final String log;
    private final Item sword;
    private final Item chestplate;
    private final boolean enderPearls;
    private final boolean goldenApples;

    VariantStage(float instabilityRate, String log, Item sword, Item chestplate,
                 boolean enderPearls, boolean goldenApples) {
        this.instabilityRate = instabilityRate;
        this.log = log;
        this.sword = sword;
        this.chestplate = chestplate;
        this.enderPearls = enderPearls;
        this.goldenApples = goldenApples;
    }

    public static VariantStage fromName(String name) {
        try {
            return valueOf(name);
        } catch (IllegalArgumentException | NullPointerException e) {
            return WOOD_AGE;
        }
    }

    public VariantStage next() {
        VariantStage[] values = values();
        return ordinal() + 1 < values.length ? values[ordinal() + 1] : this;
    }

    public float getInstabilityRate() {
        return instabilityRate;
    }

    public String getLog() {
        return log;
    }

    public boolean isEarly() {
        return this == WOOD_AGE || this == STONE_AGE;
    }

    public ItemStack mainHandStack() {
        return new ItemStack(sword);
    }

    public ItemStack chestStack() {
        return new ItemStack(chestplate);
    }

    public ItemStack offHandStack() {
        if (enderPearls) {
            return new ItemStack(Items.ENDER_PEARL, 4);
        }
        if (goldenApples) {
            return new ItemStack(Items.GOLDEN_APPLE, 2);
        }
        return ItemStack.EMPTY;
    }
}
