package com.itmecasey.arcweapons;

import com.itmecasey.arcweapons.script.WeaponScriptEvents;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** What all five weapons do to a mob they hit: the damage, and then Static Stun, Life Draw, Collector and the script events. */
public final class Hits {
    private Hits() {
    }

    /**
     * Damages a mob in the player's name and applies the chips. A weapon that hits faster than a mob's damage cooldown, or with
     * several projectiles at once, asks for every hit to count. True if the hit killed the mob.
     */
    public static boolean damage(ServerPlayer player, Chips chips, LivingEntity target, float amount, int hop, boolean everyHit) {
        if (!target.isAlive()) {
            return false;
        }
        if (everyHit) {
            target.invulnerableTime = 0;
        }
        ServerLevel level = player.serverLevel();
        if (!target.hurt(level.damageSources().playerAttack(player), amount)) {
            return false;
        }
        after(player, chips, target, amount, hop);
        return !target.isAlive();
    }

    /** The chips' part of a hit that has already been dealt. */
    public static void after(ServerPlayer player, Chips chips, LivingEntity target, float amount, int hop) {
        ServerLevel level = player.serverLevel();
        if (target.isAlive()) {
            if (chips.stunTicks() > 0) {
                // a mob at the end of a chain is stunned longest
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, chips.stunTicks() + 4 * hop, 6, false, true), player);
            }
            return;
        }
        if (chips.lifeDrawShare() > 0) {
            player.heal((float) (target.getMaxHealth() * chips.lifeDrawShare()));
            Looks.sound(level, player.position(), "life_draw", chips, 1.0F);
            level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.2, player.getZ(), 3, 0.3, 0.3, 0.3, 0.0);
        }
        if (chips.collector()) {
            collect(player, target);
        }
        if (WeaponScriptEvents.heard("kill")) {
            WeaponScriptEvents.fire(new WeaponScriptEvents.Event("kill", player.getName().getString(),
                    level.dimension().location().toString(), target.getBlockX(), target.getBlockY(), target.getBlockZ(),
                    type(target), hop, amount, chips.weapon().key()));
        }
    }

    static String type(LivingEntity mob) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
    }

    /** Tells scripts that a weapon attacked. */
    static void fired(ServerPlayer player, Chips chips, String subject, int count, double damage) {
        if (WeaponScriptEvents.heard("shot")) {
            WeaponScriptEvents.fire(new WeaponScriptEvents.Event("shot", player.getName().getString(),
                    player.level().dimension().location().toString(), player.getBlockX(), player.getBlockY(), player.getBlockZ(),
                    subject, count, damage, chips.weapon().key()));
        }
    }

    /**
     * Lightning jumping on from a mob that took {@code amount}: each jump goes to the nearest valid mob in reach that it can see,
     * never one already in {@code reached}. Returns how many mobs it reached.
     */
    public static int chain(ServerPlayer player, Chips chips, LivingEntity from, float amount, Set<LivingEntity> reached) {
        ServerLevel level = player.serverLevel();
        reached.add(from);
        LivingEntity current = from;
        float damage = amount;
        int jumps = 0;
        for (int hop = 1; hop <= chips.chainHops(); hop++) {
            LivingEntity next = nearest(player, chips, current, reached);
            if (next == null) {
                break;
            }
            damage = chips.chainDamage(damage);
            reached.add(next);
            Looks.jump(level, chips, current, next, hop);
            Looks.sound(level, next.position(), "chain_jump", chips, 1.0F + 0.08F * (hop - 1));
            damage(player, chips, next, damage, hop, true);
            current = next;
            jumps++;
        }
        return jumps;
    }

    private static LivingEntity nearest(ServerPlayer player, Chips chips, LivingEntity from, Set<LivingEntity> reached) {
        double reach = chips.chainRange();
        List<LivingEntity> near = player.level().getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(reach),
                e -> !reached.contains(e) && Targets.valid(e, player, chips) && e.distanceTo(from) <= reach && from.hasLineOfSight(e));
        return near.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(from))).orElse(null);
    }

    /** Collector: what a mob just dropped goes into the player's inventory, and its experience to the player. */
    private static void collect(ServerPlayer player, LivingEntity dead) {
        AABB around = dead.getBoundingBox().inflate(WeaponRules.COLLECT_RADIUS);
        for (ItemEntity drop : player.level().getEntitiesOfClass(ItemEntity.class, around, item -> item.tickCount < 2)) {
            ItemStack stack = drop.getItem().copy();
            player.getInventory().add(stack);
            if (stack.isEmpty()) {
                drop.discard();
            } else {
                drop.setItem(stack);
            }
        }
        for (ExperienceOrb orb : player.level().getEntitiesOfClass(ExperienceOrb.class, around, o -> o.tickCount < 2)) {
            player.giveExperiencePoints(orb.getValue());
            orb.discard();
        }
    }
}
