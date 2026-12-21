package com.tva.multiverse.roles;

import com.tva.multiverse.data.TvaAgentData;
import com.tva.multiverse.registry.ModAttachments;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** Проверка прав УВИ на основе Data Attachment. */
public final class TvaRoleSystem {

    private TvaRoleSystem() {
    }

    public enum TvaRole {
        NONE,
        ANALYST,
        HUNTER,
        JUDGE,
        HE_WHO_REMAINS;

        public static TvaRole parse(String value) {
            try {
                return valueOf(value);
            } catch (IllegalArgumentException e) {
                return NONE;
            }
        }

        public boolean atLeast(TvaRole required) {
            return ordinal() >= required.ordinal();
        }
    }

    public static TvaAgentData get(Player player) {
        return player.getData(ModAttachments.TVA_ROLE.get());
    }

    public static TvaRole role(Player player) {
        return get(player).getRole();
    }

    public static void setRole(Player player, TvaRole role) {
        get(player).setRole(role);
    }

    public static boolean has(Player player, TvaRole required) {
        return role(player).atLeast(required);
    }

    public static boolean canUseProjector(Player player) {
        return has(player, TvaRole.ANALYST);
    }

    public static boolean canUseTemPad(Player player) {
        return has(player, TvaRole.HUNTER);
    }

    public static boolean canUseTracker(Player player) {
        return has(player, TvaRole.HUNTER);
    }

    public static boolean isImmuneToReset(Player player) {
        return has(player, TvaRole.HE_WHO_REMAINS);
    }

    /** @return false и сообщение об отказе, если прав недостаточно. */
    public static boolean require(Player player, TvaRole required) {
        if (has(player, required)) {
            return true;
        }
        if (!player.level().isClientSide) {
            player.sendSystemMessage(Component.literal("[УВИ] ДОСТУП ЗАПРЕЩЁН — требуется роль " + required)
                    .withStyle(ChatFormatting.RED));
        }
        return false;
    }
}
