package com.kuronami.ricetomeetyou.network;

import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Consumer;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.work.HandWorkSoundPhase;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkSite;
import com.kuronami.ricetomeetyou.work.WorkStartInfo;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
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
        *///?} else {
        PayloadTypeRegistry.playC2S().register(WorkCompletePayload.TYPE, WorkCompletePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(WorkCancelPayload.TYPE, WorkCancelPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RamenOrderPayload.TYPE, RamenOrderPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(WorkStartPayload.TYPE, WorkStartPayload.CODEC);
        //?}

        ServerPlayNetworking.registerGlobalReceiver(WorkCompletePayload.TYPE, WorkNetwork::handle);
        ServerPlayNetworking.registerGlobalReceiver(WorkCancelPayload.TYPE, WorkNetwork::handleCancel);
        ServerPlayNetworking.registerGlobalReceiver(RamenOrderPayload.TYPE, RamenOrderNetwork::handle);

        WorkRecordManager.setStartListener(WorkNetwork::onWorkStarted);
    }

    public static void registerClient() {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(
                WorkStartPayload.TYPE,
                (payload, context) -> context.client().execute(() -> clientStartHandler.accept(payload)));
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
        ServerPlayNetworking.send(player, new WorkStartPayload(
                info.pos(), info.id(), info.type().ordinal(), info.totalMillis(),
                new ArrayList<>(info.needleFractions()), new ArrayList<>(info.bandCenters())));
        //? if >=26.1 {
        /* playStartSound(player.level(), info);
        *///?} else {
        playStartSound(player.serverLevel(), info);
        //?}
    }

    /** Plays the type's start sound at the work site; returns the event that was played. */
    public static SoundEvent playStartSound(ServerLevel level, WorkStartInfo info) {
        SoundEvent sound = ModSounds.handWorkSound(info.type(), HandWorkSoundPhase.START);
        level.playSound(null, info.pos(), sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        return sound;
    }

    private static void handle(WorkCompletePayload payload, ServerPlayNetworking.Context context) {
        ServerPlayer player = context.player();
        //? if >=26.1 {
        /* ServerLevel level = player.level();
        *///?} else {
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
                    device.completeSharedWork(player.getUUID(), player.getEyePosition(), payload.outcomes());
                    return;
                }
            }
            WorkRecordManager.complete(player.getUUID(), player.getEyePosition(),
                    payload.pos(), payload.outcomes(), site);
        });
    }

    private static void handleCancel(WorkCancelPayload payload, ServerPlayNetworking.Context context) {
        handleCancelFor(context.player().getUUID(), payload.pos(), payload.workId());
    }

    public static void handleCancelFor(java.util.UUID worker, BlockPos pos, long workId) {
        WorkRecordManager.cancel(worker, pos, workId);
    }
}
