package com.kuronami.ricetomeetyou.network;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

/** Cancels one started work. The id keeps a late cancel from removing a newer work at the same block. */
public record WorkCancelPayload(BlockPos pos, long workId) implements CustomPacketPayload {

    public static final Type<WorkCancelPayload> TYPE =
            //? if >=1.21.11 {
            /* new Type<>(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "work_cancel"));
            *///?} else {
            new Type<>(ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "work_cancel"));
            //?}

    public static final StreamCodec<RegistryFriendlyByteBuf, WorkCancelPayload> CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeBlockPos(payload.pos());
                        buf.writeLong(payload.workId());
                    },
                    buf -> new WorkCancelPayload(buf.readBlockPos(), buf.readLong()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
