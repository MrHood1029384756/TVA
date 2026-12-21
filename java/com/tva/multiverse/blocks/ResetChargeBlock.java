package com.tva.multiverse.blocks;

import com.mojang.serialization.MapCodec;
import com.tva.multiverse.blockentity.ResetChargeBlockEntity;
import com.tva.multiverse.registry.ModAttachments;
import com.tva.multiverse.registry.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;

/** Заряд сброса: 15 секунд тикающего отсчёта и расширяющейся фиолетовой сферы. */
public final class ResetChargeBlock extends BaseEntityBlock {

    public static final MapCodec<ResetChargeBlock> CODEC = simpleCodec(ResetChargeBlock::new);

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    private static Properties createProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PURPLE)
                .strength(1.5F)
                .lightLevel(state -> 7)
                .pushReaction(PushReaction.DESTROY);
    }

    public ResetChargeBlock() {
        this(createProperties());
    }

    public ResetChargeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ResetChargeBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        activate(level, pos, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor,
                                   BlockPos fromPos, boolean isMoving) {
        if (level.hasNeighborSignal(pos)) {
            activate(level, pos, null);
        }
    }

    private void activate(Level level, BlockPos pos, Player player) {
        if (level.isClientSide) {
            return;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof ResetChargeBlockEntity charge) {
            String branchId = player == null ? "" : ModAttachments.get(player).getBranchId();
            charge.start(branchId);
            level.scheduleTick(pos, this, 20);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof ResetChargeBlockEntity charge)) {
            return;
        }

        if (charge.step()) {
            int elapsed = charge.getTotalSeconds() - charge.getCountdown();
            // Звук только для игроков рядом — не рассылаем по всему серверу.
            if (elapsed % 1 == 0) {
                level.playSound(null, pos, ModSoundEvents.RESET_CHARGE_TICK.get(), SoundSource.BLOCKS,
                        0.35F, 1.0F + elapsed * 0.02F);
            }
            spawnSphere(level, pos, elapsed);
            level.scheduleTick(pos, this, 20);
        } else {
            charge.detonate();
            charge.clear();
        }
    }

    private void spawnSphere(ServerLevel level, BlockPos pos, int radius) {
        for (int i = 0; i < 32; i++) {
            double angle = i * Math.PI / 16.0;
            double x = pos.getX() + 0.5 + Math.cos(angle) * radius;
            double z = pos.getZ() + 0.5 + Math.sin(angle) * radius;
            level.sendParticles(ParticleTypes.PORTAL, x, pos.getY() + 0.5 + radius * 0.15, z,
                    1, 0.0, 0.0, 0.0, 0.02);
            level.sendParticles(ParticleTypes.FLAME, x, pos.getY() + 0.5, z,
                    1, 0.0, 0.0, 0.0, 0.01);
        }
    }
}
