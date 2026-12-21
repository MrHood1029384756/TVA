package com.tva.multiverse.blockentity;

import com.tva.multiverse.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** BlockEntity монитора УВИ — источник данных для TvaMonitorRenderer. */
public final class TvaMonitorBlockEntity extends BlockEntity {

    public TvaMonitorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TVA_MONITOR.get(), pos, state);
    }
}
