package com.itmecasey.arcweapons.menu;

import com.itmecasey.arcweapons.Menus;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.item.ArcRifleItem;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The settings of the rifle in the player's hand. Every change arrives as a button number. */
public class RifleSettingsMenu extends AbstractContainerMenu {
    public static final int INVENTORY_X = 8;
    public static final int INVENTORY_Y = 148;
    /** The settings, in button order. Targeting cycles through its modes; the rest are set to the value sent. */
    public static final List<String> SETTINGS = List.of("targeting", "volume", "range", "jumps", "pierce");
    private static final int SHIFT = 20;

    private final InteractionHand hand;

    public RifleSettingsMenu(int id, Inventory inventory) {
        super(Menus.SETTINGS.type(), id);
        this.hand = inventory.player.getMainHandItem().getItem() instanceof ArcRifleItem ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack held = inventory.player.getItemInHand(hand);
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, INVENTORY_X + column * 18, INVENTORY_Y + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, INVENTORY_X + column * 18, INVENTORY_Y + 58));
        }
        // the rifle being set up stays where it is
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

    public ItemStack rifle(Player player) {
        ItemStack held = player.getItemInHand(hand);
        return held.getItem() instanceof ArcRifleItem ? held : ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        ItemStack rifle = rifle(player);
        int what = id >>> SHIFT;
        int value = id & (1 << SHIFT) - 1;
        if (rifle.isEmpty() || what < 0 || what >= SETTINGS.size()) {
            return false;
        }
        String setting = SETTINGS.get(what);
        Map<String, Integer> next = new HashMap<>(ModContent.SETTINGS.getOrDefault(rifle, Map.of()));
        if (setting.equals("targeting")) {
            next.put(setting, (ArcRifleItem.upgrades(rifle).targeting() + 1) % 3);
        } else {
            next.put(setting, value);
        }
        ModContent.SETTINGS.set(rifle, Map.copyOf(next));
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return !rifle(player).isEmpty();
    }
}
