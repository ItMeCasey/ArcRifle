package com.itmecasey.arcweapons.forge;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcweapons.ArcWeapons;
import com.itmecasey.arcweapons.DevHook;
import com.itmecasey.arcweapons.LoaderHooks;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.client.ArcWeaponsClient;
import com.itmecasey.arcweapons.item.ArcWeaponItem;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.minecraftforge.common.capabilities.Capability;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.minecraftforge.common.capabilities.ForgeCapabilities;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.minecraftforge.common.capabilities.ICapabilityProvider;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.minecraftforge.common.util.LazyOptional;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.minecraftforge.energy.IEnergyStorage;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;

/**
 * Forge entry point. Registration, menus, events and the creative tab go through Barely Core in {@link ArcWeapons}; what is left
 * here has no Core counterpart: the energy of the FE weapons, whose capacity changes with their chips (Core's held storage has a
 * fixed size), and the client hooks ({@link ForgeArcGunItem} and {@link ForgeClientEvents}).
 */
@Mod(ModContent.MODID)
public final class ForgeArcWeapons {
    public ForgeArcWeapons() {
        LoaderHooks.gunFactory = ForgeArcGunItem::new;
        ArcWeapons.init(FMLPaths.GAMEDIR.get());
        // core-bypass: held energy whose capacity follows the chips; attached the way Forge attaches it
        MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class, ForgeArcWeapons::attach);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ArcWeaponsClient.init();
            ForgeClientEvents.init(FMLJavaModLoadingContext.get().getModEventBus());
        }
        DevHook.install(FMLEnvironment.dist == Dist.CLIENT);
    }

    // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
    private static void attach(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();
        if (stack.getItem() instanceof ArcWeaponItem weapon && !weapon.weapon().usesCells()) {
            // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
            LazyOptional<IEnergyStorage> value = LazyOptional.of(() -> energy(stack, weapon));
            event.addCapability(ResourceLocation.fromNamespaceAndPath(ModContent.MODID, "energy"), new ICapabilityProvider() {
                @Override
                // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
                public <T> LazyOptional<T> getCapability(Capability<T> capability, Direction side) {
                    // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
                    return ForgeCapabilities.ENERGY.orEmpty(capability, value);
                }
            });
        }
    }

    // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
    private static IEnergyStorage energy(ItemStack stack, ArcWeaponItem weapon) {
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
                return weapon.chips(stack).capacity();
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
