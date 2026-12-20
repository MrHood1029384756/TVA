package com.multiversetva.branch;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.nexus.MultiverseManager;
import com.multiversetva.nexus.NexusEventType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/**
 * Менеджер ветвящихся временных линий (фасад над {@link MultiverseManager}).
 *
 * <p>Реестр активных веток теперь хранится в {@code MultiverseSavedData}
 * (Overworld) и синхронизируется клиентам. Полная реализация динамической
 * регистрации ServerLevel {@code multiversetva:branch_<id>} с модифицированным
 * сидом — шаг 4.</p>
 */
public final class BranchDimensionManager {

    /**
     * Создаёт новую ветку {@code multiversetva:branch_<id>} при Событии Нексуса.
     *
     * @return id ветки (например, {@code branch_3f9a12c1})
     */
    public static String createBranch(MinecraftServer server, ServerPlayer culprit, NexusEventType reason) {
        String suffix = Long.toString(java.util.UUID.randomUUID().getMostSignificantBits() & 0xFFFFFFFFL, 36);
        String branchId = "branch_" + suffix;

        // ШАГ 4: динамическая регистрация ServerLevel (копия Overworld с изменённым сидом).
        // Реестр веток ведёт MultiverseSavedData, клиенты получают список через SyncBranchesPayload.
        MultiverseManager.addBranch(server, branchId, culprit, reason.getReason().getString());
        MultiverseTvaMod.LOGGER.info("Branch {} registered (culprit: {}, reason: {})",
                branchId, culprit.getGameProfile().getName(), reason);

        return branchId;
    }

    /**
     * Зачистка ветки (старый путь) — теперь детонация Заряда перезагрузки
     * обрабатывается в {@link MultiverseManager#onChargeDetonate}.
     */
    public static void pruneBranch(Level dimension) {
        MultiverseTvaMod.LOGGER.info("Branch {} pruned", dimension.dimension().location().getPath());
    }

    private BranchDimensionManager() {
    }
}
