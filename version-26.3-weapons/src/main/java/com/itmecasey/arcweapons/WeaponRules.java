package com.itmecasey.arcweapons;

/** The numbers of the bare weapons and of the chips, level by level. Plain Java; written up in UPGRADES.md. Index 0 is no chip. */
public final class WeaponRules {
    // FE weapons: rifle, bow, sword
    public static final int[] CAPACITY = {1_000_000, 2_500_000, 5_000_000, 10_000_000, 25_000_000, 50_000_000};
    /** What the pistol and the SMG report to Arc Driller as their FE capacity. They do not run on FE, and it divides by this. */
    public static final int CELL_TOOL_CAPACITY = 1;

    public static final int[] HOPS = {0, 1, 2, 3, 4, 6};
    public static final double[] JUMP = {0, 3, 3.5, 4, 4.5, 5};
    public static final double[] FALLOFF = {0, 0.60, 0.65, 0.70, 0.75, 0.80};
    public static final int[] EXTRA_TARGETS = {0, 1, 2, 3, 4, 6};
    public static final int[] STUN = {0, 20, 30, 40, 50, 60};
    /** Each mob a shot passes through takes this share of the one before it. */
    public static final double PIERCE_FALLOFF = 0.85;
    /** How far a mob's drops are searched for when the Collector chip is fitted, in blocks. */
    public static final double COLLECT_RADIUS = 3.0;

    // rifle
    public static final int RIFLE_SHOT_COST = 5_000;
    public static final float RIFLE_DAMAGE = 6.0F;
    public static final int[] RIFLE_RANGE = {16, 24, 32, 40, 52, 64};
    public static final int RIFLE_COOLDOWN = 8;

    // pistol and SMG
    public static final float PISTOL_DAMAGE = 5.0F;
    public static final int PISTOL_COOLDOWN = 6;
    public static final int[] PISTOL_RANGE = {32, 40, 48, 56, 72, 96};
    public static final int[] PISTOL_MAGAZINE = {12, 16, 20, 24, 30, 36};
    public static final int PISTOL_RELOAD = 30;
    public static final float SMG_DAMAGE = 2.5F;
    /** Ticks between SMG shots before Overdrive. */
    public static final int SMG_INTERVAL = 3;
    public static final int[] SMG_RANGE = {28, 36, 44, 52, 64, 80};
    public static final int[] SMG_MAGAZINE = {40, 50, 60, 75, 90, 120};
    public static final int SMG_RELOAD = 44;
    /** How far an SMG bolt can stray from the crosshair, in degrees. */
    public static final double SMG_SPREAD = 1.5;
    /** Blocks a bolt covers a tick; Arc Effects draws its bullet at the same speed. */
    public static final double BOLT_SPEED = 2.4;
    /** How far from the wall it hit a ricocheting bolt looks for its next mob, in blocks. */
    public static final double RICOCHET_REACH = 12.0;
    public static final int[] RICOCHETS = {0, 1, 2, 3};
    /** How much of the base fire rate each Overdrive level adds once the trigger has been held for {@link #OVERDRIVE_RAMP} ticks. */
    public static final double OVERDRIVE_PER_LEVEL = 0.25;
    public static final int OVERDRIVE_RAMP = 60;

    // bow
    public static final int BOW_COST = 12_000;
    /** Damage of the mob the arrow lands on, and of the lightning on the mobs around it, at full draw. */
    public static final float BOW_DAMAGE = 10.0F;
    public static final float BOW_BURST_DAMAGE = 6.0F;
    public static final double BOW_BURST_RADIUS = 3.5;
    /** Blocks a tick an arrow leaves at, at full draw, and how Range raises it. */
    public static final double BOW_SPEED = 2.4;
    public static final double[] BOW_RANGE = {1.0, 1.1, 1.2, 1.3, 1.45, 1.6};
    public static final double ARROW_GRAVITY = 0.05;
    public static final double ARROW_DRAG = 0.99;
    public static final int ARROW_LIFE = 200;
    public static final int[] ARROWS = {1, 3, 4, 5};
    /** Degrees between neighboring arrows of a Multishot fan. */
    public static final double FAN_DEGREES = 8.0;
    public static final double MIN_DRAW = 0.1;

