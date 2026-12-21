package com.tva.multiverse.registry;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.items.AgentTemPadItem;
import com.tva.multiverse.items.HeWhoRemainsTemPadItem;
import com.tva.multiverse.items.VariantTrackerItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {

    private ModItems() {
    }

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, MultiverseTVA.MODID);

    public static final DeferredHolder<Item, AgentTemPadItem> AGENT_TEMPAD =
            ITEMS.register("agent_tempad", AgentTemPadItem::new);

    /** Уникальный предмет: нет рецепта, только креатив/команда /give. */
    public static final DeferredHolder<Item, HeWhoRemainsTemPadItem> HE_WHO_REMAINS_TEMPAD =
            ITEMS.register("he_who_remains_tempad", HeWhoRemainsTemPadItem::new);

    public static final DeferredHolder<Item, BlockItem> TVA_MONITOR_ITEM =
            ITEMS.register("tva_monitor", () -> new BlockItem(ModBlocks.TVA_MONITOR.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> RESET_CHARGE_ITEM =
            ITEMS.register("reset_charge", () -> new BlockItem(ModBlocks.RESET_CHARGE.get(), new Item.Properties()));

    public static final DeferredHolder<Item, BlockItem> TIMELINE_PROJECTOR_ITEM =
            ITEMS.register("timeline_projector", () -> new BlockItem(ModBlocks.TIMELINE_PROJECTOR.get(), new Item.Properties()));

    /** Ручной радар для агентов УВИ. */
    public static final DeferredHolder<Item, VariantTrackerItem> VARIANT_TRACKER =
            ITEMS.register("variant_tracker", VariantTrackerItem::new);

    public static final DeferredHolder<Item, BlockItem> TVA_ADMIN_CONSOLE_ITEM =
            ITEMS.register("tva_admin_console", () -> new BlockItem(ModBlocks.TVA_ADMIN_CONSOLE.get(), new Item.Properties()));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
