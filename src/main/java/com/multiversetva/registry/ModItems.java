package com.multiversetva.registry;

import com.multiversetva.MultiverseTvaMod;
import com.multiversetva.item.AgentTemPadItem;
import com.multiversetva.item.HeWhoRemainsTemPadItem;
import com.multiversetva.item.TemPadItem;
import com.multiversetva.item.VariantTrackerItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Регистрация предметов мода.
 *
 * <p>Заряд Темпада хранится как Data Component ({@link ModDataComponents#TEMPAD_ENERGY});
 * отсутствие компонента на ItemStack трактуется как полный заряд (новый предмет).</p>
 */
public final class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MultiverseTvaMod.MODID);

    /** Темпад агента УВИ: открывает GUI, тратит энергию на временную дверь. */
    public static final DeferredItem<AgentTemPadItem> AGENT_TEMPAD = ITEMS.registerItem(
            "agent_tempad", AgentTemPadItem::new,
            new Item.Properties().stacksTo(1));

    /** Темпад Того, Кто Остаётся: бесконечная энергия, прун веток, только креатив/команда. */
    public static final DeferredItem<HeWhoRemainsTemPadItem> HE_WHO_REMAINS_TEMPAD = ITEMS.registerItem(
            "he_who_remains_tempad", HeWhoRemainsTemPadItem::new,
            new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));

    /** Трекер Варианта: радар агента УВИ (HUD: дистанция, направление, измерение). */
    public static final DeferredItem<VariantTrackerItem> VARIANT_TRACKER = ITEMS.registerItem(
            "variant_tracker", VariantTrackerItem::new,
            new Item.Properties().stacksTo(1));

    // BlockItem'ы для блоков
    public static final DeferredItem<BlockItem> TVA_MONITOR_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.TVA_MONITOR);
    public static final DeferredItem<BlockItem> TIMELINE_PROJECTOR_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.TIMELINE_PROJECTOR);
    public static final DeferredItem<BlockItem> RESET_CHARGE_ITEM = ITEMS.registerSimpleBlockItem(ModBlocks.RESET_CHARGE);

    private ModItems() {
    }

    /** Начальный (полный) заряд нового Темпада агента. */
    public static int defaultEnergy() {
        return TemPadItem.MAX_ENERGY;
    }
}
