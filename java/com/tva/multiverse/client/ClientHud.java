package com.tva.multiverse.client;

import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.items.VariantTrackerItem;
import com.tva.multiverse.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

import java.util.UUID;

/** HUD трекера: цель, расстояние, направление и измерение. */
@EventBusSubscriber(modid = MultiverseTVA.MODID, value = Dist.CLIENT)
public final class ClientHud {

    private ClientHud() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }

        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof VariantTrackerItem)) {
            stack = player.getOffhandItem();
        }
        if (!(stack.getItem() instanceof VariantTrackerItem)) {
            return;
        }

        ModDataComponents.TrackerTarget targetData = stack.get(ModDataComponents.TRACKER_TARGET.get());
        GuiGraphics graphics = event.getGuiGraphics();
        if (targetData == null) {
            draw(graphics, 0, "Трекер: цель не задана (ПКМ — привязать)", 0xAAAAAA);
            return;
        }

        Player target = mc.level.getPlayerByUUID(targetData.playerUuid());
        if (target == null) {
            draw(graphics, 0, "Трекер: " + targetData.playerName() + " не в этом измерении", 0xFF5555);
            draw(graphics, 14, "Последнее измерение: " + targetData.lastDimension(), 0xAAAAAA);
            return;
        }

        Vec3 delta = target.position().subtract(player.position());
        double distance = delta.length();
        float targetYaw = (float) (Mth.atan2(delta.x, -delta.z) * 180.0 / Math.PI);
        float relative = Mth.wrapDegrees(targetYaw - player.getYRot());

        draw(graphics, 0, "Цель: " + target.getName().getString(), 0xFFFF55);
        draw(graphics, 14, "Расстояние: " + Math.round(distance) + " бл.", 0xFFAA00);
        draw(graphics, 28, "Направление: " + arrow(relative) + " (" + Math.round(relative) + "°)", 0xFFAA00);
        draw(graphics, 42, "Измерение: " + target.level().dimension().location(), 0xAAAAAA);
        if (distance <= 50.0) {
            draw(graphics, 56, "ВРЕМЕННЫЕ СЛЕДЫ АКТИВНЫ", 0xFF8800);
        }
    }

    private static String arrow(float relative) {
        if (relative > -22.5F && relative < 22.5F) {
            return "↑ ВПЕРЁД";
        }
        if (relative > 22.5F && relative < 157.5F) {
            return "→ ПРАВО";
        }
        if (relative < -22.5F && relative > -157.5F) {
            return "← ЛЕВО";
        }
        return "↓ НАЗАД";
    }

    private static void draw(GuiGraphics graphics, int y, String text, int color) {
        graphics.drawString(Minecraft.getInstance().font, text, 12, 12 + y, color, true);
    }
}
