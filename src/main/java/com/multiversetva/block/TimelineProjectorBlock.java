package com.multiversetva.block;

import com.multiversetva.block.entity.TimelineProjectorBlockEntity;
import com.multiversetva.client.screen.TimelineProjectorScreen;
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
 * Голографический проектор линий времени (зал управления УВИ).
 *
 * <p>Над блоком (высота 1.5–2.5) BlockEntityRenderer рисует 3D-голограмму:
 * оранжево-белая Священная линия времени и изогнутые линии ветвлений,
 * краснеющие и мигающие при нестабильности выше 80%. ПКМ открывает
 * GUI-карту мультивселенной.</p>
 */
public class TimelineProjectorBlock extends Block implements EntityBlock {

    public TimelineProjectorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            // Класс загружается только на клиенте (ленивая загрузка)
            TimelineProjectorScreen.open();
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TimelineProjectorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(BlockState state, Level level,
                                                                  BlockEntityType<T> type) {
        // Тикер не нужен: анимация делается в BER через partialTick
        return null;
    }
}
