package com.itmecasey.arcweapons;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arcdriller.item.DrillMining;
import com.itmecasey.arcweapons.item.ArcRifleItem;
import com.itmecasey.arcweapons.net.ShotPayload;
import com.itmecasey.arcweapons.script.RifleScriptEvents;
import com.itmecasey.barelycore.api.network.BarelyCorePayloads;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The server side of a shot: aim, hit the mobs on the line, jump on from the last one, pay, and tell clients what to draw. */
public final class RifleShot {
    private RifleShot() {
    }

    /** One mob a shot hit, and the damage it took. */
    public record Hit(LivingEntity target, float damage, int hop) {
    }

    /** What a shot did, for the self test and the scripts. */
    public record Result(List<Hit> hits, int kills, int cost) {
    }

    /** Fires the rifle held in this hand. False, and nothing spent, if it is empty. */
    public static boolean fire(ServerPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        RifleUpgrades chips = ArcRifleItem.upgrades(stack);
        DrillMining.refill(player, stack);
        boolean creative = player.getAbilities().instabuild;
        int cost = chips.shotCost();
        ServerLevel level = player.serverLevel();
        if (!creative && ArcDrillItem.energy(stack) < cost) {
            level.playSound(null, player.blockPosition(), ModContent.EMPTY, SoundSource.PLAYERS, chips.volume(), 1.0F);
            return false;
        }
        Result result = shoot(player, hand, chips);
        if (!creative) {
            ArcDrillItem.setEnergy(stack, ArcDrillItem.energy(stack) - cost);
        }
        player.getCooldowns().addCooldown(stack.getItem(), RifleRules.COOLDOWN);
        return true;
    }

