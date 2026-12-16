package com.itmecasey.arcweapons.fabric;

import com.itmecasey.arcweapons.client.ArcRifleClient;
import net.fabricmc.api.ClientModInitializer;

/** Fabric client entry: the beam is drawn in Arc Driller's pass. */
public final class FabricArcRifleClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ArcRifleClient.init();
    }
}
