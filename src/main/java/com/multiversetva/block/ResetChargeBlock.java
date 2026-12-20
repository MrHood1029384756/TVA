package com.multiversetva.block;

import com.multiversetva.branch.BranchDimensionManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Заряд перезагрузки (Reset Charge).
 *
 * <p>Агент УВИ ставит блок на месте События Нексуса в ветвящемся мире.
 * При активации (ПКМ или редстоуном) запускается таймер на 10 секунд
 * (200 тиков) с визуальным эффектом расширяющейся фиолетово-оранжевой сферы,
 * после чего ветка зачищается, а агенты возвращаются в УВИ.</p>
 */
public class ResetChargeBlock extends Block {

    /** Таймер активации: 10 секунд = 200 тиков. */
    public static final int COUNTDOWN_TICKS = 200;

    public ResetChargeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            armCharge(serverLevel, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos,
                                   Block neighborBlock, BlockPos fromPos, boolean isMoving) {
        // Активация редстоуном
        if (!level.isClientSide && level.hasNeighborSignal(pos) && level instanceof ServerLevel serverLevel) {
            armCharge(serverLevel, pos);
        }
    }

    private void armCharge(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0F, 0.6F);
        level.scheduleTick(pos, this, COUNTDOWN_TICKS);
        level.players().forEach(p -> p.displayClientMessage(Component.translatable(
                "message.multiversetva.charge.armed", pos.getX(), pos.getY(), pos.getZ()), false));
    }

    /**
     * Срабатывание таймера: расширяющаяся фиолетово-оранжевая сфера,
     * затем зачистка ветки (BranchDimensionManager).
     */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // Визуальная волна: 10 расширяющихся колец сферы
        for (int radius = 1; radius <= 10; radius++) {
            int points = 30 + radius * 6;
            for (int i = 0; i < points; i++) {
                double theta = random.nextDouble() * Math.PI * 2.0D;
                double phi = Math.acos(2.0D * random.nextDouble() - 1.0D);
                double x = pos.getX() + 0.5D + radius * Math.sin(phi) * Math.cos(theta);
                double y = pos.getY() + 0.5D + radius * Math.cos(phi);
                double z = pos.getZ() + 0.5D + radius * Math.sin(phi) * Math.sin(theta);
                // фиолетовый (WITCH) и оранжевый (FLAME) цвета волны
                level.sendParticles(random.nextBoolean()
                                ? net.minecraft.core.particles.ParticleTypes.WITCH
                                : net.minecraft.core.particles.ParticleTypes.FLAME,
                        x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0F, 0.4F);

        // Зачистка ветки, в которой стоит заряд (шаг 4 — полная реализация)
        BranchDimensionManager.requestPrune(level);
    }
}
