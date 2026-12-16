package com.itmecasey.arcweapons.script;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * Events scripts listen to: {@code shot} (the rifle fired) and {@code kill} (a shot killed a mob). A listener that throws is
 * logged as one line and skipped.
 */
public final class RifleScriptEvents {
    public static final Set<String> NAMES = Set.of("shot", "kill");

    private static final Logger LOG = Logger.getLogger("arcweapons");

    private record Listener(String owner, String name, Consumer<Event> call) {
    }

    private static final List<Listener> LISTENERS = new CopyOnWriteArrayList<>();

    /**
     * What a listener receives. {@code subject} is the entity type of the first mob hit (shot) or of the mob killed (kill);
     * {@code count} is the mobs hit (shot) or the jump it died on (kill, 0 on the line); {@code damage} is all damage dealt
     * (shot) or the killing hit's.
     */
    public record Event(String name, String player, String dimension, int x, int y, int z, String subject, int count,
                        double damage) {
    }

    private RifleScriptEvents() {
    }

    static void on(String owner, String name, Consumer<Event> listener) {
        if (!NAMES.contains(name)) {
            throw new IllegalArgumentException("ArcWeapons: unknown event " + name + ", use one of shot, kill");
        }
        LISTENERS.add(new Listener(owner, name, listener));
    }

    /** Drops the listeners one kind of script registered, so that a reload does not stack them. */
    public static void clear(String owner) {
        LISTENERS.removeIf(listener -> listener.owner().equals(owner));
    }

    /** Cheap when nobody listens, so that the game code can skip collecting the values. */
    public static boolean heard(String name) {
        return LISTENERS.stream().anyMatch(listener -> listener.name().equals(name));
    }

    public static void fire(Event event) {
        for (Listener listener : LISTENERS) {
            if (listener.name().equals(event.name())) {
                try {
                    listener.call().accept(event);
                } catch (RuntimeException | LinkageError e) {
                    LOG.warning("Arc Weapons: a script listener for " + event.name() + " failed: " + e);
                }
            }
        }
    }
}
