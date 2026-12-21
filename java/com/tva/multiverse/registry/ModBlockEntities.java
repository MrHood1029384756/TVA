package com.tva.multiverse.registry;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.blockentity.ResetChargeBlockEntity;
import com.tva.multiverse.blockentity.TimelineProjectorBlockEntity;
import com.tva.multiverse.blockentity.TvaMonitorBlockEntity;
import com.tva.multiverse.blockentity.TvaAdminConsoleBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {

    private ModBlockEntities() {
    }

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MultiverseTVA.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ResetChargeBlockEntity>> RESET_CHARGE =
            BLOCK_ENTITIES.register("reset_charge", () ->
                    BlockEntityType.Builder.of(ResetChargeBlockEntity::new, ModBlocks.RESET_CHARGE.get())
                            // Если сборка NeoForge требует Type, передай new BlockEntityType.Type<>(CODEC, STREAM_CODEC)
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TimelineProjectorBlockEntity>> TIMELINE_PROJECTOR =
            BLOCK_ENTITIES.register("timeline_projector", () ->
                    BlockEntityType.Builder.of(TimelineProjectorBlockEntity::new, ModBlocks.TIMELINE_PROJECTOR.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TvaAdminConsoleBlockEntity>> TVA_ADMIN_CONSOLE =
            BLOCK_ENTITIES.register("tva_admin_console", () ->
                    BlockEntityType.Builder.of(TvaAdminConsoleBlockEntity::new, ModBlocks.TVA_ADMIN_CONSOLE.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TvaMonitorBlockEntity>> TVA_MONITOR =
            BLOCK_ENTITIES.register("tva_monitor", () ->
                    BlockEntityType.Builder.of(TvaMonitorBlockEntity::new, ModBlocks.TVA_MONITOR.get())
                            .build(null));

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
