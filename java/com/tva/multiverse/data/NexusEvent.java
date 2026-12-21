package com.tva.multiverse.data;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/** Описание События Нексуса — передаётся в GUI монитора/темпада и в пакеты. */
public record NexusEvent(
        UUID variantUuid,
        String variantName,
        String reason,
        BlockPos pos,
        ResourceLocation dimension,
        String branchId,
        long timestamp
) {
}
