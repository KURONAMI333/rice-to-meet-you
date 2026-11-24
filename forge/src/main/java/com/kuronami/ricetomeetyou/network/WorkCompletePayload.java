package com.kuronami.ricetomeetyou.network;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public record WorkCompletePayload(BlockPos pos, List<CheckOutcome> outcomes) {

    private static final int MAX_OUTCOMES = 64;

    public static void encode(WorkCompletePayload payload, FriendlyByteBuf buf) {
        buf.writeBlockPos(payload.pos());
        buf.writeVarInt(payload.outcomes().size());
        for (CheckOutcome outcome : payload.outcomes()) {
            buf.writeByte(outcome.ordinal());
        }
    }

    public static WorkCompletePayload decode(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        int count = Math.min(Math.max(buf.readVarInt(), 0), MAX_OUTCOMES);
        List<CheckOutcome> outcomes = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int ordinal = buf.readUnsignedByte();
            CheckOutcome[] values = CheckOutcome.values();
            outcomes.add(ordinal < values.length ? values[ordinal] : CheckOutcome.MISS);
        }
        return new WorkCompletePayload(pos, outcomes);
    }
}
