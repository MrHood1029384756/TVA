package com.multiversetva;

import com.mojang.logging.LogUtils;
import com.multiversetva.config.TVAConfig;
import com.multiversetva.event.MultiverseTickHandler;
import com.multiversetva.event.NexusEventHandler;
import com.multiversetva.event.TvaCommands;
import com.multiversetva.network.ModNetworking;
import com.multiversetva.registry.ModAttachments;
import com.multiversetva.registry.ModBlockEntities;
import com.multiversetva.registry.ModBlocks;
import com.multiversetva.registry.ModCreativeTabs;
import com.multiversetva.registry.ModDataComponents;
import com.multiversetva.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

/**
 * Multiverse & TVA — мод по мотивам сериала «Локи».
 *
 * <p>Точка входа мода: регистрирует все DeferredRegister'ы (включая
 * BlockEntity), конфиг, вешает слушатели игровой шины (События Нексуса,
 * тик мультивселенной, команды) и настраивает сетевые payload'ы через
 * {@link RegisterPayloadHandlersEvent}. Клиентские регистрации
 * (BER голограммы, HUD Трекера) — в {@code client.ClientModEvents}.</p>
 */
@Mod(MultiverseTvaMod.MODID)
public class MultiverseTvaMod {

    public static final String MODID = "multiversetva";
    public static final String NETWORK_VERSION = "1";

    public static final Logger LOGGER = LogUtils.getLogger();

    public MultiverseTvaMod(IEventBus modEventBus, ModContainer modContainer) {
        // Регистры (модовая шина)
        ModItems.ITEMS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        ModDataComponents.DATA_COMPONENT_TYPES.register(modEventBus);
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);

        // Конфиг
        modContainer.registerConfig(ModConfig.Type.COMMON, TVAConfig.SPEC);

        // Сеть: PayloadRegistrar
        modEventBus.addListener(this::onRegisterPayloadHandlers);

        // Игровые события (игровая шина)
        NeoForge.EVENT_BUS.register(NexusEventHandler.class);
        NeoForge.EVENT_BUS.register(MultiverseTickHandler.class);
        NeoForge.EVENT_BUS.addListener(TvaCommands::onRegisterCommands);

        LOGGER.info("Multiverse & TVA initialized. The Sacred Timeline is being watched.");
    }

    private void onRegisterPayloadHandlers(final RegisterPayloadHandlersEvent event) {
        ModNetworking.register(event.registrar(MultiverseTvaMod.NETWORK_VERSION));
    }
}
