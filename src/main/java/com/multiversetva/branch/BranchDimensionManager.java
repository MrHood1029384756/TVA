package com.multiversetva.branch;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.nexus.NexusEventType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Менеджер ветвящихся временных линий.
 *
 * <p>Ведёт реестр активных веток {@code multiversetva:branch_<id>}. Полная
 * реализация (создание/удаление ServerLevel с модифицированным сидом на основе
 * Overworld) выполняется на шаге 4 — здесь каркас: генерация id, реестр,
 * зачистка ветки с возвратом игроков.</p>
 */
public final class BranchDimensionManager {

    /** Активные ветки: id → причина создания. Порядок сохраняется для GUI монитора. */
    private static final Map<String, BranchInfo> ACTIVE_BRANCHES = new LinkedHashMap<>();

    /** Информация о ветке для GUI монитора УВИ (шаг 3). */
    public record BranchInfo(String id, String culpritName, NexusEventType reason, long createdAt) {
    }

    // ==================================================================
    // Создание ветки
    // ==================================================================

    /**
     * Создаёт новую ветку {@code multiversetva:branch_<id>} при Событии Нексуса.
     *
     * @return id ветки (например, {@code branch_3f9a12c1})
     */
    public static String createBranch(MinecraftServer server, ServerPlayer culprit, NexusEventType reason) {
        String suffix = Long.toString(java.util.UUID.randomUUID().getMostSignificantBits() & 0xFFFFFFFFL, 36);
        String branchId = "branch_" + suffix;

        // ШАГ 4: динамическая регистрация ServerLevel (копия Overworld с изменённым сидом)
        // через модификацию реестров измерений сервера; сейчас ветка только регистрируется
        // в реестре менеджера — игроки продолжают играть в Overworld.
        ACTIVE_BRANCHES.put(branchId, new BranchInfo(branchId, culprit.getGameProfile().getName(), reason, server.overworld().getGameTime()));
        MultiverseTvaMod.LOGGER.info("Branch {} registered (culprit: {}, reason: {})",
                branchId, culprit.getGameProfile().getName(), reason);

        return branchId;
    }

    // ==================================================================
    // Реестр (для GUI Темпада и монитора УВИ)
    // ==================================================================

    /** Неизменяемый список активных веток. */
    public static Map<String, BranchInfo> getActiveBranches() {
        return Collections.unmodifiableMap(ACTIVE_BRANCHES);
    }

    // ==================================================================
    // Зачистка ветки (prune)
    // ==================================================================

    /**
     * Запрос зачистки ветки (из ResetChargeBlock): все игроки измерения
     * возвращаются в УВИ, ветка подлежит удалению.
     */
    public static void requestPrune(ServerLevel branchLevel) {
        Level level = branchLevel;

        // Все игроки ветки → в измерение УВИ (или Священную линию, если TVA недоступен)
        for (ServerPlayer player : branchLevel.players()) {
            ServerLevel destination = branchLevel.getServer().getLevel(com.multiversetva.dimension.TvaDimensions.TVA);
            if (destination == null) {
                destination = branchLevel.getServer().overworld();
            }
            BlockPos spawn = destination.getSharedSpawnPos();
            player.teleportTo(destination, spawn.getX() + 0.5D, spawn.getY(), spawn.getZ() + 0.5D,
                    player.getYRot(), player.getXRot());
            player.displayClientMessage(Component.translatable("message.multiversetva.branch.pruned"), false);
        }

        level.playSound(null, branchLevel.getSharedSpawnPos(),
                SoundEvents.PORTAL_TRIGGER, SoundSource.BLOCKS, 1.0F, 0.3F);

        pruneBranch(branchLevel.dimension());
    }

    /** Удаляет ветку из реестра (сам ServerLevel выгружается на шаге 4). */
    public static void pruneBranch(Level dimension) {
        String path = dimension.dimension().location().getPath();
        ACTIVE_BRANCHES.remove(path);
        MultiverseTvaMod.LOGGER.info("Branch {} pruned", path);
        // ШАГ 4: выгрузка ServerLevel и удаление чанков измерения
    }

    private BranchDimensionManager() {
    }
}
