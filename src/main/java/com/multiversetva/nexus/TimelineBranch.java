package com.multiversetva.nexus;

import net.minecraft.core.BlockPos;

import java.util.UUID;

/**
 * Временная ветка (Timeline Branch) — запись о разветвлении Священной линии времени.
 *
 * @param branchId          UUID ветки
 * @param dimension         имя измерения (например, {@code multiversetva:branch_1})
 * @param variantPlayerId   UUID игрока, вызвавшего разветвление (Варианта)
 * @param variantName       никнейм Варианта
 * @param nexusReason       причина разветвления («Возрождение Дракона», «Массовое убийство: 5000 мобов»)
 * @param nexusOrigin       координаты точки События Нексуса
 * @param instabilityLevel  уровень нестабильности 0.0–100.0 (100 = «Красная черта»)
 * @param creationTimestamp время создания (game time сервера)
 * @param lastSeenPos       последняя известная позиция Варианта (для трекера)
 * @param lastSeenDimension измерение последней известной позиции Варианта
 */
public record TimelineBranch(
        UUID branchId,
        String dimension,
        UUID variantPlayerId,
        String variantName,
        String nexusReason,
        BlockPos nexusOrigin,
        float instabilityLevel,
        long creationTimestamp,
        BlockPos lastSeenPos,
        String lastSeenDimension) {

    /** Порог «Красной черты» нестабильности. */
    public static final float RED_LINE = 100.0F;
    /** Порог, с которого линия на голограмме начинает мигать красным. */
    public static final float DANGER_THRESHOLD = 80.0F;

    public boolean isDangerous() {
        return instabilityLevel >= DANGER_THRESHOLD;
    }

    public boolean reachedRedLine() {
        return instabilityLevel >= RED_LINE;
    }

    public TimelineBranch withInstability(float newLevel) {
        return new TimelineBranch(branchId, dimension, variantPlayerId, variantName, nexusReason,
                nexusOrigin, Math.min(newLevel, RED_LINE), creationTimestamp, lastSeenPos, lastSeenDimension);
    }

    public TimelineBranch withLastSeen(BlockPos pos, String dimension) {
        return new TimelineBranch(branchId, dimension, variantPlayerId, variantName, nexusReason,
                nexusOrigin, instabilityLevel, creationTimestamp, pos, dimension);
    }
}
