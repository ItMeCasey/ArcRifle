package com.itmecasey.arcweapons;

import com.itmecasey.arcweapons.item.ArcGunItem;
import com.itmecasey.arcweapons.script.WeaponScriptEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** The server side of the pistol and the SMG: firing from the magazine, and reloading it from an Energy Cell. */
public final class Guns {
    private Guns() {
    }

    public static int ammo(ItemStack stack) {
        return stack.getOrDefault(ModContent.AMMO, 0);
    }

    public static boolean reloading(ItemStack stack) {
        return stack.has(ModContent.RELOAD);
    }

    /** Fires one bolt from the gun in this hand. False if it is reloading or its magazine is empty. */
    public static boolean fire(ServerPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Chips chips = ((ArcGunItem) stack.getItem()).chips(stack);
        if (!player.getAbilities().instabuild) {
            if (reloading(stack)) {
                return false;
            }
            int rounds = ammo(stack);
            if (rounds <= 0) {
                Looks.sound(player.serverLevel(), player.position(), "gun_empty", chips, 1.0F);
                player.getCooldowns().addCooldown(stack.getItem(), 10);
                return false;
            }
            stack.set(ModContent.AMMO, rounds - 1);
        }
        boolean smg = chips.weapon() == Weapon.SMG;
        Bolts.fire(player, hand, chips, smg ? WeaponRules.SMG_SPREAD : 0.0);
        Looks.sound(player.serverLevel(), player.position(), smg ? "smg_shot" : "pistol_shot", chips, 0.95F + player.getRandom().nextFloat() * 0.1F);
        Hits.fired(player, chips, "", 1, chips.damage());
        if (!smg) {
            player.getCooldowns().addCooldown(stack.getItem(), WeaponRules.PISTOL_COOLDOWN);
        }
        return true;
    }

    /**
     * One tick of a carried gun. An empty magazine starts reloading while the gun is held and an Energy Cell is carried; the
     * cell is used up when the reload finishes, so putting the gun away mid-reload costs nothing.
     */
    public static void tick(ServerPlayer player, ItemStack stack, boolean held) {
        Chips chips = ((ArcGunItem) stack.getItem()).chips(stack);
        Integer left = stack.get(ModContent.RELOAD);
        if (left == null) {
            if (held && !player.getAbilities().instabuild && ammo(stack) <= 0 && cellSlot(player) >= 0) {
                stack.set(ModContent.RELOAD, chips.reloadTicks());
                Looks.sound(player.serverLevel(), player.position(), "reload_start", chips, 1.0F);
            }
            return;
        }
        int cell = cellSlot(player);
        if (!held || cell < 0) {
            stack.remove(ModContent.RELOAD);
            return;
        }
        if (left > 1) {
            stack.set(ModContent.RELOAD, left - 1);
            return;
        }
        player.getInventory().getItem(cell).shrink(1);
        stack.remove(ModContent.RELOAD);
        stack.set(ModContent.AMMO, chips.magazine());
        Looks.sound(player.serverLevel(), player.position(), "reload_done", chips, 1.0F);
        if (WeaponScriptEvents.heard("reload")) {
            WeaponScriptEvents.fire(new WeaponScriptEvents.Event("reload", player.getName().getString(),
                    player.level().dimension().location().toString(), player.getBlockX(), player.getBlockY(), player.getBlockZ(),
                    "arcweapons:energy_cell", chips.magazine(), 0, chips.weapon().key()));
        }
    }

    private static int cellSlot(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(ModContent.ENERGY_CELL)) {
                return slot;
            }
        }
        return -1;
    }
}
