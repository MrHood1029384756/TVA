package com.multiversetva.registry;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.block.ResetChargeBlock;
import com.multiversetva.block.TimelineProjectorBlock;
import com.multiversetva.block.TvaMonitorBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Регистрация блоков мода: TVA Monitor и Reset Charge.
 * BlockItem'ы регистрируются в {@link ModItems}.
 */
public final class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MultiverseTvaMod.MODID);

    /** Терминал/монитор УВИ: список разветвлений, виновник, причина, координаты. */
    public static final DeferredBlock<TvaMonitorBlock> TVA_MONITOR = BLOCKS.registerBlock(
            "tva_monitor", TvaMonitorBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops());

    /** Голографический проектор линий времени: 3D-голограмма ветвлений над блоком. */
    public static final DeferredBlock<TimelineProjectorBlock> TIMELINE_PROJECTOR = BLOCKS.registerBlock(
            "timeline_projector", TimelineProjectorBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 7));

    /** Заряд перезагрузки: таймер 10 секунд, расширяющаяся сфера, зачистка ветки. */
    public static final DeferredBlock<ResetChargeBlock> RESET_CHARGE = BLOCKS.registerBlock(
            "reset_charge", ResetChargeBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST));

    private ModBlocks() {
    }
}
