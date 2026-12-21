package com.tva.multiverse.client.gui;

import com.tva.multiverse.Constants;
import com.tva.multiverse.client.ClientMultiverseCache;
import com.tva.multiverse.data.TimelineBranch;
import com.tva.multiverse.items.AgentTemPadItem;
import com.tva.multiverse.network.ModNetworking;
import com.tva.multiverse.network.OpenTimeDoorPayload;
import com.tva.multiverse.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Темпад Агента: список измерений, координаты и открытие Временной Двери. */
public class AgentTemPadScreen extends Screen {

    protected static final int BG = 0xE61A110B;
    protected static final int FRAME = 0xFFFF6A00;
    protected static final int TITLE = 0xFFFF8C00;
    protected static final int CREAM = 0xFFF5DEB3;
    protected static final int RED = 0xFFFF2A2A;

    protected final boolean infinite;
    protected BranchList branchList;
    protected int listHeight;
    protected EditBox xField;
    protected EditBox yField;
    protected EditBox zField;

    public AgentTemPadScreen() {
        this(false);
    }

    public AgentTemPadScreen(boolean infinite) {
        super(Component.literal(infinite ? "ТЕМПАД: ТОТ, КТО ОСТАЁТСЯ" : "ТЕМПАД АГЕНТА УВИ"));
        this.infinite = infinite;
    }

    @Override
    protected void init() {
        int listWidth = Math.min(230, width / 3);
        listHeight = height - 70;
        branchList = new BranchList(minecraft, listWidth, listHeight, 32, 24);
        branchList.setPosition(14, 32);
        addRenderableWidget(branchList);

        branchList.add(new BranchEntry("СВЯЩЕННАЯ ЛИНИЯ ВРЕМЕНИ", "minecraft:overworld",
                Constants.SACRED_TIMELINE.toString(), BlockPos.ZERO, null));
        branchList.add(new BranchEntry("ШТАБ-КВАРТИРА УВИ", "multiverse_tva:tva",
                "multiverse_tva:tva", new BlockPos(0, 100, 0), null));
        for (TimelineBranch branch : ClientMultiverseCache.getBranches()) {
            branchList.add(new BranchEntry(branch.variantName() + " — " + branch.dimensionName(),
                    branch.nexusReason(), branch.dimensionName(), branch.nexusOrigin(), branch.branchId()));
        }

        int right = width - listWidth - 28;
        xField = new EditBox(font, right, 60, 70, 18, Component.literal("X"));
        yField = new EditBox(font, right + 78, 60, 70, 18, Component.literal("Y"));
        zField = new EditBox(font, right + 156, 60, 70, 18, Component.literal("Z"));
        xField.setMaxLength(8);
        yField.setMaxLength(8);
        zField.setMaxLength(8);
        xField.setFilter(s -> s.isEmpty() || s.matches("-?\\d+"));
        yField.setFilter(s -> s.isEmpty() || s.matches("-?\\d+"));
        zField.setFilter(s -> s.isEmpty() || s.matches("-?\\d+"));
        fillCoords(ClientMultiverseCache.getSelectedPos());
        if (minecraft.player != null) {
            ItemStack held = minecraft.player.getItemInHand(InteractionHand.MAIN_HAND);
            ModDataComponents.TemPadTarget saved = held.get(ModDataComponents.TEMPAD_TARGET.get());
            if (saved != null) {
                ClientMultiverseCache.setSelectedDimension(saved.dimension().toString());
                fillCoords(saved.pos());
            }
        }
        addRenderableWidget(xField);
        addRenderableWidget(yField);
        addRenderableWidget(zField);

        addRenderableWidget(new TvaButton(right, 96, 226, 24,
                Component.literal("ОТКРЫТЬ ВРЕМЕННУЮ ДВЕРЬ"), button -> openDoor()));
    }

    protected void fillCoords(BlockPos pos) {
        xField.setValue(String.valueOf(pos.getX()));
        yField.setValue(String.valueOf(pos.getY()));
        zField.setValue(String.valueOf(pos.getZ()));
    }

    protected void openDoor() {
        BlockPos pos = readPos();
        ClientMultiverseCache.setSelectedPos(pos);
        ModNetworking.sendToServer(new OpenTimeDoorPayload(
                ResourceLocation.parse(ClientMultiverseCache.getSelectedDimension()), pos));
        Minecraft.getInstance().setScreen(null);
    }

    protected BlockPos readPos() {
        try {
            return new BlockPos(Integer.parseInt(xField.getValue()),
                    Integer.parseInt(yField.getValue()), Integer.parseInt(zField.getValue()));
        } catch (NumberFormatException e) {
            return ClientMultiverseCache.getSelectedPos();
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
        graphics.drawString(font, getTitle(), 16, 14, TITLE);
        graphics.renderOutline(12, 30, branchList.getWidth(), listHeight, FRAME);
        graphics.drawString(font, "КООРДИНАТЫ ЦЕЛИ", width - branchList.getWidth() - 40, 42, TITLE);
        drawEnergy(graphics);
    }

    protected void drawEnergy(GuiGraphics graphics) {
        int right = width - branchList.getWidth() - 28;
        graphics.drawString(font, "ЭНЕРГИЯ ТЕМПАДА", right, 132, TITLE);
        if (infinite) {
            graphics.drawString(font, "БЕСКОНЕЧНО [ЦИТАДЕЛЬ]", right, 147, CREAM);
            return;
        }
        ItemStack stack = Minecraft.getInstance().player == null ? ItemStack.EMPTY
                : Minecraft.getInstance().player.getItemInHand(InteractionHand.MAIN_HAND);
        int energy = stack.getItem() instanceof AgentTemPadItem agent ? agent.getEnergy(stack)
                : Constants.AGENT_TEMPAD_MAX_ENERGY;
        for (int i = 0; i < 10; i++) {
            int color = i < energy / 10 ? FRAME : 0x55402000;
            graphics.fill(right + i * 22, 148, right + i * 22 + 18, 158, color);
        }
        graphics.drawString(font, energy + " / " + Constants.AGENT_TEMPAD_MAX_ENERGY, right, 162, CREAM);
    }

    private final class BranchList extends ObjectSelectionList<BranchEntry> {
        private BranchList(Minecraft mc, int listWidth, int listHeight, int y, int itemHeight) {
            super(mc, listWidth, listHeight, y, itemHeight);
        }

        private int add(BranchEntry entry) {
            return super.addEntry(entry);
        }
    }

    private final class BranchEntry extends ObjectSelectionList.Entry<BranchEntry> {
        private final String label;
        private final String description;
        private final String dimension;
        private final BlockPos pos;
        private final java.util.UUID branchId;

        private BranchEntry(String label, String description, String dimension, BlockPos pos,
                            java.util.UUID branchId) {
            this.label = label;
            this.description = description;
            this.dimension = dimension;
            this.pos = pos;
            this.branchId = branchId;
        }

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height,
                           int mouseX, int mouseY, boolean hovering, float partialTick) {
            boolean selected = branchList.getSelected() == this;
            int color = label.contains("ВРЕМЕНИ") ? FRAME : (selected ? TITLE : CREAM);
            graphics.drawString(font, label, left + 6, top + 2, color, false);
            graphics.drawString(font, description, left + 6, top + 12, selected ? CREAM : 0xFF9E8B70, false);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            branchList.setSelected(this);
            ClientMultiverseCache.setSelectedDimension(dimension);
            ClientMultiverseCache.setSelectedPos(pos);
            fillCoords(pos);
            return true;
        }

        @Override
        public Component getNarration() {
            return Component.literal(label);
        }
    }
}
