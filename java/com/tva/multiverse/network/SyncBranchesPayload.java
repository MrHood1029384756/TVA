package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.client.ClientMultiverseCache;
import com.tva.multiverse.data.ClientTimelineData;
import com.tva.multiverse.data.TimelineBranch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/** Сервер -> клиент: полный список активных ветвей для голограммы и HUD. */
public record SyncBranchesPayload(List<TimelineBranch> branches) implements CustomPacketPayload {

    public static final Type<SyncBranchesPayload> TYPE = new Type<>(MultiverseTVA.id("sync_branches"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncBranchesPayload> CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.branches.size());
                for (TimelineBranch branch : payload.branches) {
                    TimelineBranch.STREAM_CODEC.encode(buf, branch);
                }
            },
            buf -> {
                int count = buf.readVarInt();
                List<TimelineBranch> list = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    list.add(TimelineBranch.STREAM_CODEC.decode(buf));
                }
                return new SyncBranchesPayload(list);
            }
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncBranchesPayload payload, IPayloadContext context) {
        ClientTimelineData.setBranches(payload.branches());
        ClientMultiverseCache.setBranches(payload.branches());
    }
}
