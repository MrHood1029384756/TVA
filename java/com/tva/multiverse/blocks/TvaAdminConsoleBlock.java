package com.tva.multiverse.blocks;

import com.mojang.serialization.MapCodec;
import com.tva.multiverse.blockentity.TvaAdminConsoleBlockEntity;
import com.tva.multiverse.network.ModNetworking;
import com.tva.multiverse.network.OpenAdminConsolePayload;
import com.tva.multiverse.roles.TvaRoleSystem;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Консоль УВИ: роли, подавитель способностей, симуляция Нексуса. */
public final class TvaAdminConsoleBlock extends BaseEntityBlock {

    public static final MapCodec<TvaAdminConsoleBlock> CODEC = simpleCodec(TvaAdminConsoleBlock::new);

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    private static Properties createProperties() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)
                .strength(4.0F)
                .requiresCorrectToolForDrops()
                .lightLevel(state -> 7);
    }

    public TvaAdminConsoleBlock() {
        this(createProperties());
    }

    public TvaAdminConsoleBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TvaAdminConsoleBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (TvaRoleSystem.require(player, TvaRoleSystem.TvaRole.JUDGE)) {
                ModNetworking.sendTo(serverPlayer, new OpenAdminConsolePayload(pos));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
