package com.itmecasey.arcweapons.forge;

import com.itmecasey.arcweapons.item.ArcRifleItem;
import net.minecraft.world.item.ItemStack;

/** The rifle on Forge. */
public final class ForgeArcRifleItem extends ArcRifleItem {
    public ForgeArcRifleItem(Properties properties) {
        super(properties);
    }

    /** A shot and charging change the stack; that must not restart the hand animation. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }
}
