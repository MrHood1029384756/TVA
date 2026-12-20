package com.multiversetva.dimension;

import com.multiversetva.MultiverseTvaMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/**
 * Ключи измерений мода.
 *
 * <ul>
 *   <li>{@link #TVA} — измерение УВИ {@code multiversetva:tva}, задано JSON-датапаком
 *       (пустота, фиксированное время — смена дня/ночи отключена).</li>
 *   <li>{@link #branch(String)} — динамическая ветка {@code multiversetva:branch_<id>}.</li>
 * </ul>
 */
public final class TvaDimensions {

    /** Священная линия времени — стандартный Overworld. */
    public static final ResourceKey<Level> SACRED_TIMELINE = Level.OVERWORLD;

    /** Измерение УВИ (JSON: data/multiversetva/dimension/tva.json). */
    public static final ResourceKey<Level> TVA = ResourceKey.create(
            Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(MultiverseTvaMod.MODID, "tva"));

    /** Ключ динамической ветки по её id (без префикса "branch_"). */
    public static ResourceKey<Level> branch(String suffix) {
        return ResourceKey.create(
                Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath(MultiverseTvaMod.MODID, "branch_" + suffix));
    }

    /** Проверка: является ли измерение веткой мода. */
    public static boolean isBranch(ResourceKey<Level> dimension) {
        return dimension.location().getNamespace().equals(MultiverseTvaMod.MODID)
                && dimension.location().getPath().startsWith("branch_");
    }

    private TvaDimensions() {
    }
}
