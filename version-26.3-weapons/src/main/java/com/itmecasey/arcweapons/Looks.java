package com.itmecasey.arcweapons;

import com.itmecasey.arceffects.api.Anchor;
import com.itmecasey.arceffects.api.ArcEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Everything the weapons show and play. All drawing is Arc Effects', asked for on the server in the weapon's color; the effects
 * are silent and the sounds are this mod's own events, scaled by the weapon's volume setting.
 */
public final class Looks {
    /** How long a rifle shot shows, in ticks. */
    static final int RIFLE_LIFE = 10;
    /**
     * Where each weapon's emitter is, from Arc Effects' usual muzzle point: right, up and forward, in blocks. The rifle's was
     * tuned by screenshot; the others are worked out from it and from each model's emitter and hand transform.
     */
    static Vec3 nudge(Weapon weapon) {
        return switch (weapon) {
            case RIFLE -> new Vec3(-0.13, 0.26, 0.0);
            case PISTOL -> new Vec3(-0.13, 0.32, 0.02);
            case SMG -> new Vec3(-0.13, 0.30, 0.10);
            case BOW -> new Vec3(-0.21, 0.21, -0.26);
            case SWORD -> Vec3.ZERO;
        };
    }

    private Looks() {
    }

    /** The front of the weapon in that hand, or the eyes of a player who is not in the world to be followed. */
    static Anchor muzzle(ServerPlayer player, InteractionHand hand, Weapon weapon) {
        return player.level().getEntity(player.getId()) == player ? Anchor.hand(player, hand, nudge(weapon)) : Anchor.at(player.getEyePosition());
    }

    public static void sound(ServerLevel level, Vec3 at, String name, Chips chips, float pitch) {
        SoundEvent event = ModContent.sound(name);
        level.playSound(null, at.x, at.y, at.z, event, SoundSource.PLAYERS, chips.volume(), pitch);
    }

    /** The same color, darker or (above 1) washed toward white. */
    static int shade(int rgb, double amount) {
        int out = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int channel = rgb >> shift & 0xFF;
            double value = amount <= 1 ? channel * amount : channel + (255 - channel) * (amount - 1);
            out |= (int) Math.clamp(value, 0, 255) << shift;
        }
        return out;
    }

    static void rifleLine(ServerLevel level, ServerPlayer player, InteractionHand hand, Chips chips, Vec3 end) {
        ArcEffects.Builder line = ArcEffects.preset("rifle");
        if (chips.picked() >= 0) {
            int color = chips.color();
            line.colors(shade(color, 0.7), color, shade(color, 1.75)).secondColor(shade(color, 0.85));
        }
        line.power((float) chips.power()).from(muzzle(player, hand, Weapon.RIFLE)).to(Anchor.at(end)).life(RIFLE_LIFE).silent().play(level);
    }

    /** One jump of chained lightning. The rifle's own jumps keep their cyan until a color is picked. */
    static void jump(ServerLevel level, Chips chips, Entity from, Entity to, int hop) {
        ArcEffects.Builder jump = ArcEffects.preset("rifle_jump");
        if (chips.weapon() != Weapon.RIFLE || chips.picked() >= 0) {
            jump.arcColors(chips.color(), shade(chips.color(), 1.8));
        }
        jump.count(hop).strength((float) Math.pow(0.8, hop)).power((float) chips.power())
                .from(Anchor.at(from.getBoundingBox().getCenter())).to(Anchor.at(to.getBoundingBox().getCenter()))
                .life(RIFLE_LIFE).silent().play(level);
    }

    static void bolt(ServerLevel level, Anchor from, Vec3 origin, Vec3 end, Chips chips) {
        int life = (int) Math.ceil(origin.distanceTo(end) / WeaponRules.BOLT_SPEED) + 16;
        ArcEffects.preset("bullet").color(chips.color()).width(chips.weapon() == Weapon.SMG ? 0.75F : 1.0F)
                .from(from).to(Anchor.at(end)).life(life).silent().play(level);
    }

    static void hit(ServerLevel level, Vec3 at, Chips chips) {
        ArcEffects.preset("hit_marker").color(chips.color()).radius(0.7F).from(Anchor.at(at)).life(10).silent().play(level);
    }

    static void arrowTrail(ServerLevel level, Anchor from, Vec3 to, Chips chips) {
        ArcEffects.beam("straight", "plasma").color(chips.color()).width(0.55F).from(from).to(Anchor.at(to)).life(7).silent().play(level);
    }

    static void burst(ServerLevel level, Vec3 at, Chips chips) {
        ArcEffects.preset("burst").color(chips.color()).radius((float) WeaponRules.BOW_BURST_RADIUS).light(6)
                .from(Anchor.at(at)).life(22).silent().play(level);
    }

    static void lightning(ServerLevel level, Vec3 from, Entity to, Chips chips) {
        ArcEffects.beam("straight", "lightning").color(chips.color()).width(0.8F)
                .from(Anchor.at(from)).to(Anchor.at(to.getBoundingBox().getCenter())).life(12).silent().play(level);
    }

    /** One frame of the sword's crescent: a curved blade of plasma, its horns trailing behind its middle. */
    static void crescent(ServerLevel level, Chips chips, Vec3 center, Vec3 forward, Vec3 right, double halfWidth) {
        // drawn from its middle out to each horn, so it does not sweep in from one side
        for (int side = -1; side <= 1; side += 2) {
            ArcEffects.Builder wave = ArcEffects.beam("chain", "plasma").color(chips.color()).width(0.9F);
            for (int i = 0; i < 4; i++) {
                double t = i / 3.0 * side;
                Vec3 point = center.add(right.scale(t * halfWidth)).add(forward.scale(-0.9 * t * t));
                if (i == 0) {
                    wave.from(Anchor.at(point));
                } else {
                    wave.to(Anchor.at(point));
                }
            }
            wave.life(4).silent().play(level);
        }
    }

    static void parry(ServerLevel level, Vec3 at, Chips chips) {
        ArcEffects.preset("crackle").color(chips.color()).radius(0.8F).from(Anchor.at(at)).life(10).silent().play(level);
    }
}
