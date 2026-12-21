package com.tva.multiverse.dimensions;

import com.tva.multiverse.Constants;
import com.tva.multiverse.MultiverseTVA;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Менеджер измерений.
 *
 * 0.0.1: реестр id ветвей иฐานовая логика create/prune.
 * 0.0.2: реальное создание ServerLevel с изменённым сидом на основе Overworld,
 *        регистрация/удаление уровня, телепортация игроков в Священную линию/Пустоту.
 */
public final class DimensionManager {

    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final Map<String, String> BRANCHES = new ConcurrentHashMap<>();

    private DimensionManager() {
    }

    /** Создать новую ветвь multiverse_tva:branch_<id>. */
    public static String createBranch(ResourceLocation sourceDimension, BlockPos nexusPos, UUID variant) {
        String id = MultiverseTVA.MODID + ":" + Constants.BRANCH_PREFIX + NEXT_ID.getAndIncrement();
        BRANCHES.put(id, variant == null ? "" : variant.toString());

        // TODO 0.0.2:
        //  LevelStem stem = new LevelStem(
        //      registryAccess.registryOrThrow(Registries.DIMENSION_TYPE).getOrThrow(ResourceKey.create(...overworld)),
        //      new NoiseBasedChunkGenerator(... seed = sourceSeed ^ branchCounter ...));
        //  registryAccess.registryOrThrow(Registries.LEVEL_STEM).register(...);
        //  ServerLevel level = server.forgeGetWorldMap().createLevel(...);
        MultiverseTVA.LOGGER.info("Создана ветка {} от {} в {}", id, sourceDimension, nexusPos);
        return id;
    }

    /** Зачистить ветку. */
    public static void prune(String branchId) {
        BRANCHES.remove(branchId);
        // TODO 0.0.2: телепортировать игроков, unregister ServerLevel, сбросить сид.
        MultiverseTVA.LOGGER.info("Ветка {} зачищена", branchId);
    }

    public static List<String> listBranches() {
        return List.copyOf(BRANCHES.keySet());
    }

    public static boolean isBranch(String dimensionId) {
        return BRANCHES.containsKey(dimensionId);
    }
}
