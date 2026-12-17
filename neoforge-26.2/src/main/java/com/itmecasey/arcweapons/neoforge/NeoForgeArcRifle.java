package com.itmecasey.arcweapons.neoforge;

import com.itmecasey.arcweapons.ArcWeapons;
import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.arcweapons.client.ArcRifleClient;
import com.itmecasey.arcweapons.item.ArcRifleItem;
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
 * NeoForge entry point. Registration, messages, events and the creative tab go through Barely Core in {@link ArcWeapons}; what is
 * left here has no Core counterpart: the rifle's energy, whose capacity changes with its chips (Core's held storage has a fixed
 * size), as the drill's does.
 */
@Mod(ModContent.MODID)
public final class NeoForgeArcRifle {
    public NeoForgeArcRifle(IEventBus modBus) {
        com.itmecasey.arcweapons.LoaderHooks.rifleFactory = NeoForgeArcRifleItem::new;
        ArcWeapons.init(FMLPaths.GAMEDIR.get());
        modBus.addListener(NeoForgeArcRifle::capabilities);
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            ArcRifleClient.init();
        }
        com.itmecasey.arcweapons.DevHook.install(FMLEnvironment.getDist() == Dist.CLIENT);
    }

    // core-bypass: held energy whose capacity follows the chips; BarelyCoreHeld only takes a fixed size
    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.Energy.ITEM,
                (stack, access) -> new ItemAccessEnergyHandler(access, com.itmecasey.arcdriller.ModContent.ENERGY,
                        ArcRifleItem.upgrades(access.getResource().toStack()).capacity(), 100_000, 0),
                ModContent.RIFLE);
    }
}
