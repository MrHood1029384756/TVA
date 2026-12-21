package com.tva.multiverse.registry;

import com.tva.multiverse.MultiverseTVA;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSoundEvents {

    private ModSoundEvents() {
    }

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, MultiverseTVA.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> TIME_DOOR_OPEN = register("time_door_open");
    public static final DeferredHolder<SoundEvent, SoundEvent> NEXUS_ALARM = register("nexus_alarm");
    public static final DeferredHolder<SoundEvent, SoundEvent> RESET_CHARGE_TICK = register("reset_charge_tick");
    public static final DeferredHolder<SoundEvent, SoundEvent> PRUNE_ZAP = register("prune_zap");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name,
                () -> SoundEvent.createVariableRangeEvent(MultiverseTVA.id(name)));
    }

    public static void register(IEventBus bus) {
        SOUND_EVENTS.register(bus);
    }
}
