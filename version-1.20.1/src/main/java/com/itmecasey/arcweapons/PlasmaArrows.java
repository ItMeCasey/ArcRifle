package com.itmecasey.arcweapons;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcdriller.item.DrillMining;
import com.itmecasey.arceffects.api.Anchor;
import com.itmecasey.arcweapons.item.ArcBowItem;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The bow's plasma arrows in flight. They fly in an arc and burst into lightning where they land; nothing here touches blocks.
 * Like the bolts they are not entities, and Arc Effects draws them.
 */
public final class PlasmaArrows {
    private static final class Arrow {
        ServerPlayer owner;
        ServerLevel level;
        Chips chips;
        double power;
        Vec3 pos;
        Vec3 speed;
        int age;
        Anchor tail;
        /** Mobs this release's lightning has already reached: a fan of arrows bursts on a mob once. */
        Set<LivingEntity> volley;
    }

    private static final List<Arrow> FLYING = new ArrayList<>();

    private PlasmaArrows() {
    }

    /** Releases the bow held in this hand after it was drawn for {@code ticks}. False, and nothing spent, if it cannot fire. */
    public static boolean release(ServerPlayer player, InteractionHand hand, int ticks) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof ArcBowItem bow)) {
            return false;
        }
        Chips chips = bow.chips(stack);
        double power = WeaponRules.draw(ticks);
        if (power < WeaponRules.MIN_DRAW) {
            return false;
        }
        boolean creative = player.getAbilities().instabuild;
        DrillMining.refill(player, stack);
        int cost = chips.energyCost();
        if (!creative) {
            if (ArcDrillItem.energy(stack) < cost) {
                Looks.sound(player.serverLevel(), player.position(), "gun_empty", chips, 1.0F);
                return false;
            }
            ArcDrillItem.setEnergy(stack, ArcDrillItem.energy(stack) - cost);
        }
        int count = chips.arrows();
        Vec3 launch = zeroed(player, chips, chips.arrowSpeed() * power);
        Set<LivingEntity> volley = new HashSet<>();
        for (int i = 0; i < count; i++) {
            Arrow arrow = new Arrow();
            arrow.owner = player;
            arrow.level = player.serverLevel();
            arrow.chips = chips;
            arrow.power = power;
            arrow.pos = player.getEyePosition();
            arrow.speed = launch.yRot((float) -Math.toRadians((i - (count - 1) / 2.0) * WeaponRules.FAN_DEGREES));
            arrow.tail = Looks.muzzle(player, hand, chips.weapon());
            arrow.volley = volley;
            FLYING.add(arrow);
        }
        Looks.sound(player.serverLevel(), player.position(), "bow_shot", chips, 0.9F + 0.2F * (float) power);
        Hits.fired(player, chips, "", count, chips.damage() * power);
        return true;
    }

    /** The velocity that lands an arrow on whatever is under the crosshair, or a straight release if that is out of reach. */
    private static Vec3 zeroed(ServerPlayer player, Chips chips, double speed) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 far = eye.add(look.scale(128));
        BlockHitResult wall = player.level().clip(new ClipContext(eye, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        boolean block = wall.getType() != HitResult.Type.MISS;
        if (block) {
            far = wall.getLocation();
        }
        List<LivingEntity> under = RifleShot.along(player, chips, eye, far);
        if (under.isEmpty() && !block) {
            return look.scale(speed);
        }
        Vec3 to = (under.isEmpty() ? far : RifleShot.on(under.get(0), eye, far)).subtract(eye);
        double[] v = WeaponRules.zero(to.x, to.y, to.z, speed);
        return v == null ? look.scale(speed) : new Vec3(v[0], v[1], v[2]);
    }

    public static int inFlight() {
        return FLYING.size();
    }

    static void clear() {
        FLYING.clear();
    }

    /** Moves every arrow one tick on. */
    public static void tick() {
        FLYING.removeIf(arrow -> !step(arrow));
    }

    private static boolean step(Arrow arrow) {
        if (arrow.owner.isRemoved() || arrow.owner.level() != arrow.level || ++arrow.age > WeaponRules.ARROW_LIFE) {
            return false;
        }
        Vec3 from = arrow.pos;
        Vec3 to = from.add(arrow.speed);
        BlockHitResult wall = arrow.level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, arrow.owner));
        if (wall.getType() != HitResult.Type.MISS) {
            to = wall.getLocation();
        }
        List<LivingEntity> line = RifleShot.along(arrow.owner, arrow.chips, from, to);
        if (!line.isEmpty()) {
            LivingEntity struck = line.get(0);
            Vec3 point = struck.getBoundingBox().inflate(0.2).clip(from, to).orElse(struck.getBoundingBox().getCenter());
            Looks.arrowTrail(arrow.level, arrow.tail, point, arrow.chips);
            Hits.damage(arrow.owner, arrow.chips, struck, (float) (WeaponRules.BOW_DAMAGE * arrow.power), 0, true);
            // the mob it lands on has had its damage
            arrow.volley.add(struck);
            burst(arrow, point);
            return false;
        }
        Looks.arrowTrail(arrow.level, arrow.tail, to, arrow.chips);
        if (wall.getType() != HitResult.Type.MISS) {
            burst(arrow, to.add(Vec3.atLowerCornerOf(wall.getDirection().getNormal()).scale(0.1)));
            return false;
        }
        arrow.pos = to;
        arrow.tail = Anchor.at(to);
        arrow.speed = arrow.speed.scale(WeaponRules.ARROW_DRAG).add(0, -WeaponRules.ARROW_GRAVITY, 0);
        return true;
    }

    private static void burst(Arrow arrow, Vec3 point) {
        double radius = WeaponRules.BOW_BURST_RADIUS;
        Looks.burst(arrow.level, point, arrow.chips);
        Looks.sound(arrow.level, point, "bow_burst", arrow.chips, 1.0F);
        for (LivingEntity mob : arrow.level.getEntitiesOfClass(LivingEntity.class, new AABB(point, point).inflate(radius),
                e -> !arrow.volley.contains(e) && Targets.valid(e, arrow.owner, arrow.chips))) {
            Vec3 center = mob.getBoundingBox().getCenter();
            if (center.distanceTo(point) > radius || arrow.level.clip(new ClipContext(point, center, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, arrow.owner)).getType() != HitResult.Type.MISS) {
                continue;
            }
            arrow.volley.add(mob);
            Looks.lightning(arrow.level, point, mob, arrow.chips);
            Hits.damage(arrow.owner, arrow.chips, mob, (float) (WeaponRules.BOW_BURST_DAMAGE * arrow.power), 0, true);
        }
    }
}
