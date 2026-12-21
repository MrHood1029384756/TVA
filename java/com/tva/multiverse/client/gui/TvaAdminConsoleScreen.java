package com.tva.multiverse.client.gui;

import com.tva.multiverse.network.ModNetworking;
import com.tva.multiverse.network.TvaAdminActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** Консоль УВИ: подавитель, симуляция Нексуса и назначение ролей. */
public final class TvaAdminConsoleScreen extends Screen {

    private static final int BG = 0xE61A110B;
    private static final int FRAME = 0xFFFF6A00;
    private static final int TITLE = 0xFFFF8C00;
    private static final int CREAM = 0xFFF5DEB3;

    private final BlockPos consolePos;
    private boolean dampenerEnabled;

    public TvaAdminConsoleScreen(BlockPos consolePos) {
        super(Component.literal("КОНСОЛЬ УВИ — УПРАВЛЕНИЕ"));
        this.consolePos = consolePos;
    }

    @Override
    protected void init() {
        addRenderableWidget(new TvaButton(16, 36, 300, 24,
                Component.literal("ПОДАВИТЕЛЬ СПОСОБНОСТЕЙ: ВКЛ/ВЫКЛ"), button -> toggleDampener()));
        addRenderableWidget(new TvaButton(16, 68, 300, 24,
                Component.literal("СИМУЛИРОВАТЬ СОБЫТИЕ НЕКСУСА"), button -> simulateNexus()));

        int y = 108;
        if (Minecraft.getInstance().level != null) {
            for (Player player : Minecraft.getInstance().level.players()) {
                String name = player.getGameProfile().getName();
                final int row = y;
                addRenderableWidget(new TvaButton(16, row, 60, 18, Component.literal(name), button -> {
                }));
                addRenderableWidget(new TvaButton(80, row, 52, 18,
                        Component.literal("ANALYST"), button -> setRole(name, "ANALYST")));
                addRenderableWidget(new TvaButton(136, row, 52, 18,
                        Component.literal("HUNTER"), button -> setRole(name, "HUNTER")));
                addRenderableWidget(new TvaButton(192, row, 46, 18,
                        Component.literal("JUDGE"), button -> setRole(name, "JUDGE")));
                addRenderableWidget(new TvaButton(242, row, 46, 18,
                        Component.literal("NONE"), button -> setRole(name, "NONE")));
                y += 22;
                if (y > height - 30) {
                    break;
                }
            }
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, BG);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.renderOutline(8, 8, width - 16, height - 16, FRAME);
        graphics.drawString(font, getTitle(), 16, 16, TITLE);
        graphics.drawString(font, "DAMPENER FIELD: " + (dampenerEnabled ? "ВКЛ" : "ВЫКЛ")
                + " (радиус 64 блока)", 16, height - 22, CREAM);
    }

    private void toggleDampener() {
        dampenerEnabled = !dampenerEnabled;
        ModNetworking.sendToServer(new TvaAdminActionPayload(TvaAdminActionPayload.TOGGLE_DAMPENER, consolePos));
    }

    private void simulateNexus() {
        ModNetworking.sendToServer(new TvaAdminActionPayload(TvaAdminActionPayload.SIMULATE_NEXUS, consolePos));
    }

    private void setRole(String playerName, String role) {
        if (Minecraft.getInstance().getConnection() != null) {
            Minecraft.getInstance().getConnection().sendCommand("tva role set " + playerName + " " + role);
        }
    }
}
