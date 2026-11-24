package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.event.P2_7bEffectEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;

import net.minecraft.server.level.ServerPlayer;

/** NeoForge の PlayerEvent.Clone は ServerPlayer#restoreFrom で発火する。 */
@Mixin(ServerPlayer.class)
public abstract class FabricPlayerCloneMixin {

    @Inject(method = "restoreFrom", at = @At("RETURN"))
    private void riceToMeetYouPlayerClone(ServerPlayer original, boolean wasDeath, CallbackInfo ci) {
        P2_7bEffectEvents.onPlayerClone(new EventAdapters.PlayerEvent.Clone(
                original, (ServerPlayer) (Object) this, wasDeath));
    }
}
