package com.multiversetva.nexus;

import net.minecraft.network.chat.Component;

/** Типы Событий Нексуса (причины ветвления Священной линии времени). */
public enum NexusEventType {

    /** Игрок расставил 4 кристалла Края для возрождения Дракона. */
    DRAGON_REVIVAL("event.multiversetva.dragon_revival"),

    /** Игрок убил 5000 враждебных мобов. */
    KILL_LIMIT("event.multiversetva.kill_limit");

    public static final NexusEventType[] VALUES = values();

    private final String translationKey;

    NexusEventType(String translationKey) {
        this.translationKey = translationKey;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    /** Человекочитаемая причина разветвления: «Возрождение Дракона» и т.п. */
    public Component getReason() {
        return Component.translatable(translationKey);
    }
}
