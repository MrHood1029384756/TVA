package com.multiversetva.block.entity;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.nexus.MultiverseManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Логика Заряда перезагрузки.
 *
 * <p>Таймер 15 секунд (300 тиков): тикающий звук каждые 20 тиков,
 * расширяющаяся фиолетовая полупрозрачная сфера (клиент). По истечении —
 * {@link MultiverseManager#onChargeDetonate}: телепортация игроков без
 * иммунитета, удаление ветки из SavedData, выгрузка измерения (шаг 4).</p>
 */
public class ResetChargeBlockEntity extends BlockEntity {

    /** Обратный отсчёт: 15 секунд = 300 тиков. */
    public static final int FUSE_LENGTH = 300;

    /** -1 = не активирован, иначе остаток тиков до детонации. */
    private int fuse = -1;

    public ResetChargeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RESET_CHARGE.get(), pos, state);
    }

    /** Активирует заряд (повторное активирование не перезапускает). */
    public void arm() {
        if (fuse < 0) {
            fuse = FUSE_LENGTH;
            setChanged();
            MultiverseTvaMod.LOGGER.debug("Reset Charge armed at {}", worldPosition);
        }
    }

    public boolean isArmed() {
        return fuse >= 0;
    }

    /** Прогресс отсчёта 0.0–1.0 (для сферы и HUD). */
    public float getProgress() {
        return fuse < 0 ? 0.0F : (FUSE_LENGTH - fuse) / (float) FUSE_LENGTH;
    }

    // ------------------------------------------------------------------
    // Серверный тик: отсчёт + тикающий звук
    // ------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, ResetChargeBlockEntity be) {
        if (be.fuse < 0) {
            return;
        }
        be.fuse--;

        // Тикающий звук каждую секунду
        if (be.fuse % 20 == 0 && be.fuse > 0) {
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.BLOCKS, 1.0F, 0.7F);
        }

        if (be.fuse <= 0) {
            be.fuse = -1;
            be.setChanged();
            if (level instanceof ServerLevel serverLevel) {
                MultiverseManager.onChargeDetonate(serverLevel, pos);
            }
        } else {
            be.setChanged();
        }
    }

    // ------------------------------------------------------------------
    // Клиентский тик: расширяющаяся фиолетовая полупрозрачная сфера
    // ------------------------------------------------------------------

    public static void clientTick(Level level, BlockPos pos, BlockState state, ResetChargeBlockEntity be) {
        if (be.fuse < 0) {
            return;
        }
        float progress = be.getProgress();
        float radius = 1.0F + progress * 6.0F;

        RandomSource random = level.getRandom();
        int points = 24;
        for (int i = 0; i < points; i++) {
            double theta = random.nextDouble() * Math.PI * 2.0D;
            double phi = Math.acos(2.0D * random.nextDouble() - 1.0D);
            double x = pos.getX() + 0.5D + radius * Math.sin(phi) * Math.cos(theta);
            double y = pos.getY() + 0.5D + radius * Math.cos(phi);
            double z = pos.getZ() + 0.5D + radius * Math.sin(phi) * Math.sin(theta);
            // Фиолетовая полупрозрачная волна (WITCH) + редкие искры (WAX_OFF оранжевый)
            level.addParticle(random.nextInt(4) == 0 ? ParticleTypes.WAX_OFF : ParticleTypes.WITCH,
                    x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }

    // ------------------------------------------------------------------
    // NBT
    // ------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.saveAdditional(tag, provider);
        tag.putInt("Fuse", fuse);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider provider) {
        super.loadAdditional(tag, provider);
        this.fuse = tag.contains("Fuse") ? tag.getInt("Fuse") : -1;
    }
}
