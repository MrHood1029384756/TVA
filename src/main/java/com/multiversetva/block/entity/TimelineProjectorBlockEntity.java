package com.multiversetva.block.entity;

import com.multiversetva.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * BlockEntity голографического проектора линий времени.
 *
 * <p>Данные веток приходят из {@code ClientMultiverseCache} (сетевая
 * синхронизация мультивселенной), поэтому BE не требует собственных
 * синхронизируемых полей; оставлен для будущего состояния проектора
 * (выделенные ветки, фильтры, режимы).</p>
 */
public class TimelineProjectorBlockEntity extends BlockEntity {

    public TimelineProjectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TIMELINE_PROJECTOR.get(), pos, state);
    }
}
