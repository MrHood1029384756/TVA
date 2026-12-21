package com.tva.multiverse.blockentity;

import com.tva.multiverse.Constants;
import com.tva.multiverse.config.TvaConfig;
import com.tva.multiverse.data.MultiverseSavedData;
import com.tva.multiverse.data.TimelineBranch;
import com.tva.multiverse.dimensions.DimensionManager;
import com.tva.multiverse.registry.ModAttachments;
import com.tva.multiverse.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Заряд перезагрузки: 15-секундный отсчёт и стирание ветки. */
public final class ResetChargeBlockEntity extends BlockEntity {

    private static final int COUNTDOWN_SECONDS = 15;

    private String branchId = "";
    private int countdown = 0;

    public ResetChargeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RESET_CHARGE.get(), pos, state);
    }

    public void start(String branchId) {
        this.branchId = branchId == null ? "" : branchId;
        this.countdown = COUNTDOWN_SECONDS;
        setChanged();
    }

    /** @return true, пока идёт отсчёт. */
    public boolean step() {
        if (countdown <= 0) {
            return false;
        }
        countdown--;
        setChanged();
        return true;
    }

    public void detonate() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        MinecraftServer server = serverLevel.getServer();
        String dimensionName = serverLevel.dimension().location().toString();
        MultiverseSavedData data = MultiverseSavedData.getOrCreate(server.overworld());
        TimelineBranch branch = data.getBranchByDimension(dimensionName);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.level() != serverLevel || ModAttachments.get(player).isTvaAgent()) {
                continue; // Агенты УВИ и владельцы активной Временной Двери имеют иммунитет
            }
            teleportOut(player, server);
        }

        if (branch != null) {
            data.removeBranch(branch.branchId());
        }
        DimensionManager.prune(dimensionName);
    }

    private void teleportOut(ServerPlayer player, MinecraftServer server) {
        ServerLevel destination = server.overworld();
        if (TvaConfig.resetDestination == TvaConfig.ResetDestination.VOID) {
            ServerLevel voidLevel = server.getLevel(
                    ResourceKey.create(Registries.DIMENSION, Constants.VOID_DIMENSION));
            if (voidLevel != null) {
                destination = voidLevel;
            }
        }
        BlockPos spawn = destination.getSharedSpawnPos();
        player.teleportTo(destination, spawn.getX() + 0.5, spawn.getY() + 1.0, spawn.getZ() + 0.5,
                player.getYRot(), player.getXRot());
    }

    public void clear() {
        branchId = "";
        countdown = 0;
        setChanged();
    }

    public String getBranchId() {
        return branchId;
    }

    public int getCountdown() {
        return countdown;
    }

    public int getTotalSeconds() {
        return COUNTDOWN_SECONDS;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("branch_id", branchId);
        tag.putInt("countdown", countdown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        branchId = tag.getString("branch_id");
        countdown = tag.getInt("countdown");
    }
}
