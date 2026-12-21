package com.tva.multiverse.data;

import com.mojang.serialization.Codec;
import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.network.ModPayloads;
import com.tva.multiverse.network.SyncBranchesPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Глобальное хранилище ветвей, привязанное к Overworld.
 * Растёт нестабильность, при достижении 80% ветка считается критической.
 */
public final class MultiverseSavedData extends SavedData {

    private static final String KEY = "multiverse_tva_branches";
    private final Map<UUID, TimelineBranch> branches = new LinkedHashMap<>();
    private ServerLevel overworld;

    public MultiverseSavedData() {
    }

    private MultiverseSavedData(ServerLevel level) {
        this.overworld = level;
    }

    public static MultiverseSavedData getOrCreate(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(
                        () -> new MultiverseSavedData(level),
                        (tag, provider) -> load(tag, provider, level)
                ),
                KEY
        );
    }

    private static MultiverseSavedData load(CompoundTag tag, HolderLookup.Provider provider, ServerLevel level) {
        MultiverseSavedData data = new MultiverseSavedData(level);
        Tag list = tag.get("branches");
        if (list != null) {
            Codec<TimelineBranch> codec = TimelineBranch.CODEC;
            var result = codec.listOf().parse(provider.createSerializationContext(NbtOps.INSTANCE), list);
            result.result().ifPresent(loaded -> loaded.forEach(branch -> data.branches.put(branch.branchId(), branch)));
            result.error().ifPresent(err -> MultiverseTVA.LOGGER.error("Ошибка загрузки ветвей: {}", err.message()));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        var result = TimelineBranch.CODEC.listOf().encodeStart(
                registries.createSerializationContext(NbtOps.INSTANCE), List.copyOf(branches.values()));
        result.result().ifPresent(list -> tag.put("branches", list));
        return tag;
    }

    @Override
    public void setDirty() {
        super.setDirty();
        syncToClients();
    }

    /** Логика тиков перенесена в VariantSimulationTicker. */
    public void tick() {
        // no-op (совместимость со старыми вызовами)
    }

    /** Заменить ветковую запись (используется симулятором и материализацией Варианта). */
    public void setBranch(TimelineBranch branch) {
        branches.put(branch.branchId(), branch);
        setDirty();
    }

    public void syncToClients() {
        if (overworld != null && overworld.getServer() != null) {
            ModPayloads.sendToAll(new SyncBranchesPayload(List.copyOf(branches.values())));
        }
    }

    public void addBranch(TimelineBranch branch) {
        branches.put(branch.branchId(), branch);
        setDirty();
    }

    public void removeBranch(UUID branchId) {
        if (branches.remove(branchId) != null) {
            setDirty();
        }
    }

    public TimelineBranch getBranchByDimension(String dimensionName) {
        return branches.values().stream()
                .filter(b -> b.dimensionName().equals(dimensionName))
                .findFirst()
                .orElse(null);
    }

    public TimelineBranch get(UUID branchId) {
        return branches.get(branchId);
    }

    public Collection<TimelineBranch> getBranches() {
        return List.copyOf(branches.values());
    }

    /** Живые записи для симулятора (позволяет заменять значения на месте). */
    public Set<Map.Entry<UUID, TimelineBranch>> getBranchEntries() {
        return branches.entrySet();
    }

    public int count() {
        return branches.size();
    }

    /** Позиция следующей ветви для DimensionManager. */
    public int nextBranchIndex() {
        return count() + 1;
    }

    public static BlockPos overworldSpawn(ServerLevel level) {
        return level.getServer().overworld().getSharedSpawnPos();
    }
}
