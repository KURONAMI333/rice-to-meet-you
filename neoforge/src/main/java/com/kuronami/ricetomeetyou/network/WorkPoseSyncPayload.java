package com.kuronami.ricetomeetyou.network;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.work.HandWorkType;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

public record WorkPoseSyncPayload(int entityId, boolean active, int workTypeOrdinal) implements CustomPacketPayload {

    public static final Type<WorkPoseSyncPayload> TYPE =
            //? if >=1.21.11 {
            /*new Type<>(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "work_pose_sync"));
            *///?} else {
            new Type<>(ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "work_pose_sync"));
            //?}

    public static final StreamCodec<RegistryFriendlyByteBuf, WorkPoseSyncPayload> CODEC =
            new StreamCodec<>() {
                @Override
                public void encode(RegistryFriendlyByteBuf buf, WorkPoseSyncPayload payload) {
                    buf.writeVarInt(payload.entityId());
                    buf.writeBoolean(payload.active());
                    buf.writeByte(payload.workTypeOrdinal());
                }

                @Override
                public WorkPoseSyncPayload decode(RegistryFriendlyByteBuf buf) {
                    return new WorkPoseSyncPayload(buf.readVarInt(), buf.readBoolean(), buf.readUnsignedByte());
                }
            };

    public HandWorkType work() {
        if (!this.active) {
            return null;
        }
        HandWorkType[] values = HandWorkType.values();
        return this.workTypeOrdinal >= 0 && this.workTypeOrdinal < values.length
                ? values[this.workTypeOrdinal] : HandWorkType.GRIP;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
