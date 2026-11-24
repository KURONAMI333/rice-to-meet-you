package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.event.P2_7Behaviors;

import net.minecraft.world.entity.player.Player;

/** 土用の丑: 走っている間の満腹度の減り（走行・走り跳び）を止める。採掘や空腹など走り以外の減りは残す。 */
@Mixin(Player.class)
public abstract class DoyoNoUshiExhaustionMixin {

    @Inject(method = "causeFoodExhaustion", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$doyoNoUshiSkipsSprintExhaustion(float amount, CallbackInfo ci) {
        if (P2_7Behaviors.doyoNoUshiBlocksExhaustion((Player) (Object) this)) {
            ci.cancel();
        }
    }
}
