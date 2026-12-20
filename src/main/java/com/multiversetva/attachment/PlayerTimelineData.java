package com.multiversetva.attachment;

import com.multiversetva.nexus.NexusEventType;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * Data Attachment игрока: состояние временной линии и розыск УВИ.
 *
 * <ul>
 *   <li>{@code killCount} — счётчик убитых враждебных мобов (порог Нексуса — 5000);</li>
 *   <li>{@code isVariant} — игрок помечен как Вариант (создал ветку);</li>
 *   <li>{@code isTvaAgent} — роль агента УВИ (получает уведомления о Нексусах);</li>
 *   <li>{@code variantBranchId} — id созданной игроком ветки (branch_&lt;id&gt;);</li>
 *   <li>{@code variantReasonKey} — ключ локализации причины ветвления.</li>
 * </ul>
 *
 * <p>Сериализуется в NBT (переживает смерть и перезапуск сервера).</p>
 */
public class PlayerTimelineData implements INBTSerializable<CompoundTag> {

    /** Порог События Нексуса «Массовое уничтожение». */
    public static final int NEXUS_KILL_LIMIT = 5000;

    private int killCount;
    private boolean isVariant;
    private boolean isTvaAgent;
    private String variantBranchId = "";
    private String variantReasonKey = "";

    // ------------------------------------------------------------------
    // Счётчик убийств
    // ------------------------------------------------------------------

    /** Увеличивает счётчик убийств. Возвращает true, если порог Нексуса достигнут ровно сейчас. */
    public boolean incrementKillCount() {
        int previous = killCount;
        killCount = Mth.clamp(killCount + 1, 0, NEXUS_KILL_LIMIT);
        return previous < NEXUS_KILL_LIMIT && killCount >= NEXUS_KILL_LIMIT;
    }

    public int getKillCount() {
        return killCount;
    }

    public void resetKillCount() {
        this.killCount = 0;
    }

    // ------------------------------------------------------------------
    // Статус Варианта / агента УВИ
    // ------------------------------------------------------------------

    public boolean isVariant() {
        return isVariant;
    }

    public void setVariant(boolean variant) {
        this.isVariant = variant;
    }

    public boolean isTvaAgent() {
        return isTvaAgent;
    }

    public void setTvaAgent(boolean tvaAgent) {
        this.isTvaAgent = tvaAgent;
    }

    public String getVariantBranchId() {
        return variantBranchId;
    }

    public void setVariantBranchId(String variantBranchId) {
        this.variantBranchId = variantBranchId == null ? "" : variantBranchId;
    }

    public String getVariantReasonKey() {
        return variantReasonKey;
    }

    public void setVariantReason(NexusEventType type) {
        this.variantReasonKey = type == null ? "" : type.getTranslationKey();
    }

    // ------------------------------------------------------------------
    // Сериализация
    // ------------------------------------------------------------------

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("KillCount", killCount);
        tag.putBoolean("IsVariant", isVariant);
        tag.putBoolean("IsTvaAgent", isTvaAgent);
        tag.putString("VariantBranchId", variantBranchId);
        tag.putString("VariantReasonKey", variantReasonKey);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        this.killCount = tag.getInt("KillCount");
        this.isVariant = tag.getBoolean("IsVariant");
        this.isTvaAgent = tag.getBoolean("IsTvaAgent");
        this.variantBranchId = tag.getString("VariantBranchId");
        this.variantReasonKey = tag.getString("VariantReasonKey");
    }
}
