package com.multiversetva.registry;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.item.TemPadItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Креативная вкладка мода. */
public final class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MultiverseTvaMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.multiversetva.main"))
                    .icon(() -> new ItemStack(ModItems.AGENT_TEMPAD.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.AGENT_TEMPAD.get());
                        output.accept(ModItems.HE_WHO_REMAINS_TEMPAD.get());
                        output.accept(ModItems.TVA_MONITOR_ITEM.get());
                        output.accept(ModItems.TIMELINE_PROJECTOR_ITEM.get());
                        output.accept(ModItems.RESET_CHARGE_ITEM.get());
                        output.accept(ModItems.VARIANT_TRACKER.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
