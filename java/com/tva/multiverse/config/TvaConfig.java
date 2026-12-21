package com.tva.multiverse.config;

/** Простой конфиг 0.1.0 (в 0.2.0 планируется файл конфигурации). */
public final class TvaConfig {

    private TvaConfig() {
    }

    /** Куда телепортировать игроков при срабатывании Заряда Перезагрузки. */
    public enum ResetDestination {
        OVERWORLD_SPAWN,
        VOID
    }

    public static ResetDestination resetDestination = ResetDestination.OVERWORLD_SPAWN;

    /** undocumented: координаты зала суда УВИ для телепортации Варианта дубинкой. */
    public static int courtX = 0;
    public static int courtY = 100;
    public static int courtZ = 0;
}
