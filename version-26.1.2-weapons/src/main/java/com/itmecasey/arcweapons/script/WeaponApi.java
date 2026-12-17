package com.itmecasey.arcweapons.script;

import com.itmecasey.arcweapons.Chips;
import com.itmecasey.arcweapons.Weapon;
import com.itmecasey.arcweapons.WeaponNames;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * What scripts see as {@code ArcWeapons}: events and read-only values for all five weapons. The assembly recipes are datapack
 * JSON of type {@code arcdriller:assembly}, so scripts add and remove them with their own recipe events.
 */
public final class WeaponApi {
    /** Reads the running world; the game code installs it while a server runs. */
    public interface Reader {
        Map<String, Object> heldWeapon(String player);
    }

    private static volatile Reader reader;

    /** Which scripts this object was handed to; their listeners are dropped together on reload. */
    private final String owner;

    WeaponApi(String owner) {
        this.owner = owner;
    }

    public static void read(Reader r) {
        reader = r;
    }

    public void on(String event, Consumer<WeaponScriptEvents.Event> listener) {
        WeaponScriptEvents.on(owner, event, listener);
    }

    /** Drops the listeners these scripts registered. */
    public void clearListeners() {
        WeaponScriptEvents.clear(owner);
    }

    /** The weapons, by the names the other calls take. */
    public List<String> weapons() {
        List<String> out = new ArrayList<>();
        for (Weapon weapon : Weapon.values()) {
            out.add(weapon.key());
        }
        return out;
    }

    /** The item id of a weapon. */
    public String item(String weapon) {
        return "arcweapons:" + Weapon.byKey(weapon).item;
    }

    /** The chips a weapon takes, in slot order, and the highest level each goes to. */
    public Map<String, Integer> augments(String weapon) {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (String name : Weapon.byKey(weapon).slots) {
            out.put(name, WeaponNames.maxLevel(name));
        }
        return out;
    }

    /** The rifle's chips. */
    public Map<String, Integer> augments() {
        return augments("rifle");
    }

    /** What a weapon with these chip levels does. */
    public Map<String, Object> statsFor(String weapon, Map<String, ? extends Number> augments) {
        Map<String, Integer> levels = new LinkedHashMap<>();
        augments.forEach((name, level) -> levels.put(name, level.intValue()));
        return stats(new Chips(Weapon.byKey(weapon), levels));
    }

    /** What a rifle with these chip levels does. */
    public Map<String, Object> statsFor(Map<String, ? extends Number> augments) {
        return statsFor("rifle", augments);
    }

    public static Map<String, Object> stats(Chips chips) {
        Weapon weapon = chips.weapon();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("weapon", weapon.key());
        out.put("color", chips.color());
        out.put("damage", chips.damage());
        out.put("stunTicks", chips.stunTicks());
        out.put("looting", chips.looting());
        out.put("lifeDraw", chips.lifeDrawShare());
        out.put("friendFilter", chips.friendFilter());
        out.put("hostileLock", chips.hostileLock());
        out.put("collector", chips.collector());
        if (weapon.usesCells()) {
            out.put("magazine", chips.magazine());
            out.put("reloadTicks", chips.reloadTicks());
            out.put("range", chips.range());
            out.put("pierceTargets", chips.pierceTargets());
        } else {
            out.put("capacity", chips.capacity());
            out.put("energyPerShot", chips.energyCost());
        }
        switch (weapon) {
            case RIFLE -> {
                out.put("range", chips.range());
                out.put("chainHops", chips.chainHops());
                out.put("chainRange", chips.chainRange());
                out.put("pierceTargets", chips.pierceTargets());
            }
            case PISTOL -> out.put("ricochets", chips.ricochets());
            case SMG -> out.put("overdrive", chips.overdrive());
            case BOW -> {
                out.put("arrows", chips.arrows());
                out.put("arrowSpeed", chips.arrowSpeed());
            }
            case SWORD -> {
                out.put("chainHops", chips.chainHops());
                out.put("chainRange", chips.chainRange());
                out.put("energyPerWave", chips.waveCost());
                out.put("parryTicks", chips.parryTicks());
            }
        }
        return out;
    }

    /** The weapon a player holds: its name, stats, chips, and its energy or rounds. Null when they hold none. */
    public Map<String, Object> heldWeapon(String player) {
        Reader r = reader;
        return r == null ? null : r.heldWeapon(player);
    }

    /** As {@link #heldWeapon}, but null unless it is the rifle. */
    public Map<String, Object> heldRifle(String player) {
        Map<String, Object> held = heldWeapon(player);
        return held != null && "rifle".equals(held.get("weapon")) ? held : null;
    }
}
