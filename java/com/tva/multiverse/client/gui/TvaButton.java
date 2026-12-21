package com.tva.multiverse.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Кнопка в стиле ретро-компьютеров УВИ: оранжевая рамка, заливка при наведении. */
public class TvaButton extends Button {

    public static final int FRAME = 0xFFFF6A00;
    public static final int BACKGROUND = 0xE61A110B;
    public static final int HOVER = 0x80FF6A00;
    public static final int DANGER = 0xFFFF2A2A;
    public static final int TEXT = 0xFFFF8C00;
    public static final int CREAM = 0xFFF5DEB3;

    private final boolean danger;

    public TvaButton(int x, int y, int width, int height, Component message, OnPress onPress) {
        this(x, y, width, height, message, onPress, false);
    }

    public TvaButton(int x, int y, int width, int height, Component message, OnPress onPress, boolean danger) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.danger = danger;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int fill = isHovered() ? HOVER : BACKGROUND;
        graphics.fill(getX(), getY(), getX() + width, getY() + height, fill);
        graphics.renderOutline(getX(), getY(), width, height, danger ? DANGER : FRAME);
        graphics.drawString(Minecraft.getInstance().font, getMessage(),
                getX() + 6, getY() + (height - 8) / 2, danger ? DANGER : TEXT, false);
    }
}
