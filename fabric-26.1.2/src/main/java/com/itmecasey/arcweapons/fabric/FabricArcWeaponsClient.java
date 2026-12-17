package com.itmecasey.arcweapons.fabric;

import com.itmecasey.arcweapons.client.ArcWeaponsClient;
import net.fabricmc.api.ClientModInitializer;

/** Fabric client entry. */
public final class FabricArcWeaponsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ArcWeaponsClient.init();
    }
}
