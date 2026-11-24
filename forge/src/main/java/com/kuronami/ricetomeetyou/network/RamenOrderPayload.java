package com.kuronami.ricetomeetyou.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

public record RamenOrderPayload(BlockPos pos, String form, int[] values) {

    private static final int MAX_VALUES = 16;

    public static void encode(RamenOrderPayload payload, FriendlyByteBuf buf) {
        buf.writeBlockPos(payload.pos());
        buf.writeUtf(payload.form(), 64);
        int[] values = payload.values();
        buf.writeVarInt(values.length);
        for (int value : values) {
            buf.writeVarInt(value);
        }
    }

    public static RamenOrderPayload decode(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        String form = buf.readUtf(64);
        int count = Math.min(Math.max(buf.readVarInt(), 0), MAX_VALUES);
        int[] values = new int[count];
        for (int i = 0; i < count; i++) {
            values[i] = buf.readVarInt();
        }
        return new RamenOrderPayload(pos, form, values);
    }

    public RamenOrderPayload {
        form = form == null ? "" : form;
        values = values == null ? new int[0] : values.clone();
    }
}
