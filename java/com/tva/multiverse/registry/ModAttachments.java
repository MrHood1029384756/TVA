package com.tva.multiverse.registry;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.data.TvaAgentData;
import com.tva.multiverse.data.VariantData;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {

    private ModAttachments() {
    }

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MultiverseTVA.MODID);

    /**
     * serialize — сохранение в NBT игрока;
     * sync       — синхронизация клиенту;
     * copyOnDeath — статус Варианта переживает возрождение;
     * builder(default) — getData() всегда возвращает объект.
     */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<VariantData>> VARIANT_DATA =
            ATTACHMENTS.register("variant_data", () -> AttachmentType.<VariantData>builder(VariantData::new)
                    .serialize(VariantData.CODEC)
                    .sync(VariantData.STREAM_CODEC)
                    .copyOnDeath()
                    .build());

    /** Роль агента УВИ: NONE / ANALYST / HUNTER / JUDGE / HE_WHO_REMAINS. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<TvaAgentData>> TVA_ROLE =
            ATTACHMENTS.register("tva_role", () -> AttachmentType.<TvaAgentData>builder(() -> new TvaAgentData())
                    .serialize(TvaAgentData.CODEC)
                    .sync(TvaAgentData.STREAM_CODEC)
                    .copyOnDeath()
                    .build());

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
    }

    public static VariantData get(Player player) {
        return player.getData(VARIANT_DATA.get());
    }

    public static void set(Player player, VariantData data) {
        player.setData(VARIANT_DATA.get(), data);
    }
}
