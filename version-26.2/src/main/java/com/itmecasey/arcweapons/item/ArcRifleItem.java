package com.itmecasey.arcweapons.item;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcdriller.item.ArcTool;
import com.itmecasey.arcweapons.RifleNames;
import com.itmecasey.arcweapons.RifleShot;
import com.itmecasey.arcweapons.RifleUpgrades;
import com.itmecasey.barelycore.api.client.tooltip.TooltipLines;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

/**
 * The Arc Rifle. It takes Arc Driller's chips, energy and battery packs: the chips are kept in the same component, and the
 * energy in the same one, so the Assembly Table, the Charging Station and the packs work on it as they do on the drill.
 */
public class ArcRifleItem extends Item implements ArcTool {
    public ArcRifleItem(Properties properties) {
        super(properties);
    }

    /** The chips fitted to this rifle. */
    public static RifleUpgrades upgrades(ItemStack stack) {
        return new RifleUpgrades(stack.getOrDefault(com.itmecasey.arcdriller.ModContent.AUGMENTS, Map.of()),
                stack.getOrDefault(com.itmecasey.arcweapons.ModContent.SETTINGS, Map.of()));
    }

    @Override
    public List<String> augmentSlots() {
        return RifleNames.SLOTS;
    }

    @Override
    public Map<String, Integer> fittedAugments(ItemStack stack) {
        return stack.getOrDefault(com.itmecasey.arcdriller.ModContent.AUGMENTS, Map.of());
    }

    /** Stores the chips; the Looting chip is the vanilla enchantment on the rifle, so kills drop what Looting gives. */
    @Override
    public void applyAugments(ItemStack stack, Map<String, Integer> augments, HolderLookup.Provider registries) {
        if (augments.isEmpty()) {
            stack.remove(com.itmecasey.arcdriller.ModContent.AUGMENTS);
            stack.remove(DataComponents.CUSTOM_MODEL_DATA);
        } else {
            stack.set(com.itmecasey.arcdriller.ModContent.AUGMENTS, Map.copyOf(augments));
            // the numbers the item model reads to show each chip: its level, in chip slot order
            stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(
                    RifleNames.SLOTS.stream().map(name -> (float) augments.getOrDefault(name, 0)).toList(), List.of(), List.of(), List.of()));
        }
        var looting = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
        int level = new RifleUpgrades(augments).looting();
        EnchantmentHelper.updateEnchantments(stack, enchantments -> enchantments.set(looting, level));
    }

    /** The large view on the Upgrade tab: the same model, flatter and bigger. */
    @Override
    public net.minecraft.resources.Identifier previewModel() {
        return com.itmecasey.arcweapons.ModContent.id("arc_rifle_preview");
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

    @Override
    public int toolCapacity(ItemStack stack) {
        return upgrades(stack).capacity();
    }

    /** A shot does not swing the arm: success without a swing. Sneaking opens the settings instead of firing. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            if (!level.isClientSide()) {
                com.itmecasey.arcweapons.Menus.SETTINGS.open((ServerPlayer) player, Component.translatable("gui.arcweapons.settings"), true,
                        (id, inventory, who) -> new com.itmecasey.arcweapons.menu.RifleSettingsMenu(id, inventory));
            }
            return InteractionResult.CONSUME;
        }
        if (level.isClientSide() || !(player instanceof ServerPlayer shooter)) {
            // to the client a successful use in creative replays the equip animation and the rifle jumps, so it fails there;
            // otherwise it succeeds, or the client would go on and use whatever is in the other hand too
            boolean still = player.getAbilities().instabuild && player.getOffhandItem().isEmpty();
            return still ? InteractionResult.FAIL : InteractionResult.CONSUME;
        }
        return RifleShot.fire(shooter, hand) ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        TooltipLines.build(lines -> lines.value(Component.translatable("tooltip.arcweapons.stored"),
                Component.translatable("tooltip.arcweapons.energy", ArcDrillItem.energy(stack), upgrades(stack).capacity()))).forEach(tooltip);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.min(13, Math.round(13.0F * ArcDrillItem.energy(stack) / upgrades(stack).capacity()));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(0.1F, 0.9F, 1.0F);
    }
}
