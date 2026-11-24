package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.kuronami.ricetomeetyou.event.P5EffectEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stat;
import net.minecraft.world.level.levelgen.PhantomSpawner;

/** NeoForge の PlayerSpawnPhantomsEvent は PhantomSpawner#tick のプレイヤーごとの判定で発火する。 */
@Mixin(PhantomSpawner.class)
public abstract class FabricPhantomSpawnMixin {

    private static final ThreadLocal<Boolean> DENIED = ThreadLocal.withInitial(() -> false);

    @Redirect(method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;blockPosition()"
                    + "Lnet/minecraft/core/BlockPos;"))
    private BlockPos riceToMeetYouCheckPhantoms(ServerPlayer player) {
        EventAdapters.PlayerSpawnPhantomsEvent event = new EventAdapters.PlayerSpawnPhantomsEvent(player);
        P5EffectEvents.onPlayerSpawnPhantoms(event);
        DENIED.set(event.result() == EventAdapters.PlayerSpawnPhantomsEvent.Result.DENY);
        return player.blockPosition();
    }

    @Redirect(method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/stats/ServerStatsCounter;"
                    + "getValue(Lnet/minecraft/stats/Stat;)I"))
    private int riceToMeetYouDenyPhantoms(ServerStatsCounter stats, Stat<?> stat) {
        if (DENIED.get()) {
            return 0;
        }
        return stats.getValue(stat);
    }
}
