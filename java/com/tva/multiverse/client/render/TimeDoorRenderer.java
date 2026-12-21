package com.tva.multiverse.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tva.multiverse.entities.TimeDoorEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/** Полупрозрачное светящееся полотно + золотая 3D-рамка двери. */
public final class TimeDoorRenderer extends EntityRenderer<TimeDoorEntity> {

    private static final ResourceLocation WHITE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/misc/white.png");

    public TimeDoorRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(TimeDoorEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));

        float age = entity.getLifeTicks() + partialTick;
        float maxLife = entity.getMaxLife();
        float scaleX = 1.0F;
        if (age < 10.0F) {
            scaleX = age / 10.0F;
        } else if (age > maxLife - 10.0F) {
            scaleX = Math.max(0.0F, (maxLife - age) / 10.0F);
        }

        float halfW = 0.65F * scaleX;
        float height = 2.4F;
        float depth = 0.07F;
        float border = 0.08F * scaleX;
        if (halfW <= border) {
            poseStack.popPose();
            return;
        }

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(WHITE_TEXTURE));
        Matrix4f matrix = poseStack.last().pose();

        // Полотно.
        drawBox(consumer, matrix, -halfW + border, border, -0.01F, halfW - border, height - border, 0.01F,
                255, 106, 0, 145);
        // Рамка.
        drawBox(consumer, matrix, -halfW, 0.0F, -depth, -halfW + border, height, depth, 255, 210, 60, 240);
        drawBox(consumer, matrix, halfW - border, 0.0F, -depth, halfW, height, depth, 255, 210, 60, 240);
        drawBox(consumer, matrix, -halfW, height - border, -depth, halfW, height, depth, 255, 210, 60, 240);
        drawBox(consumer, matrix, -halfW, 0.0F, -depth, halfW, border, depth, 255, 210, 60, 240);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private static void drawBox(VertexConsumer consumer, Matrix4f matrix,
                                float x1, float y1, float z1, float x2, float y2, float z2,
                                int r, int g, int b, int a) {
        int light = LightTexture.FULL_BRIGHT;
        int overlay = OverlayTexture.NO_OVERLAY;
        addQuad(consumer, matrix, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, r, g, b, a, light, overlay);
        addQuad(consumer, matrix, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, r, g, b, a, light, overlay);
        addQuad(consumer, matrix, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, r, g, b, a, light, overlay);
        addQuad(consumer, matrix, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, r, g, b, a, light, overlay);
        addQuad(consumer, matrix, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, r, g, b, a, light, overlay);
        addQuad(consumer, matrix, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, a, light, overlay);
    }

    private static void addQuad(VertexConsumer consumer, Matrix4f matrix,
                                float x1, float y1, float z1, float x2, float y2, float z2,
                                float x3, float y3, float z3, float x4, float y4, float z4,
                                int r, int g, int b, int a, int light, int overlay) {
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a).setUv(0.0F, 1.0F)
                .setOverlay(overlay).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a).setUv(1.0F, 1.0F)
                .setOverlay(overlay).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, x3, y3, z3).setColor(r, g, b, a).setUv(1.0F, 0.0F)
                .setOverlay(overlay).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
        consumer.addVertex(matrix, x4, y4, z4).setColor(r, g, b, a).setUv(0.0F, 0.0F)
                .setOverlay(overlay).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(TimeDoorEntity entity) {
        return WHITE_TEXTURE;
    }
}
