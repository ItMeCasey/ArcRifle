package com.itmecasey.arcweapons;

import com.itmecasey.arceffects.api.Anchor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The pistol's and the SMG's bolts in flight. They are not entities: the server moves each one along its line every tick, and
 * what players see is Arc Effects' bullet, which crosses the same line at the same speed.
 */
public final class Bolts {
    private static final class Bolt {
        ServerPlayer owner;
        ServerLevel level;
        Chips chips;
        Vec3 pos;
        Vec3 dir;
        double left;
        int bounces;
        int passed;
        double traveled;
        /** The mob that was under the crosshair when the trigger was pulled, and how far off it was. */
        LivingEntity aimed;
        double aimedAt;
        final Set<LivingEntity> hit = new HashSet<>();
    }

    private static final List<Bolt> FLYING = new ArrayList<>();

    private Bolts() {
    }

    static void fire(ServerPlayer player, InteractionHand hand, Chips chips, double spread) {
        Bolt bolt = new Bolt();
        bolt.owner = player;
        bolt.level = player.serverLevel();
        bolt.chips = chips;
        bolt.pos = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        bolt.left = chips.range();
        Vec3 reach = bolt.pos.add(look.scale(bolt.left));
        BlockHitResult sight = wall(bolt, bolt.pos, reach);
        if (sight.getType() != HitResult.Type.MISS) {
            reach = sight.getLocation();
        }
        List<LivingEntity> under = RifleShot.along(player, chips, bolt.pos, reach);
        if (!under.isEmpty()) {
            bolt.aimed = under.get(0);
            bolt.aimedAt = bolt.aimed.getBoundingBox().getCenter().distanceTo(bolt.pos);
        } else if (spread > 0) {
            var random = player.getRandom();
            double size = Math.tan(Math.toRadians(spread));
            look = look.add(random.triangle(0, size), random.triangle(0, size), random.triangle(0, size)).normalize();
        }
        bolt.dir = look;
        bolt.bounces = chips.ricochets();
        FLYING.add(bolt);
        Looks.bolt(bolt.level, Looks.muzzle(player, hand, chips.weapon()), bolt.pos,
                bolt.aimed == null ? end(bolt) : RifleShot.on(bolt.aimed, bolt.pos, reach), chips);
    }

    /** Where the bolt will stop if nothing moves: the wall, the last mob it can pass through, or the end of its range. */
    private static Vec3 end(Bolt bolt) {
        Vec3 to = bolt.pos.add(bolt.dir.scale(bolt.left));
        BlockHitResult wall = wall(bolt, bolt.pos, to);
        if (wall.getType() != HitResult.Type.MISS) {
            to = wall.getLocation();
        }
        int more = bolt.chips.pierceTargets() + 1 - bolt.passed;
        for (LivingEntity mob : RifleShot.along(bolt.owner, bolt.chips, bolt.pos, to)) {
            if (!bolt.hit.contains(mob) && --more <= 0) {
                return mob.getBoundingBox().inflate(0.2).clip(bolt.pos, to).orElse(to);
            }
        }
        return to;
    }

    private static BlockHitResult wall(Bolt bolt, Vec3 from, Vec3 to) {
        return bolt.level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, bolt.owner));
    }

    public static int inFlight() {
        return FLYING.size();
    }

    static void clear() {
        FLYING.clear();
    }

    /** Moves every bolt one tick on. */
    public static void tick() {
        FLYING.removeIf(bolt -> !step(bolt));
    }

    /** One tick of one bolt. False when it is spent. */
    private static boolean step(Bolt bolt) {
        if (bolt.owner.isRemoved() || bolt.owner.level() != bolt.level) {
            return false;
        }
        double length = Math.min(WeaponRules.BOLT_SPEED, bolt.left);
        Vec3 from = bolt.pos;
        Vec3 to = from.add(bolt.dir.scale(length));
        BlockHitResult wall = wall(bolt, from, to);
        boolean blocked = wall.getType() != HitResult.Type.MISS;
        if (blocked) {
            to = wall.getLocation();
        }
        List<LivingEntity> line = new ArrayList<>(RifleShot.along(bolt.owner, bolt.chips, from, to));
        // the mob that was aimed at is hit when the bolt gets to it, even if it has stepped off the line since
        LivingEntity aimed = bolt.aimed;
        if (aimed != null && bolt.traveled + length >= bolt.aimedAt) {
            bolt.aimed = null;
            if (!line.contains(aimed) && !bolt.hit.contains(aimed) && Targets.valid(aimed, bolt.owner, bolt.chips)
                    && wall(bolt, from, aimed.getBoundingBox().getCenter()).getType() == HitResult.Type.MISS) {
                line.add(0, aimed);
            }
        }
        bolt.traveled += length;
        for (LivingEntity mob : line) {
            if (!bolt.hit.add(mob)) {
                continue;
            }
            Looks.hit(bolt.level, mob.getBoundingBox().inflate(0.2).clip(from, to).orElse(mob.getBoundingBox().getCenter()), bolt.chips);
            Hits.damage(bolt.owner, bolt.chips, mob, bolt.chips.pierceDamage(bolt.passed), 0, true);
            if (++bolt.passed > bolt.chips.pierceTargets()) {
                return false;
            }
            if (bolt.passed == 1) {
                Vec3 through = RifleShot.on(mob, from, to);
                Looks.bolt(bolt.level, Anchor.at(through), through, end(bolt), bolt.chips);
            }
        }
        if (blocked) {
            return ricochet(bolt, to.add(Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(0.05)));
        }
        bolt.pos = to;
        bolt.left -= length;
        return bolt.left > 1e-6;
    }

    /** Ricochet: off a wall toward the nearest mob the bolt has not hit and can see from there. False when there is none. */
    private static boolean ricochet(Bolt bolt, Vec3 point) {
        if (bolt.bounces <= 0) {
            return false;
        }
        double reach = WeaponRules.RICOCHET_REACH;
        LivingEntity next = bolt.level.getEntitiesOfClass(LivingEntity.class, new AABB(point, point).inflate(reach),
                        e -> !bolt.hit.contains(e) && Targets.valid(e, bolt.owner, bolt.chips)
                                && e.getBoundingBox().getCenter().distanceTo(point) <= reach
                                && wall(bolt, point, e.getBoundingBox().getCenter()).getType() == HitResult.Type.MISS)
                .stream().min(Comparator.comparingDouble(e -> e.getBoundingBox().getCenter().distanceToSqr(point))).orElse(null);
        if (next == null) {
            return false;
        }
        bolt.bounces--;
        bolt.aimed = null;
        bolt.pos = point;
        bolt.dir = next.getBoundingBox().getCenter().subtract(point).normalize();
        bolt.left = reach + 1;
        Looks.bolt(bolt.level, Anchor.at(point), point, end(bolt), bolt.chips);
        Looks.sound(bolt.level, point, "ricochet", bolt.chips, 1.0F);
        return true;
    }
}
