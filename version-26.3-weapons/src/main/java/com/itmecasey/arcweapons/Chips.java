package com.itmecasey.arcweapons;

import static com.itmecasey.arcweapons.WeaponRules.*;

import java.util.Map;

/**
 * What a weapon does with the chips fitted to it and what the player chose on its settings page. Plain Java; the numbers are in
 * {@link WeaponRules} and written up in UPGRADES.md. A chip the weapon does not take does nothing.
 */
public record Chips(Weapon weapon, Map<String, Integer> fitted, Map<String, Integer> settings) {
    /** Targeting modes, in the order the settings page cycles through them. */
    public static final int ALL = 0;
    public static final int NO_FRIENDS = 1;
    public static final int HOSTILES_ONLY = 2;

    public Chips(Weapon weapon, Map<String, Integer> fitted) {
        this(weapon, fitted, Map.of());
    }

    public static Chips bare(Weapon weapon) {
        return new Chips(weapon, Map.of());
    }

    private int level(String augment) {
        if (!weapon.slots.contains(augment)) {
            return 0;
        }
        return Math.clamp(fitted.getOrDefault(augment, 0), 0, WeaponNames.maxLevel(augment));
    }

    /** What the player chose on the settings page: an upper limit, or the chip's full value when nothing was chosen. */
    private int limited(String setting, int least, int full) {
        return Math.clamp(settings.getOrDefault(setting, full), least, full);
    }

    /** How loud the weapon's sounds are, 0 to 1. */
    public float volume() {
        return Math.clamp(settings.getOrDefault("volume", 100), 0, 100) / 100.0F;
    }

    /** The swatch picked on the settings page, or -1 for the weapon's own color. */
    public int swatch() {
        int picked = settings.getOrDefault("color", -1);
        return picked >= 0 && picked < COLORS.length ? picked : -1;
    }

    /** The color of the weapon's effects, as 0xRRGGBB. */
    public int color() {
        return swatch() < 0 ? weapon.defaultColor : COLORS[swatch()];
    }

    /** FE the weapon holds. */
    public int capacity() {
        return weapon.usesCells() ? CELL_TOOL_CAPACITY : CAPACITY[level("capacity")];
    }

    /** Shots a full magazine holds; 0 for a weapon that runs on FE. */
    public int magazine() {
        return switch (weapon) {
            case PISTOL -> PISTOL_MAGAZINE[level("capacity")];
            case SMG -> SMG_MAGAZINE[level("capacity")];
            default -> 0;
        };
    }

    /** Ticks a reload takes; Efficiency takes 10% off a level. */
    public int reloadTicks() {
        int base = switch (weapon) {
            case PISTOL -> PISTOL_RELOAD;
            case SMG -> SMG_RELOAD;
            default -> 0;
        };
        return (int) Math.round(base * (1.0 - 0.1 * level("efficiency")));
    }

    /** Blocks a beam or bolt reaches; 0 for the bow and the sword. */
    public int range() {
        int full = switch (weapon) {
            case RIFLE -> RIFLE_RANGE[level("range")];
            case PISTOL -> PISTOL_RANGE[level("range")];
            case SMG -> SMG_RANGE[level("range")];
            default -> 0;
        };
        return full == 0 ? 0 : limited("range", 1, full);
    }

    /** Blocks a tick a fully drawn bow's arrow leaves at. */
    public double arrowSpeed() {
        return BOW_SPEED * BOW_RANGE[level("range")];
    }

    /** Who the weapon may hit: everything without the Targeting chip, and with it what the settings page says. */
    public int targeting() {
        if (level("targeting") == 0) {
            return ALL;
        }
        return Math.clamp(settings.getOrDefault("targeting", NO_FRIENDS), ALL, HOSTILES_ONLY);
    }

    public boolean friendFilter() {
        return targeting() == NO_FRIENDS;
    }

    public boolean hostileLock() {
        return targeting() == HOSTILES_ONLY;
    }

    public boolean collector() {
        return level("collector") > 0;
    }

