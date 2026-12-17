package com.itmecasey.arcweapons.dev;

/** Starts the dev checks when the build has them (-PdevTools) and they were asked for. */
public final class DevEntry {
    private DevEntry() {
    }

    public static void install(boolean client) {
        if (Boolean.getBoolean("arcweapons.selftest")) {
            SelfTest.install();
        }
        if (client && (System.getenv("ARCWEAPONS_SHOTS") != null || System.getenv("ARCWEAPONS_VIEWER") != null)) {
            RifleTour.install(false);
        }
        if (client && System.getenv("ARCWEAPONS_PLAY") != null) {
            RifleTour.install(true);
        }
    }
}
