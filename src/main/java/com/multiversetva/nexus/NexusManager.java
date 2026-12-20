package com.multiversetva.nexus;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.attachment.PlayerTimelineData;
import com.multiversetva.branch.BranchDimensionManager;
import com.multiversetva.dimension.TvaDimensions;
import com.multiversetva.network.NexusAlertPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Ядро механики Событий Нексуса.
 *
 * <p>При событии: игрок помечается как Вариант, создаётся ветка
 * {@code modid:branch_<id>}, счётчик убийств сбрасывается, а всем игрокам в
 * измерении УВИ (и всем агентам УВИ) отправляется {@link NexusAlertPayload}
 * с ником Варианта, причиной и координатами.</p>
 */
public final class NexusManager {

    private NexusManager() {
    }

    /**
     * Регистрирует Событие Нексуса, созданное игроком.
     *
     * @param type    тип события (причина ветвления)
     * @param culprit игрок-нарушитель (Вариант)
     */
    public static void onNexusEvent(NexusEventType type, ServerPlayer culprit) {
        PlayerTimelineData data = culprit.getData(com.multiversetva.registry.ModAttachments.TIMELINE_DATA.get());

        // Уже создал ветку — повторно не триггерим
        if (data.isVariant()) {
            return;
        }

        // 1. Игрок становится Вариантом
        data.setVariant(true);
        data.setVariantReason(type);
        data.resetKillCount();

        // 2. Создаётся новая временная ветка (шаг 4 — полная реализация измерения)
        String branchId = BranchDimensionManager.createBranch(culprit.server, culprit, type);
        data.setVariantBranchId(branchId);

        // 3. Сообщение и звук Варианту
        culprit.displayClientMessage(Component.translatable(
                "message.multiversetva.variant_became", type.getReason(), branchId), false);
        culprit.level().playSound(null, culprit.blockPosition(),
                SoundEvents.PORTAL_TRIGGER, SoundSource.PLAYERS, 1.0F, 0.5F);

        // 4. Уведомление УВИ: всем в измерении tva и всем агентам УВИ
        NexusAlertPayload payload = new NexusAlertPayload(
                type,
                culprit.getGameProfile().getName(),
                branchId,
                culprit.blockPosition().asLong());

        culprit.server.getPlayerList().getPlayers().forEach(online -> {
            PlayerTimelineData onlineData = online.getData(com.multiversetva.registry.ModAttachments.TIMELINE_DATA.get());
            boolean inTvaDimension = online.level().dimension().equals(TvaDimensions.TVA);
            if (inTvaDimension || onlineData.isTvaAgent()) {
                PacketDistributor.sendToPlayer(online, payload);
            }
        });

        MultiverseTvaMod.LOGGER.info("Nexus event [{}] by {} — branch {} created",
                type, culprit.getGameProfile().getName(), branchId);
    }
}
