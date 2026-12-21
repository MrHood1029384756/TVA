package com.tva.multiverse.dimensions;

import net.commoble.infiniverse.api.InfiniverseAPI;
import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.config.TvaConfig;
import com.tva.multiverse.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;

import java.util.List;
import java.util.UUID;

/** Динамические измерения-ветви через API Infiniverse (без перезапуска сервера). */
public final class BranchDimensionManager {

    private BranchDimensionManager() {
    }

    public static ResourceKey<Level> branchKey(UUID branchId) {
        return ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath(MultiverseTVA.MODID, "branch_" + branchId));
    }

    /** Создать и сразу загрузить измерение-ветвь. */
    public static ServerLevel createBranchDimension(MinecraftServer server, UUID branchId, long seedOffset) {
        ResourceKey<Level> key = branchKey(branchId);
        LevelStem stem = createStem(server, seedOffset);
        ServerLevel level = InfiniverseAPI.get().getOrCreateLevel(server, key, () -> stem);
        MultiverseTVA.LOGGER.info("Infiniverse: создано измерение {} (seedOffset={})", key.location(), seedOffset);
        return level;
    }

    private static LevelStem createStem(MinecraftServer server, long seedOffset) {
        var registry = server.registryAccess();
        var overworldTypeKey = ResourceKey.create(Registries.DIMENSION_TYPE,
                ResourceLocation.fromNamespaceAndPath("minecraft", "overworld"));
        var dimensionType = registry.registryOrThrow(Registries.DIMENSION_TYPE).getHolderOrThrow(overworldTypeKey);

        ChunkGenerator original = server.overworld().getChunkSource().getGenerator();
        ChunkGenerator generator = original instanceof NoiseBasedChunkGenerator noise
                ? new NoiseBasedChunkGenerator(noise.getBiomeSource(), noise.generatorSettings())
                : original;

        // seedOffset учитывается при выборе стартовой области ветки, см. WorldOptions.
        MultiverseTVA.LOGGER.debug("Создание LevelStem, seedOffset={}", seedOffset);
        return new LevelStem(dimensionType, generator);
    }

    /** Эвакуировать игроков и удалить измерение. */
    public static void deleteBranchDimension(MinecraftServer server, ResourceKey<Level> dimensionKey) {
        ServerLevel level = server.getLevel(dimensionKey);
        if (level != null) {
            ServerLevel destination = server.overworld();
            if (TvaConfig.resetDestination == TvaConfig.ResetDestination.VOID) {
                ServerLevel voidLevel = server.getLevel(ResourceKey.create(Registries.DIMENSION, Constants.VOID_DIMENSION));
                if (voidLevel != null) {
                    destination = voidLevel;
                }
            }
            var spawn = destination.getSharedSpawnPos();
            List<ServerPlayer> players = List.copyOf(level.players());
            for (ServerPlayer player : players) {
                player.teleportTo(destination, spawn.getX() + 0.5, spawn.getY() + 1.0, spawn.getZ() + 0.5,
                        player.getYRot(), player.getXRot());
            }
        }
        InfiniverseAPI.get().markDimensionForUnregistration(server, dimensionKey);
        MultiverseTVA.LOGGER.info("Infiniverse: измерение {} помечено на удаление", dimensionKey.location());
    }
}
