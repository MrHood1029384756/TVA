package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.blockentity.TvaAdminConsoleBlockEntity;
import com.tva.multiverse.roles.TvaRoleSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Клиент -> сервер: действия админ-консоли УВИ. */
public record TvaAdminActionPayload(int actionType, BlockPos consolePos) implements CustomPacketPayload {

    public static final int TOGGLE_DAMPENER = 0;
    public static final int SIMULATE_NEXUS = 1;

    public static final Type<TvaAdminActionPayload> TYPE = new Type<>(MultiverseTVA.id("tva_admin_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TvaAdminActionPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.actionType);
                buf.writeBlockPos(p.consolePos);
            },
            buf -> new TvaAdminActionPayload(buf.readVarInt(), buf.readBlockPos())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TvaAdminActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!TvaRoleSystem.require(player, TvaRoleSystem.TvaRole.JUDGE)) {
                return;
            }
            BlockEntity be = player.level().getBlockEntity(payload.consolePos());
            if (!(be instanceof TvaAdminConsoleBlockEntity console)) {
                return;
            }
            if (payload.actionType() == TOGGLE_DAMPENER) {
                console.setDampenerEnabled(!console.isDampenerEnabled());
            } else if (payload.actionType() == SIMULATE_NEXUS) {
                console.simulateNexusEvent(player);
            }
        });
    }
}
