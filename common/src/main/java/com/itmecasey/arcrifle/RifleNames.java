package com.itmecasey.arcrifle;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What the mod registers, by name, readable while the mod starts. {@link #SLOTS} is the chip slot order of the Upgrade tab:
 * the drill's three shared chips first, then the ones this mod adds.
 */
public final class RifleNames {
    public static final String RIFLE = "arc_rifle";
    /** Chips the drill has too; their items belong to Arc Driller. */
    public static final List<String> SHARED = List.of("capacity", "efficiency", "range");
    /** Chips this mod adds, and the most levels each has: a stack of chips is the level. */
    public static final Map<String, Integer> OWN = own();
    public static final List<String> SLOTS = slots();
    public static final List<String> PARTS = List.of("rifle_stock", "helix_coil");
    public static final List<String> ITEMS = items();
    public static final List<String> SOUNDS = List.of("rifle_shot", "chain_jump", "rifle_empty", "life_draw");

    private RifleNames() {
    }

    private static Map<String, Integer> own() {
        Map<String, Integer> chips = new LinkedHashMap<>();
        chips.put("friend_filter", 1);
        chips.put("hostile_lock", 1);
        chips.put("chain_arc", 5);
        chips.put("pierce", 5);
        chips.put("static_stun", 5);
        chips.put("looting", 3);
        chips.put("collector", 1);
        chips.put("life_draw", 3);
        return java.util.Collections.unmodifiableMap(chips);
    }

    private static List<String> slots() {
        List<String> names = new ArrayList<>(SHARED);
        names.addAll(own().keySet());
        return List.copyOf(names);
    }

    private static List<String> items() {
        List<String> names = new ArrayList<>(List.of(RIFLE));
        names.addAll(PARTS);
        own().keySet().forEach(chip -> names.add(chip + "_upgrade"));
        return List.copyOf(names);
    }
}