    /** Aims, damages and sends the effect. The energy is the caller's. */
    public static Result shoot(ServerPlayer player, InteractionHand hand, RifleUpgrades chips) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        double range = chips.range();
        BlockHitResult wall = level.clip(new ClipContext(eye, eye.add(look.scale(range)), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        double reach = wall.getType() == HitResult.Type.MISS ? range : wall.getLocation().distanceTo(eye);
        Vec3 end = eye.add(look.scale(reach));

        List<Hit> hits = new ArrayList<>();
        List<ShotPayload.Segment> segments = new ArrayList<>();
        List<LivingEntity> line = along(player, chips, eye, end);
        int passed = 0;
        Vec3 last = end;
        for (LivingEntity target : line) {
            if (passed > chips.pierceTargets()) {
                break;
            }
            hits.add(new Hit(target, chips.pierceDamage(passed), 0));
            last = target.getBoundingBox().getCenter();
            passed++;
        }
        // the line stops at the last mob it passes through, or at the wall
        segments.add(new ShotPayload.Segment(eye, hits.isEmpty() ? end : last, 1.0F, true));

        // the chain starts from the last mob on the line
        if (!hits.isEmpty() && chips.chainHops() > 0) {
            chain(player, chips, hits, segments);
        }

        int kills = 0;
        Set<LivingEntity> killed = new HashSet<>();
        for (Hit hit : hits) {
            if (damage(player, hit, chips)) {
                kills++;
                killed.add(hit.target());
            }
            if (!hit.target().isAlive()) {
                killed.add(hit.target());
            }
        }
        if (chips.collector()) {
            for (LivingEntity dead : killed) {
                collect(player, dead);
            }
        }

        level.playSound(null, player.blockPosition(), ModContent.SHOT, SoundSource.PLAYERS, chips.volume(), 0.95F + level.getRandom().nextFloat() * 0.1F);
        BarelyCorePayloads.sendToTracking(level, player.blockPosition(),
                new ShotPayload(player.getId(), hand == InteractionHand.MAIN_HAND, (float) chips.power(), segments));
        if (RifleScriptEvents.heard("shot")) {
            RifleScriptEvents.fire(new RifleScriptEvents.Event("shot", player.getName().getString(),
                    level.dimension().location().toString(), player.getBlockX(), player.getBlockY(), player.getBlockZ(),
                    hits.isEmpty() ? "" : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                            .getKey(hits.get(0).target().getType()).toString(), hits.size(), hits.stream().mapToDouble(Hit::damage).sum()));
        }
        return new Result(hits, kills, chips.shotCost());
    }

    /** The valid mobs on the line, nearest first. */
    private static List<LivingEntity> along(ServerPlayer player, RifleUpgrades chips, Vec3 eye, Vec3 end) {
        AABB box = new AABB(eye, end).inflate(1.0);
        List<LivingEntity> near = player.level().getEntitiesOfClass(LivingEntity.class, box, e -> Targets.valid(e, player, chips));
        List<LivingEntity> line = new ArrayList<>();
        for (LivingEntity candidate : near) {
            Optional<Vec3> hit = candidate.getBoundingBox().inflate(0.2).clip(eye, end);
            if (hit.isPresent()) {
                line.add(candidate);
            }
        }
        line.sort(Comparator.comparingDouble(e -> e.distanceToSqr(eye)));
        return line;
    }

    /** Jumps from the last mob on the line to the nearest unhit one in range, and on, losing damage at each jump. */
    private static void chain(ServerPlayer player, RifleUpgrades chips, List<Hit> hits, List<ShotPayload.Segment> segments) {
        Set<LivingEntity> reached = new HashSet<>();
        hits.forEach(hit -> reached.add(hit.target()));
        Hit from = hits.get(hits.size() - 1);
        for (int hop = 1; hop <= chips.chainHops(); hop++) {
            double reach = chips.chainRange();
            LivingEntity current = from.target();
            List<LivingEntity> near = player.level().getEntitiesOfClass(LivingEntity.class,
                    current.getBoundingBox().inflate(reach), e -> !reached.contains(e) && Targets.valid(e, player, chips)
                            && e.distanceTo(current) <= reach && current.hasLineOfSight(e));
            if (near.isEmpty()) {
                return;
            }
            LivingEntity next = near.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(current))).get();
            float damage = chips.chainDamage(from.damage(), hop);
            Hit jump = new Hit(next, damage, hop);
            hits.add(jump);
            reached.add(next);
            // each jump is a thinner, dimmer arc than the one before
            segments.add(new ShotPayload.Segment(current.getBoundingBox().getCenter(), next.getBoundingBox().getCenter(),
                    (float) Math.pow(0.8, hop), false));
            // each jump zaps where it lands, a little higher each time
            player.level().playSound(null, next.blockPosition(), ModContent.JUMP, SoundSource.PLAYERS, chips.volume(), 1.0F + 0.08F * (hop - 1));
            from = jump;
        }
    }

    /** True if the hit killed the mob. */
    private static boolean damage(ServerPlayer player, Hit hit, RifleUpgrades chips) {
        LivingEntity target = hit.target();
        boolean hurt = target.hurt(player.level().damageSources().playerAttack(player), hit.damage());
        if (hurt && target.isAlive() && chips.stunTicks() > 0) {
            // the last jump of a chain stuns longest, a mob on the line least
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, chips.stunTicks() + 4 * hit.hop(), 6, false, true), player);
        }
        if (hurt && !target.isAlive() && chips.lifeDrawShare() > 0) {
            // Life Draw: a share of the dead mob's health goes to the shooter
            player.heal((float) (target.getMaxHealth() * chips.lifeDrawShare()));
            player.level().playSound(null, player.blockPosition(), ModContent.LIFE_DRAW, SoundSource.PLAYERS, chips.volume(), 1.0F);
            player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, player.getX(), player.getY() + 1.2, player.getZ(), 3, 0.3, 0.3, 0.3, 0.0);
        }
        if (hurt && !target.isAlive() && RifleScriptEvents.heard("kill")) {
            RifleScriptEvents.fire(new RifleScriptEvents.Event("kill", player.getName().getString(),
                    player.level().dimension().location().toString(), target.getBlockX(), target.getBlockY(), target.getBlockZ(),
                    net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString(), hit.hop(), hit.damage()));
        }
        return hurt && !target.isAlive();
    }

    /** Collector: what a mob just dropped goes into the shooter's inventory, and its experience to the shooter. */
    private static void collect(ServerPlayer player, LivingEntity dead) {
        AABB around = dead.getBoundingBox().inflate(RifleRules.COLLECT_RADIUS);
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
