package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.event.P5EffectEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** NeoForge の LivingChangeTargetEvent は Mob#setTarget で発火する。 */
@Mixin(Mob.class)
public abstract class FabricMobTargetMixin {

    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYouChangeTarget(LivingEntity target, CallbackInfo ci) {
        EventAdapters.LivingChangeTargetEvent event =
                new EventAdapters.LivingChangeTargetEvent((LivingEntity) (Object) this, target);
        P5EffectEvents.onLivingChangeTarget(event);
        if (event.isCanceled()) {
            ci.cancel();
        }
    }
}
