package com.itmecasey.arcweapons.item;

import com.itmecasey.arcweapons.PlasmaArrows;
import com.itmecasey.arcweapons.Weapon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** The plasma bow: drawn like a vanilla bow, runs on FE and needs no arrow items. */
public class ArcBowItem extends ArcWeaponItem {
    public ArcBowItem(Properties properties) {
        super(properties, Weapon.BOW);
    }

    @Override
    public float dockScale() {
        // docked, the item definition shows a copy of the model that lies along the cradle
        return 0.28F;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> settings = settings(level, player, hand);
        if (settings != null) {
            return settings;
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remainingTime) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        PlasmaArrows.release(player, player.getUsedItemHand(), getUseDuration(stack, entity) - remainingTime);
    }
}
