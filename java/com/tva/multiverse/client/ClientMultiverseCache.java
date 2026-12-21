package com.tva.multiverse.client;

import com.tva.multiverse.data.TimelineBranch;
import net.minecraft.core.BlockPos;

import java.util.List;
import java.util.UUID;

/** Клиентский кэш ветвей и выбранной цели для GUI УВИ. */
public final class ClientMultiverseCache {

    private ClientMultiverseCache() {
    }

    private static List<TimelineBranch> branches = List.of();
    private static UUID selectedBranchId;
    private static String selectedDimension = "minecraft:overworld";
    private static BlockPos selectedPos = BlockPos.ZERO;

    public static void setBranches(List<TimelineBranch> list) {
        branches = List.copyOf(list);
    }

    public static List<TimelineBranch> getBranches() {
        return branches;
    }

    /** Псевдоним для рендеров монитора/проектора. */
    public static List<TimelineBranch> getActiveBranches() {
        return branches;
    }

    public static TimelineBranch getSelectedBranch() {
        if (selectedBranchId == null) {
            return null;
        }
        return branches.stream().filter(b -> b.branchId().equals(selectedBranchId)).findFirst().orElse(null);
    }

    public static void select(TimelineBranch branch) {
        selectedBranchId = branch.branchId();
        selectedDimension = branch.dimensionName();
        selectedPos = branch.nexusOrigin();
    }

    public static UUID getSelectedBranchId() {
        return selectedBranchId;
    }

    public static String getSelectedDimension() {
        return selectedDimension;
    }

    public static BlockPos getSelectedPos() {
        return selectedPos;
    }

    public static void setSelectedDimension(String value) {
        selectedDimension = value;
    }

    public static void setSelectedPos(BlockPos value) {
        selectedPos = value;
    }
}
