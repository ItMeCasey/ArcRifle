package com.itmecasey.arcweapons;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;

/** Who a shot may hit, from the chips on the rifle. */
public final class Targets {
    private Targets() {
    }

    /** True if the rifle may hit this entity. */
    public static boolean valid(LivingEntity target, ServerPlayer shooter, RifleUpgrades chips) {
        if (target == shooter || !target.isAlive() || target.isSpectator() || target instanceof ArmorStand || !target.isAttackable()) {
            return false;
        }
        if (target instanceof Player other && !shooter.canHarmPlayer(other)) {
            return false;
        }
        if (chips.hostileLock() && !hostile(target, shooter)) {
            return false;
        }
        return !chips.friendFilter() || !friendly(target);
    }

    /** What the No Friends mode spares: pets, villagers, golems, players, and anything with a name tag. */
    public static boolean friendly(LivingEntity target) {
        if (target instanceof Player || target instanceof AbstractVillager || target instanceof IronGolem
                || target instanceof SnowGolem || target.hasCustomName()) {
            return true;
        }
        return target instanceof OwnableEntity pet && pet.getOwner() != null;
    }

    /** What the Hostiles Only mode allows: hostile mobs, and any mob that is after the shooter. */
    public static boolean hostile(LivingEntity target, ServerPlayer shooter) {
        return target instanceof Enemy || target instanceof Mob mob && mob.getTarget() == shooter;
    }
}
