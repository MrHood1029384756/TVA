package com.tva.multiverse.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tva.multiverse.blockentity.TvaMonitorBlockEntity;
import com.tva.multiverse.blocks.TvaMonitorBlock;
import com.tva.multiverse.client.ClientMultiverseCache;
import com.tva.multiverse.data.TimelineBranch;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

import java.util.List;

/** Экран монитора УВИ: тёмная панель, Sacred Timeline и толстые ответвления. */
public final class TvaMonitorRenderer implements BlockEntityRenderer<TvaMonitorBlockEntity> {

    private static final ResourceLocation WHITE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/misc/white.png");

    public TvaMonitorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TvaMonitorBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        Direction facing = blockEntity.getBlockState().getValue(TvaMonitorBlock.FACING);
        poseStack.translate(0.5, 0.5, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        poseStack.translate(-0.5, -0.5, 0.506);

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(WHITE_TEXTURE));
        Matrix4f matrix = poseStack.last().pose();

        // Тёмный фон экрана.
        drawQuad2D(consumer, matrix, 0.12F, 0.22F, 0.88F, 0.88F, 0.0F, 22, 12, 6, 245);

        // Sacred Timeline: ореол + белая сердцевина.
        drawThickLine2D(consumer, matrix, 0.15F, 0.55F, 0.85F, 0.55F, 0.045F, 0.002F, 255, 115, 0, 220);
        drawThickLine2D(consumer, matrix, 0.15F, 0.55F, 0.85F, 0.55F, 0.018F, 0.003F, 255, 245, 200, 255);

        List<TimelineBranch> branches = ClientMultiverseCache.getActiveBranches();
        int limit = Math.min(branches.size(), 6);
        for (int i = 0; i < limit; i++) {
            TimelineBranch branch = branches.get(i);
            float startX = 0.24F + (i * 0.14F) % 0.45F;
            float startY = 0.55F;
            float dirY = (i % 2 == 0) ? 1.0F : -1.0F;
            float offset = 0.12F + branch.instabilityLevel() / 100.0F * 0.18F;
            float midX = startX + 0.08F;
            float endX = Math.min(0.84F, startX + 0.24F);
            float endY = startY + dirY * offset;

            boolean critical = branch.instabilityLevel() > 75.0F;
            int r = 255;
            int g = critical ? 30 : 140;
            int b = critical ? 30 : 0;

            drawThickLine2D(consumer, matrix, startX, startY, midX, endY, 0.032F, 0.004F, r, g, b, 230);
            drawThickLine2D(consumer, matrix, midX, endY, endX, endY, 0.032F, 0.004F, r, g, b, 230);
            drawThickLine2D(consumer, matrix, startX, startY, midX, endY, 0.012F, 0.005F, 255, 250, 220, 255);
            drawThickLine2D(consumer, matrix, midX, endY, endX, endY, 0.012F, 0.005F, 255, 250, 220, 255);
        }
        poseStack.popPose();
    }

    private static void drawThickLine2D(VertexConsumer consumer, Matrix4f matrix,
                                        float x1, float y1, float x2, float y2,
                                        float thickness, float z, int r, int g, int b, int a) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 0.0001F) {
            return;
        }
        float nx = (-dy / len) * (thickness * 0.5F);
        float ny = (dx / len) * (thickness * 0.5F);
        int light = LightTexture.FULL_BRIGHT;
        int overlay = OverlayTexture.NO_OVERLAY;

        quad(consumer, matrix, x1 - nx, y1 - ny, x2 - nx, y2 - ny, x2 + nx, y2 + ny, x1 + nx, y1 + ny,
                z, r, g, b, a, light, overlay, 0.0F, 0.0F);
    }

    private static void drawQuad2D(VertexConsumer consumer, Matrix4f matrix,
                                   float x1, float y1, float x2, float y2, float z,
                                   int r, int g, int b, int a) {
        quad(consumer, matrix, x1, y1, x2, y1, x2, y2, x1, y2,
                z, r, g, b, a, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.0F, 0.0F);
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix,
                             float x1, float y1, float x2, float y2, float x3, float y3, float x4, float y4,
                             float z, int r, int g, int b, int a, int light, int overlay,
                             float nx, float ny) {
        consumer.addVertex(matrix, x1, y1, z).setColor(r, g, b, a).setUv(0.0F, 1.0F)
                .setOverlay(overlay).setLight(light).setNormal(nx, ny, 1.0F);
        consumer.addVertex(matrix, x2, y2, z).setColor(r, g, b, a).setUv(1.0F, 1.0F)
                .setOverlay(overlay).setLight(light).setNormal(nx, ny, 1.0F);
        consumer.addVertex(matrix, x3, y3, z).setColor(r, g, b, a).setUv(1.0F, 0.0F)
                .setOverlay(overlay).setLight(light).setNormal(nx, ny, 1.0F);
        consumer.addVertex(matrix, x4, y4, z).setColor(r, g, b, a).setUv(0.0F, 0.0F)
                .setOverlay(overlay).setLight(light).setNormal(nx, ny, 1.0F);
    }
}
