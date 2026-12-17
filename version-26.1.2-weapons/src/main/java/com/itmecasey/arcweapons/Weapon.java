package com.itmecasey.arcweapons;

import java.util.List;
import java.util.Locale;

/**
 * The five weapons: the item each one is, its own effect color, and the chips it takes in the slot order of the Assembly
 * Table's Upgrade tab. Plain Java.
 */
public enum Weapon {
    RIFLE("arc_rifle", 0xFFA21F,
            "capacity", "efficiency", "range", "targeting", "chain_arc", "pierce", "static_stun", "looting", "collector", "life_draw"),
    PISTOL("arc_pistol", 0x16D9E8,
            "capacity", "efficiency", "range", "targeting", "ricochet", "pierce", "static_stun", "looting", "collector", "life_draw"),
    SMG("arc_smg", 0x3DFF6A,
            "capacity", "efficiency", "range", "targeting", "overdrive", "pierce", "static_stun", "looting", "collector", "life_draw"),
    BOW("arc_bow", 0x9B5CFF,
            "capacity", "efficiency", "range", "targeting", "multishot", "static_stun", "looting", "collector", "life_draw"),
    SWORD("arc_sword", 0xFF2E3C,
            "capacity", "efficiency", "targeting", "chain_arc", "parry", "static_stun", "looting", "collector", "life_draw");

    public final String item;
    public final int defaultColor;
    public final List<String> slots;

    Weapon(String item, int defaultColor, String... slots) {
        this.item = item;
        this.defaultColor = defaultColor;
        this.slots = List.of(slots);
    }

    /** True for the pistol and the SMG, which fire from a magazine of Energy Cell charge instead of FE. */
    public boolean usesCells() {
        return this == PISTOL || this == SMG;
    }

    /** The name scripts use: rifle, pistol, smg, bow or sword. */
    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static Weapon byKey(String key) {
        for (Weapon weapon : values()) {
            if (weapon.key().equals(key)) {
                return weapon;
            }
        }
        throw new IllegalArgumentException("ArcWeapons: unknown weapon " + key + ", use one of rifle, pistol, smg, bow, sword");
    }
}
