package com.itmecasey.arcweapons.client;


/** The client half of {@link com.itmecasey.arcweapons.ArcWeapons}. Call it on the client only. */
public final class ArcRifleClient {
    private ArcRifleClient() {
    }

    public static void init() {
        com.itmecasey.barelycore.api.client.BarelyCoreClient.screen(com.itmecasey.arcweapons.Menus.SETTINGS, RifleSettingsScreen::new);
    }
}
