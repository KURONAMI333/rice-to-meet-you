package com.kuronami.ricetomeetyou.network;

import java.util.function.Supplier;

import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;

import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public final class RamenOrderNetwork {

    private RamenOrderNetwork() {
    }

    public static void handle(RamenOrderPayload payload, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.setPacketHandled(true);
        ServerPlayer serverPlayer = context.getSender();
        if (serverPlayer == null) {
            return;
        }
        var level = serverPlayer.serverLevel();
        var pos = payload.pos();
        // 読み込まれていない場所・手の届かない器（遠くの他人の器）は書き換えない。
        if (!level.isLoaded(pos)
                || serverPlayer.distanceToSqr(pos.getCenter()) > ServingVesselMenu.MAX_DISTANCE_SQR) {
            return;
        }
        if (!RamenStyles.JIRO.equals(payload.form()) && !RamenStyles.ICHIRAN.equals(payload.form())) {
            return;
        }
        if (level.getBlockEntity(pos) instanceof VesselBlockEntity vessel
                && payload.form().equals(vessel.selectedDish())) {
            vessel.selectOrder(new RamenOrderData("", payload.form(), payload.values()));
        }
    }
}
