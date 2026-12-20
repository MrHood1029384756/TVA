package com.multiversetva.network;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.nexus.TimelineBranch;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Сервер → клиент: полная синхронизация списка активных временных веток.
 * Отправляется при изменении списка, при входе игрока и периодически
 * (обновление нестабильности и последних позиций Вариантов).
 */
public record SyncBranchesPayload(List<TimelineBranch> branches) implements CustomPacketPayload {

    public static final Type<SyncBranchesPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(MultiverseTvaMod.MODID, "sync_branches"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncBranchesPayload> STREAM_CODEC =
            StreamCodec.of(SyncBranchesPayload::encode, SyncBranchesPayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, SyncBranchesPayload payload) {
        buf.writeVarInt(payload.branches().size());
        for (TimelineBranch branch : payload.branches()) {
            buf.writeLong(branch.branchId().getMostSignificantBits());
            buf.writeLong(branch.branchId().getLeastSignificantBits());
            buf.writeUtf(branch.dimension());
            buf.writeLong(branch.variantPlayerId().getMostSignificantBits());
            buf.writeLong(branch.variantPlayerId().getLeastSignificantBits());
            buf.writeUtf(branch.variantName());
            buf.writeUtf(branch.nexusReason());
            buf.writeLong(branch.nexusOrigin().asLong());
            buf.writeFloat(branch.instabilityLevel());
            buf.writeLong(branch.creationTimestamp());
            buf.writeLong(branch.lastSeenPos().asLong());
            buf.writeUtf(branch.lastSeenDimension());
        }
    }

    private static SyncBranchesPayload decode(RegistryFriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<TimelineBranch> branches = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            UUID branchId = new UUID(buf.readLong(), buf.readLong());
            String dimension = buf.readUtf();
            UUID variantPlayerId = new UUID(buf.readLong(), buf.readLong());
            String variantName = buf.readUtf();
            String nexusReason = buf.readUtf();
            BlockPos nexusOrigin = BlockPos.of(buf.readLong());
            float instability = buf.readFloat();
            long created = buf.readLong();
            BlockPos lastSeen = BlockPos.of(buf.readLong());
            String lastSeenDim = buf.readUtf();
            branches.add(new TimelineBranch(branchId, dimension, variantPlayerId, variantName,
                    nexusReason, nexusOrigin, instability, created, lastSeen, lastSeenDim));
        }
        return new SyncBranchesPayload(branches);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
