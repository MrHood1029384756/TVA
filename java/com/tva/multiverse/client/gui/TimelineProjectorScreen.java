package com.tva.multiverse.client.gui;

import com.tva.multiverse.client.ClientMultiverseCache;
import com.tva.multiverse.data.TimelineBranch;
import com.tva.multiverse.network.BindTrackerPayload;
import com.tva.multiverse.network.ModNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Карта линий времени и досье выбранной ветки. */
public final class TimelineProjectorScreen extends Screen {

    private static final int BG = 0xE61A110B;
    private static final int FRAME = 0xFFFF6A00;
    private static final int TITLE = 0xFFFF8C00;
    private static final int CREAM = 0xFFF5DEB3;
    private static final int RED = 0xFFFF2A2A;

    public TimelineProjectorScreen() {
        super(Component.literal("ГОЛОГРАФИЧЕСКИЙ ПРОЕКТОР УВИ"));
    }

    @Override
    protected void init() {
        int y = height - 110;
        addRenderableWidget(new TvaButton(16, y, 230, 22,
                Component.literal("НАЗНАЧИТЬ ЦЕЛЬ НА ТРЕКЕР"), button -> bindTracker()));
        addRenderableWidget(new TvaButton(16, y + 28, 230, 22,
                Component.literal("ЗАГРУЗИТЬ КООРДИНАТЫ В ТЕМПАД"), button -> loadToTemPad()));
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
        drawTimelineMap(graphics);
        drawDossier(graphics);
    }

    private void drawTimelineMap(GuiGraphics graphics) {
        int centerY = 92;
        graphics.fill(20, centerY - 1, width - 20, centerY + 1, 0xFFFFF0C0);
        List<TimelineBranch> branches = ClientMultiverseCache.getBranches();
        long time = System.currentTimeMillis() / 200L;
        for (int i = 0; i < Math.min(branches.size(), 6); i++) {
            TimelineBranch branch = branches.get(i);
            float instability = branch.instabilityLevel();
            boolean danger = instability > 75.0F;
            int color = danger ? ((time % 2L == 0L) ? RED : 0x80FF2A2A) : FRAME;
            int startX = width / 2;
            int endX = Math.min(width - 30, startX + 70 + i * 22);
            int direction = (i % 2 == 0) ? -1 : 1;
            int endY = centerY + direction * (30 + (int) (instability * 0.4F));
            for (int step = 0; step <= 20; step++) {
                float t = step / 20.0F;
                int x = (int) (startX + (endX - startX) * t);
                float curve = t * t * (3 - 2 * t);
                int y = (int) (centerY + (endY - centerY) * curve);
                graphics.fill(x, y, x + 2, y + 2, color);
            }
            graphics.fill(endX - 1, endY - 1, endX + 3, endY + 3, danger ? RED : TITLE);
            graphics.drawString(font, String.valueOf((int) instability) + "%", endX + 5, endY - 5, color);
        }
        graphics.drawString(font, "СВЯЩЕННАЯ ЛИНИЯ ВРЕМЕНИ", width - 180, centerY - 14, CREAM);
    }

    private void drawDossier(GuiGraphics graphics) {
        int y = height - 190;
        graphics.drawString(font, "ДОСЬЕ ВЕТКИ", 16, y - 16, TITLE);
        TimelineBranch branch = ClientMultiverseCache.getSelectedBranch();
        if (branch == null) {
            graphics.drawString(font, "Ветка не выбрана", 16, y, CREAM);
            return;
        }
        graphics.drawString(font, "ID: " + branch.branchId(), 16, y, CREAM);
        graphics.drawString(font, "Нарушитель: " + branch.variantName(), 16, y + 14, TITLE);
        graphics.drawString(font, "Причина: " + branch.nexusReason(), 16, y + 28, CREAM);
        graphics.drawString(font, "Координаты: " + branch.nexusOrigin().getX() + ", "
                + branch.nexusOrigin().getY() + ", " + branch.nexusOrigin().getZ(), 16, y + 42, CREAM);
        graphics.drawString(font, "Нестабильность: " + String.format("%.1f%%", branch.instabilityLevel()),
                16, y + 56, branch.isCritical() ? RED : TITLE);
    }

    private void bindTracker() {
        TimelineBranch branch = ClientMultiverseCache.getSelectedBranch();
        if (branch != null) {
            ModNetworking.sendToServer(new BindTrackerPayload(branch.variantPlayerId(),
                    net.minecraft.resources.ResourceLocation.parse(branch.dimensionName()), branch.nexusOrigin()));
        }
        Minecraft.getInstance().setScreen(null);
    }

    private void loadToTemPad() {
        bindTracker(); // сервер записывает координаты и в Трекер, и в Темпад
    }
}
