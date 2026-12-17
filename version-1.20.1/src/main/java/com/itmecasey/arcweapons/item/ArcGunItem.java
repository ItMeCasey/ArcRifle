package com.itmecasey.arcweapons.item;

import com.itmecasey.arcweapons.Chips;
import com.itmecasey.arcweapons.Guns;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.WeaponRules;
import com.itmecasey.barelycore.api.client.tooltip.TooltipLines;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** The pistol and the SMG. Both fire bolts from a magazine of Energy Cell charge; the SMG fires for as long as use is held. */
public class ArcGunItem extends ArcWeaponItem {
    public ArcGunItem(Properties properties, Weapon weapon) {
        super(properties, weapon);
    }

    @Override
    public float dockScale() {
        return weapon() == Weapon.SMG ? 0.3F : 0.53F;
    }

    @Override
    public float dockShift() {
        return weapon() == Weapon.SMG ? 1.8F : 0.5F;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> settings = settings(level, player, hand);
        if (settings != null) {
            return settings;
        }
        if (weapon() == Weapon.SMG) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(player.getItemInHand(hand));
        }
        if (level.isClientSide() || !(player instanceof ServerPlayer shooter)) {
            return clientFire(player, hand);
        }
        ItemStack held = player.getItemInHand(hand);
        return Guns.fire(shooter, hand) ? InteractionResultHolder.consume(held) : InteractionResultHolder.fail(held);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return weapon() == Weapon.SMG ? 72000 : 0;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
        if (weapon() == Weapon.SMG && user instanceof ServerPlayer player) {
            trigger(player, stack, getUseDuration(stack) - ticksRemaining);
        }
    }

    /** One tick of the SMG's trigger being held, {@code held} ticks after it went down. True if a bolt left. */
    public boolean trigger(ServerPlayer player, ItemStack stack, int held) {
        Chips chips = chips(stack);
        if (!WeaponRules.smgFires(held, chips.overdrive())) {
            return false;
        }
        boolean dry = !player.getAbilities().instabuild && (Guns.reloading(stack) || Guns.ammo(stack) <= 0);
        // an empty SMG clicks every half second, not on every shot it cannot take
        if (dry && player.getCooldowns().isOnCooldown(stack.getItem())) {
            return false;
        }
        return Guns.fire(player, player.getUsedItemHand());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity owner, int slot, boolean selected) {
        if (owner instanceof ServerPlayer player) {
            // "selected" is by slot number and is also true in other compartments, so ask the hands
            Guns.tick(player, stack, stack == player.getMainHandItem() || stack == player.getOffhandItem());
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag flag) {
        TooltipLines.build(lines -> lines.value(Component.translatable("tooltip.arcweapons.magazine"),
                Component.translatable("tooltip.arcweapons.rounds", Guns.ammo(stack), chips(stack).magazine()))).forEach(tooltip::add);
    }

    /** The magazine; while reloading, how far the reload has come. */
    @Override
    public int getBarWidth(ItemStack stack) {
        Chips chips = chips(stack);
        Integer left = ModContent.RELOAD.get(stack);
        double share = left != null ? 1.0 - (double) left / Math.max(1, chips.reloadTicks()) : (double) Guns.ammo(stack) / chips.magazine();
        return (int) com.itmecasey.arcdriller.Java17.clamp(Math.round(13 * share), 0, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Guns.reloading(stack) ? 0xC8C8C8 : chips(stack).color();
    }
}
