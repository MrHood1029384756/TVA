package com.tva.multiverse.world;

import com.tva.multiverse.Constants;
import com.tva.multiverse.MultiverseTVA;
import com.tva.multiverse.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** При первом входе в УВИ строит ретро-зал управления в стиле 70-х. */
@EventBusSubscriber(modid = MultiverseTVA.MODID)
public final class TvaStarterRoomGenerator {

    public static final BlockPos TVA_SPAWN_POS = new BlockPos(0, 65, 0);

    private TvaStarterRoomGenerator() {
    }

    @SubscribeEvent
    public static void onPlayerEnterTva(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (event.getTo().location().equals(Constants.TVA_DIMENSION)) {
            ServerLevel tvaLevel = player.serverLevel();
            // Комната строится один раз: проверяем пол под точкой спавна.
            if (tvaLevel.getBlockState(TVA_SPAWN_POS.below()).isAir()) {
                buildStarterRoom(tvaLevel, TVA_SPAWN_POS);
                MultiverseTVA.LOGGER.info("Построен стартовый зал УВИ в {}", TVA_SPAWN_POS);
            }
        }
    }

    public static void buildStarterRoom(ServerLevel level, BlockPos center) {
        int radius = 7;
        int height = 6;

        BlockState floorMain = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState floorTrim = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        BlockState wallMain = Blocks.STRIPPED_SPRUCE_WOOD.defaultBlockState();
        BlockState wallPillar = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        BlockState ceiling = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockState lightBlock = Blocks.OCHRE_FROGLIGHT.defaultBlockState();
        BlockState glass = Blocks.ORANGE_STAINED_GLASS.defaultBlockState();

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                for (int y = -1; y <= height; y++) {
                    BlockPos pos = center.offset(x, y, z);
                    if (y == -1) {
                        level.setBlock(pos, Math.abs(x) == 4 || Math.abs(z) == 4 ? floorTrim : floorMain, 3);
                    } else if (y == height) {
                        boolean lamp = (Math.abs(x) == 3 || x == 0) && (Math.abs(z) == 3 || z == 0);
                        level.setBlock(pos, lamp ? lightBlock : ceiling, 3);
                    } else if (Math.abs(x) == radius || Math.abs(z) == radius) {
                        boolean pillar = (Math.abs(x) == radius && Math.abs(z) == radius) || x == 0 || z == 0;
                        boolean window = y >= 2 && y <= 4 && Math.abs(x) <= 5 && Math.abs(z) <= 5;
                        level.setBlock(pos, pillar ? wallPillar : (window ? glass : wallMain), 3);
                    } else {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }

        // Командный стол.
        for (int x = -2; x <= 2; x++) {
            level.setBlock(center.offset(x, 0, -4), Blocks.DARK_OAK_PLANKS.defaultBlockState(), 3);
        }
        level.setBlock(center.offset(0, 1, -4), facing(ModBlocks.TVA_MONITOR.get().defaultBlockState()), 3);
        level.setBlock(center.offset(1, 1, -4), facing(ModBlocks.TVA_ADMIN_CONSOLE.get().defaultBlockState()), 3);
        level.setBlock(center.offset(0, 0, -2), Blocks.DARK_OAK_STAIRS.defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH), 3);
    }

    private static BlockState facing(BlockState state) {
        return state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH)
                : state;
    }
}
