package com.kuronami.ricetomeetyou.network;

import java.util.Optional;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkSite;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class WorkNetwork {

    public interface SiteLookup {
        Optional<WorkSite> find(ServerLevel level, BlockPos pos);
    }

    private static SiteLookup siteLookup = (level, pos) ->
            level.getBlockEntity(pos) instanceof WorkSite site ? Optional.of(site) : Optional.empty();

    private WorkNetwork() {
    }

    public static void setSiteLookup(SiteLookup lookup) {
        siteLookup = lookup;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                WorkCompletePayload.TYPE, WorkCompletePayload.CODEC, WorkNetwork::handle);
    }

    private static void handle(WorkCompletePayload payload, IPayloadContext context) {
        Player player = context.player();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        context.enqueueWork(() -> {
            ServerLevel level = serverPlayer.serverLevel();
            siteLookup.find(level, payload.pos()).ifPresent(site -> {
                if (site instanceof DeviceBlockEntity device) {
                    DeviceKind kind = device.deviceKind();
                    if (kind == DeviceKind.STONE_MILL) {
                        device.completeHoldWork(serverPlayer.getUUID());
                        return;
                    }
                    if (kind == DeviceKind.MORTAR) {
                        device.completeSharedWork(serverPlayer.getUUID(), serverPlayer.position(),
                                payload.outcomes());
                        return;
                    }
                }
                WorkRecordManager.complete(serverPlayer.getUUID(), serverPlayer.position(),
                        payload.pos(), payload.outcomes(), site);
            });
        });
    }
}
