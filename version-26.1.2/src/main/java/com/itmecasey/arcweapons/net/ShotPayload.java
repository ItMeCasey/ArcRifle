package com.itmecasey.arcweapons.net;

import com.itmecasey.arcweapons.ModContent;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
// core-bypass: the payload type is the vanilla interface; it is sent and received through BarelyCorePayloads
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

/**
 * Tells clients what a shot looked like: who fired it, from which hand, how far up the chips the rifle is, and the line it
 * drew. The first segment leaves the rifle's muzzle; the rest are the jumps from one mob to the next.
 */
// core-bypass: the payload type is the vanilla interface; it is sent and received through BarelyCorePayloads
public record ShotPayload(int shooter, boolean mainHand, float power, List<Segment> segments) implements CustomPacketPayload {
    /** More segments than this are not worth drawing. */
    public static final int MAX_SEGMENTS = 12;

    /** One stretch of the shot. {@code strength} is 1 for the line and smaller for each jump; {@code fromMuzzle} starts it at the rifle. */
    public record Segment(Vec3 from, Vec3 to, float strength, boolean fromMuzzle) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Segment> CODEC = StreamCodec.composite(
                Vec3.STREAM_CODEC, Segment::from,
                Vec3.STREAM_CODEC, Segment::to,
                ByteBufCodecs.FLOAT, Segment::strength,
                ByteBufCodecs.BOOL, Segment::fromMuzzle,
                Segment::new);
    }

    public static final Type<ShotPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ModContent.MODID, "shot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ShotPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ShotPayload::shooter,
            ByteBufCodecs.BOOL, ShotPayload::mainHand,
            ByteBufCodecs.FLOAT, ShotPayload::power,
            Segment.CODEC.apply(ByteBufCodecs.list(MAX_SEGMENTS)), ShotPayload::segments,
            ShotPayload::new);

    @Override
    public Type<ShotPayload> type() {
        return TYPE;
    }
}
