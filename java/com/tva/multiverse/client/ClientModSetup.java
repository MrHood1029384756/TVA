package com.tva.multiverse.client;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.client.render.TimelineProjectorRenderer;
import com.tva.multiverse.client.render.TimeDoorRenderer;
import com.tva.multiverse.client.render.TvaMonitorRenderer;
import com.tva.multiverse.client.render.VariantEntityRenderer;
import com.tva.multiverse.registry.ModEntityTypes;
import com.tva.multiverse.registry.ModBlockEntities;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MultiverseTVA.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientModSetup {

    private ClientModSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            BlockEntityRenderers.register(ModBlockEntities.TIMELINE_PROJECTOR.get(), TimelineProjectorRenderer::new);
            BlockEntityRenderers.register(ModBlockEntities.TVA_MONITOR.get(), TvaMonitorRenderer::new);
        });
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.TIME_DOOR.get(), TimeDoorRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.VARIANT.get(), VariantEntityRenderer::new);
    }
}
