package com.itmecasey.arcweapons.fabric;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcweapons.ArcWeapons;
import com.itmecasey.arcweapons.DevHook;
import com.itmecasey.arcweapons.LoaderHooks;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.item.ArcRifleItem;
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

/** Fabric entry point. Everything goes through Barely Core in {@link ArcWeapons} except the rifle's energy. */
public final class FabricArcRifle implements ModInitializer {
    @Override
    public void onInitialize() {
        LoaderHooks.rifleFactory = FabricArcRifleItem::new;
        ArcWeapons.init(FabricLoader.getInstance().getGameDir());
        // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
        EnergyStorage.ITEM.registerForItems((stack, context) -> new RifleEnergy(context), ModContent.RIFLE);
        DevHook.install(FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT);
    }

    /** The rifle's charge, changed through the item context so a cancelled transfer undoes it. */
    // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
    private record RifleEnergy(ContainerItemContext context) implements EnergyStorage {
        private boolean isRifle() {
            return context.getItemVariant().isOf(ModContent.RIFLE);
        }

        private ItemStack stack() {
            return context.getItemVariant().toStack(1);
        }

        @Override
        // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
        public long insert(long wanted, TransactionContext transaction) {
            if (!isRifle() || wanted <= 0) {
                return 0;
            }
            ItemStack stack = stack();
            int stored = ArcDrillItem.energy(stack);
            int accepted = (int) Math.max(0, Math.min(wanted, Math.min(100_000, ArcRifleItem.upgrades(stack).capacity() - stored)));
            if (accepted <= 0) {
                return 0;
            }
            ArcDrillItem.setEnergy(stack, stored + accepted);
            // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
            return context.exchange(ItemVariant.of(stack), 1, transaction) == 1 ? accepted : 0;
        }

        @Override
        // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
        public long extract(long wanted, TransactionContext transaction) {
            return 0;
        }

        @Override
        public boolean supportsExtraction() {
            return false;
        }

        @Override
        public long getAmount() {
            return isRifle() ? ArcDrillItem.energy(stack()) * context.getAmount() : 0;
        }

        @Override
        public long getCapacity() {
            return isRifle() ? (long) ArcRifleItem.upgrades(stack()).capacity() * context.getAmount() : 0;
        }
    }
}
