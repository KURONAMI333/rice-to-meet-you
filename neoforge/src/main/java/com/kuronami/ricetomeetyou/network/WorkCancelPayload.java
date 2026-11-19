package com.kuronami.ricetomeetyou.network;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record WorkCancelPayload(BlockPos pos) implements CustomPacketPayload {

    public static final Type<WorkCancelPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "work_cancel"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WorkCancelPayload> CODEC =
            StreamCodec.of(
                    (buf, payload) -> buf.writeBlockPos(payload.pos()),
                    buf -> new WorkCancelPayload(buf.readBlockPos()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
