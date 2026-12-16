package com.itmecasey.arcweapons;

import java.util.Map;

/** What the chips fitted to a rifle do, level by level. Plain Java; the numbers are written up in UPGRADES.md. */
public record RifleUpgrades(Map<String, Integer> fitted, Map<String, Integer> settings) {
    public static final RifleUpgrades NONE = new RifleUpgrades(Map.of());

    /** With nothing turned down on the settings page. */
    public RifleUpgrades(Map<String, Integer> fitted) {
        this(fitted, Map.of());
    }

    /** What the player chose on the settings page: an upper limit, or the chip's full value when nothing was chosen. */
    private int limited(String setting, int full) {
        return Math.clamp(settings.getOrDefault(setting, full), 0, full);
    }

    /** How loud the rifle's sounds are, 0 to 1. */
    public float volume() {
        return Math.clamp(settings.getOrDefault("volume", 100), 0, 100) / 100.0F;
    }

    // index 0 is no chip
    private static final int[] CAPACITY = {RifleRules.CAPACITY, 2_500_000, 5_000_000, 10_000_000, 25_000_000, 50_000_000};
    private static final int[] RANGE = {RifleRules.RANGE, 24, 32, 40, 52, 64};
    private static final int[] HOPS = {0, 1, 2, 3, 4, 6};
    private static final double[] JUMP = {0, 3, 3.5, 4, 4.5, 5};
    private static final double[] FALLOFF = {0, 0.60, 0.65, 0.70, 0.75, 0.80};
    private static final int[] EXTRA_TARGETS = {0, 1, 2, 3, 4, 6};
    private static final int[] STUN = {0, 20, 30, 40, 50, 60};

    private int level(String augment, int max) {
        return Math.clamp(fitted.getOrDefault(augment, 0), 0, max);
    }

    public int capacity() {
        return CAPACITY[level("capacity", 5)];
    }

    public int range() {
        return Math.max(1, limited("range", RANGE[level("range", 5)]));
    }

    /** Targeting modes, in the order the settings page cycles through them. */
    public static final int ALL = 0;
    public static final int NO_FRIENDS = 1;
    public static final int HOSTILES_ONLY = 2;

    /** Who the rifle may hit: everything without the Targeting chip, and with it what the settings page says. */
    public int targeting() {
        if (level("targeting", 1) == 0) {
            return ALL;
        }
        return Math.clamp(settings.getOrDefault("targeting", NO_FRIENDS), ALL, HOSTILES_ONLY);
    }

    /** True when tamed pets, villagers, golems, players and named mobs are spared. */
    public boolean friendFilter() {
        return targeting() == NO_FRIENDS;
    }

    /** True when only hostile mobs, and neutral ones that are after the shooter, are hit. */
    public boolean hostileLock() {
        return targeting() == HOSTILES_ONLY;
    }

    public boolean collector() {
        return level("collector", 1) > 0;
    }

    /** How many times a shot jumps on after its target. */
    public int chainHops() {
        return limited("jumps", HOPS[level("chain_arc", 5)]);
    }

    /** How far, in blocks, it can jump from one mob to the next. */
    public double chainRange() {
        return JUMP[level("chain_arc", 5)];
    }

    /** Mobs a shot passes through after the first. */
    public int pierceTargets() {
        return limited("pierce", EXTRA_TARGETS[level("pierce", 5)]);
    }

    /** Ticks of stun on a hit mob; 0 with no chip. */
    public int stunTicks() {
        return STUN[level("static_stun", 5)];
    }

    /** The share of a killed mob's health the shooter takes back: 10% a level. */
    public double lifeDrawShare() {
        return 0.10 * level("life_draw", 3);
    }

    /** The Looting level a kill gets. */
    public int looting() {
        return level("looting", 3);
    }

    /** Damage of the shot's first hit. */
    public float damage() {
        return RifleRules.DAMAGE;
    }

    /** Damage of the mob after {@code passed} others on the line: each takes {@link RifleRules#PIERCE_FALLOFF} of the last. */
    public float pierceDamage(int passed) {
        return (float) (damage() * Math.pow(RifleRules.PIERCE_FALLOFF, passed));
    }

    /** Damage of the jump {@code hop} (1 for the first) that starts from a mob that took {@code from}. */
    public float chainDamage(float from, int hop) {
        return (float) (from * FALLOFF[level("chain_arc", 5)]);
    }

    /** FE a shot takes, with the chips: each effect adds to what it costs, Efficiency takes 10% off a level. */
    public int shotCost() {
        double cost = RifleRules.SHOT_COST
                * (1.0 + 0.12 * level("chain_arc", 5) + 0.10 * level("pierce", 5) + 0.08 * level("static_stun", 5)
                + 0.05 * level("looting", 3) + 0.15 * level("life_draw", 3))
                * (1.0 - 0.1 * level("efficiency", 5));
        return Math.max(1, (int) Math.round(cost));
    }

    /** How far up the levels the whole rifle is, 0 bare to 1 with everything fitted. The beam grows with it. */
    public double power() {
        int total = 0;
        for (String augment : fitted.keySet()) {
            total += level(augment, 5);
        }
        // the three shared and three leveled chips of five, plus a looting of three and the single chips
        return Math.min(1.0, total / 32.0);
    }
}
