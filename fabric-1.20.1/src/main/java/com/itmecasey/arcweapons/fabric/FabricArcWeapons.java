package com.itmecasey.arcweapons.fabric;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcweapons.ArcWeapons;
import com.itmecasey.arcweapons.DevHook;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.item.ArcWeaponItem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.item.ItemStack;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import team.reborn.energy.api.EnergyStorage;

/**
 * Fabric entry point. Registration, menus, events and the creative tab go through Barely Core in {@link ArcWeapons}; what is left
 * here has no Core counterpart: the energy of the FE weapons, whose capacity changes with their chips (Core's held storage has a
 * fixed size). The sword's two hooks, the reload motion, the cradle models and the SMG's walking speed are the mixins in the {@code mixin} package.
 */
public final class FabricArcWeapons implements ModInitializer {
    @Override
    public void onInitialize() {
        ArcWeapons.init(FabricLoader.getInstance().getGameDir());
        // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
        EnergyStorage.ITEM.registerForItems((stack, context) -> new WeaponEnergy(context), ModContent.RIFLE, ModContent.BOW, ModContent.SWORD);
        DevHook.install(FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT);
    }

    /** A weapon's charge, changed through the item context so a cancelled transfer undoes it. */
    // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
    private record WeaponEnergy(ContainerItemContext context) implements EnergyStorage {
        /** The stack in the slot, or an empty one if it is no longer an FE weapon. */
        private ItemStack stack() {
            ItemStack stack = context.getItemVariant().toStack(1);
            return stack.getItem() instanceof ArcWeaponItem weapon && !weapon.weapon().usesCells() ? stack : ItemStack.EMPTY;
        }

        private static int capacity(ItemStack stack) {
            return ((ArcWeaponItem) stack.getItem()).chips(stack).capacity();
        }

        @Override
        public long insert(long wanted, TransactionContext transaction) {
            ItemStack stack = stack();
            if (stack.isEmpty() || wanted <= 0) {
                return 0;
            }
            int stored = ArcDrillItem.energy(stack);
            int accepted = (int) Math.max(0, Math.min(wanted, Math.min(100_000, capacity(stack) - stored)));
            if (accepted <= 0) {
                return 0;
            }
            ArcDrillItem.setEnergy(stack, stored + accepted);
            // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
            return context.exchange(ItemVariant.of(stack), 1, transaction) == 1 ? accepted : 0;
        }

        @Override
        public long extract(long wanted, TransactionContext transaction) {
            return 0;
        }

        @Override
        public boolean supportsExtraction() {
            return false;
        }

        @Override
        public long getAmount() {
            ItemStack stack = stack();
            return stack.isEmpty() ? 0 : ArcDrillItem.energy(stack) * context.getAmount();
        }

        @Override
        public long getCapacity() {
            ItemStack stack = stack();
            return stack.isEmpty() ? 0 : (long) capacity(stack) * context.getAmount();
        }
    }
}
