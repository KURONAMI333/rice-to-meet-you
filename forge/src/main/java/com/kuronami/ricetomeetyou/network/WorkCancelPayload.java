package com.kuronami.ricetomeetyou.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/** Cancels one started work. The id keeps a late cancel from removing a newer work at the same block. */
public record WorkCancelPayload(BlockPos pos, long workId) {

    public static void encode(WorkCancelPayload payload, FriendlyByteBuf buf) {
        buf.writeBlockPos(payload.pos());
        buf.writeLong(payload.workId());
    }

    public static WorkCancelPayload decode(FriendlyByteBuf buf) {
        return new WorkCancelPayload(buf.readBlockPos(), buf.readLong());
    }
}
