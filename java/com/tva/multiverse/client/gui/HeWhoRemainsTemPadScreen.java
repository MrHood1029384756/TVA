package com.tva.multiverse.client.gui;

import com.tva.multiverse.client.ClientMultiverseCache;
import com.tva.multiverse.network.ModNetworking;
import com.tva.multiverse.network.PruneBranchPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.UUID;

/** Темпад Того, Кто Остаётся: Prune, мгновенный переход, заморозка времени. */
public final class HeWhoRemainsTemPadScreen extends AgentTemPadScreen {

    public HeWhoRemainsTemPadScreen() {
        super(true);
    }

    @Override
    protected void init() {
        super.init();
        int right = width - Math.min(230, width / 3) - 28;
        addRenderableWidget(new TvaButton(right, 180, 226, 22,
                Component.literal("МГНОВЕННЫЙ ПЕРЕХОД"), button -> instantTeleport()));
        addRenderableWidget(new TvaButton(right, 208, 226, 22,
                Component.literal("СТЕРЕТЬ ВЕТКУ (PRUNE)"), button -> prune(), true));
        addRenderableWidget(new TvaButton(right, 236, 226, 22,
                Component.literal("ЗАМОРОЗИТЬ ВРЕМЯ В ВЕТКЕ"), button -> freezeTime()));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, "ПАНЕЛЬ АДМИНИСТРАТОРА МУЛЬТИВСЕЛЕННОЙ",
                16, height - 22, TITLE);
    }

    private void prune() {
        UUID branchId = ClientMultiverseCache.getSelectedBranchId();
        if (branchId != null) {
            ModNetworking.sendToServer(new PruneBranchPayload(branchId));
        }
        Minecraft.getInstance().setScreen(null);
    }

    private void instantTeleport() {
        openDoor(); // портал создаётся мгновенно перед игроком без траты энергии
    }

    private void freezeTime() {
        if (Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    Component.literal("[УВИ] Заморозка тиков ветки — функция 0.0.5"), true);
        }
    }
}
