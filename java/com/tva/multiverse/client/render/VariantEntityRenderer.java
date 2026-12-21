package com.tva.multiverse.client.render;

import com.mojang.authlib.GameProfile;
import com.tva.multiverse.entities.VariantEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

/** Рендер Варианта со скином оригинального игрока. */
public final class VariantEntityRenderer extends HumanoidMobRenderer<VariantEntity, PlayerModel<VariantEntity>> {

    public VariantEntityRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(VariantEntity entity) {
        UUID uuid = entity.getOriginalUuid().orElseGet(UUID::randomUUID);
        GameProfile profile = new GameProfile(uuid, entity.getOriginalName());
        PlayerSkin skin = Minecraft.getInstance().getSkinManager().getInsecureSkin(profile);
        return skin == null ? DefaultPlayerSkin.get(uuid).texture() : skin.texture();
    }
}
