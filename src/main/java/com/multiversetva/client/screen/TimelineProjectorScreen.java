package com.multiversetva.client.screen;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.network.ClientMultiverseCache;
import com.multiversetva.network.ProjectorTrackPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.NetworkManager;

import java.util.List;

/**
 * GUI-карта мультивселенной (открывается ПКМ по проектору линий времени).
 *
 * <p>Показывает все активные ветки: ник Варианта, причину разветвления,
 * шкалу приближения к «Красной черте» и координаты нарушителя в реальном
 * времени. Кнопка «Передать данные на Темпад/Трекер» привязывает Трекер
 * агента к выбранной ветке.</p>
 */
public class TimelineProjectorScreen extends Screen {

    private static final int MAX_ROWS = 6;
    private static final int COLOR_ORANGE = 0xFFFF8C00;
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_RED = 0xFFFF3333;

    public static void open() {
        Minecraft.getInstance().setScreen(new TimelineProjectorScreen());
    }

    public TimelineProjectorScreen() {
        super(Component.translatable("gui.multiversetva.timeline_projector.title"));
    }

    @Override
    protected void init() {
        List<com.multiversetva.nexus.TimelineBranch> branches = ClientMultiverseCache.getBranches();
        int rows = Math.min(branches.size(), MAX_ROWS);
        for (int i = 0; i < rows; i++) {
            var branch = branches.get(i);
            int rowY = 52 + i * 24;
            addRenderableWidget(Button.builder(
                            Component.translatable("gui.multiversetva.timeline_projector.track"),
                            button -> NetworkManager.sendToServer(new ProjectorTrackPayload(branch.branchId().toString())))
                    .bounds(this.width / 2 + 88, rowY, 72, 18)
                    .build());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        // Заголовок
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 16, COLOR_ORANGE);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.multiversetva.timeline_projector.subtitle"),
                this.width / 2, 30, 0xFFAAAAAA);

        List<com.multiversetva.nexus.TimelineBranch> branches = ClientMultiverseCache.getBranches();
        if (branches.isEmpty()) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("gui.multiversetva.timeline_projector.empty"),
                    this.width / 2, 70, 0xFF888888);
            return;
        }

        for (int i = 0; i < Math.min(branches.size(), MAX_ROWS); i++) {
            var branch = branches.get(i);
            int rowY = 52 + i * 24;
            int color = branch.isDangerous() ? COLOR_RED : COLOR_WHITE;

            // Вариант + причина
            graphics.drawString(this.font,
                    Component.translatable("gui.multiversetva.timeline_projector.row",
                            branch.variantName(), branch.nexusReason()),
                    this.width / 2 - 160, rowY + 5, color, false);

            // Координаты Варианта (реальное время — из кэша синхронизации)
            graphics.drawString(this.font,
                    Component.translatable("gui.multiversetva.timeline_projector.pos",
                            branch.lastSeenPos().getX(), branch.lastSeenPos().getY(),
                            branch.lastSeenPos().getZ()),
                    this.width / 2 - 160, rowY + 14, 0xFFCCCCCC, false);

            // Шкала приближения к «Красной черте»
            int barX = this.width / 2 - 10;
            int barW = 90;
            int barH = 6;
            graphics.fill(barX, rowY + 8, barX + barW, rowY + 8 + barH, 0xFF222222);
            int fillW = (int) (barW * Math.min(branch.instabilityLevel(), 100.0F) / 100.0F);
            int fill = branch.reachedRedLine() ? 0xFFFF0000
                    : branch.isDangerous() ? 0xFFFF5533 : 0xFFAA55FF;
            graphics.fill(barX, rowY + 8, barX + fillW, rowY + 8 + barH, fill);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
