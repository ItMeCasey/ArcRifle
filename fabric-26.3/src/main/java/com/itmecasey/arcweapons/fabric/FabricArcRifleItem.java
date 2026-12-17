package com.itmecasey.arcweapons.fabric;

import com.itmecasey.arcweapons.item.ArcRifleItem;
// core-bypass: the hand animation hook is an interface on the item class; Core has no counterpart
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The rifle on Fabric. */
public final class FabricArcRifleItem extends ArcRifleItem implements FabricItem {
    public FabricArcRifleItem(net.minecraft.world.item.Item.Properties properties) {
        super(properties);
    }

    /** A shot and charging change the stack; that must not restart the hand animation. */
    @Override
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }
}
