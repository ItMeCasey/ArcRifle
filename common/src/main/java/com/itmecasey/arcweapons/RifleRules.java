package com.itmecasey.arcweapons;

/** The numbers of the bare rifle. Plain Java; written up in UPGRADES.md. */
public final class RifleRules {
    /** FE a bare rifle holds. */
    public static final int CAPACITY = 1_000_000;
    /** FE one shot takes before chips. */
    public static final int SHOT_COST = 5_000;
    /** Damage of one hit: three hearts. */
    public static final float DAMAGE = 6.0F;
    /** Blocks a bare rifle reaches. */
    public static final int RANGE = 16;
    /** Ticks between shots. */
    public static final int COOLDOWN = 8;
    /** Each mob a shot passes through takes this share of the one before it. */
    public static final double PIERCE_FALLOFF = 0.85;
    /** How far a mob's drops are searched for when the Collector chip is fitted, in blocks. */
    public static final double COLLECT_RADIUS = 3.0;

    private RifleRules() {
    }
}
