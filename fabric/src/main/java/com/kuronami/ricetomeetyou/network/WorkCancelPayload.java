package com.kuronami.ricetomeetyou.network;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.core.BlockPos;
//? if >=1.21 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?} else {
/*import net.minecraft.network.FriendlyByteBuf;
*/
//?}
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

/** Cancels one started work. The id keeps a late cancel from removing a newer work at the same block. */
//? if >=1.21 {
public record WorkCancelPayload(BlockPos pos, long workId) implements CustomPacketPayload {
//?} else {
/*public record WorkCancelPayload(BlockPos pos, long workId) {
*/
//?}

    //? if >=1.21 {
    public static final Type<WorkCancelPayload> TYPE =
            //? if >=1.21.11 {
            /*new Type<>(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "work_cancel"));
            *///?} else if >=1.21 {
            new Type<>(ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "work_cancel"));
            //?} else {
            /*new Type<>(com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "work_cancel"));
            *///?}

    public static final StreamCodec<RegistryFriendlyByteBuf, WorkCancelPayload> CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeBlockPos(payload.pos());
                        buf.writeLong(payload.workId());
                    },
                    buf -> new WorkCancelPayload(buf.readBlockPos(), buf.readLong()));
    //?} else {
/*    public static final ResourceLocation ID =
            new ResourceLocation(RiceToMeetYou.MODID, "work_cancel");

    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeLong(this.workId);
    }

    public static WorkCancelPayload read(FriendlyByteBuf buf) {
        return new WorkCancelPayload(buf.readBlockPos(), buf.readLong());
    }
*/
    //?}

    //? if >=1.21 {
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    //?}
}
