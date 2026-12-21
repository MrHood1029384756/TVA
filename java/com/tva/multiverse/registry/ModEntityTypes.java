package com.tva.multiverse.registry;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.entities.TimeDoorEntity;
import com.tva.multiverse.entities.VariantEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntityTypes {

    private ModEntityTypes() {
    }

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MultiverseTVA.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<TimeDoorEntity>> TIME_DOOR =
            ENTITY_TYPES.register("time_door", () -> EntityType.Builder
                    .of(TimeDoorEntity::new, MobCategory.MISC)
                    .sized(1.4F, 2.5F)
                    .clientTrackingRange(8)
                    .updateInterval(1) // обновление каждый тик — важно для анимации двери
                    .fireImmune()
                    .build("time_door"));

    public static final DeferredHolder<EntityType<?>, EntityType<VariantEntity>> VARIANT =
            ENTITY_TYPES.register("variant", () -> EntityType.Builder
                    .of(VariantEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(64)
                    .build("variant"));

    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
    }
}
