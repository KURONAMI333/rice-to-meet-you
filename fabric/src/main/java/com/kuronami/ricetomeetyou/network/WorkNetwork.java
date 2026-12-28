package com.kuronami.ricetomeetyou.network;

import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Consumer;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.sound.SoundKit;
import com.kuronami.ricetomeetyou.work.HandWorkSoundPhase;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkSite;
import com.kuronami.ricetomeetyou.work.WorkStartInfo;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
//? if >=1.21 {
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//?} else {
/*import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
*/
//?}
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public final class WorkNetwork {

    public interface SiteLookup {
        Optional<WorkSite> find(ServerLevel level, BlockPos pos);
    }

    private static SiteLookup siteLookup = (level, pos) ->
            level.getBlockEntity(pos) instanceof WorkSite site ? Optional.of(site) : Optional.empty();

    private static Consumer<WorkStartPayload> clientStartHandler = payload -> {
    };

    private static Consumer<WorkPoseSyncPayload> clientPoseSyncHandler = payload -> {
    };

    private static MinecraftServer currentServer;

    private WorkNetwork() {
    }

    public static void setSiteLookup(SiteLookup lookup) {
        siteLookup = lookup;
    }

    public static void setClientStartHandler(Consumer<WorkStartPayload> handler) {
        clientStartHandler = handler == null ? payload -> {
        } : handler;
    }

    public static void setClientPoseSyncHandler(Consumer<WorkPoseSyncPayload> handler) {
        clientPoseSyncHandler = handler == null ? payload -> {
        } : handler;
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> currentServer = server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            if (currentServer == server) currentServer = null;
        });

        //? if >=26.1 {
        /* PayloadTypeRegistry.serverboundPlay().register(WorkCompletePayload.TYPE, WorkCompletePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(WorkCancelPayload.TYPE, WorkCancelPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RamenOrderPayload.TYPE, RamenOrderPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(WorkStartPayload.TYPE, WorkStartPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(WorkPoseSyncPayload.TYPE, WorkPoseSyncPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(WorkCompletePayload.TYPE,
                (payload, context) -> handle(payload, context));
        ServerPlayNetworking.registerGlobalReceiver(WorkCancelPayload.TYPE,
                (payload, context) -> handleCancel(payload, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(RamenOrderPayload.TYPE,
                (payload, context) -> RamenOrderNetwork.handle(payload, context.player()));
        *///?} else if >=1.21 {
        PayloadTypeRegistry.playC2S().register(WorkCompletePayload.TYPE, WorkCompletePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(WorkCancelPayload.TYPE, WorkCancelPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RamenOrderPayload.TYPE, RamenOrderPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(WorkStartPayload.TYPE, WorkStartPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(WorkPoseSyncPayload.TYPE, WorkPoseSyncPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(WorkCompletePayload.TYPE,
                (payload, context) -> handle(payload, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(WorkCancelPayload.TYPE,
                (payload, context) -> handleCancel(payload, context.player()));
        ServerPlayNetworking.registerGlobalReceiver(RamenOrderPayload.TYPE,
                (payload, context) -> RamenOrderNetwork.handle(payload, context.player()));
        //?} else {
/*        ServerPlayNetworking.registerGlobalReceiver(WorkCompletePayload.ID,
                (server, player, handler, buf, responseSender) -> {
                    WorkCompletePayload payload = WorkCompletePayload.read(buf);
                    server.execute(() -> handle(payload, player));
                });
        ServerPlayNetworking.registerGlobalReceiver(WorkCancelPayload.ID,
                (server, player, handler, buf, responseSender) -> {
                    WorkCancelPayload payload = WorkCancelPayload.read(buf);
                    server.execute(() -> handleCancel(payload, player));
                });
        ServerPlayNetworking.registerGlobalReceiver(RamenOrderPayload.ID,
                (server, player, handler, buf, responseSender) -> {
                    RamenOrderPayload payload = RamenOrderPayload.read(buf);
                    server.execute(() -> RamenOrderNetwork.handle(payload, player));
                });
*/
        //?}

        WorkRecordManager.setStartListener(WorkNetwork::onWorkStarted);
        WorkRecordManager.setStopListener(WorkNetwork::onWorkStopped);
    }

    public static void registerClient() {
        //? if >=1.21 {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                WorkStartPayload.TYPE,
                (payload, context) -> context.client().execute(() -> clientStartHandler.accept(payload)));
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                WorkPoseSyncPayload.TYPE,
                (payload, context) -> context.client().execute(() -> clientPoseSyncHandler.accept(payload)));
        //?} else {
/*        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                WorkStartPayload.ID,
                (client, handler, buf, responseSender) -> {
                    WorkStartPayload payload = WorkStartPayload.read(buf);
                    client.execute(() -> clientStartHandler.accept(payload));
                });
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                WorkPoseSyncPayload.ID,
                (client, handler, buf, responseSender) -> {
                    WorkPoseSyncPayload payload = WorkPoseSyncPayload.read(buf);
                    client.execute(() -> clientPoseSyncHandler.accept(payload));
                });
*/
        //?}
    }

    private static void onWorkStarted(WorkStartInfo info) {
        MinecraftServer server = currentServer;
        if (server == null) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(info.worker());
        if (player == null) {
            return;
        }
        WorkStartPayload payload = new WorkStartPayload(
                info.pos(), info.id(), info.type().ordinal(), info.totalMillis(),
                new ArrayList<>(info.needleFractions()), new ArrayList<>(info.bandCenters()));
        //? if >=1.21 {
        ServerPlayNetworking.send(player, payload);
        //?} else {
/*        FriendlyByteBuf buf = PacketByteBufs.create();
        payload.write(buf);
        ServerPlayNetworking.send(player, WorkStartPayload.ID, buf);
*/
        //?}
        sendPoseSyncToTrackers(player, new WorkPoseSyncPayload(player.getId(), true, info.type().ordinal()));
        //? if >=26.1 {
        /* playStartSound(player.level(), info);
        *///?} else {

        playStartSound(player.serverLevel(), info);
        //?}
    }

    private static void onWorkStopped(java.util.UUID worker) {
        MinecraftServer server = currentServer;
        if (server == null) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(worker);
        if (player == null) {
            return;
        }
        sendPoseSyncToTrackers(player, new WorkPoseSyncPayload(player.getId(), false, 0));
    }

    private static void sendPoseSyncToTrackers(ServerPlayer player, WorkPoseSyncPayload payload) {
        for (ServerPlayer tracker : net.fabricmc.fabric.api.networking.v1.PlayerLookup.tracking(player)) {
            if (tracker == player) {
                continue;
            }
            //? if >=1.21 {
            ServerPlayNetworking.send(tracker, payload);
            //?} else {
/*            FriendlyByteBuf buf = PacketByteBufs.create();
            payload.write(buf);
            ServerPlayNetworking.send(tracker, WorkPoseSyncPayload.ID, buf);
*/
            //?}
        }
    }

    /** Plays the type's start sound at the work site; returns the event that was played. */
    public static SoundEvent playStartSound(ServerLevel level, WorkStartInfo info) {
        SoundEvent sound = ModSounds.handWorkSound(info.type(), HandWorkSoundPhase.START);
        SoundKit.playLayered(level, info.pos(), SoundSource.BLOCKS, 1.0F, 1.0F,
                SoundKit.SPREAD_MECHANISM, ModSounds.handWorkLayers(info.type(), HandWorkSoundPhase.START));
        return sound;
    }

    //? if >=26.1 {
    /*private static void handle(WorkCompletePayload payload, ServerPlayNetworking.Context context) {
        ServerPlayer player = context.player();
        ServerLevel level = player.level();
    *///?} else {
    private static void handle(WorkCompletePayload payload, ServerPlayer player) {
        ServerLevel level = player.serverLevel();
    //?}
        siteLookup.find(level, payload.pos()).ifPresent(site -> {
            if (site instanceof DeviceBlockEntity device) {
                DeviceKind kind = device.deviceKind();
                if (kind == DeviceKind.STONE_MILL) {
                    device.completeHoldWork(player.getUUID(), player.getEyePosition());
                    return;
                }
                if (kind == DeviceKind.MORTAR) {
                    // 共有作業は針の結果を1人分ずつ受け取る。あり得ない申告は共有の記録から外す。
                    if (WorkRecordManager.acceptSharedSubmission(player.getUUID(),
                            level.dimension(), payload.pos(), payload.outcomes())) {
                        device.completeSharedWork(player.getUUID(), player.getEyePosition(), payload.outcomes());
                    }
                    return;
                }
            }
            if (!WorkRecordManager.acceptSubmission(player.getUUID(), level.dimension(),
                    payload.pos(), payload.outcomes())) {
                return;
            }
            WorkRecordManager.complete(player.getUUID(), player.getEyePosition(),
                    level.dimension(), payload.pos(), payload.outcomes(), site);
        });
    }

    private static void handleCancel(WorkCancelPayload payload, ServerPlayer player) {
        handleCancelFor(player.getUUID(), player.level().dimension(), payload.pos(), payload.workId());
    }

    public static void handleCancelFor(java.util.UUID worker,
            net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
            BlockPos pos, long workId) {
        WorkRecordManager.cancel(worker, dimension, pos, workId);
    }
}
