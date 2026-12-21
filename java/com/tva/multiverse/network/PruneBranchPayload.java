package com.tva.multiverse.network;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.data.MultiverseSavedData;
import com.tva.multiverse.data.TimelineBranch;
import com.tva.multiverse.dimensions.BranchDimensionManager;
import com.tva.multiverse.roles.TvaRoleSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

/** Клиент -> сервер: стереть ветку (Prune). */
public record PruneBranchPayload(UUID branchId) implements CustomPacketPayload {

    public static final Type<PruneBranchPayload> TYPE = new Type<>(MultiverseTVA.id("prune_branch"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PruneBranchPayload> CODEC = StreamCodec.of(
            (buf, p) -> buf.writeUUID(p.branchId),
            buf -> new PruneBranchPayload(buf.readUUID())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PruneBranchPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!TvaRoleSystem.require(player, TvaRoleSystem.TvaRole.JUDGE)) {
                return;
            }
            var data = MultiverseSavedData.getOrCreate(player.server.overworld());
            TimelineBranch branch = data.get(payload.branchId());
            if (branch == null) {
                player.sendSystemMessage(Component.literal("[УВИ] Ветка не найдена").withStyle(ChatFormatting.RED));
                return;
            }
            ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION,
                    ResourceLocation.parse(branch.dimensionName()));
            player.level().playSound(null, player.blockPosition(),
                com.tva.multiverse.registry.ModSoundEvents.PRUNE_ZAP.get(),
                net.minecraft.sounds.SoundSource.BLOCKS, 0.7F, 1.0F);
        BranchDimensionManager.deleteBranchDimension(player.server, key);
            data.removeBranch(payload.branchId());
            player.sendSystemMessage(Component.literal("[УВИ] Ветка стёрта: " + branch.dimensionName())
                    .withStyle(ChatFormatting.GOLD));
        });
    }
}
