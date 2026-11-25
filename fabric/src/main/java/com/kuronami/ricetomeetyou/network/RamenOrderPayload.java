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

//? if >=1.21 {
public record RamenOrderPayload(BlockPos pos, String form, int[] values) implements CustomPacketPayload {
//?} else {
/*public record RamenOrderPayload(BlockPos pos, String form, int[] values) {
*/
//?}

    //? if >=1.21 {
    public static final Type<RamenOrderPayload> TYPE =
            //? if >=1.21.11 {
            /*new Type<>(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "ramen_order"));
            *///?} else if >=1.21 {
            new Type<>(ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "ramen_order"));
            //?} else {
            /*new Type<>(com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "ramen_order"));
            *///?}

    public static final StreamCodec<RegistryFriendlyByteBuf, RamenOrderPayload> CODEC =
            new StreamCodec<>() {
                @Override
                public void encode(RegistryFriendlyByteBuf buf, RamenOrderPayload payload) {
                    buf.writeBlockPos(payload.pos());
                    buf.writeUtf(payload.form(), 64);
                    int[] values = payload.values();
                    buf.writeVarInt(values.length);
                    for (int value : values) {
                        buf.writeVarInt(value);
                    }
                }

                @Override
                public RamenOrderPayload decode(RegistryFriendlyByteBuf buf) {
                    BlockPos pos = buf.readBlockPos();
                    String form = buf.readUtf(64);
                    int count = Math.min(Math.max(buf.readVarInt(), 0), 16);
                    int[] values = new int[count];
                    for (int i = 0; i < count; i++) {
                        values[i] = buf.readVarInt();
                    }
                    return new RamenOrderPayload(pos, form, values);
                }
            };
    //?} else {
/*    public static final ResourceLocation ID =
            new ResourceLocation(RiceToMeetYou.MODID, "ramen_order");

    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeUtf(this.form, 64);
        buf.writeVarInt(this.values.length);
        for (int value : this.values) {
            buf.writeVarInt(value);
        }
    }

    public static RamenOrderPayload read(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        String form = buf.readUtf(64);
        int count = Math.min(Math.max(buf.readVarInt(), 0), 16);
        int[] values = new int[count];
        for (int i = 0; i < count; i++) {
            values[i] = buf.readVarInt();
        }
        return new RamenOrderPayload(pos, form, values);
    }
*/
    //?}

    public RamenOrderPayload {
        form = form == null ? "" : form;
        values = values == null ? new int[0] : values.clone();
    }

    //? if >=1.21 {
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    //?}
}
