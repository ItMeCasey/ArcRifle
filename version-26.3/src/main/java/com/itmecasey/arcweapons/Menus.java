package com.itmecasey.arcweapons;

import com.itmecasey.arcweapons.menu.RifleSettingsMenu;
import com.itmecasey.barelycore.api.menu.BarelyCoreMenu;

/** The mod's menus, made by Barely Core when {@link ArcWeapons#init} runs. */
public final class Menus {
    public static BarelyCoreMenu<RifleSettingsMenu, Boolean> SETTINGS;

    private Menus() {
    }
}
