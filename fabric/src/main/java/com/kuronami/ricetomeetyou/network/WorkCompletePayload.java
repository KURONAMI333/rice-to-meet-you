package com.kuronami.ricetomeetyou.network;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;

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

//? if >=1.21 {
public record WorkCompletePayload(BlockPos pos, List<CheckOutcome> outcomes) implements CustomPacketPayload {
//?} else {
/*public record WorkCompletePayload(BlockPos pos, List<CheckOutcome> outcomes) {
*/
//?}

    private static final int MAX_OUTCOMES = 64;

    //? if >=1.21 {
    public static final Type<WorkCompletePayload> TYPE =
            //? if >=1.21.11 {
            /*new Type<>(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "work_complete"));
            *///?} else if >=1.21 {
            new Type<>(ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "work_complete"));
            //?} else {
            /*new Type<>(com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "work_complete"));
            *///?}

    public static final StreamCodec<RegistryFriendlyByteBuf, WorkCompletePayload> CODEC =
            new StreamCodec<>() {
                @Override
                public void encode(RegistryFriendlyByteBuf buf, WorkCompletePayload payload) {
                    buf.writeBlockPos(payload.pos());
                    buf.writeVarInt(payload.outcomes().size());
                    for (CheckOutcome outcome : payload.outcomes()) {
                        buf.writeByte(outcome.ordinal());
                    }
                }

                @Override
                public WorkCompletePayload decode(RegistryFriendlyByteBuf buf) {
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
            };
    //?} else {
/*    public static final ResourceLocation ID =
            new ResourceLocation(RiceToMeetYou.MODID, "work_complete");

    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeVarInt(this.outcomes.size());
        for (CheckOutcome outcome : this.outcomes) {
            buf.writeByte(outcome.ordinal());
        }
    }

    public static WorkCompletePayload read(FriendlyByteBuf buf) {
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
*/
    //?}

    //? if >=1.21 {
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    //?}
}
