package com.multiversetva.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Конфиг мода (COMMON). Пока: куда возвращать игроков при зачистке ветки
 * Зарядом перезагрузки — на спавн Священной линии или в измерение Пустоты.
 */
public final class TVAConfig {

    public enum ResetDestination {
        /** Спавн Священной линии времени (Overworld). */
        SACRED_SPAWN,
        /** Измерение Пустоты modid:void (если создано на шаге 4). */
        TVA_VOID
    }

    public static final ModConfigSpec SPEC;

    /** Куда телепортируются игроки без иммунитета при детонации Заряда перезагрузки. */
    public static final ModConfigSpec.EnumValue<ResetDestination> RESET_DESTINATION;

    /** Прирост нестабильности ветки в секунду (0.0–100.0 шкала). */
    public static final ModConfigSpec.DoubleValue INSTABILITY_PER_SECOND;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Multiverse & TVA settings").push("multiverse");
        RESET_DESTINATION = builder
                .comment("Where players without immunity are sent when a branch is pruned by a Reset Charge.")
                .defineEnum("resetDestination", ResetDestination.SACRED_SPAWN);
        INSTABILITY_PER_SECOND = builder
                .comment("Instability growth per second per branch (0.0 = frozen, 100.0 = Red Line).")
                .defineInRange("instabilityPerSecond", 0.1D, 0.0D, 10.0D);
        builder.pop();

        SPEC = builder.build();
    }

    private TVAConfig() {
    }
}
