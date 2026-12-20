package com.multiversetva.client;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.block.entity.TimelineProjectorBlockEntity;
import com.multiversetva.client.render.TimelineProjectorRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/**
 * Клиентская регистрация (модовая шина): BlockEntityRenderer'ы и HUD-слои.
 */
@EventBusSubscriber(modid = MultiverseTvaMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {

    /** Регистрация BER голограммы проектора. */
    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                com.multiversetva.registry.ModBlockEntities.TIMELINE_PROJECTOR.get(),
                TimelineProjectorRenderer::new);
    }

    /** HUD Трекера Варианта. */
    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(TrackerHudLayer.id(), new TrackerHudLayer());
    }

    private ClientModEvents() {
    }
}
