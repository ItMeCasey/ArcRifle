package com.itmecasey.arcrifle;

import com.itmecasey.arcrifle.menu.RifleSettingsMenu;
import com.itmecasey.barelycore.api.menu.BarelyCoreMenu;

/** The mod's menus, made by Barely Core when {@link ArcRifle#init} runs. */
public final class Menus {
    public static BarelyCoreMenu<RifleSettingsMenu, Boolean> SETTINGS;

    private Menus() {
    }
}
