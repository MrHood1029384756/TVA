package com.tva.multiverse.registry;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.blocks.ResetChargeBlock;
import com.tva.multiverse.blocks.TimelineProjectorBlock;
import com.tva.multiverse.blocks.TvaAdminConsoleBlock;
import com.tva.multiverse.blocks.TvaMonitorBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {

    private ModBlocks() {
    }

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, MultiverseTVA.MODID);

    public static final DeferredHolder<Block, TvaMonitorBlock> TVA_MONITOR =
            BLOCKS.register("tva_monitor", () -> new TvaMonitorBlock());

    public static final DeferredHolder<Block, ResetChargeBlock> RESET_CHARGE =
            BLOCKS.register("reset_charge", () -> new ResetChargeBlock());

    public static final DeferredHolder<Block, TimelineProjectorBlock> TIMELINE_PROJECTOR =
            BLOCKS.register("timeline_projector", () -> new TimelineProjectorBlock());

    public static final DeferredHolder<Block, TvaAdminConsoleBlock> TVA_ADMIN_CONSOLE =
            BLOCKS.register("tva_admin_console", () -> new TvaAdminConsoleBlock());

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
