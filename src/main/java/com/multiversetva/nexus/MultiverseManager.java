package com.multiversetva.nexus;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.config.TVAConfig;
import com.multiversetva.network.SyncBranchesPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.UUID;

/**
 * Серверный фасад над {@link MultiverseSavedData}: создание/удаление веток,
 * рост нестабильности («Красная черта»), синхронизация с клиентами,
 * детонация Заряда перезагрузки.
 */
public final class MultiverseManager {

    private static final String DATA_NAME = "multiverse_data";

    /** Каждые N тиков растёт нестабильность (1 секунда). */
    private static final int INSTABILITY_PERIOD = 20;
    /** Каждые N тиков рассылается синхронизация (5 секунд). */
    private static final int SYNC_PERIOD = 100;
    /** Каждые N тиков — частицы «следов Варианта» у держателя Трекера (0.5 с). */
    private static final int TRACKER_PARTICLE_PERIOD = 10;

    private static int tickCounter = 0;

    // ==================================================================
    // Доступ к SavedData
    // ==================================================================

    public static MultiverseSavedData getData(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(MultiverseSavedData::new, MultiverseSavedData::load), DATA_NAME);
    }

    // ==================================================================
    // Создание / удаление веток
    // ==================================================================

    /**
     * Регистрирует новую ветку в SavedData и синхронизирует клиентам.
     *
     * @return созданная ветка
     */
    public static TimelineBranch addBranch(MinecraftServer server, String branchId, ServerPlayer culprit,
                                           String reason) {
        UUID uuid = UUID.nameUUIDFromBytes(branchId.getBytes());
        TimelineBranch branch = new TimelineBranch(
                uuid,
                MultiverseTvaMod.MODID + ":" + branchId,
                culprit.getUUID(),
                culprit.getGameProfile().getName(),
                reason,
                culprit.blockPosition(),
                0.0F,
                server.overworld().getGameTime(),
                culprit.blockPosition(),
                culprit.level().dimension().location().toString());
        getData(server).addBranch(branch);
        syncAll(server);
        return branch;
    }

    /** Удаляет ветку из мультивселенной (исчезает с голограммы в УВИ). */
    public static boolean removeBranch(MinecraftServer server, UUID branchId) {
        boolean removed = getData(server).removeBranch(branchId);
        if (removed) {
            syncAll(server);
        }
        return removed;
    }

    // ==================================================================
    // Тик сервера: нестабильность, последние позиции, трекер, синхронизация
    // ==================================================================

    public static void tick(MinecraftServer server) {
        tickCounter++;

        // Рост нестабильности и обновление позиций Вариантов — раз в секунду
        if (tickCounter % INSTABILITY_PERIOD == 0) {
            updateBranches(server);
        }
        // Синхронизация с клиентами — раз в 5 секунд
        if (tickCounter % SYNC_PERIOD == 0) {
            syncAll(server);
        }
        // Временные следы Варианта для держателей Трекера — раз в 0.5 секунды
        if (tickCounter % TRACKER_PARTICLE_PERIOD == 0) {
            trackerParticles(server);
        }
    }

    private static void updateBranches(MinecraftServer server) {
        MultiverseSavedData data = getData(server);
        float growth = TVAConfig.INSTABILITY_PER_SECOND.get().floatValue();
        boolean changed = false;
        List<TimelineBranch> snapshot = data.getBranches();
        for (TimelineBranch branch : snapshot) {
            TimelineBranch updated = branch.withInstability(branch.instabilityLevel() + growth);

            // Обновляем последнюю известную позицию Варианта (для Трекера)
            ServerPlayer variant = server.getPlayerList().getPlayer(branch.variantPlayerId());
            if (variant != null) {
                updated = updated.withLastSeen(variant.blockPosition(),
                        variant.level().dimension().location().toString());
            }

            if (updated.reachedRedLine() && !branch.reachedRedLine()) {
                MultiverseTvaMod.LOGGER.warn("Branch {} reached the RED LINE (instability 100)!", branch.dimension());
                notifyTvaAgents(server, variant, branch);
            }

            if (updated != branch) {
                data.addBranch(updated);
                changed = true;
            }
        }
        if (changed) {
            data.setDirty();
        }
    }

    private static void notifyTvaAgents(MinecraftServer server, ServerPlayer variant, TimelineBranch branch) {
        Component message = Component.translatable("message.multiversetva.branch.red_line",
                branch.variantName(), branch.dimension());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean inTva = player.level().dimension().location().getPath().equals("tva");
            if (inTva || player.getData(com.multiversetva.registry.ModAttachments.TIMELINE_DATA.get()).isTvaAgent()) {
                player.displayClientMessage(message, false);
                player.level().playSound(null, player.blockPosition(),
                        SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.0F, 0.4F);
            }
        }
    }

    // ==================================================================
    // Синхронизация с клиентами
    // ==================================================================

    /** Рассылает актуальный список веток всем игрокам (для голограмм, GUI и HUD). */
    public static void syncAll(MinecraftServer server) {
        PacketDistributor.sendToAllPlayers(new SyncBranchesPayload(getData(server).getBranches()));
    }

    // ==================================================================
    // Следы Варианта для Трекера
    // ==================================================================

    private static void trackerParticles(MinecraftServer server) {
        for (ServerPlayer holder : server.getPlayerList().getPlayers()) {
            com.multiversetva.item.TrackedVariant tracked =
                    com.multiversetva.item.VariantTrackerItem.getTracked(holder);
            if (tracked == null) {
                continue;
            }
            ServerPlayer target = server.getPlayerList().getPlayer(tracked.variantPlayerId());
            if (target == null || target.level() != holder.level()) {
                continue;
            }
            if (holder.position().distanceToSqr(target.position()) > 50.0D * 50.0D) {
                continue; // подсветка только в пределах 50 блоков
            }
            // Оранжевые «временные следы» вокруг Варианта, видит только держатель Трекера
            ((ServerLevel) holder.level()).sendParticles(java.util.List.of(holder),
                    net.minecraft.core.particles.ParticleTypes.FLAME,
                    false, target.getX(), target.getY() + 0.2D, target.getZ(),
                    8, 0.4D, 0.8D, 0.4D, 0.01D);
        }
    }

    // ==================================================================
    // Детонация Заряда перезагрузки (ResetChargeBlockEntity)
    // ==================================================================

    /**
     * Полная зачистка ветки: игроки без иммунитета уходят по конфигу,
     * ветка удаляется из SavedData, блок уничтожается, измерение помечается
     * на выгрузку (шаг 4).
     */
    public static void onChargeDetonate(ServerLevel branchLevel, BlockPos pos) {
        MinecraftServer server = branchLevel.getServer();
        String dimension = branchLevel.dimension().location().toString();
        TimelineBranch branch = getData(server).findByDimension(dimension);

        // 1. Телепортация игроков без иммунитета
        Level destinationLevel = resolveDestination(server);
        BlockPos destinationPos = destinationLevel.getSharedSpawnPos();
        for (ServerPlayer player : branchLevel.players()) {
            boolean immune = player.isCreative()
                    || player.getData(com.multiversetva.registry.ModAttachments.TIMELINE_DATA.get()).isTvaAgent();
            if (immune) {
                player.displayClientMessage(Component.translatable(
                        "message.multiversetva.charge.immune"), false);
                continue;
            }
            player.teleportTo((ServerLevel) destinationLevel,
                    destinationPos.getX() + 0.5D, destinationPos.getY(), destinationPos.getZ() + 0.5D,
                    player.getYRot(), player.getXRot());
            player.displayClientMessage(Component.translatable(
                    "message.multiversetva.charge.detonated"), false);
        }

        // 2. Звук и частицы взрыва
        branchLevel.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 2.0F, 0.4F);
        branchLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER,
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 2, 1.0D, 1.0D, 1.0D, 0.0D);

        // 3. Ветка удаляется из мультивселенной (исчезает с голограммы в УВИ)
        if (branch != null) {
            removeBranch(server, branch.branchId());
            MultiverseTvaMod.LOGGER.info("Branch {} pruned by Reset Charge at {}", dimension, pos);
        }

        // 4. Измерение помечается на выгрузку и очистку данных региона (шаг 4),
        //    пока — блок исчезает
        branchLevel.removeBlock(pos, false);
    }

    private static Level resolveDestination(MinecraftServer server) {
        TVAConfig.ResetDestination destination = TVAConfig.RESET_DESTINATION.get();
        if (destination == TVAConfig.ResetDestination.TVA_VOID) {
            ServerLevel voidLevel = server.getLevel(
                    net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MultiverseTvaMod.MODID, "void")));
            if (voidLevel != null) {
                return voidLevel;
            }
            // Пустота ещё не создана — откатываемся на Священную линию
        }
        return server.overworld();
    }

    private MultiverseManager() {
    }
}
