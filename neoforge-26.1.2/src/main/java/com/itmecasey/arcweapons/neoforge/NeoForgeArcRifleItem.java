package com.itmecasey.arcweapons.neoforge;

import com.itmecasey.arcweapons.item.ArcRifleItem;
import net.minecraft.world.item.ItemStack;

/** The rifle on NeoForge. */
public final class NeoForgeArcRifleItem extends ArcRifleItem {
    public NeoForgeArcRifleItem(Properties properties) {
        super(properties);
    }

    /** A shot and charging change the stack; that must not restart the hand animation. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
}
