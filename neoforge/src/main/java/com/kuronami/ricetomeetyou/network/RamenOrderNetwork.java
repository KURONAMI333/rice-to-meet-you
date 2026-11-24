package com.kuronami.ricetomeetyou.network;

import com.kuronami.ricetomeetyou.dish.RamenOrderData;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;

import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;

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
            if (!RamenStyles.JIRO.equals(payload.form()) && !RamenStyles.ICHIRAN.equals(payload.form())) {
                return;
            }
            //? if >=26.1 {
            /* var level = serverPlayer.level();
            var pos = payload.pos();
            // 読み込まれていない場所・手の届かない器（遠くの他人の器）は書き換えない。
            if (!level.isLoaded(pos)
                    || serverPlayer.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) > ServingVesselMenu.MAX_DISTANCE_SQR) {
            *///?} else {
            var level = serverPlayer.serverLevel();
            var pos = payload.pos();
            // 読み込まれていない場所・手の届かない器（遠くの他人の器）は書き換えない。
            if (!level.isLoaded(pos)
                    || serverPlayer.distanceToSqr(pos.getCenter()) > ServingVesselMenu.MAX_DISTANCE_SQR) {
            //?}
                return;
            }
            if (level.getBlockEntity(pos) instanceof VesselBlockEntity vessel
                    && payload.form().equals(vessel.selectedDish())) {
                vessel.selectOrder(new RamenOrderData("", payload.form(), payload.values()));
            }
        });
    }
}
