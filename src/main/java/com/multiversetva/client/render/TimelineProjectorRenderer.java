package com.multiversetva.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.multiversetva.block.entity.TimelineProjectorBlockEntity;
import com.multiversetva.network.ClientMultiverseCache;
import com.multiversetva.nexus.TimelineBranch;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/**
 * BlockEntityRenderer голографического проектора линий времени.
 *
 * <p>Над блоком (1.5–2.5 блока) рисует светящуюся 3D-голограмму через
 * {@link RenderType#lines()}: центральная оранжево-белая линия — Священная
 * линия времени; по каждой активной ветке от центра отходит изогнутая линия.
 * При нестабильности &gt; 80% линия становится красной и мигает; на
 * «Красной черте» (100%) мигание максимально частое.</p>
 */
public class TimelineProjectorRenderer implements BlockEntityRenderer<TimelineProjectorBlockEntity> {

    private static final int CURVE_SEGMENTS = 14;
    private static final float SACRED_LINE_HALF_LENGTH = 2.2F;
    private static final float SACRED_LINE_HEIGHT = 0.7F; // над верхом блока (итог ~1.7)

    @Override
    public void render(TimelineProjectorBlockEntity be, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Level level = be.getLevel();
        if (level == null) {
            return;
        }
        float time = level.getGameTime() + partialTick;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D); // центр блока
        VertexConsumer lines = bufferSource.getBuffer(RenderType.lines());

        // ---- Священная линия времени: оранжево-белая прямая вдоль X ----
        float sacredPulse = 0.85F + 0.15F * Mth.sin(time * 0.08F);
        drawLine(poseStack, lines,
                -SACRED_LINE_HALF_LENGTH, SACRED_LINE_HEIGHT, 0.0F,
                SACRED_LINE_HALF_LENGTH, SACRED_LINE_HEIGHT, 0.0F,
                1.0F, 0.8F, 0.45F, sacredPulse);

        // ---- Ветвления: изогнутые линии от центральной ----
        int index = 0;
        for (TimelineBranch branch : ClientMultiverseCache.getBranches()) {
            drawBranch(poseStack, lines, branch, index++, time);
        }

        poseStack.popPose();
    }

    private void drawBranch(PoseStack pose, VertexConsumer lines, TimelineBranch branch, int index, float time) {
        boolean danger = branch.isDangerous();
        boolean redLine = branch.reachedRedLine();

        // Цвет: фиолетовая ветка / красная мигающая при опасности
        float r, g, b;
        if (danger) {
            // Мигание: частота растёт ближе к Красной черте
            float speed = redLine ? 0.9F : 0.35F;
            float alpha = 0.25F + 0.75F * Math.abs(Mth.sin(time * speed));
            r = 1.0F;
            g = redLine ? 0.05F : 0.15F;
            b = 0.1F;
            drawBranchCurve(pose, lines, branch, index, r, g, b, alpha);
        } else {
            float pulse = 0.7F + 0.3F * Mth.sin(time * 0.15F + index);
            drawBranchCurve(pose, lines, branch, index, 0.62F, 0.3F, 1.0F, pulse);
        }
    }

    /** Изогнутая линия ветвления: параметрическая кривая от центральной линии вверх/в сторону. */
    private void drawBranchCurve(PoseStack pose, VertexConsumer lines, TimelineBranch branch,
                                 int index, float r, float g, float b, float alpha) {
        // Стабильное направление по хэшу UUID ветки
        float angle = (Mth.abs(branch.branchId().hashCode()) % 360) * Mth.DEG_TO_RAD;
        float instability = branch.instabilityLevel();

        float prevX = 0.0F;
        float prevY = SACRED_LINE_HEIGHT;
        float prevZ = 0.0F;

        for (int s = 1; s <= CURVE_SEGMENTS; s++) {
            float t = s / (float) CURVE_SEGMENTS;
            float radius = t * (1.6F + instability / 100.0F * 0.8F);
            // Высота растёт с нестабильностью: 1.5–2.5 блока над блоком
            float y = SACRED_LINE_HEIGHT + t * (0.8F + instability / 100.0F * 1.0F)
                    + Mth.sin(t * Mth.PI) * 0.25F;
            float x = Mth.cos(angle) * radius;
            float z = Mth.sin(angle) * radius;

            drawLine(pose, lines, prevX, prevY, prevZ, x, y, z, r, g, b, alpha);
            prevX = x;
            prevY = y;
            prevZ = z;
        }

        // Узел на конце ветки (мерцающая точка выше линии)
        float nodePulse = 0.5F + 0.5F * Mth.sin(time * 0.5F + index);
        drawLine(pose, lines, prevX, prevY, prevZ, prevX, prevY + 0.08F + 0.04F * nodePulse, prevZ,
                r, g, b, alpha);
    }

    private static void drawLine(PoseStack pose, VertexConsumer vc,
                                 float x1, float y1, float z1, float x2, float y2, float z2,
                                 float r, float g, float b, float a) {
        vc.addVertex(pose.last(), x1, y1, z1).setColor(r, g, b, a).setNormal(pose.last(), 0.0F, 1.0F, 0.0F);
        vc.addVertex(pose.last(), x2, y2, z2).setColor(r, g, b, a).setNormal(pose.last(), 0.0F, 1.0F, 0.0F);
    }
}
