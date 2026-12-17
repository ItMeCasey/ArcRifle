package com.itmecasey.arcweapons;

import com.itmecasey.arcweapons.menu.WeaponSettingsMenu;
import com.itmecasey.barelycore.api.menu.BarelyCoreMenu;

/** The mod's menus, made by Barely Core when {@link ArcWeapons#init} runs. */
public final class Menus {
    public static BarelyCoreMenu<WeaponSettingsMenu, Boolean> SETTINGS;

    private Menus() {
    }
}
