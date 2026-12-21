package com.tva.multiverse.events;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.entities.VariantEntity;
import com.tva.multiverse.registry.ModEntityTypes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@EventBusSubscriber(modid = MultiverseTVA.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class VariantAttributes {

    private VariantAttributes() {
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntityTypes.VARIANT.get(), VariantEntity.createAttributes().build());
    }
}
