package com.multiversetva.block;

import com.multiversetva.MultiverseTvaMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Терминал/монитор УВИ. При ПКМ открывает карту/список всех текущих
 * разветвлений: ник игрока-нарушителя (Варианта), причина разветвления
 * («Возрождение Дракона», «Превышен лимит убийств: 5000») и кнопка
 * копирования координат в Темпад (шаг 3).
 */
public class TvaMonitorBlock extends Block {

    public TvaMonitorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            // ШАГ 3: здесь откроется BranchListScreen из данных BranchDimensionManager.
            serverPlayer.displayClientMessage(Component.translatable(
                    "message.multiversetva.monitor.gui_todo"), false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
