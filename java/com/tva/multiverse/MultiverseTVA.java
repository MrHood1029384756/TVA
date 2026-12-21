package com.tva.multiverse;

import com.mojang.logging.LogUtils;
import com.tva.multiverse.events.NexusEventHandler;
import com.tva.multiverse.network.ModPayloads;
import com.tva.multiverse.registry.ModAttachments;
import com.tva.multiverse.registry.ModBlockEntities;
import com.tva.multiverse.registry.ModBlocks;
import com.tva.multiverse.registry.ModCreativeTabs;
import com.tva.multiverse.registry.ModDataComponents;
import com.tva.multiverse.registry.ModEntityTypes;
import com.tva.multiverse.registry.ModItems;
import com.tva.multiverse.registry.ModSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(MultiverseTVA.MODID)
public class MultiverseTVA {

    public static final String MODID = "multiverse_tva";
    public static final String VERSION = "0.0.10";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MultiverseTVA(IEventBus modEventBus) {
        // Регистрации на mod bus
        ModDataComponents.register(modEventBus);
        ModItems.register(modEventBus);          // предметы + BlockItems
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModEntityTypes.register(modEventBus);
        ModSoundEvents.register(modEventBus);

        // Data Attachments
        ModAttachments.register(modEventBus);

        // Сетевые пакеты регистрируются ModNetworking через RegisterPayloadHandlersEvent

        // Игровые события на NeoForge.EVENT_BUS
        NeoForge.EVENT_BUS.register(new NexusEventHandler());

        LOGGER.info("Multiverse & TVA {} инициализирован", VERSION);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
