package com.multiversetva.nexus;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Глобальный менеджер мультивселенной: список всех активных временных веток,
 * привязан к DataStorage Overworld ({@link SavedData}).
 *
 * <p>Хранится на сервере, синхронизируется с клиентами через
 * {@code SyncBranchesPayload} (см. {@link MultiverseManager#syncAll}).</p>
 */
public class MultiverseSavedData extends SavedData {

    private static final String TAG_BRANCHES = "Branches";

    private final Map<UUID, TimelineBranch> branches = new LinkedHashMap<>();

    // ------------------------------------------------------------------
    // CRUD
    // ------------------------------------------------------------------

    public void addBranch(TimelineBranch branch) {
        branches.put(branch.branchId(), branch);
        setDirty();
    }

    public boolean removeBranch(UUID branchId) {
        boolean removed = branches.remove(branchId) != null;
        if (removed) {
            setDirty();
        }
        return removed;
    }

    /** Ветка по измерению ({@code multiversetva:branch_N}) — для Reset Charge. */
    public TimelineBranch findByDimension(String dimension) {
        return branches.values().stream()
                .filter(b -> b.dimension().equals(dimension))
                .findFirst().orElse(null);
    }

    public TimelineBranch findByVariant(UUID variantPlayerId) {
        return branches.values().stream()
                .filter(b -> b.variantPlayerId().equals(variantPlayerId))
                .findFirst().orElse(null);
    }

    public List<TimelineBranch> getBranches() {
        return Collections.unmodifiableList(new ArrayList<>(branches.values()));
    }

    // ------------------------------------------------------------------
    // Сериализация (NBT)
    // ------------------------------------------------------------------

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (TimelineBranch branch : branches.values()) {
            CompoundTag t = new CompoundTag();
            t.putUUID("BranchId", branch.branchId());
            t.putString("Dimension", branch.dimension());
            t.putUUID("VariantPlayerId", branch.variantPlayerId());
            t.putString("VariantName", branch.variantName());
            t.putString("NexusReason", branch.nexusReason());
            t.putLong("NexusOrigin", branch.nexusOrigin().asLong());
            t.putFloat("InstabilityLevel", branch.instabilityLevel());
            t.putLong("CreationTimestamp", branch.creationTimestamp());
            t.putLong("LastSeenPos", branch.lastSeenPos().asLong());
            t.putString("LastSeenDimension", branch.lastSeenDimension());
            list.add(t);
        }
        tag.put(TAG_BRANCHES, list);
        return tag;
    }

    public static MultiverseSavedData load(CompoundTag tag, HolderLookup.Provider provider) {
        MultiverseSavedData data = new MultiverseSavedData();
        ListTag list = tag.getList(TAG_BRANCHES, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            if (!t.hasUUID("BranchId") || !t.hasUUID("VariantPlayerId")) {
                continue;
            }
            data.branches.put(t.getUUID("BranchId"), new TimelineBranch(
                    t.getUUID("BranchId"),
                    t.getString("Dimension"),
                    t.getUUID("VariantPlayerId"),
                    t.getString("VariantName"),
                    t.getString("NexusReason"),
                    BlockPos.of(t.getLong("NexusOrigin")),
                    t.getFloat("InstabilityLevel"),
                    t.getLong("CreationTimestamp"),
                    BlockPos.of(t.getLong("LastSeenPos")),
                    t.getString("LastSeenDimension")));
        }
        return data;
    }
}
