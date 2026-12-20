package com.multiversetva.event;

import com.multiversetva.attachment.PlayerTimelineData;
import com.multiversetva.nexus.NexusEventType;
import com.multiversetva.nexus.NexusManager;
import com.multiversetva.registry.ModAttachments;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Слушатели Событий Нексуса (NeoForge.EVENT_BUS):
 *
 * <ol>
 *   <li><b>Возрождение Дракона Края</b> — игрок ставит 4 кристалла Энда у портала
 *       (счётчик на игрока); резервный детектор: Дракон появился вне Края.</li>
 *   <li><b>Массовое уничтожение</b> — счётчик убийств враждебных мобов
 *       ({@link LivingDeathEvent}); при 5000 — Событие Нексуса.</li>
 * </ol>
 */
public final class NexusEventHandler {

    /** Счётчик установленных кристаллов Энда на игрока (для возрождения Дракона нужно 4). */
    private static final Map<UUID, Integer> END_CRYSTAL_PLACEMENTS = new HashMap<>();

    /** Радиус от центра Края, в котором учитываются кристаллы. */
    private static final double END_PORTAL_RADIUS = 100.0D;

    // ==================================================================
    // 1. Массовое уничтожение: 5000 убитых мобов
    // ==================================================================

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        // Учитываем только убийства враждебных мобов игроком
        if (!(event.getEntity() instanceof Monster)) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer)) {
            return;
        }

        PlayerTimelineData data = killer.getData(ModAttachments.TIMELINE_DATA.get());
        if (data.isVariant()) {
            return; // уже в розыске — счётчик не имеет значения
        }

        if (data.incrementKillCount()) {
            // Порог 5000 достигнут: ветвление + база розыска УВИ
            NexusManager.onNexusEvent(NexusEventType.KILL_LIMIT, killer);
        }
    }

    // ==================================================================
    // 2. Возрождение Дракона Края: установка 4 кристаллов Энда
    // ==================================================================

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (level.isClientSide() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        // Кристалл Энда ставится именно в Крае у выходного портала
        if (!event.getItemStack().is(Items.END_CRYSTAL) || level.dimension() != Level.END) {
            return;
        }
        if (event.getPos().distToCenterSqr(0.5D, level.getMinBuildHeight() + 65D, 0.5D) > END_PORTAL_RADIUS * END_PORTAL_RADIUS) {
            return; // слишком далеко от портала — не учитываем
        }

        int placed = END_CRYSTAL_PLACEMENTS.merge(player.getUUID(), 1, Integer::sum);
        if (placed >= 4) {
            END_CRYSTAL_PLACEMENTS.remove(player.getUUID());
            // 4 кристалла Края установлены — инициировано возрождение Дракона
            NexusManager.onNexusEvent(NexusEventType.DRAGON_REVIVAL, player);
        }
    }

    /**
     * Резервный детектор: Дракон появился в измерении, отличном от ванильного Края
     * (например, в ветке). Срабатывание только для «новых» драконов, не загруженных с диска.
     */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof EnderDragon) || !(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.dimension() == Level.END) {
            return; // ванильный Край — норма
        }

        // Виновник — ближайший игрок к дракону
        ServerPlayer culprit = serverLevel.getNearestPlayer(event.getEntity(), 128.0D);
        if (culprit != null) {
            NexusManager.onNexusEvent(NexusEventType.DRAGON_REVIVAL, culprit);
        }
    }

    /** Сброс счётчика кристаллов (например, при выходе игрока с сервера). */
    public static void clearCrystalTracker(UUID playerId) {
        END_CRYSTAL_PLACEMENTS.remove(playerId);
    }

    private NexusEventHandler() {
    }
}
