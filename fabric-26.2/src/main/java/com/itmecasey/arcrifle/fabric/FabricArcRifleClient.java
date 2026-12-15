package com.itmecasey.arcrifle.fabric;

import com.itmecasey.arcrifle.client.ArcRifleClient;
import net.fabricmc.api.ClientModInitializer;

/** Fabric client entry: the beam is drawn in Arc Driller's pass. */
public final class FabricArcRifleClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ArcRifleClient.init();
    }
}
