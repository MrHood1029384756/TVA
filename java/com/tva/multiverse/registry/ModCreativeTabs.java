package com.tva.multiverse.registry;

import com.tva.multiverse.MultiverseTVA;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {

    private ModCreativeTabs() {
    }

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MultiverseTVA.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TVA_TAB =
            CREATIVE_TABS.register("tva", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.multiverse_tva.tva"))
                    .icon(() -> new ItemStack(ModItems.AGENT_TEMPAD.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.AGENT_TEMPAD.get());
                        output.accept(ModItems.HE_WHO_REMAINS_TEMPAD.get());
                        output.accept(ModItems.TVA_MONITOR_ITEM.get());
                        output.accept(ModItems.RESET_CHARGE_ITEM.get());
                        output.accept(ModItems.TIMELINE_PROJECTOR_ITEM.get());
                        output.accept(ModItems.VARIANT_TRACKER.get());
                        output.accept(ModItems.TVA_ADMIN_CONSOLE_ITEM.get());
                    })
                    .build());

    public static void register(IEventBus bus) {
        CREATIVE_TABS.register(bus);
    }
}
