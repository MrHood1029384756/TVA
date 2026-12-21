package com.tva.multiverse.world;

import com.tva.multiverse.Constants;
import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.data.MultiverseSavedData;
import com.tva.multiverse.data.TimelineBranch;
import com.tva.multiverse.entities.VariantEntity;
import com.tva.multiverse.registry.ModEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** При первом входе в ветвь материализует NPC-Варианта с экипировкой текущей стадии. */
@EventBusSubscriber(modid = MultiverseTVA.MODID)
public final class VariantMaterializer {

    private VariantMaterializer() {
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        String dimName = event.getTo().location().toString();
        if (!event.getTo().location().getPath().startsWith(Constants.BRANCH_PREFIX)) {
            return;
        }

        MultiverseSavedData data = MultiverseSavedData.getOrCreate(player.server.overworld());
        TimelineBranch branch = data.getBranchByDimension(dimName);
        if (branch == null || branch.isVariantSpawned()) {
            return;
        }
        ServerLevel level = player.server.getLevel(event.getTo());
        if (level == null) {
            return;
        }

        BlockPos origin = branch.nexusOrigin();
        BlockPos spawn = origin.above(2);
        VariantEntity variant = new VariantEntity(ModEntityTypes.VARIANT.get(), level);
        variant.setPos(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5);
        variant.setVariantIdentity(branch.variantPlayerId(), branch.variantName(), branch.variantStage());
        level.addFreshEntity(variant);

        data.setBranch(branch.withSpawned(true));
        MultiverseTVA.LOGGER.info("Вариант {} материализован в {}", branch.variantName(), dimName);
    }
}
