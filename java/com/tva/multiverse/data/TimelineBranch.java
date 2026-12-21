package com.tva.multiverse.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

/** Одна активная ветвь мультивселенной. */
public record TimelineBranch(
        UUID branchId,
        String dimensionName,
        UUID variantPlayerId,
        String variantName,
        String nexusReason,
        BlockPos nexusOrigin,
        float instabilityLevel,
        long creationTimestamp,
        VariantStage variantStage,
        boolean isVariantSpawned
) {

    private static final Codec<UUID> UUID_CODEC = Codec.STRING.xmap(UUID::fromString, UUID::toString);

    public static final Codec<TimelineBranch> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUID_CODEC.fieldOf("branch_id").forGetter(TimelineBranch::branchId),
            Codec.STRING.fieldOf("dimension").forGetter(TimelineBranch::dimensionName),
            UUID_CODEC.fieldOf("variant_id").forGetter(TimelineBranch::variantPlayerId),
            Codec.STRING.fieldOf("variant_name").forGetter(TimelineBranch::variantName),
            Codec.STRING.fieldOf("reason").forGetter(TimelineBranch::nexusReason),
            Codec.INT.fieldOf("x").forGetter(b -> b.nexusOrigin.getX()),
            Codec.INT.fieldOf("y").forGetter(b -> b.nexusOrigin.getY()),
            Codec.INT.fieldOf("z").forGetter(b -> b.nexusOrigin.getZ()),
            Codec.FLOAT.fieldOf("instability").forGetter(TimelineBranch::instabilityLevel),
            Codec.LONG.fieldOf("created").forGetter(TimelineBranch::creationTimestamp),
            Codec.STRING.optionalFieldOf("stage", VariantStage.WOOD_AGE.name())
                    .forGetter(b -> b.variantStage.name()),
            Codec.BOOL.optionalFieldOf("spawned", false).forGetter(TimelineBranch::isVariantSpawned)
    ).apply(instance, (id, dim, variantId, name, reason, x, y, z, instability, created, stage, spawned) ->
            new TimelineBranch(id, dim, variantId, name, reason, new BlockPos(x, y, z),
                    instability, created, VariantStage.fromName(stage), spawned)));

    public static final StreamCodec<RegistryFriendlyByteBuf, TimelineBranch> STREAM_CODEC = StreamCodec.of(
            (buf, branch) -> {
                buf.writeUUID(branch.branchId);
                buf.writeUtf(branch.dimensionName);
                buf.writeUUID(branch.variantPlayerId);
                buf.writeUtf(branch.variantName);
                buf.writeUtf(branch.nexusReason);
                buf.writeBlockPos(branch.nexusOrigin);
                buf.writeFloat(branch.instabilityLevel);
                buf.writeLong(branch.creationTimestamp);
                buf.writeUtf(branch.variantStage.name());
                buf.writeBoolean(branch.isVariantSpawned);
            },
            buf -> new TimelineBranch(
                    buf.readUUID(),
                    buf.readUtf(),
                    buf.readUUID(),
                    buf.readUtf(),
                    buf.readUtf(),
                    buf.readBlockPos(),
                    buf.readFloat(),
                    buf.readLong(),
                    VariantStage.fromName(buf.readUtf()),
                    buf.readBoolean()
            )
    );

    public TimelineBranch() {
        this(UUID.randomUUID(), "", UUID.randomUUID(), "", "", BlockPos.ZERO,
                0.0F, System.currentTimeMillis(), VariantStage.WOOD_AGE, false);
    }

    /** Красная черта — 80% нестабильности. */
    public boolean isCritical() {
        return instabilityLevel >= 80.0F;
    }

    public TimelineBranch withInstability(float value) {
        return new TimelineBranch(branchId, dimensionName, variantPlayerId, variantName,
                nexusReason, nexusOrigin, Math.max(0.0F, Math.min(100.0F, value)),
                creationTimestamp, variantStage, isVariantSpawned);
    }

    public TimelineBranch withStage(VariantStage stage) {
        return new TimelineBranch(branchId, dimensionName, variantPlayerId, variantName,
                nexusReason, nexusOrigin, instabilityLevel, creationTimestamp, stage, isVariantSpawned);
    }

    public TimelineBranch withSpawned(boolean spawned) {
        return new TimelineBranch(branchId, dimensionName, variantPlayerId, variantName,
                nexusReason, nexusOrigin, instabilityLevel, creationTimestamp, variantStage, spawned);
    }
}