    /** How many times lightning jumps on after its target. The sword has jumps of its own; Chain Arc adds to them. */
    public int chainHops() {
        int own = weapon == Weapon.SWORD ? SWORD_HOPS : 0;
        return limited("jumps", 0, own + HOPS[level("chain_arc")]);
    }

    /** How far, in blocks, it can jump from one mob to the next. */
    public double chainRange() {
        double chip = JUMP[level("chain_arc")];
        return weapon == Weapon.SWORD ? Math.max(SWORD_JUMP, chip) : chip;
    }

    /** Damage of the jump that starts from a mob that took {@code from}. */
    public float chainDamage(float from) {
        double kept = FALLOFF[level("chain_arc")];
        return (float) (from * (weapon == Weapon.SWORD ? Math.max(SWORD_FALLOFF, kept) : kept));
    }

    /** Mobs a shot passes through after the first. */
    public int pierceTargets() {
        return limited("pierce", 0, EXTRA_TARGETS[level("pierce")]);
    }

    /** Walls a bolt bounces off toward another mob. */
    public int ricochets() {
        return limited("ricochet", 0, RICOCHETS[level("ricochet")]);
    }

    /** The Overdrive level in use. */
    public int overdrive() {
        return limited("overdrive", 0, level("overdrive"));
    }

    /** Arrows one release of the bow looses. */
    public int arrows() {
        return limited("arrows", 1, ARROWS[level("multishot")]);
    }

    /** Ticks a swing keeps deflecting projectiles; 0 with no Parry chip. */
    public int parryTicks() {
        return PARRY_TICKS[level("parry")];
    }

    public double parryReach() {
        return PARRY_REACH[level("parry")];
    }

    /** Ticks of stun on a hit mob; 0 with no chip. */
    public int stunTicks() {
        return STUN[level("static_stun")];
    }

    /** The share of a killed mob's health the player takes back: 10% a level. */
    public double lifeDrawShare() {
        return 0.10 * level("life_draw");
    }

    /** The Looting level a kill gets. */
    public int looting() {
        return level("looting");
    }

    /** Damage of the weapon's main hit, before armor. */
    public float damage() {
        return switch (weapon) {
            case RIFLE -> RIFLE_DAMAGE;
            case PISTOL -> PISTOL_DAMAGE;
            case SMG -> SMG_DAMAGE;
            case BOW -> BOW_DAMAGE;
            case SWORD -> (float) (1 + SWORD_BASE_DAMAGE) + SWORD_POWER_DAMAGE;
        };
    }

    /** Damage of the mob after {@code passed} others on the line: each takes {@link WeaponRules#PIERCE_FALLOFF} of the last. */
    public float pierceDamage(int passed) {
        return (float) (damage() * Math.pow(PIERCE_FALLOFF, passed));
    }

    private int cost(int base) {
        double cost = base
                * (1.0 + 0.12 * level("chain_arc") + 0.10 * level("pierce") + 0.08 * level("static_stun")
                + 0.05 * level("looting") + 0.15 * level("life_draw") + 0.25 * level("multishot") + 0.05 * level("parry"))
                * (1.0 - 0.1 * level("efficiency"));
        return Math.max(1, (int) Math.round(cost));
    }

    /** FE one use takes, with the chips: a rifle shot, a bow release or a powered sword hit. 0 for the cell weapons. */
    public int energyCost() {
        return switch (weapon) {
            case RIFLE -> cost(RIFLE_SHOT_COST);
            case BOW -> cost(BOW_COST);
            case SWORD -> cost(SWORD_HIT_COST);
            default -> 0;
        };
    }

    /** FE a crescent wave takes. */
    public int waveCost() {
        return weapon == Weapon.SWORD ? cost(SWORD_WAVE_COST) : 0;
    }

    /** How far up the levels the whole weapon is, 0 bare to 1. The rifle's beam grows with it. */
    public double power() {
        int total = 0;
        for (String augment : fitted.keySet()) {
            total += Math.min(5, level(augment));
        }
        return Math.min(1.0, total / 32.0);
    }
}
