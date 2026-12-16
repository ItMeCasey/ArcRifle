package com.itmecasey.arcweapons.neoforge;

import com.itmecasey.arcweapons.ArcWeapons;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.client.ArcWeaponsClient;
import com.itmecasey.arcweapons.item.ArcWeaponItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.neoforged.neoforge.capabilities.Capabilities;
// core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.energy.ItemAccessEnergyHandler;

/**
 * NeoForge entry point. Registration, menus, events and the creative tab go through Barely Core in {@link ArcWeapons}; what is
 * left here has no Core counterpart: the energy of the FE weapons, whose capacity changes with their chips (Core's held storage
 * has a fixed size), and the first person reload motion.
 */
@Mod(ModContent.MODID)
public final class NeoForgeArcWeapons {
    public NeoForgeArcWeapons(IEventBus modBus) {
        ArcWeapons.init(FMLPaths.GAMEDIR.get());
        modBus.addListener(NeoForgeArcWeapons::capabilities);
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            ArcWeaponsClient.init();
            NeoForgeClient.init(modBus);
        }
        com.itmecasey.arcweapons.DevHook.install(FMLEnvironment.getDist() == Dist.CLIENT);
    }

    // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.Energy.ITEM,
                (stack, access) -> new ItemAccessEnergyHandler(access, com.itmecasey.arcdriller.ModContent.ENERGY,
                        ((ArcWeaponItem) stack.getItem()).chips(access.getResource().toStack()).capacity(), 100_000, 0),
                ModContent.RIFLE, ModContent.BOW, ModContent.SWORD);
    }
}
