package com.tva.multiverse.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.tva.multiverse.roles.TvaRoleSystem.TvaRole;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Роль агента УВИ, хранится в Data Attachment игрока. */
public final class TvaAgentData {

    public static final Codec<TvaAgentData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("role").forGetter(d -> d.role.name())
    ).apply(instance, value -> new TvaAgentData(TvaRole.parse(value))));

    public static final StreamCodec<RegistryFriendlyByteBuf, TvaAgentData> STREAM_CODEC = StreamCodec.of(
            (buf, data) -> buf.writeUtf(data.role.name()),
            buf -> new TvaAgentData(TvaRole.parse(buf.readUtf()))
    );

    private TvaRole role;

    public TvaAgentData() {
        this(TvaRole.NONE);
    }

    public TvaAgentData(TvaRole role) {
        this.role = role;
    }

    public TvaRole getRole() {
        return role;
    }

    public void setRole(TvaRole role) {
        this.role = role;
    }
}
