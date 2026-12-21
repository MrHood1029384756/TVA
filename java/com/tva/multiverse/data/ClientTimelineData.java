package com.tva.multiverse.data;

import java.util.List;

/** Клиентское хранилище ветвей, заполняется пакетом SyncBranchesPayload. */
public final class ClientTimelineData {

    private ClientTimelineData() {
    }

    private static List<TimelineBranch> branches = List.of();

    public static void setBranches(List<TimelineBranch> list) {
        branches = List.copyOf(list);
    }

    public static List<TimelineBranch> getBranches() {
        return branches;
    }
}
