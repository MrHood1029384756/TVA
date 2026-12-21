package com.tva.multiverse.events;

import com.tva.multiverse.Constants;
import com.tva.multiverse.data.MultiverseSavedData;
import com.tva.multiverse.data.TimelineBranch;
import com.tva.multiverse.data.VariantStage;
import com.tva.multiverse.data.VariantData;
import com.tva.multiverse.dimensions.DimensionManager;
import com.tva.multiverse.network.ModPayloads;
import com.tva.multiverse.network.NexusAlertPayload;
import com.tva.multiverse.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** События Нексуса: 5000 убийств и возрождение Дракона Края. */
public final class NexusEventHandler {

    private static final String REASON_KILLS = "Превышен лимит убийств: 5000";
    private static final String REASON_DRAGON = "Возрождение Дракона Края";

    private static final double CRYSTAL_ATTRIBUTION_RADIUS = 8.0;
    private static final double DRAGON_ATTRIBUTION_RADIUS = 64.0;

    /** Кристалл -> игрок, который, вероятнее всего, его установил. */
    private static final Map<BlockPos, UUID> CRYSTAL_PLACERS = new HashMap<>();

    /** Массовое уничтожение: 5000 убийств одним игроком. */
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        Level level = victim.level();
        if (level.isClientSide || victim instanceof Player) {
            return;
        }

        DamageSource source = event.getSource();
        Entity attacker = source.getEntity();
        if (!(attacker instanceof ServerPlayer player)) {
            return;
        }

        VariantData data = ModAttachments.get(player);
        if (data.isVariant()) {
            return; // Вариант уже помечен — повторных ветвей не создаём
        }

        int kills = data.addKill();
        if (kills >= Constants.KILL_THRESHOLD && data.markVariant(REASON_KILLS)) {
            triggerNexusEvent(player, REASON_KILLS, player.blockPosition(), level);
        }
    }

    /** Возрождение дракона: отслеживаем установку кристаллов и появление EnderDragon. */
    @SubscribeEvent
    public void onEntityJoin(EntityJoinLevelEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide) {
            return;
        }

        Entity entity = event.getEntity();
        if (entity instanceof EndCrystal crystal) {
            BlockPos pos = crystal.blockPosition().immutable();
            Player nearest = level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(),
                    CRYSTAL_ATTRIBUTION_RADIUS, null);
            if (nearest != null) {
                // Защита от неограниченного роста карты на долгоживущем сервере.
                if (CRYSTAL_PLACERS.size() > 128) {
                    CRYSTAL_PLACERS.clear();
                }
                CRYSTAL_PLACERS.put(pos, nearest.getUUID());
            }
            return;
        }

        if (entity instanceof EnderDragon dragon) {
            // Первый природный дракон не считается нарушением — только возрождённый.
            if (level instanceof ServerLevel serverLevel
                    && (serverLevel.getDragonFight() == null
                    || !serverLevel.getDragonFight().hasPreviouslyKilledDragon())) {
                return;
            }
            BlockPos pos = dragon.blockPosition();
            UUID suspect = mostFrequentPlacer();
            ServerPlayer culprit = resolveCulprit(level, suspect, pos);

            if (culprit != null) {
                VariantData data = ModAttachments.get(culprit);
                if (data.markVariant(REASON_DRAGON)) {
                    triggerNexusEvent(culprit, REASON_DRAGON, pos, level);
                }
            }
            CRYSTAL_PLACERS.clear();
        }
    }

    /** Темпоральный парадокс: крафт Маяка в Священной линии. */
    @SubscribeEvent
    public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        if (player.level().dimension().location().equals(Constants.SACRED_TIMELINE)
                && event.getCrafting().is(Items.BEACON)) {
            triggerOnce(player, "Темпоральный парадокс: Создание Маяка");
        }
    }

    /** Аномалия: разрушение спавнера с 10% шансом. */
    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        if (player.level().dimension().location().equals(Constants.SACRED_TIMELINE)
                && event.getState().is(Blocks.SPAWNER)
                && player.getRandom().nextFloat() < 0.10F) {
            triggerOnce(player, "Аномалия: Уничтожение спавнера");
        }
    }

    private void triggerOnce(ServerPlayer player, String reason) {
        VariantData data = ModAttachments.get(player);
        if (!data.isVariant() && data.markVariant(reason)) {
            triggerNexusEvent(player, reason, player.blockPosition(), player.level());
        }
    }

    /** Создать ветку, пометить Варианта и уведомить агентов УВИ. */
    private void triggerNexusEvent(ServerPlayer variant, String reason, BlockPos pos, Level level) {
        String branchId = DimensionManager.createBranch(level.dimension().location(), pos, variant.getUUID());
        ModAttachments.get(variant).setBranchId(branchId);

        if (level.getServer() != null) {
            MultiverseSavedData saved = MultiverseSavedData.getOrCreate(level.getServer().overworld());
            saved.addBranch(new TimelineBranch(
                    UUID.randomUUID(),
                    branchId,
                    variant.getUUID(),
                    variant.getGameProfile().getName(),
                    reason,
                    pos.immutable(),
                    0.0F,
                    System.currentTimeMillis(),
                    VariantStage.WOOD_AGE,
                    false
            ));
        }

        NexusAlertPayload payload = new NexusAlertPayload(
                variant.getGameProfile().getName(),
                reason,
                branchId,
                pos.getX(), pos.getY(), pos.getZ()
        );

        if (level.getServer() != null) {
            for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
                if (isTvaAgent(player)) {
                    ModPayloads.sendTo(player, payload);
                }
            }
        }
    }

    /** Агент УВИ — в измерении TVA или с выставленной ролью в аттачменте. */
    private boolean isTvaAgent(ServerPlayer player) {
        return player.level().dimension().location().equals(Constants.TVA_DIMENSION)
                || ModAttachments.get(player).isTvaAgent();
    }

    private UUID mostFrequentPlacer() {
        Map<UUID, Integer> counts = new HashMap<>();
        for (UUID uuid : CRYSTAL_PLACERS.values()) {
            counts.merge(uuid, 1, Integer::sum);
        }
        UUID best = null;
        int bestCount = 0;
        for (Map.Entry<UUID, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > bestCount) {
                best = entry.getKey();
                bestCount = entry.getValue();
            }
        }
        return best;
    }

    private ServerPlayer resolveCulprit(Level level, UUID suspect, BlockPos pos) {
        if (level.getServer() == null) {
            return null;
        }
        if (suspect != null) {
            ServerPlayer byUuid = level.getServer().getPlayerList().getPlayer(suspect);
            if (byUuid != null) {
                return byUuid;
            }
        }
        Player nearest = level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(),
                DRAGON_ATTRIBUTION_RADIUS, null);
        return nearest instanceof ServerPlayer serverPlayer ? serverPlayer : null;
    }
}
