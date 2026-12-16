package com.itmecasey.arcweapons.client;

import com.itmecasey.arcdriller.beam.BeamMath;
import com.itmecasey.arcdriller.beam.Vec;
import com.itmecasey.arcdriller.client.BeamPipeline;
import com.itmecasey.arcdriller.client.BeamQuads;
import com.itmecasey.arcdriller.client.BeamRenderer;
import java.util.Random;
import java.util.function.DoubleUnaryOperator;
import com.itmecasey.arcweapons.net.ShotPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * The rifle's shot, drawn the way Arc Driller draws its plasma stream: one wavy path as a halo, a body and a white-hot core
 * stacked on each other, a thinner second stream, bands of light running along it, a flicker, and glows where it lands and
 * leaves. Amber instead of the drill's red and magenta. A shot shows for a few ticks and fades. The line is the stream; each
 * chain jump is one of the drill's lightning arcs, jagged and re-striking, thinner and dimmer with every jump.
 */
public final class HelixBeam {
    /** Ticks a shot shows. */
    static final int LIFE = 10;
    private static final int SEGMENTS = 40;
    private static final double WAVES = 0.42;
    private static final double AMPLITUDE = 0.16;
    private static final double SPEED = 0.55;

    static final int HALO = 0xC25200;
    static final int BODY = 0xFFA21F;
    static final int CORE = 0xFFF1C2;
    static final int SECOND = 0xFF7A00;
    /** The drill's lightning arc colors, so a jump reads as the same bolt. */
    static final int ARC_GLOW = 0x16B8E8;
    static final int ARC_CORE = 0xD8FFFF;

    /** Where the barrel tip is, from the point the drill's muzzle is matched to: right, up and forward, in blocks. Tuned by screenshot. */
    static final double NUDGE_RIGHT = -0.13;
    static final double NUDGE_UP = 0.26;
    static final double NUDGE_FORWARD = 0.0;

    private record Active(ShotPayload shot, double start) {
    }

    private record Seg(Vec from, Vec to, float strength) {
    }

    private static final List<Active> ACTIVE = new ArrayList<>();

    private HelixBeam() {
    }

