package com.tva.multiverse.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tva.multiverse.blockentity.TimelineProjectorBlockEntity;
import com.tva.multiverse.client.ClientMultiverseCache;
import com.tva.multiverse.data.TimelineBranch;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.List;

/** 3D-голограмма линий времени: объёмные лучи, видные со всех сторон. */
public final class TimelineProjectorRenderer implements BlockEntityRenderer<TimelineProjectorBlockEntity> {

    private static final ResourceLocation WHITE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/misc/white.png");

    public TimelineProjectorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TimelineProjectorBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5, 1.6, 0.5);

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucentEmissive(WHITE_TEXTURE));
        Matrix4f matrix = poseStack.last().pose();

        // Sacred Timeline: ореол и сердцевина.
        draw3DBeam(consumer, matrix, new Vec3(-1.6, 0, 0), new Vec3(1.6, 0, 0), 0.08F, 255, 110, 0, 160);
        draw3DBeam(consumer, matrix, new Vec3(-1.6, 0, 0), new Vec3(1.6, 0, 0), 0.03F, 255, 240, 180, 255);

        List<TimelineBranch> branches = ClientMultiverseCache.getActiveBranches();
        int limit = Math.min(branches.size(), 6);
        for (int i = 0; i < limit; i++) {
            TimelineBranch branch = branches.get(i);
            float startX = -1.0F + (i * 0.45F) % 1.8F;
            float dirY = (i % 2 == 0) ? 1.0F : -1.0F;
            float dirZ = ((i / 2) % 2 == 0) ? 0.25F : -0.25F;
            float heightOffset = 0.35F + branch.instabilityLevel() / 100.0F * 0.55F;

            Vec3 pStart = new Vec3(startX, 0, 0);
            Vec3 pMid = new Vec3(startX + 0.35F, dirY * heightOffset, dirZ);
            Vec3 pEnd = new Vec3(Math.min(1.6F, startX + 0.95F), dirY * heightOffset, dirZ);

            boolean critical = branch.instabilityLevel() > 75.0F;
            int r = 255;
            int g = critical ? 35 : 130;
            int b = critical ? 35 : 0;

            draw3DBeam(consumer, matrix, pStart, pMid, 0.055F, r, g, b, 170);
            draw3DBeam(consumer, matrix, pMid, pEnd, 0.055F, r, g, b, 170);
            draw3DBeam(consumer, matrix, pStart, pMid, 0.022F, 255, 250, 210, 255);
            draw3DBeam(consumer, matrix, pMid, pEnd, 0.022F, 255, 250, 210, 255);
        }
        poseStack.popPose();
    }

    /** Голограмма шире блока — расширяем область отрисовки. */
    @Override
    public AABB getRenderBoundingBox(TimelineProjectorBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(3.0);
    }

    private static void draw3DBeam(VertexConsumer consumer, Matrix4f matrix, Vec3 start, Vec3 end,
                                   float thickness, int r, int g, int b, int a) {
        float half = thickness * 0.5F;
        int light = LightTexture.FULL_BRIGHT;
        int overlay = OverlayTexture.NO_OVERLAY;
        float sx = (float) start.x, sy = (float) start.y, sz = (float) start.z;
        float ex = (float) end.x, ey = (float) end.y, ez = (float) end.z;

        // Горизонтальная плоскость.
        addDoubleSidedQuad(consumer, matrix, sx, sy, sz - half, ex, ey, ez - half,
                ex, ey, ez + half, sx, sy, sz + half, r, g, b, a, light, overlay);
        // Вертикальная плоскость.
        addDoubleSidedQuad(consumer, matrix, sx, sy - half, sz, ex, ey - half, ez,
                ex, ey + half, ez, sx, sy + half, sz, r, g, b, a, light, overlay);
    }

    private static void addDoubleSidedQuad(VertexConsumer consumer, Matrix4f matrix,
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

        consumer.addVertex(matrix, x4, y4, z4).setColor(r, g, b, a).setUv(0.0F, 0.0F)
                .setOverlay(overlay).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
        consumer.addVertex(matrix, x3, y3, z3).setColor(r, g, b, a).setUv(1.0F, 0.0F)
                .setOverlay(overlay).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
        consumer.addVertex(matrix, x2, y2, z2).setColor(r, g, b, a).setUv(1.0F, 1.0F)
                .setOverlay(overlay).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
        consumer.addVertex(matrix, x1, y1, z1).setColor(r, g, b, a).setUv(0.0F, 1.0F)
                .setOverlay(overlay).setLight(light).setNormal(0.0F, -1.0F, 0.0F);
    }
}
