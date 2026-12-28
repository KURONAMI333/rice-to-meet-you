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

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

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

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("2");
        registrar.playToServer(
                WorkCompletePayload.TYPE, WorkCompletePayload.CODEC, WorkNetwork::handle);
        registrar.playToServer(
                WorkCancelPayload.TYPE, WorkCancelPayload.CODEC, WorkNetwork::handleCancel);
        registrar.playToClient(
                WorkStartPayload.TYPE, WorkStartPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> clientStartHandler.accept(payload)));
        registrar.playToClient(
                WorkPoseSyncPayload.TYPE, WorkPoseSyncPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> clientPoseSyncHandler.accept(payload)));

        event.registrar("3").playToServer(
                RamenOrderPayload.TYPE, RamenOrderPayload.CODEC, RamenOrderNetwork::handle);

        WorkRecordManager.setStartListener(info -> {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) {
                return;
            }
            ServerPlayer player = server.getPlayerList().getPlayer(info.worker());
            if (player == null) {
                return;
            }
            PacketDistributor.sendToPlayer(player, new WorkStartPayload(
                    info.pos(), info.id(), info.type().ordinal(), info.totalMillis(),
                    new ArrayList<>(info.needleFractions()), new ArrayList<>(info.bandCenters())));
            PacketDistributor.sendToPlayersTrackingEntity(player,
                    new WorkPoseSyncPayload(player.getId(), true, info.type().ordinal()));
            //? if >=26.1 {
            /* playStartSound(player.level(), info);
            *///?} else {
            playStartSound(player.serverLevel(), info);
            //?}
        });

        WorkRecordManager.setStopListener(worker -> {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) {
                return;
            }
            ServerPlayer player = server.getPlayerList().getPlayer(worker);
            if (player == null) {
                return;
            }
            PacketDistributor.sendToPlayersTrackingEntity(player,
                    new WorkPoseSyncPayload(player.getId(), false, 0));
        });
    }

    /** Plays the type's start sound at the work site; returns the event that was played. */
    public static SoundEvent playStartSound(ServerLevel level, WorkStartInfo info) {
        SoundEvent sound = ModSounds.handWorkSound(info.type(), HandWorkSoundPhase.START);
        SoundKit.playLayered(level, info.pos(), SoundSource.BLOCKS, 1.0F, 1.0F,
                SoundKit.SPREAD_MECHANISM, ModSounds.handWorkLayers(info.type(), HandWorkSoundPhase.START));
        return sound;
    }

    private static void handle(WorkCompletePayload payload, IPayloadContext context) {
        Player player = context.player();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        context.enqueueWork(() -> {
            //? if >=26.1 {
            /* ServerLevel level = serverPlayer.level();
            *///?} else {
            ServerLevel level = serverPlayer.serverLevel();
            //?}
            siteLookup.find(level, payload.pos()).ifPresent(site -> {
                if (site instanceof DeviceBlockEntity device) {
                    DeviceKind kind = device.deviceKind();
                    if (kind == DeviceKind.STONE_MILL) {
                        device.completeHoldWork(serverPlayer.getUUID(), serverPlayer.getEyePosition());
                        return;
                    }
                    if (kind == DeviceKind.MORTAR) {
                        // 共有作業は針の結果を1人分ずつ受け取る。あり得ない申告は共有の記録から外す。
                        if (WorkRecordManager.acceptSharedSubmission(serverPlayer.getUUID(),
                                level.dimension(), payload.pos(), payload.outcomes())) {
                            device.completeSharedWork(serverPlayer.getUUID(), serverPlayer.getEyePosition(),
                                    payload.outcomes());
                        }
                        return;
                    }
                }
                if (!WorkRecordManager.acceptSubmission(serverPlayer.getUUID(), level.dimension(),
                        payload.pos(), payload.outcomes())) {
                    return;
                }
                WorkRecordManager.complete(serverPlayer.getUUID(), serverPlayer.getEyePosition(),
                        level.dimension(), payload.pos(), payload.outcomes(), site);
            });
        });
    }

    private static void handleCancel(WorkCancelPayload payload, IPayloadContext context) {
        Player player = context.player();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        context.enqueueWork(() -> handleCancelFor(serverPlayer.getUUID(),
                serverPlayer.level().dimension(), payload.pos(), payload.workId()));
    }

    public static void handleCancelFor(java.util.UUID worker,
            net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
            BlockPos pos, long workId) {
        WorkRecordManager.cancel(worker, dimension, pos, workId);
    }
}
