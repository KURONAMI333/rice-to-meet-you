package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.client.SkillCheckClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.player.KeyboardInput;

/**
 * 手作業とミニゲームの間は跳ばせない。SPACE は判定のキーでもあり、跳ぶと視線が台から外れて
 * 作業が切れる。NeoForge は MovementInputUpdateEvent（SkillCheckClient.onMovement）で同じことをしている。
 */
@Mixin(KeyboardInput.class)
public abstract class SkillCheckNoJumpMixin {

    //? if >=1.21.11 {
    /*@Inject(method = "tick", at = @At("TAIL"))
    private void riceToMeetYou$noJumpDuringWork(CallbackInfo ci) {
        if (!SkillCheckClient.suppressesJump()) {
            return;
        }
        KeyboardInput self = (KeyboardInput) (Object) this;
        var keys = self.keyPresses;
        self.keyPresses = new net.minecraft.world.entity.player.Input(
                keys.forward(), keys.backward(), keys.left(), keys.right(),
                false, keys.shift(), keys.sprint());
    }
    *///?} else {
    @Inject(method = "tick", at = @At("TAIL"))
    private void riceToMeetYou$noJumpDuringWork(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        if (SkillCheckClient.suppressesJump()) {
            ((KeyboardInput) (Object) this).jumping = false;
        }
    }
    //?}
}
