package com.tva.multiverse.blockentity;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.data.MultiverseSavedData;
import com.tva.multiverse.data.TimelineBranch;
import com.tva.multiverse.dimensions.DimensionManager;
import com.tva.multiverse.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/** Консоль УВИ: состояние подавителя и тестовые События Нексуса. */
public final class TvaAdminConsoleBlockEntity extends BlockEntity {

    public static final int DAMPENER_RADIUS = 64;

    private boolean dampenerEnabled;
    private int simulatedEvents;

    public TvaAdminConsoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TVA_ADMIN_CONSOLE.get(), pos, state);
    }

    public boolean isDampenerEnabled() {
        return dampenerEnabled;
    }

    public void setDampenerEnabled(boolean value) {
        dampenerEnabled = value;
        setChanged();
    }

    public int getSimulatedEvents() {
        return simulatedEvents;
    }

    /** Создать тестовую ветвь для отладки проектора. */
    public void simulateNexusEvent(ServerPlayer player) {
        if (level == null || level.isClientSide) {
            return;
        }
        String dimensionName = DimensionManager.createBranch(level.dimension().location(),
                getBlockPos(), player.getUUID());
        simulatedEvents++;
        MultiverseSavedData data = MultiverseSavedData.getOrCreate(player.server.overworld());
        data.addBranch(new TimelineBranch(
                UUID.randomUUID(), dimensionName, player.getUUID(), player.getGameProfile().getName(),
                "Тестовое Событие Нексуса (админ-консоль)", getBlockPos().immutable(),
                0.0F, System.currentTimeMillis(),
                com.tva.multiverse.data.VariantStage.WOOD_AGE, false
        ));
        setChanged();
        MultiverseTVA.LOGGER.info("Симулировано Событие Нексуса: {}", dimensionName);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("dampener", dampenerEnabled);
        tag.putInt("simulated", simulatedEvents);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        dampenerEnabled = tag.getBoolean("dampener");
        simulatedEvents = tag.getInt("simulated");
    }
}
