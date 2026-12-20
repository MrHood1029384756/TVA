package com.multiversetva.block;

import com.multiversetva.block.entity.ResetChargeBlockEntity;
import com.multiversetva.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Улучшенный заряд перезагрузки (блок-бомба для удаления ветки).
 *
 * <p>Агент ставит его в измерении-ветвлении рядом с точкой Нексуса и
 * активирует ПКМ (или редстоуном). Запускается 15-секундный отсчёт
 * ({@link ResetChargeBlockEntity}): тикающий звук + расширяющаяся
 * фиолетовая полупрозрачная сфера. По истечении — игроки без иммунитета
 * уходят по конфигу, ветка удаляется из {@code MultiverseSavedData}
 * (исчезает с голограммы), измерение помечается на выгрузку.</p>
 */
public class ResetChargeBlock extends Block implements EntityBlock {

    public ResetChargeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ResetChargeBlockEntity charge) {
            charge.arm();
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos,
                                   Block neighborBlock, BlockPos fromPos, boolean isMoving) {
        // Активация редстоуном
        if (!level.isClientSide && level.hasNeighborSignal(pos)
                && level.getBlockEntity(pos) instanceof ResetChargeBlockEntity charge) {
            charge.arm();
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ResetChargeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(BlockState state, Level level,
                                                                  BlockEntityType<T> type) {
        if (type != ModBlockEntities.RESET_CHARGE.get()) {
            return null;
        }
        BlockEntityTicker<ResetChargeBlockEntity> ticker = level.isClientSide
                ? ResetChargeBlockEntity::clientTick
                : ResetChargeBlockEntity::serverTick;
        return (BlockEntityTicker<T>) ticker;
    }
}
