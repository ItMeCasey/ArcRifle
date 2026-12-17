package com.itmecasey.arcweapons;

import com.itmecasey.arcdriller.item.ArcDrillItem;
import com.itmecasey.arceffects.api.Anchor;
import com.itmecasey.arcdriller.item.DrillMining;
import com.itmecasey.arcweapons.item.ArcRifleItem;
import java.util.ArrayList;
import java.util.Comparator;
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

/** The server side of a rifle shot: aim, hit the mobs on the line, jump on from the last one, pay, and have Arc Effects draw it. */
public final class RifleShot {
    private RifleShot() {
    }

    /** Fires the rifle held in this hand. False, and nothing spent, if it is empty. */
    public static boolean fire(ServerPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Chips chips = ((ArcRifleItem) stack.getItem()).chips(stack);
        DrillMining.refill(player, stack);
        boolean creative = player.getAbilities().instabuild;
        int cost = chips.energyCost();
        if (!creative && ArcDrillItem.energy(stack) < cost) {
            Looks.sound(player.serverLevel(), player.position(), "rifle_empty", chips, 1.0F);
            return false;
        }
        shoot(player, hand, chips);
        if (!creative) {
            ArcDrillItem.setEnergy(stack, ArcDrillItem.energy(stack) - cost);
        }
        player.getCooldowns().addCooldown(stack.getItem(), WeaponRules.RIFLE_COOLDOWN);
        return true;
    }

    /** Aims, damages and draws. The energy is the caller's. Returns how many mobs were hit. */
    public static int shoot(ServerPlayer player, InteractionHand hand, Chips chips) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        double range = chips.range();
        BlockHitResult wall = level.clip(new ClipContext(eye, eye.add(look.scale(range)), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        double reach = wall.getType() == HitResult.Type.MISS ? range : wall.getLocation().distanceTo(eye);
        Vec3 end = eye.add(look.scale(reach));

        List<LivingEntity> line = along(player, chips, eye, end);
        List<LivingEntity> struck = line.subList(0, Math.min(line.size(), 1 + chips.pierceTargets()));
        // the line stops at the last mob it passes through, or at the wall
        if (struck.isEmpty()) {
            Looks.rifleLine(level, Looks.muzzle(player, hand, Weapon.RIFLE), chips, end);
        } else {
            Vec3 first = on(struck.get(0), eye, end);
            Looks.rifleLine(level, Looks.muzzle(player, hand, Weapon.RIFLE), chips, first);
            if (struck.size() > 1) {
                Looks.rifleLine(level, Anchor.at(first), chips, on(struck.get(struck.size() - 1), eye, end));
            }
        }

        int hits = struck.size();
        for (int passed = 0; passed < struck.size(); passed++) {
            Hits.damage(player, chips, struck.get(passed), chips.pierceDamage(passed), 0, false);
        }
        if (!struck.isEmpty() && chips.chainHops() > 0) {
            // the chain starts from the last mob on the line
            Set<LivingEntity> reached = new HashSet<>(struck);
            hits += Hits.chain(player, chips, struck.get(struck.size() - 1), chips.pierceDamage(struck.size() - 1), reached);
        }

        Looks.sound(level, player.position(), "rifle_shot", chips, 0.95F + level.getRandom().nextFloat() * 0.1F);
        Hits.fired(player, chips, struck.isEmpty() ? "" : Hits.type(struck.get(0)), hits, chips.damage());
        return hits;
    }

    /** Where the line from {@code from} to {@code to} meets the mob. */
    static Vec3 on(LivingEntity mob, Vec3 from, Vec3 to) {
        return mob.getBoundingBox().inflate(0.2).clip(from, to).orElse(mob.getBoundingBox().getCenter());
    }

    /** The valid mobs on the line, nearest first. */
    static List<LivingEntity> along(ServerPlayer player, Chips chips, Vec3 from, Vec3 to) {
        List<LivingEntity> line = new ArrayList<>();
        for (LivingEntity candidate : player.level().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.0),
                e -> Targets.valid(e, player, chips))) {
            if (candidate.getBoundingBox().inflate(0.2).clip(from, to).isPresent() || candidate.getBoundingBox().inflate(0.2).contains(from)) {
                line.add(candidate);
            }
        }
        line.sort(Comparator.comparingDouble(e -> e.distanceToSqr(from)));
        return line;
    }
}
