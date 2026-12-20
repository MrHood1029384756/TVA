package com.multiversetva.registry;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.attachment.PlayerTimelineData;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * Data Attachments мода: данные временной линии игрока
 * (счётчик убийств, статус Варианта, роль агента УВИ, id ветки).
 */
public final class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MultiverseTvaMod.MODID);

    /** Сериализуемый аттачмент игрока: статистика Нексуса и розыск УВИ. */
    public static final Supplier<AttachmentType<PlayerTimelineData>> TIMELINE_DATA =
            ATTACHMENT_TYPES.register("timeline_data",
                    () -> AttachmentType.serializable(PlayerTimelineData::new).build());

    private ModAttachments() {
    }
}
