package com.tva.multiverse.blockentity;

import com.tva.multiverse.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Хранилище состояния проектора. Сами линии берутся из клиентского кэша
 * (ClientTimelineData), поэтому BlockEntity минимален.
 */
public final class TimelineProjectorBlockEntity extends BlockEntity {

    public TimelineProjectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TIMELINE_PROJECTOR.get(), pos, state);
    }
}
