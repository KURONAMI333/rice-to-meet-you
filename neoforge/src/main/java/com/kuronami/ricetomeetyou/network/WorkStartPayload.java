package com.kuronami.ricetomeetyou.network;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.work.HandWorkType;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

public record WorkStartPayload(BlockPos pos, long workId, int workType, long totalMillis,
                               List<Float> needleFractions, List<Double> bandCenters) implements CustomPacketPayload {

    private static final int MAX_NEEDLES = 64;

    public static final Type<WorkStartPayload> TYPE =
            //? if >=1.21.11 {
            /* new Type<>(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "work_start"));
            *///?} else {
            new Type<>(ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "work_start"));
            //?}

    public static final StreamCodec<RegistryFriendlyByteBuf, WorkStartPayload> CODEC =
            new StreamCodec<>() {
                @Override
                public void encode(RegistryFriendlyByteBuf buf, WorkStartPayload payload) {
                    buf.writeBlockPos(payload.pos());
                    buf.writeLong(payload.workId());
                    buf.writeByte(payload.workType());
                    buf.writeLong(payload.totalMillis());
                    buf.writeVarInt(payload.needleFractions().size());
                    for (float fraction : payload.needleFractions()) {
                        buf.writeFloat(fraction);
                    }
                    buf.writeVarInt(payload.bandCenters().size());
                    for (double center : payload.bandCenters()) {
                        buf.writeDouble(center);
                    }
                }

                @Override
                public WorkStartPayload decode(RegistryFriendlyByteBuf buf) {
                    BlockPos pos = buf.readBlockPos();
                    long workId = buf.readLong();
                    int type = buf.readUnsignedByte();
                    long total = buf.readLong();
                    int needleCount = Math.min(Math.max(buf.readVarInt(), 0), MAX_NEEDLES);
                    List<Float> fractions = new ArrayList<>(needleCount);
                    for (int i = 0; i < needleCount; i++) {
                        fractions.add(buf.readFloat());
                    }
                    int bandCount = Math.min(Math.max(buf.readVarInt(), 0), MAX_NEEDLES);
                    List<Double> centers = new ArrayList<>(bandCount);
                    for (int i = 0; i < bandCount; i++) {
                        centers.add(buf.readDouble());
                    }
                    return new WorkStartPayload(pos, workId, type, total, fractions, centers);
                }
            };

    public HandWorkType work() {
        HandWorkType[] values = HandWorkType.values();
        return this.workType >= 0 && this.workType < values.length ? values[this.workType] : HandWorkType.GRIP;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
