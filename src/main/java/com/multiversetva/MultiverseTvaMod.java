package com.multiversetva;

import com.mojang.logging.LogUtils;
import com.multiversetva.event.NexusEventHandler;
import com.multiversetva.network.ModNetworking;
import com.multiversetva.registry.ModAttachments;
import com.multiversetva.registry.ModBlocks;
import com.multiversetva.registry.ModCreativeTabs;
import com.multiversetva.registry.ModDataComponents;
import com.multiversetva.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

/**
 * Multiverse & TVA — мод по мотивам сериала «Локи».
 *
 * <p>Точка входа мода: регистрирует все DeferredRegister'ы, вешает слушатель
 * {@link NexusEventHandler} на игровую шину событий и настраивает сетевые
 * payload'ы через {@link RegisterPayloadHandlersEvent}.</p>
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
        ModCreativeTabs.TABS.register(modEventBus);
        ModDataComponents.DATA_COMPONENT_TYPES.register(modEventBus);
        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);

        // Сеть: PayloadRegistrar
        modEventBus.addListener(this::onRegisterPayloadHandlers);

        // Игровые события: События Нексуса (игровая шина)
        NeoForge.EVENT_BUS.register(NexusEventHandler.class);

        LOGGER.info("Multiverse & TVA initialized. The Sacred Timeline is being watched.");
    }

    private void onRegisterPayloadHandlers(final RegisterPayloadHandlersEvent event) {
        ModNetworking.register(event.registrar(MultiverseTvaMod.NETWORK_VERSION));
    }
}
