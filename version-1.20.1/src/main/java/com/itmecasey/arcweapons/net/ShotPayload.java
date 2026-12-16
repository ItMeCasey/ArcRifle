package com.itmecasey.arcweapons.net;

import com.itmecasey.arcweapons.ModContent;
import com.itmecasey.barelycore.api.network.BarelyCorePayload;
import com.itmecasey.barelycore.api.network.PayloadCodec;
import com.itmecasey.barelycore.api.network.PayloadType;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * Tells clients what a shot looked like: who fired it, from which hand, how far up the chips the rifle is, and the line it
 * drew. The first segment leaves the rifle's muzzle; the rest are the jumps from one mob to the next.
 */
public record ShotPayload(int shooter, boolean mainHand, float power, List<Segment> segments) implements BarelyCorePayload {
    /** More segments than this are not worth drawing. */
    public static final int MAX_SEGMENTS = 12;

    /** One stretch of the shot. {@code strength} is 1 for the line and smaller for each jump; {@code fromMuzzle} starts it at the rifle. */
    public record Segment(Vec3 from, Vec3 to, float strength, boolean fromMuzzle) {
    }

    public static final PayloadType<ShotPayload> TYPE = new PayloadType<>(new ResourceLocation(ModContent.MODID, "shot"));
    public static final PayloadCodec<ShotPayload> CODEC = PayloadCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.shooter());
                buf.writeBoolean(payload.mainHand());
                buf.writeFloat(payload.power());
                int count = Math.min(MAX_SEGMENTS, payload.segments().size());
                buf.writeVarInt(count);
                for (int i = 0; i < count; i++) {
                    Segment segment = payload.segments().get(i);
                    vec(buf, segment.from());
                    vec(buf, segment.to());
                    buf.writeFloat(segment.strength());
                    buf.writeBoolean(segment.fromMuzzle());
                }
            },
            buf -> {
                int shooter = buf.readVarInt();
                boolean mainHand = buf.readBoolean();
                float power = buf.readFloat();
                int count = Math.min(MAX_SEGMENTS, buf.readVarInt());
                List<Segment> segments = new ArrayList<>();
                for (int i = 0; i < count; i++) {
                    segments.add(new Segment(new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()),
                            new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readFloat(), buf.readBoolean()));
                }
                return new ShotPayload(shooter, mainHand, power, segments);
            });

    private static void vec(net.minecraft.network.FriendlyByteBuf buf, Vec3 v) {
        buf.writeDouble(v.x);
        buf.writeDouble(v.y);
        buf.writeDouble(v.z);
    }

    @Override
    public PayloadType<ShotPayload> type() {
        return TYPE;
    }
}
