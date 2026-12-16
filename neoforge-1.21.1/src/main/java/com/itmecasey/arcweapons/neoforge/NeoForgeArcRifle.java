package com.itmecasey.arcweapons.neoforge;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcweapons.ArcWeapons;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.client.ArcRifleClient;
import com.itmecasey.arcweapons.item.ArcRifleItem;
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
 * NeoForge entry point. Registration, messages, events and the creative tab go through Barely Core in {@link ArcWeapons}; what is
 * left here has no Core counterpart: the rifle's energy, whose capacity changes with its chips (Core's held storage has a fixed
 * size), as the drill's does, and the baked model hooks in {@link NeoForgeClient}.
 */
@Mod(ModContent.MODID)
public final class NeoForgeArcRifle {
    public NeoForgeArcRifle(IEventBus modBus) {
        com.itmecasey.arcweapons.LoaderHooks.rifleFactory = NeoForgeArcRifleItem::new;
        ArcWeapons.init(FMLPaths.GAMEDIR.get());
        modBus.addListener(NeoForgeArcRifle::capabilities);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ArcRifleClient.init();
        }
        com.itmecasey.arcweapons.DevHook.install(FMLEnvironment.dist == Dist.CLIENT);
    }

    // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
    private static void capabilities(RegisterCapabilitiesEvent event) {
        // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
        event.registerItem(Capabilities.EnergyStorage.ITEM, (stack, context) -> energy(stack), ModContent.RIFLE);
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
                return ArcRifleItem.upgrades(stack).capacity();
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
