package com.tva.multiverse.events;

import com.tva.multiverse.Constants;
import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.data.MultiverseSavedData;
import com.tva.multiverse.data.TimelineBranch;
import com.tva.multiverse.data.VariantStage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Map;
import java.util.UUID;

/** Фоновый симулятор: рост нестабильности и progression Вариантов в пустых ветках. */
@EventBusSubscriber(modid = MultiverseTVA.MODID)
public final class VariantSimulationTicker {

    private static final int INSTABILITY_INTERVAL = 200;   // 10 секунд
    private static final int STAGE_INTERVAL = 2400;        // 2 минуты

    private static int tickCounter;

    private VariantSimulationTicker() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (!event.hasTime()) {
            return;
        }
        MinecraftServer server = event.getServer();
        MultiverseSavedData data = MultiverseSavedData.getOrCreate(server.overworld());
        if (data.count() == 0) {
            return;
        }

        tickCounter++;
        boolean changed = false;

        if (tickCounter % INSTABILITY_INTERVAL == 0) {
            for (Map.Entry<UUID, TimelineBranch> entry : data.getBranchEntries()) {
                TimelineBranch branch = entry.getValue();
                float rate = branch.variantStage().getInstabilityRate();
                if (branch.instabilityLevel() < 100.0F) {
                    entry.setValue(branch.withInstability(branch.instabilityLevel() + rate));
                    changed = true;
                }
            }
        }

        if (tickCounter % STAGE_INTERVAL == 0) {
            for (Map.Entry<UUID, TimelineBranch> entry : data.getBranchEntries()) {
                TimelineBranch branch = entry.getValue();
                ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION,
                        ResourceLocation.parse(branch.dimensionName()));
                ServerLevel level = server.getLevel(key);
                if (level != null && !level.players().isEmpty()) {
                    continue; // в ветке есть игроки — стадия не двигается
                }
                VariantStage next = branch.variantStage().next();
                if (next == branch.variantStage()) {
                    continue;
                }
                entry.setValue(branch.withStage(next));
                changed = true;
                notifyTvaStaff(server, branch.variantName(), next);
                MultiverseTVA.LOGGER.info("Вариант {} перешёл на стадию {}", branch.variantName(), next);
            }
        }

        if (changed) {
            data.setDirty(); // override рассылает SyncBranchesPayload
        }
    }

    private static void notifyTvaStaff(MinecraftServer server, String variantName, VariantStage stage) {
        for (var player : server.getPlayerList().getPlayers()) {
            if (player.level().dimension().location().equals(Constants.TVA_DIMENSION)) {
                player.sendSystemMessage(Component.literal("[УВИ] Отчёт Варианта " + variantName + ": "
                        + stage.getLog()).withStyle(ChatFormatting.GOLD));
            }
        }
    }
}