    // sword
    /** The blade's attack damage attribute on top of a player's own 1: what it does with no energy left. */
    public static final double SWORD_BASE_DAMAGE = 5.0;
    /** Added to a powered hit at full swing charge, for 14 in all. */
    public static final float SWORD_POWER_DAMAGE = 8.0F;
    public static final double SWORD_ATTACK_SPEED = -2.4;
    public static final int SWORD_HIT_COST = 3_000;
    public static final int SWORD_WAVE_COST = 8_000;
    /** Jumps the sword's lightning makes with no Chain Arc chip; the chip's jumps come on top. */
    public static final int SWORD_HOPS = 2;
    public static final double SWORD_JUMP = 4.0;
    public static final double SWORD_FALLOFF = 0.60;
    public static final float WAVE_DAMAGE = 8.0F;
    public static final int WAVE_RANGE = 8;
    /** Half width of the crescent where it starts, how much it widens a block, and half its height. */
    public static final double WAVE_HALF_WIDTH = 1.2;
    public static final double WAVE_WIDEN = 0.2;
    public static final double WAVE_HALF_HEIGHT = 1.5;
    public static final int[] PARRY_TICKS = {0, 6, 9, 12};
    public static final double[] PARRY_REACH = {0, 3.5, 4.0, 5.0};

    private WeaponRules() {
    }

    /**
     * The velocity, no faster than {@code speed}, whose arrow arc passes through the point (x, y, z) from where it starts, taking
     * the flattest such arc; null if the point is out of reach.
     */
    public static double[] zero(double x, double y, double z, double speed) {
        // after whole ticks the arrow is at v * run - fall; between two ticks it flies straight
        double run = 0, fall = 0, step = 1, drop = 0;
        for (int tick = 0; tick < ARROW_LIFE; tick++) {
            for (int part = 1; part <= 20; part++) {
                double f = part / 20.0;
                double s = run + step * f, up = y + fall + drop * f;
                double vx = x / s, vy = up / s, vz = z / s;
                if (vx * vx + vy * vy + vz * vz <= speed * speed) {
                    return new double[] {vx, vy, vz};
                }
            }
            run += step;
            fall += drop;
            step *= ARROW_DRAG;
            drop = drop * ARROW_DRAG + ARROW_GRAVITY;
        }
        return null;
    }

    /**
     * Shots an SMG has earned after its trigger was held for {@code ticks}, not counting the first. The rate starts at one shot
     * every {@link #SMG_INTERVAL} ticks and climbs evenly over {@link #OVERDRIVE_RAMP} ticks to its Overdrive top.
     */
    public static double smgShots(int ticks, int overdrive) {
        double top = OVERDRIVE_PER_LEVEL * overdrive;
        double ramp = Math.min(ticks, OVERDRIVE_RAMP);
        double area = ticks + top * (ramp * ramp / (2.0 * OVERDRIVE_RAMP) + Math.max(0, ticks - OVERDRIVE_RAMP));
        return area / SMG_INTERVAL;
    }

    /** True if an SMG fires on the tick that is {@code held} ticks after its trigger went down. */
    public static boolean smgFires(int held, int overdrive) {
        if (held <= 0) {
            return held == 0;
        }
        return Math.floor(smgShots(held, overdrive) + 1e-9) > Math.floor(smgShots(held - 1, overdrive) + 1e-9);
    }

    /** How far a bow is drawn after {@code ticks}, 0 to 1, on the vanilla bow's curve. */
    public static double draw(int ticks) {
        double t = ticks / 20.0;
        return Math.clamp((t * t + 2 * t) / 3, 0.0, 1.0);
    }
}
