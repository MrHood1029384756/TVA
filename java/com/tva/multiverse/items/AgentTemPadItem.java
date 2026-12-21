package com.tva.multiverse.items;

import com.tva.multiverse.Constants;
import com.tva.multiverse.registry.ModDataComponents;
import net.minecraft.world.item.Item;

/** Обычный темпад агента УВИ — крафтится, тратит заряд на порталы. */
public final class AgentTemPadItem extends TemPadBaseItem {

    public AgentTemPadItem() {
        super(new Item.Properties()
                .stacksTo(1)
                .component(ModDataComponents.TEMPAD_ENERGY.get(), Constants.AGENT_TEMPAD_MAX_ENERGY));
    }

    @Override
    public boolean isInfinite() {
        return false;
    }
}
