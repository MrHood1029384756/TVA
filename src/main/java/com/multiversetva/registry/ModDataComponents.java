package com.multiversetva.registry;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.item.TemPadItem;
import com.multiversetva.item.TrackedVariant;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Data Components (1.21+) мода.
 *
 * <p>Заряд Темпада хранится прямо в ItemStack как integer-компонент: он
 * автоматически синхронизируется с клиентом и не требует ручного NBT.</p>
 */
public final class ModDataComponents {

    public static final DeferredRegister.DataComponents DATA_COMPONENT_TYPES =
            DeferredRegister.createDataComponents(MultiverseTvaMod.MODID);

    /** Текущая энергия Темпада: 0..{@link TemPadItem#MAX_ENERGY}. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TEMPAD_ENERGY =
            DATA_COMPONENT_TYPES.registerComponentType("tempad_energy", () -> DataComponentType.<Integer>builder()
                    .persistent(ExtraCodecs.intRange(0, TemPadItem.MAX_ENERGY))
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    /** Цель Трекера Варианта (привязанный игрок + последняя известная позиция). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TrackedVariant>> TRACKED_VARIANT =
            DATA_COMPONENT_TYPES.registerComponentType("tracked_variant", () -> DataComponentType.<TrackedVariant>builder()
                    .persistent(TrackedVariant.CODEC)
                    .networkSynchronized(TrackedVariant.STREAM_CODEC)
                    .build());

    private ModDataComponents() {
    }
}
