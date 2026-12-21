package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.Constants;
import com.tva.multiverse.entities.TimeDoorEntity;
import com.tva.multiverse.items.AgentTemPadItem;
import com.tva.multiverse.items.HeWhoRemainsTemPadItem;
import com.tva.multiverse.roles.TvaRoleSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Клиент -> сервер: открыть Временную Дверь к точке Нексуса. */
public record OpenTimeDoorPayload(ResourceLocation targetDimension, BlockPos targetPos) implements CustomPacketPayload {

    public static final Type<OpenTimeDoorPayload> TYPE = new Type<>(MultiverseTVA.id("open_time_door"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenTimeDoorPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeResourceLocation(p.targetDimension);
                buf.writeBlockPos(p.targetPos);
            },
            buf -> new OpenTimeDoorPayload(buf.readResourceLocation(), buf.readBlockPos())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(OpenTimeDoorPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!TvaRoleSystem.require(player, TvaRoleSystem.TvaRole.HUNTER)) {
                return;
            }
            ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
            int cost = Constants.PORTAL_ENERGY_COST;
            if (stack.getItem() instanceof HeWhoRemainsTemPadItem) {
                cost = 0;
            } else if (!(stack.getItem() instanceof AgentTemPadItem agent)) {
                return;
            } else if (!agent.consumeEnergy(stack, cost)) {
                return;
            }

            // Приоритет у сохранённой в Темпаде точки (DataComponent), иначе — из пакета.
            com.tva.multiverse.registry.ModDataComponents.TemPadTarget saved =
                    stack.get(com.tva.multiverse.registry.ModDataComponents.TEMPAD_TARGET.get());
            ResourceLocation dimension = saved == null ? payload.targetDimension() : saved.dimension();
            BlockPos target = saved == null ? payload.targetPos() : saved.pos();

            ResourceKey<Level> dimensionKey =
                    ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, dimension);
            // Звук и частицы портала agora обрабатывает сама сущность TimeDoorEntity.
            TimeDoorEntity.spawnTimeDoorInFrontOfPlayer(player, dimensionKey, target);
        });
    }
}
