package com.itmecasey.arcweapons;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What the mod registers, by name, readable while the mod starts. */
public final class WeaponNames {
    /** Chips the drill has too; their items belong to Arc Driller. */
    public static final List<String> SHARED = List.of("capacity", "efficiency", "range");
    /** Chips this mod adds, and the most levels each has: a stack of chips is the level. */
    public static final Map<String, Integer> OWN = own();
    public static final List<String> PARTS = List.of("rifle_stock", "helix_coil", "pistol_frame", "smg_receiver", "bow_limb",
            "blade_emitter", "energy_cell");
    public static final List<String> ITEMS = items();
    public static final List<String> SOUNDS = List.of("rifle_shot", "chain_jump", "rifle_empty", "life_draw",
            "pistol_shot", "smg_shot", "gun_empty", "reload_start", "reload_done", "ricochet",
            "bow_shot", "bow_burst", "sword_hit", "sword_wave", "parry");

    private WeaponNames() {
    }

    private static Map<String, Integer> own() {
        Map<String, Integer> chips = new LinkedHashMap<>();
        chips.put("targeting", 1);
        chips.put("chain_arc", 5);
        chips.put("pierce", 5);
        chips.put("static_stun", 5);
        chips.put("looting", 3);
        chips.put("collector", 1);
        chips.put("life_draw", 3);
        chips.put("ricochet", 3);
        chips.put("overdrive", 5);
        chips.put("multishot", 3);
        chips.put("parry", 3);
        return Collections.unmodifiableMap(chips);
    }

    /** The highest level of any chip, shared or this mod's. */
    public static int maxLevel(String augment) {
        return OWN.getOrDefault(augment, 5);
    }

    private static List<String> items() {
        List<String> names = new ArrayList<>();
        for (Weapon weapon : Weapon.values()) {
            names.add(weapon.item);
        }
        names.addAll(PARTS);
        own().keySet().forEach(chip -> names.add(chip + "_upgrade"));
        return List.copyOf(names);
    }
}
