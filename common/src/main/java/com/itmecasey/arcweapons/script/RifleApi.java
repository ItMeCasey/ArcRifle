package com.itmecasey.arcweapons.script;

import com.itmecasey.arcweapons.RifleNames;
import com.itmecasey.arcweapons.RifleUpgrades;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * What scripts see as {@code ArcWeapons}: events and read-only values. The rifle's assembly recipes are datapack JSON of type
 * {@code arcdriller:assembly}, so scripts add and remove them with their own recipe events.
 */
public final class RifleApi {
    /** Reads the running world; the game code installs it while a server runs. */
    public interface Reader {
        Map<String, Object> heldRifle(String player);
    }

    private static volatile Reader reader;

    /** Which scripts this object was handed to; their listeners are dropped together on reload. */
    private final String owner;

    RifleApi(String owner) {
        this.owner = owner;
    }

    public static void read(Reader r) {
        reader = r;
    }

    public void on(String event, Consumer<RifleScriptEvents.Event> listener) {
        RifleScriptEvents.on(owner, event, listener);
    }

    /** Drops the listeners these scripts registered. */
    public void clearListeners() {
        RifleScriptEvents.clear(owner);
    }

    /** Every chip of the rifle and the highest level it goes to. */
    public Map<String, Integer> augments() {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (String name : RifleNames.SHARED) {
            out.put(name, 5);
        }
        out.putAll(RifleNames.OWN);
        return out;
    }

    /** What a rifle with these chip levels does. */
    public Map<String, Object> statsFor(Map<String, ? extends Number> augments) {
        Map<String, Integer> levels = new LinkedHashMap<>();
        augments.forEach((name, level) -> levels.put(name, level.intValue()));
        return stats(new RifleUpgrades(levels));
    }

    public static Map<String, Object> stats(RifleUpgrades chips) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("capacity", chips.capacity());
        out.put("range", chips.range());
        out.put("damage", chips.damage());
        out.put("energyPerShot", chips.shotCost());
        out.put("chainHops", chips.chainHops());
        out.put("chainRange", chips.chainRange());
        out.put("pierceTargets", chips.pierceTargets());
        out.put("stunTicks", chips.stunTicks());
        out.put("looting", chips.looting());
        out.put("friendFilter", chips.friendFilter());
        out.put("hostileLock", chips.hostileLock());
        out.put("collector", chips.collector());
        return out;
    }

    /** The rifle a player holds: energy, augments and the stats. Null when they hold none. */
    public Map<String, Object> heldRifle(String player) {
        Reader r = reader;
        return r == null ? null : r.heldRifle(player);
    }
}
