package com.kuronami.ricetomeetyou.network;

import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class RamenOrderNetwork {

    private RamenOrderNetwork() {
    }

    public static void handle(RamenOrderPayload payload, ServerPlayNetworking.Context context) {
        ServerPlayer serverPlayer = context.player();
        if (!RamenStyles.JIRO.equals(payload.form()) && !RamenStyles.ICHIRAN.equals(payload.form())) {
            return;
        }
        //? if >=26.1 {
        /*var level = serverPlayer.level();
        *///?} else {
        var level = serverPlayer.serverLevel();
        //?}

        var pos = payload.pos();
        // 読み込まれていない場所・手の届かない器（遠くの他人の器）は書き換えない。
        if (!level.isLoaded(pos)
                //? if >=26.1 {
                /*|| serverPlayer.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > ServingVesselMenu.MAX_DISTANCE_SQR) {
                *///?} else {
                || serverPlayer.distanceToSqr(pos.getCenter()) > ServingVesselMenu.MAX_DISTANCE_SQR) {
                //?}

            return;
        }
        if (level.getBlockEntity(pos) instanceof VesselBlockEntity vessel
                && payload.form().equals(vessel.selectedDish())) {
            vessel.selectOrder(new RamenOrderData("", payload.form(), payload.values()));
        }
    }
}