    public static void add(ShotPayload shot) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        ACTIVE.add(new Active(shot, minecraft.level.getGameTime()));
    }

    private static Vec3 muzzle(Player player, InteractionHand hand, float partialTick) {
        Vec3 base = BeamRenderer.muzzle(player, hand, partialTick);
        Vec3 look = player.getViewVector(partialTick);
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
        Vec3 up = right.cross(look).normalize();
        return base.add(right.scale(NUDGE_RIGHT)).add(up.scale(NUDGE_UP)).add(look.scale(NUDGE_FORWARD));
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, Vec3 camera, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            ACTIVE.clear();
            return;
        }
        double time = minecraft.level.getGameTime() + partialTick;
        ACTIVE.removeIf(active -> time - active.start() > LIFE);
        for (Active active : ACTIVE) {
            double age = time - active.start();
            ShotPayload shot = active.shot();
            Entity shooter = minecraft.level.getEntity(shot.shooter());
            List<Seg> segments = new ArrayList<>();
            for (ShotPayload.Segment segment : shot.segments()) {
                Vec3 from = segment.fromMuzzle() && shooter instanceof Player player
                        ? muzzle(player, shot.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, partialTick)
                        : segment.from();
                segments.add(new Seg(BeamRenderer.local(from, camera), BeamRenderer.local(segment.to(), camera), segment.strength()));
            }
            collector.submitCustomGeometry(poseStack, BeamPipeline.TYPE, (pose, buffer) -> {
                BeamQuads quads = new BeamQuads(pose, buffer);
                for (int i = 0; i < segments.size(); i++) {
                    draw(quads, segments.get(i), age, time, i);
                }
            });
        }
    }

    private static List<Vec> stream(Vec from, Vec to, double time, double phase) {
        List<Vec> points = new ArrayList<>(SEGMENTS + 1);
        for (int i = 0; i <= SEGMENTS; i++) {
            points.add(BeamMath.wave(from, to, i / (double) SEGMENTS, time, WAVES, AMPLITUDE, SPEED, phase));
        }
        return points;
    }

    /** Thin where it leaves the rifle, so it does not swallow the first person view. */
    private static double taper(double t) {
        return Math.min(1.0, 0.2 + t * 2.2);
    }

    /** Bright bands that run along the shot. */
    private static double pulse(double t, double time) {
        return 0.8 + 0.2 * Math.sin(t * 22.0 + time * 0.9);
    }

    private static void draw(BeamQuads quads, Seg seg, double age, double time, int index) {
        double length = seg.to().sub(seg.from()).length();
        if (length < 0.05) {
            return;
        }
        if (index > 0) {
            arcs(quads, seg, age, time, length, index);
            return;
        }
        double fade = Math.pow(Math.max(0.0, 1.0 - age / LIFE), 0.8) * (0.6 + 0.4 * seg.strength());
        double w = seg.strength();
        double flicker = 0.92 + 0.08 * Math.sin(time * 2.3);
        List<Vec> main = stream(seg.from(), seg.to(), time, index * 1.7);
        List<Vec> second = stream(seg.from(), seg.to(), time, 2.4 + index * 1.7);
        quads.ribbon(main, HALO, t -> 0.36 * w * taper(t) * flicker, t -> 0.6 * pulse(t, time) * fade, 0.0);
        quads.ribbon(main, BODY, t -> 0.13 * w * taper(t) * flicker, t -> 0.9 * pulse(t, time) * fade, 0.004);
        quads.ribbon(main, CORE, t -> 0.045 * w * taper(t), t -> fade, 0.008);
        quads.ribbon(second, SECOND, t -> 0.08 * w * taper(t), t -> 0.6 * pulse(t, time + 5) * fade, 0.002);

        Vec end = seg.to();
        quads.glow(end, HALO, 0.55 * w * flicker, 0.7 * fade);
        quads.glow(end, BODY, 0.3 * w * flicker, 0.75 * fade);
        quads.glow(end, CORE, 0.11 * w, 0.95 * fade);
        if (index == 0) {
            quads.glow(seg.from(), BODY, 0.07, 0.8 * fade);
        }
    }

    /** A chain jump: three bolts, each jumping to a new shape on its own clock, brightest the instant it strikes, with forks. */
    private static void arcs(BeamQuads quads, Seg seg, double age, double time, double length, int index) {
        double fade = Math.pow(Math.max(0.0, 1.0 - age / LIFE), 0.8);
        double w = 0.55 + 0.45 * seg.strength();
        // short jumps get smaller zigzags, or they turn into a knot
        double size = Math.min(1.0, length / 3.0);
        for (int arc = 0; arc < 3; arc++) {
            double clock = time / (1.5 + arc * 0.45) + arc * 0.37 + index * 0.21;
            long strike = index * 7919L + (long) Math.floor(clock) * 31 + arc * 977L;
            double strength = (1.0 - 0.45 * (clock - Math.floor(clock))) * (arc == 2 ? 0.55 : 1.0) * fade * seg.strength();
            double weight = (arc == 2 ? 0.6 : 1.0) * w;
            List<Vec> bolt = BeamMath.bolt(seg.from(), seg.to(), strike, 5, (0.26 + 0.07 * arc) * size);
            streak(quads, bolt, t -> weight, strength);
            Random random = new Random(strike);
            for (List<Vec> fork : BeamMath.forks(bolt, strike, arc == 2 ? 1 : 3, 0.75 * size)) {
                streak(quads, fork, t -> (1.0 - 0.85 * t) * 0.65 * weight, strength * 0.8);
            }
            if (arc < 2 && bolt.size() > 12) {
                Vec knot = bolt.get(6 + random.nextInt(bolt.size() - 12));
                quads.glow(knot, ARC_GLOW, 0.14, 0.7 * strength);
                quads.glow(knot, ARC_CORE, 0.045, 0.95 * strength);
            }
        }
        quads.glow(seg.to(), ARC_GLOW, 0.3 * w, 0.75 * fade * seg.strength());
        quads.glow(seg.to(), ARC_CORE, 0.1, 0.95 * fade * seg.strength());
    }

    private static void streak(BeamQuads quads, List<Vec> path, DoubleUnaryOperator width, double strength) {
        quads.streak(path, ARC_GLOW, t -> 0.05 * width.applyAsDouble(t), 0.55 * strength, 0.006);
        quads.streak(path, ARC_CORE, t -> 0.012 * width.applyAsDouble(t), strength, 0.012);
    }
}
