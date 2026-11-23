package com.kuronami.ricetomeetyou.network;

import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class RamenOrderNetwork {

    private RamenOrderNetwork() {
    }

    public static void handle(RamenOrderPayload payload, IPayloadContext context) {
        Player player = context.player();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        context.enqueueWork(() -> {
            if (serverPlayer.serverLevel().getBlockEntity(payload.pos()) instanceof VesselBlockEntity vessel) {
                vessel.selectOrder(new RamenOrderData("", payload.form(), payload.values()));
            }
        });
    }
}
