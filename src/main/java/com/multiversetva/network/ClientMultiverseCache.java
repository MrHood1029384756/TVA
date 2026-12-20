package com.multiversetva.network;

import com.multiversetva.nexus.TimelineBranch;

import java.util.List;

/**
 * Клиентский кэш списка веток (заполняется из {@code SyncBranchesPayload}).
 * Используется BER-голограммой проектора, GUI картой мультивселенной и HUD Трекера.
 */
public final class ClientMultiverseCache {

    private static volatile List<TimelineBranch> branches = List.of();

    public static void update(List<TimelineBranch> newBranches) {
        branches = List.copyOf(newBranches);
    }

    public static List<TimelineBranch> getBranches() {
        return branches;
    }

    /** Ветка по UUID Варианта — для HUD Трекера (свежие координаты). */
    public static TimelineBranch findByVariant(java.util.UUID variantPlayerId) {
        return branches.stream()
                .filter(b -> b.variantPlayerId().equals(variantPlayerId))
                .findFirst().orElse(null);
    }

    public static TimelineBranch findById(java.util.UUID branchId) {
        return branches.stream()
                .filter(b -> b.branchId().equals(branchId))
                .findFirst().orElse(null);
    }

    private ClientMultiverseCache() {
    }
}
