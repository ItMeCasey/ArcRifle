package com.itmecasey.arcweapons.item;

import com.itmecasey.arcweapons.RifleShot;
import com.itmecasey.arcweapons.Weapon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** The Arc Rifle: an instant plasma beam. */
public class ArcRifleItem extends ArcWeaponItem {
    public ArcRifleItem(Properties properties) {
        super(properties, Weapon.RIFLE);
    }

    /** About twice the drill's length, so it is drawn smaller in the cradle and moved to lie centered along it. */
    @Override
    public float dockScale() {
        return 0.36F;
    }

    @Override
    public float dockShift() {
        return 3.0F;
    }

    /** A shot does not swing the arm: success without a swing. Sneaking opens the settings instead of firing. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> settings = settings(level, player, hand);
        if (settings != null) {
            return settings;
        }
        if (level.isClientSide() || !(player instanceof ServerPlayer shooter)) {
            return clientFire(player, hand);
        }
        ItemStack held = player.getItemInHand(hand);
        return RifleShot.fire(shooter, hand) ? InteractionResultHolder.consume(held) : InteractionResultHolder.fail(held);
    }
}
