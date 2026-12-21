package com.tva.multiverse.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Данные агента/Варианта, хранящиеся в Data Attachment игрока.
 * В 0.0.1 ведём счётчик убийств, статус Варианта и id текущей ветки.
 */
public final class VariantData {

    public static final Codec<VariantData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("kills").forGetter(d -> d.kills),
            Codec.BOOL.fieldOf("is_variant").forGetter(d -> d.isVariant),
            Codec.STRING.fieldOf("reason").forGetter(d -> d.reason),
            Codec.STRING.fieldOf("branch_id").forGetter(d -> d.branchId),
            Codec.BOOL.fieldOf("tva_agent").forGetter(d -> d.tvaAgent)
    ).apply(instance, VariantData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, VariantData> STREAM_CODEC = StreamCodec.of(
            (buf, data) -> {
                buf.writeInt(data.kills);
                buf.writeBoolean(data.isVariant);
                buf.writeUtf(data.reason);
                buf.writeUtf(data.branchId);
                buf.writeBoolean(data.tvaAgent);
            },
            buf -> new VariantData(buf.readInt(), buf.readBoolean(), buf.readUtf(), buf.readUtf(), buf.readBoolean())
    );

    private int kills;
    private boolean isVariant;
    private String reason;
    private String branchId;
    private boolean tvaAgent;

    public VariantData() {
        this(0, false, "", "", false);
    }

    public VariantData(int kills, boolean isVariant, String reason, String branchId, boolean tvaAgent) {
        this.kills = kills;
        this.isVariant = isVariant;
        this.reason = reason == null ? "" : reason;
        this.branchId = branchId == null ? "" : branchId;
        this.tvaAgent = tvaAgent;
    }

    public int getKills() {
        return kills;
    }

    public int addKill() {
        return ++kills;
    }

    public void resetKills() {
        kills = 0;
    }

    public boolean isVariant() {
        return isVariant;
    }

    /** @return true, если статус был установлен именно сейчас. */
    public boolean markVariant(String reason) {
        if (isVariant) {
            return false;
        }
        isVariant = true;
        this.reason = reason == null ? "" : reason;
        return true;
    }

    public void clearVariant() {
        isVariant = false;
        reason = "";
        branchId = "";
    }

    public String getReason() {
        return reason;
    }

    public String getBranchId() {
        return branchId;
    }

    public void setBranchId(String branchId) {
        this.branchId = branchId == null ? "" : branchId;
    }

    public boolean isTvaAgent() {
        return tvaAgent;
    }

    public void setTvaAgent(boolean tvaAgent) {
        this.tvaAgent = tvaAgent;
    }
}
