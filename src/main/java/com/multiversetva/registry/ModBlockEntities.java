package com.multiversetva.registry;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.block.entity.ResetChargeBlockEntity;
import com.multiversetva.block.entity.TimelineProjectorBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;

/** Регистрация BlockEntity мода. */
public final class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MultiverseTvaMod.MODID);

    /** Голографический проектор линий времени. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TimelineProjectorBlockEntity>> TIMELINE_PROJECTOR =
            BLOCK_ENTITIES.register("timeline_projector", () ->
                    BlockEntityType.Builder.of(TimelineProjectorBlockEntity::new, ModBlocks.TIMELINE_PROJECTOR.get())
                            .build(null));

    /** Улучшенный заряд перезагрузки (таймер, сфера, детонация). */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ResetChargeBlockEntity>> RESET_CHARGE =
            BLOCK_ENTITIES.register("reset_charge", () ->
                    BlockEntityType.Builder.of(ResetChargeBlockEntity::new, ModBlocks.RESET_CHARGE.get())
                            .build(null));

    private ModBlockEntities() {
    }
}
