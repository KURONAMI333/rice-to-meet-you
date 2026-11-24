package com.kuronami.ricetomeetyou.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.event.P5EffectEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.SpawnUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.EntitySpawnReason;
*///?} else {
import net.minecraft.world.entity.MobSpawnType;
//?}

/** NeoForge の MobSpawnEvent.PositionCheck は SpawnUtil#trySpawnMob の前で発火する。 */
@Mixin(SpawnUtil.class)
public abstract class FabricMobSpawnCheckMixin {

    @Inject(method = "trySpawnMob", at = @At("HEAD"), cancellable = true)
    //? if >=1.21.11 {
    /*private static <T extends Mob> void riceToMeetYouSpawnCheck(EntityType<T> type, EntitySpawnReason spawnType,
    *///?} else {
    private static <T extends Mob> void riceToMeetYouSpawnCheck(EntityType<T> type, MobSpawnType spawnType,
    //?}
                                                                ServerLevel level, BlockPos pos,
                                                                int minCount, int maxCount,
                                                                int attempts, SpawnUtil.Strategy strategy,
                                                                CallbackInfoReturnable<Optional<T>> cir) {
        EventAdapters.MobSpawnEvent.PositionCheck event = new EventAdapters.MobSpawnEvent.PositionCheck(
                level, pos.getX(), pos.getY(), pos.getZ(), spawnType);
        P5EffectEvents.onMobSpawnPositionCheck(event);
        if (event.result() == EventAdapters.MobSpawnEvent.PositionCheck.Result.FAIL) {
            cir.setReturnValue(Optional.empty());
        }
    }
}
