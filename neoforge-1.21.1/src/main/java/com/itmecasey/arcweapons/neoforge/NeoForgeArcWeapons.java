package com.itmecasey.arcweapons.neoforge;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcweapons.ArcWeapons;
import com.itmecasey.arcweapons.DevHook;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.client.ArcWeaponsClient;
import com.itmecasey.arcweapons.item.ArcWeaponItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.neoforged.neoforge.capabilities.Capabilities;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * NeoForge entry point. Registration, menus, events and the creative tab go through Barely Core in {@link ArcWeapons}; what is
 * left here has no Core counterpart: the energy of the FE weapons, whose capacity changes with their chips (Core's held storage
 * has a fixed size), and the client hooks in {@link NeoForgeClient}.
 */
@Mod(ModContent.MODID)
public final class NeoForgeArcWeapons {
    public NeoForgeArcWeapons(IEventBus modBus) {
        ArcWeapons.init(FMLPaths.GAMEDIR.get());
        modBus.addListener(NeoForgeArcWeapons::capabilities);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ArcWeaponsClient.init();
            NeoForgeClient.init(modBus);
        }
        DevHook.install(FMLEnvironment.dist == Dist.CLIENT);
    }

    // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
    private static void capabilities(RegisterCapabilitiesEvent event) {
        // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
        event.registerItem(Capabilities.EnergyStorage.ITEM, (stack, context) -> energy(stack), ModContent.RIFLE, ModContent.BOW, ModContent.SWORD);
    }

    // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
    private static IEnergyStorage energy(ItemStack stack) {
        // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
        return new IEnergyStorage() {
            @Override
            public int receiveEnergy(int amount, boolean simulate) {
                int stored = ArcDrillItem.energy(stack);
                int taken = Math.max(0, Math.min(amount, Math.min(100_000, getMaxEnergyStored() - stored)));
                if (taken > 0 && !simulate) {
                    ArcDrillItem.setEnergy(stack, stored + taken);
                }
                return taken;
            }

            @Override
            public int extractEnergy(int amount, boolean simulate) {
                return 0;
            }

            @Override
            public int getEnergyStored() {
                return ArcDrillItem.energy(stack);
            }

            @Override
            public int getMaxEnergyStored() {
                return stack.getItem() instanceof ArcWeaponItem weapon ? weapon.chips(stack).capacity() : 0;
            }

            @Override
            public boolean canExtract() {
                return false;
            }

            @Override
            public boolean canReceive() {
                return true;
            }
        };
    }
}
