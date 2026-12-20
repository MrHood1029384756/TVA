package com.multiversetva.client;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.item.VariantTrackerItem;
import com.multiversetva.network.ClientMultiverseCache;
import com.multiversetva.nexus.TimelineBranch;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * HUD-слой Трекера Варианта: пока Трекер в руке (или в левой руке),
 * отображает целевое измерение, точную дистанцию до Варианта и стрелку
 * направления (вращается к цели).
 */
public class TrackerHudLayer implements LayeredDraw.Layer {

    private static final int COLOR_ORANGE = 0xFFFF8C00;
    private static final int COLOR_WHITE = 0xFFFFFFFF;
    private static final int COLOR_BG = 0x88101018;

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui) {
            return;
        }

        // Трекер в основной или левой руке
        ItemStack tracker = null;
        if (player.getMainHandItem().getItem() instanceof VariantTrackerItem) {
            tracker = player.getMainHandItem();
        } else if (player.getOffhandItem().getItem() instanceof VariantTrackerItem) {
            tracker = player.getOffhandItem();
        }
        if (tracker == null) {
            return;
        }

        var tracked = VariantTrackerItem.getTracked(tracker);
        if (tracked == null) {
            graphics.fill(6, 6, 130, 34, COLOR_BG);
            graphics.drawString(minecraft.font,
                    Component.translatable("hud.multiversetva.tracker.no_target"), 12, 12, 0xFF888888, false);
            return;
        }

        // Свежая позиция из кэша синхронизации мультивселенной
        TimelineBranch branch = tracked.uuid() == null ? null : ClientMultiverseCache.findByVariant(tracked.uuid());
        var targetPos = branch != null ? branch.lastSeenPos() : net.minecraft.core.BlockPos.of(tracked.packedPos());
        String dimension = branch != null ? branch.lastSeenDimension() : tracked.dimension();

        // Дистанция (в текущем измерении; в другом — «?»-дистанция неизвестна)
        String distanceText;
        boolean sameDimension = player.level().dimension().location().toString().equals(dimension);
        if (sameDimension) {
            double distance = Math.sqrt(player.distanceToSqr(
                    targetPos.getX() + 0.5D, targetPos.getY() + 0.5D, targetPos.getZ() + 0.5D));
            distanceText = String.format("%.0f m", distance);
        } else {
            distanceText = Component.translatable("hud.multiversetva.tracker.other_dimension").getString();
        }

        // Панель HUD
        int x = 6, y = 6, w = 150, h = 46;
        graphics.fill(x, y, x + w, y + h, COLOR_BG);
        graphics.drawString(minecraft.font,
                Component.translatable("hud.multiversetva.tracker.target", tracked.variantName()),
                x + 6, y + 5, COLOR_ORANGE, false);
        graphics.drawString(minecraft.font,
                Component.translatable("hud.multiversetva.tracker.dimension", dimension),
                x + 6, y + 17, COLOR_WHITE, false);
        graphics.drawString(minecraft.font,
                Component.translatable("hud.multiversetva.tracker.distance", distanceText),
                x + 6, y + 29, COLOR_WHITE, false);

        // Стрелка направления (только в том же измерении)
        if (sameDimension) {
            double dx = (targetPos.getX() + 0.5D) - player.getX();
            double dz = (targetPos.getZ() + 0.5D) - player.getZ();
            float screenAngle = (float) Math.toDegrees(Math.atan2(dz, dx));
            float rotation = 90.0F - screenAngle + player.getYRot();

            graphics.pose().pushPose();
            graphics.pose().translate(x + w - 22, y + h / 2.0F, 0);
            graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(Mth.wrapDegrees(rotation)));
            graphics.drawCenteredString(minecraft.font, "➤", 0, -4, COLOR_ORANGE);
            graphics.pose().popPose();
        }
    }

    public static ResourceLocation id() {
        return ResourceLocation.fromNamespaceAndPath(MultiverseTvaMod.MODID, "tracker_hud");
    }
}
