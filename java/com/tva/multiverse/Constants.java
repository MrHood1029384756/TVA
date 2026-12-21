package com.tva.multiverse;

import net.minecraft.resources.ResourceLocation;

public final class Constants {

    private Constants() {
    }

    /** Измерение УВИ (датапак: data/multiverse_tva/dimension/tva.json). */
    public static final ResourceLocation TVA_DIMENSION = MultiverseTVA.id("tva");

    /** Пустота — альтернативная точка выброса при зачистке ветки. */
    public static final ResourceLocation VOID_DIMENSION = MultiverseTVA.id("void");

    /** Священная линия времени. */
    public static final ResourceLocation SACRED_TIMELINE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "overworld");

    /** Префикс id динамических ветвей: multiverse_tva:branch_<id>. */
    public static final String BRANCH_PREFIX = "branch_";

    /** Порог убийств для События Нексуса. */
    public static final int KILL_THRESHOLD = 5000;

    /** Время жизни Временной Двери — 15 секунд. */
    public static final int TIME_DOOR_LIFETIME_TICKS = 15 * 20;

    /** Задержка Заряда Сброса — 10 секунд. */
    public static final int RESET_CHARGE_DELAY_TICKS = 10 * 20;

    /** Максимальный заряд Темпада Агента. */
    public static final int AGENT_TEMPAD_MAX_ENERGY = 100;

    /** Стоимость открытия одного портала. */
    public static final int PORTAL_ENERGY_COST = 25;
}
