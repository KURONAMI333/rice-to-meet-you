package com.kuronami.ricetomeetyou.network;

import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.sound.SoundKit;
import com.kuronami.ricetomeetyou.work.HandWorkSoundPhase;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkSite;
import com.kuronami.ricetomeetyou.work.WorkStartInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;

public final class WorkNetwork {

    private static final String PROTOCOL_VERSION = "2";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(RiceToMeetYou.MODID, "main"))
            .networkProtocolVersion(() -> PROTOCOL_VERSION)
            .clientAcceptedVersions(PROTOCOL_VERSION::equals)
            .serverAcceptedVersions(PROTOCOL_VERSION::equals)
            .simpleChannel();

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

    public static void register(FMLCommonSetupEvent event) {
        event.enqueueWork(WorkNetwork::registerMessages);

        WorkRecordManager.setStartListener(info -> {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server == null) {
                return;
            }
            ServerPlayer player = server.getPlayerList().getPlayer(info.worker());
            if (player == null) {
                return;
            }
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new WorkStartPayload(
                    info.pos(), info.id(), info.type().ordinal(), info.totalMillis(),
                    new ArrayList<>(info.needleFractions()), new ArrayList<>(info.bandCenters())));
            CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player),
                    new WorkPoseSyncPayload(player.getId(), true, info.type().ordinal()));
            playStartSound(player.serverLevel(), info);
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
            CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player),
                    new WorkPoseSyncPayload(player.getId(), false, 0));
        });
    }

    private static void registerMessages() {
        CHANNEL.messageBuilder(WorkCompletePayload.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(WorkCompletePayload::encode)
                .decoder(WorkCompletePayload::decode)
                .consumerMainThread(WorkNetwork::handle)
                .add();
        CHANNEL.messageBuilder(WorkCancelPayload.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder(WorkCancelPayload::encode)
                .decoder(WorkCancelPayload::decode)
                .consumerMainThread(WorkNetwork::handleCancel)
                .add();
        CHANNEL.messageBuilder(WorkStartPayload.class, 2, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(WorkStartPayload::encode)
                .decoder(WorkStartPayload::decode)
                .consumerMainThread(WorkNetwork::handleStart)
                .add();
        CHANNEL.messageBuilder(RamenOrderPayload.class, 3, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RamenOrderPayload::encode)
                .decoder(RamenOrderPayload::decode)
                .consumerMainThread(RamenOrderNetwork::handle)
                .add();
        CHANNEL.messageBuilder(WorkPoseSyncPayload.class, 4, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(WorkPoseSyncPayload::encode)
                .decoder(WorkPoseSyncPayload::decode)
                .consumerMainThread(WorkNetwork::handlePoseSync)
                .add();
    }

    /** Plays the type's start sound at the work site; returns the event that was played. */
    public static SoundEvent playStartSound(ServerLevel level, WorkStartInfo info) {
        SoundEvent sound = ModSounds.handWorkSound(info.type(), HandWorkSoundPhase.START);
        SoundKit.playLayered(level, info.pos(), SoundSource.BLOCKS, 1.0F, 1.0F,
                SoundKit.SPREAD_MECHANISM, ModSounds.handWorkLayers(info.type(), HandWorkSoundPhase.START));
        return sound;
    }

    private static void handle(WorkCompletePayload payload, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.setPacketHandled(true);
        ServerPlayer serverPlayer = context.getSender();
        if (serverPlayer == null) {
            return;
        }
        ServerLevel level = serverPlayer.serverLevel();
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
    }

    private static void handleCancel(WorkCancelPayload payload, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.setPacketHandled(true);
        ServerPlayer serverPlayer = context.getSender();
        if (serverPlayer == null) {
            return;
        }
        handleCancelFor(serverPlayer.getUUID(), serverPlayer.level().dimension(),
                payload.pos(), payload.workId());
    }

    private static void handleStart(WorkStartPayload payload, Supplier<NetworkEvent.Context> contextSupplier) {
        contextSupplier.get().setPacketHandled(true);
        clientStartHandler.accept(payload);
    }

    private static void handlePoseSync(WorkPoseSyncPayload payload, Supplier<NetworkEvent.Context> contextSupplier) {
        contextSupplier.get().setPacketHandled(true);
        clientPoseSyncHandler.accept(payload);
    }

    public static void handleCancelFor(java.util.UUID worker,
            net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension,
            BlockPos pos, long workId) {
        WorkRecordManager.cancel(worker, dimension, pos, workId);
    }
}
