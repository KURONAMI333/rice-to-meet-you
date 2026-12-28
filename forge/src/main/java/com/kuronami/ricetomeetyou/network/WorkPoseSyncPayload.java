package com.kuronami.ricetomeetyou.network;

import com.kuronami.ricetomeetyou.work.HandWorkType;

import net.minecraft.network.FriendlyByteBuf;

public record WorkPoseSyncPayload(int entityId, boolean active, int workTypeOrdinal) {

    public static void encode(WorkPoseSyncPayload payload, FriendlyByteBuf buf) {
        buf.writeVarInt(payload.entityId());
        buf.writeBoolean(payload.active());
        buf.writeByte(payload.workTypeOrdinal());
    }

    public static WorkPoseSyncPayload decode(FriendlyByteBuf buf) {
        return new WorkPoseSyncPayload(buf.readVarInt(), buf.readBoolean(), buf.readUnsignedByte());
    }

    public HandWorkType work() {
        if (!this.active) {
            return null;
        }
        HandWorkType[] values = HandWorkType.values();
        return this.workTypeOrdinal >= 0 && this.workTypeOrdinal < values.length
                ? values[this.workTypeOrdinal] : HandWorkType.GRIP;
    }
}
