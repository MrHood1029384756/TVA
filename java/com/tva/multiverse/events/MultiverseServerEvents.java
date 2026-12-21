package com.tva.multiverse.events;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.data.MultiverseSavedData;
import com.tva.multiverse.items.VariantTrackerItem;
import com.tva.multiverse.registry.ModDataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;

import java.util.UUID;

/** Тики сервера: рост нестабильности и временные следы для владельцев трекера. */
@EventBusSubscriber(modid = MultiverseTVA.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class MultiverseServerEvents {

    private static final double TRACE_RADIUS = 50.0;
    /** Сканируем владельцев трекеров раз в 10 тиков, а не каждый тик. */
    private static final int TRACE_INTERVAL = 10;
    private static int tickCounter;

    private MultiverseServerEvents() {
    }

    @SubscribeEvent
    public static void onServerTick(Post event) {
        if (!event.hasTime()) {
            return;
        }
        MinecraftServer server = event.getServer();
        MultiverseSavedData.getOrCreate(server.overworld()).tick();

        if (++tickCounter % TRACE_INTERVAL != 0) {
            return;
        }
        for (ServerPlayer owner : server.getPlayerList().getPlayers()) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = owner.getItemInHand(hand);
                if (stack.getItem() instanceof VariantTrackerItem) {
                    ModDataComponents.TrackerTarget target = stack.get(ModDataComponents.TRACKER_TARGET.get());
                    if (target != null) {
                        spawnTraces(owner, target.playerUuid());
                    }
                }
            }
        }
    }

    private static void spawnTraces(ServerPlayer owner, UUID uuid) {
        ServerPlayer target = owner.getServer().getPlayerList().getPlayer(uuid);
        if (target == null || target.level() != owner.level() || !(target.level() instanceof ServerLevel level)) {
            return;
        }
        if (target.distanceToSqr(owner) > TRACE_RADIUS * TRACE_RADIUS) {
            return;
        }
        level.sendParticles(ParticleTypes.FLAME,
                target.getX(), target.getY() + 0.6, target.getZ(),
                6, 0.3, 0.5, 0.3, 0.02);
    }
}
