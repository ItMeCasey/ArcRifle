package com.itmecasey.arcweapons.client;

import com.itmecasey.arcdriller.client.BeamRenderer;

/** The client half of {@link com.itmecasey.arcweapons.ArcWeapons}. Call it on the client only. */
public final class ArcRifleClient {
    private ArcRifleClient() {
    }

    public static void init() {
        // the shot is drawn with Arc Driller's beams, in the same pass
        BeamRenderer.LAYERS.add(HelixBeam::submit);
        com.itmecasey.barelycore.api.client.BarelyCoreClient.screen(com.itmecasey.arcweapons.Menus.SETTINGS, RifleSettingsScreen::new);
    }
}
