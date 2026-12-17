package com.itmecasey.arcweapons;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcdriller.item.DrillMining;
import com.itmecasey.arcweapons.item.ArcSwordItem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The server side of the sword: the lightning a powered hit chains on, the crescent wave of a charged swing, and Parry. */
public final class Blade {
    private static final class Wave {
        ServerPlayer owner;
        ServerLevel level;
        Chips chips;
        Vec3 pos;
        Vec3 forward;
        Vec3 right;
        int traveled;
        final Set<LivingEntity> hit = new HashSet<>();
    }

    private record Guard(ServerPlayer player, Chips chips, int ticks) {
    }

    private static final List<Wave> WAVES = new ArrayList<>();
    private static final Map<ServerPlayer, Guard> GUARDS = new HashMap<>();

    private Blade() {
    }

    /** True if the sword has the energy for a powered hit, or needs none. */
    public static boolean powered(ItemStack stack, Chips chips, boolean creative) {
        return creative || ArcDrillItem.energy(stack) >= chips.energyCost();
    }

    /** A melee hit has landed. With energy for it, the hit is paid for and its lightning chains on. */
    public static void hit(ServerPlayer player, ItemStack stack, LivingEntity target) {
        Chips chips = ((ArcSwordItem) stack.getItem()).chips(stack);
        boolean creative = player.getAbilities().instabuild;
        DrillMining.refill(player, stack);
        if (!powered(stack, chips, creative)) {
            Looks.sound(player.serverLevel(), player.position(), "gun_empty", chips, 1.0F);
            return;
        }
        if (!creative) {
            ArcDrillItem.setEnergy(stack, ArcDrillItem.energy(stack) - chips.energyCost());
        }
        Looks.sound(player.serverLevel(), target.position(), "sword_hit", chips, 1.0F);
        Hits.after(player, chips, target, chips.damage(), 0);
        int jumps = Hits.chain(player, chips, target, chips.damage(), new HashSet<>());
        Hits.fired(player, chips, "", 1 + jumps, chips.damage());
    }

    /** A swing of the sword, hit or miss. {@code charged} is whether the attack meter was full when it began. */
    public static void swing(ServerPlayer player, ItemStack stack, boolean charged) {
        Chips chips = ((ArcSwordItem) stack.getItem()).chips(stack);
        if (chips.parryTicks() > 0) {
            Guard guard = new Guard(player, chips, chips.parryTicks());
            GUARDS.put(player, guard);
            deflect(guard);
        }
        if (charged) {
            wave(player, stack, chips);
        }
    }

    /** Throws the crescent. False, and nothing spent, without the energy for it. */
    public static boolean wave(ServerPlayer player, ItemStack stack, Chips chips) {
        boolean creative = player.getAbilities().instabuild;
        DrillMining.refill(player, stack);
        int cost = chips.waveCost();
        if (!creative) {
            if (ArcDrillItem.energy(stack) < cost) {
                return false;
            }
            ArcDrillItem.setEnergy(stack, ArcDrillItem.energy(stack) - cost);
        }
        Wave wave = new Wave();
        wave.owner = player;
        wave.level = player.serverLevel();
        wave.chips = chips;
        wave.forward = player.getLookAngle();
        float yaw = player.getYRot() * ((float) Math.PI / 180.0F);
        wave.right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        wave.pos = player.getEyePosition().add(0, -0.35, 0);
        WAVES.add(wave);
        Looks.sound(wave.level, wave.pos, "sword_wave", chips, 1.0F);
        Hits.fired(player, chips, "", 1, WeaponRules.WAVE_DAMAGE);
        return true;
    }

    public static int waves() {
        return WAVES.size();
    }

    static void clear() {
        WAVES.clear();
        GUARDS.clear();
    }

