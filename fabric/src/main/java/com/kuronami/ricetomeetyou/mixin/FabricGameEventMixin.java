package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.event.EffectEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/** NeoForge の VanillaGameEvent は ServerLevel#gameEvent で発火する。 */
@Mixin(ServerLevel.class)
public abstract class FabricGameEventMixin {

    //? if >=1.21 {
    @Inject(method = "gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/world/phys/Vec3;"
            + "Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V",
            at = @At("HEAD"), cancellable = true)
    private void riceToMeetYouGameEvent(Holder<GameEvent> event, Vec3 position, GameEvent.Context context,
                                        CallbackInfo ci) {
        EventAdapters.VanillaGameEvent adapter = new EventAdapters.VanillaGameEvent(context.sourceEntity());
        EffectEvents.onVanillaGameEvent(adapter);
        if (adapter.isCanceled()) {
            ci.cancel();
        }
    }
    //?} else {
    /*@Inject(method = "gameEvent(Lnet/minecraft/world/level/gameevent/GameEvent;Lnet/minecraft/world/phys/Vec3;"
            + "Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V",
            at = @At("HEAD"), cancellable = true)
    private void riceToMeetYouGameEvent(GameEvent event, Vec3 position, GameEvent.Context context,
                                        CallbackInfo ci) {
        EventAdapters.VanillaGameEvent adapter = new EventAdapters.VanillaGameEvent(context.sourceEntity());
        EffectEvents.onVanillaGameEvent(adapter);
        if (adapter.isCanceled()) {
            ci.cancel();
        }
    }
    *///?}
}
