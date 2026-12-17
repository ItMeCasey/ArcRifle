package com.itmecasey.arcweapons.item;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcdriller.item.ArcTool;
import com.itmecasey.arcweapons.Chips;
import com.itmecasey.arcweapons.Menus;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.menu.WeaponSettingsMenu;
import com.itmecasey.barelycore.api.client.tooltip.TooltipLines;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

/**
 * What the five weapons share. Each takes Arc Driller's chips, kept in the same component, so the Assembly Table fits them and
 * the Charging Station shows them; the FE weapons keep their energy in the drill's component too.
 */
public abstract class ArcWeaponItem extends Item implements ArcTool {
    private final Weapon weapon;

    protected ArcWeaponItem(Properties properties, Weapon weapon) {
        super(properties);
        this.weapon = weapon;
    }

    public final Weapon weapon() {
        return weapon;
    }

    /** What this stack does, with its chips and its settings. */
    public Chips chips(ItemStack stack) {
        return new Chips(weapon, fittedAugments(stack), stack.getOrDefault(ModContent.SETTINGS, Map.of()));
    }

    @Override
    public List<String> augmentSlots() {
        return weapon.slots;
    }

    @Override
    public Map<String, Integer> fittedAugments(ItemStack stack) {
        return stack.getOrDefault(com.itmecasey.arcdriller.ModContent.AUGMENTS, Map.of());
    }

    /** Stores the chips; the Looting chip is the vanilla enchantment on the weapon, so kills drop what Looting gives. */
    @Override
    public void applyAugments(ItemStack stack, Map<String, Integer> augments, HolderLookup.Provider registries) {
        if (augments.isEmpty()) {
            stack.remove(com.itmecasey.arcdriller.ModContent.AUGMENTS);
        } else {
            // the item model reads the chips from here too, to show each one
            stack.set(com.itmecasey.arcdriller.ModContent.AUGMENTS, Map.copyOf(augments));
        }
        var looting = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
        Chips fitted = new Chips(weapon, augments);
        EnchantmentHelper.updateEnchantments(stack, enchantments -> enchantments.set(looting, fitted.looting()));
        // a smaller Capacity holds fewer rounds
        if (stack.getOrDefault(ModContent.AMMO, 0) > fitted.magazine()) {
            stack.set(ModContent.AMMO, fitted.magazine());
        }
    }

    /** The large view on the Upgrade tab: this version has no item model component, so a marked copy tells the model. */
    @Override
    public ItemStack previewStack(ItemStack stack) {
        ItemStack preview = stack.copy();
        preview.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(1));
        return preview;
    }

    @Override
    public int toolCapacity(ItemStack stack) {
        return chips(stack).capacity();
    }

    /** Opens the settings page if the player is sneaking; null if they are not, and the weapon should do its own thing. */
    protected InteractionResultHolder<ItemStack> settings(Level level, Player player, InteractionHand hand) {
        if (!player.isSecondaryUseActive()) {
            return null;
        }
        if (!level.isClientSide()) {
            Menus.SETTINGS.open((ServerPlayer) player, Component.translatable("gui.arcweapons.settings." + weapon.key()), true,
                    (id, inventory, who) -> new WeaponSettingsMenu(id, inventory));
        }
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    /**
     * What the client answers to a use that fires at once. A successful use in creative replays the equip animation and the
     * weapon jumps, so it fails there; otherwise it succeeds, or the client would go on and use whatever is in the other hand too.
     */
    protected static InteractionResultHolder<ItemStack> clientFire(Player player, InteractionHand hand) {
        boolean still = player.getAbilities().instabuild && player.getOffhandItem().isEmpty();
        ItemStack held = player.getItemInHand(hand);
        return still ? InteractionResultHolder.fail(held) : InteractionResultHolder.consume(held);
    }

    /*
     * Shots, reloads and charging change the stack; that must not restart the hand animation. Core has no counterpart, and each
     * loader asks the item through a method of its own. Both are declared here without @Override, because each exists only on
     * its loader; the self test checks that the loader's one binds.
     */

    // core-bypass: NeoForge's and Forge's item hook for the re-equip animation; Core has no counterpart
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    // core-bypass: Fabric API's item hook for the re-equip animation; Core has no counterpart
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        TooltipLines.build(lines -> lines.value(Component.translatable("tooltip.arcweapons.stored"),
                Component.translatable("tooltip.arcweapons.energy", ArcDrillItem.energy(stack), chips(stack).capacity()))).forEach(tooltip::add);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return (int) Math.min(13, Math.round(13.0 * ArcDrillItem.energy(stack) / chips(stack).capacity()));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return chips(stack).color();
    }
}