    /** Moves every wave a block on, and runs the parries that are still open. */
    public static void tick() {
        ArcSwordItem.endPower();
        WAVES.removeIf(wave -> !step(wave));
        GUARDS.values().removeIf(guard -> guard.ticks() <= 1 || guard.player().isRemoved()
                || !(guard.player().getMainHandItem().getItem() instanceof ArcSwordItem));
        GUARDS.replaceAll((player, guard) -> {
            deflect(guard);
            return new Guard(player, guard.chips(), guard.ticks() - 1);
        });
    }

    private static boolean step(Wave wave) {
        if (wave.owner.isRemoved() || wave.owner.level() != wave.level || wave.traveled >= WeaponRules.WAVE_RANGE) {
            return false;
        }
        Vec3 next = wave.pos.add(wave.forward);
        if (wave.level.clip(new ClipContext(wave.pos, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, wave.owner))
                .getType() != HitResult.Type.MISS) {
            return false;
        }
        Vec3 from = wave.pos;
        wave.pos = next;
        wave.traveled++;
        double half = WeaponRules.WAVE_HALF_WIDTH + WeaponRules.WAVE_WIDEN * wave.traveled;
        // it leaves the blade, in the right hand, and comes to the middle over its first blocks
        double out = Math.max(0, 1 - (wave.traveled - 1) / 3.0);
        Looks.crescent(wave.level, wave.chips, next.add(wave.right.scale(0.7 * out)), wave.forward, wave.right, half * (1 - 0.6 * out));
        AABB box = new AABB(from, next).inflate(half + 1, WeaponRules.WAVE_HALF_HEIGHT + 2, half + 1);
        for (LivingEntity mob : wave.level.getEntitiesOfClass(LivingEntity.class, box,
                e -> !wave.hit.contains(e) && Targets.valid(e, wave.owner, wave.chips))) {
            AABB body = mob.getBoundingBox();
            Vec3 offset = body.getCenter().subtract(from);
            double along = offset.dot(wave.forward);
            double across = Math.abs(offset.dot(wave.right));
            boolean inHeight = body.maxY >= next.y - WeaponRules.WAVE_HALF_HEIGHT && body.minY <= next.y + WeaponRules.WAVE_HALF_HEIGHT;
            double girth = body.getXsize() / 2;
            if (along < -girth || along > 1 + girth || across > half + girth || !inHeight
                    || wave.level.clip(new ClipContext(from, body.getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, wave.owner))
                    .getType() != HitResult.Type.MISS) {
                continue;
            }
            wave.hit.add(mob);
            Looks.hit(wave.level, body.getCenter(), wave.chips);
            Hits.damage(wave.owner, wave.chips, mob, WeaponRules.WAVE_DAMAGE, 0, true);
        }
        return wave.traveled < WeaponRules.WAVE_RANGE;
    }

    /** Sends every projectile that is coming at the player, in reach and not behind them, back where it came from. */
    private static void deflect(Guard guard) {
        ServerPlayer player = guard.player();
        double reach = guard.chips().parryReach();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        for (Projectile shot : player.level().getEntitiesOfClass(Projectile.class, player.getBoundingBox().inflate(reach),
                p -> p.isAlive() && p.getOwner() != player)) {
            Vec3 velocity = shot.getDeltaMovement();
            Vec3 toward = eye.subtract(shot.position());
            if (velocity.lengthSqr() < 1e-4 || velocity.dot(toward) <= 0 || look.dot(toward.normalize().scale(-1)) < -0.2) {
                continue;
            }
            var owner = shot.getOwner();
            Vec3 back = owner != null && owner.isAlive() ? owner.getBoundingBox().getCenter().subtract(shot.position()).normalize() : look;
            shot.setDeltaMovement(back.scale(Math.max(1.0, velocity.length())));
            shot.setOwner(player);
            shot.hurtMarked = true;
            Looks.parry(player.serverLevel(), shot.position(), guard.chips());
            Looks.sound(player.serverLevel(), shot.position(), "parry", guard.chips(), 1.0F);
        }
    }
}
