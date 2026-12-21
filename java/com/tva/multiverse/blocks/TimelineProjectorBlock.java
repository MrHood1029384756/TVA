package com.tva.multiverse.blocks;

import com.mojang.serialization.MapCodec;
import com.tva.multiverse.blockentity.TimelineProjectorBlockEntity;
import com.tva.multiverse.data.MultiverseSavedData;
import com.tva.multiverse.network.ModPayloads;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Голографический проектор линий времени в зале управления УВИ. */
public final class TimelineProjectorBlock extends BaseEntityBlock {

    public static final MapCodec<TimelineProjectorBlock> CODEC = simpleCodec(TimelineProjectorBlock::new);

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    private static Properties createProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
                .strength(3.0F)
                .requiresCorrectToolForDrops()
                .lightLevel(state -> 9);
    }

    public TimelineProjectorBlock() {
        this(createProperties());
    }

    public TimelineProjectorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TimelineProjectorBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && level.getServer() != null) {
            if (!com.tva.multiverse.roles.TvaRoleSystem.require(player,
                    com.tva.multiverse.roles.TvaRoleSystem.TvaRole.ANALYST)) {
                return InteractionResult.FAIL;
            }
            int count = MultiverseSavedData.getOrCreate(level.getServer().overworld()).count();
            ModPayloads.sendOpenProjector(serverPlayer, count);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
