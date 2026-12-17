package com.itmecasey.arcweapons.menu;

import com.itmecasey.arcweapons.Chips;
import com.itmecasey.arcweapons.Menus;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.item.ArcWeaponItem;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The settings of the weapon in the player's hand. Every change arrives as a button number. */
public class WeaponSettingsMenu extends AbstractContainerMenu {
    public static final int INVENTORY_X = 8;
    public static final int INVENTORY_Y = 184;
    /** The settings, in button order. Targeting cycles through its modes; the rest are set to the value sent. */
    public static final List<String> SETTINGS = List.of("targeting", "volume", "range", "jumps", "pierce", "ricochet", "overdrive", "arrows", "color");
    /** The color value that goes back to the weapon's own color. */
    public static final int OWN_COLOR = 1 << 24;
    private static final int SHIFT = 25;

    private final InteractionHand hand;

    public WeaponSettingsMenu(int id, Inventory inventory) {
        super(Menus.SETTINGS.type(), id);
        this.hand = inventory.player.getMainHandItem().getItem() instanceof ArcWeaponItem ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack held = inventory.player.getItemInHand(hand);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, INVENTORY_X + column * 18, INVENTORY_Y + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, INVENTORY_X + column * 18, INVENTORY_Y + 58));
        }
        // the weapon being set up stays where it is
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);
            if (slot.getItem() == held) {
                Slot locked = new Slot(slot.container, slot.getContainerSlot(), slot.x, slot.y) {
                    @Override
                    public boolean mayPickup(Player player) {
                        return false;
                    }
                };
                locked.index = slot.index;
                slots.set(i, locked);
            }
        }
    }

    public static int button(String setting, int value) {
        return SETTINGS.indexOf(setting) << SHIFT | value;
    }

    public ItemStack weapon(Player player) {
        ItemStack held = player.getItemInHand(hand);
        return held.getItem() instanceof ArcWeaponItem ? held : ItemStack.EMPTY;
    }

    /** What the weapon being set up does, or null if it has left the hand. */
    public Chips chips(Player player) {
        ItemStack held = weapon(player);
        return held.getItem() instanceof ArcWeaponItem item ? item.chips(held) : null;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        ItemStack held = weapon(player);
        int what = id >>> SHIFT;
        int value = id & (1 << SHIFT) - 1;
        if (held.isEmpty() || what < 0 || what >= SETTINGS.size()) {
            return false;
        }
        String setting = SETTINGS.get(what);
        Map<String, Integer> next = new HashMap<>(held.getOrDefault(ModContent.SETTINGS, Map.of()));
        if (setting.equals("targeting")) {
            next.put(setting, (chips(player).targeting() + 1) % 3);
        } else if (setting.equals("color") && value >= OWN_COLOR) {
            next.remove(setting);
        } else {
            next.put(setting, value);
        }
        held.set(ModContent.SETTINGS, Map.copyOf(next));
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return !weapon(player).isEmpty();
    }
}
