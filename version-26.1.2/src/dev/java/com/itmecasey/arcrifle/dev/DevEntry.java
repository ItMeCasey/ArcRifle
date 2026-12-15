package com.itmecasey.arcrifle.dev;

/** Starts the dev checks when the build has them (-PdevTools) and they were asked for. */
public final class DevEntry {
    private DevEntry() {
    }

    public static void install(boolean client) {
        if (Boolean.getBoolean("arcrifle.selftest")) {
            SelfTest.install();
        }
        if (client && (System.getenv("ARCRIFLE_SHOTS") != null || System.getenv("ARCRIFLE_VIEWER") != null)) {
            RifleTour.install(false);
        }
        if (client && System.getenv("ARCRIFLE_PLAY") != null) {
            RifleTour.install(true);
        }
    }
}
