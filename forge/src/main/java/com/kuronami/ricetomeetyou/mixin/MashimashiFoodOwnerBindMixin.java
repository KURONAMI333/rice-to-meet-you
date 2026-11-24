package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.event.MashimashiFoodOwner;

import net.minecraft.world.entity.player.Player;

/** マシマシ: プレイヤーを作った時点で FoodData に持ち主を渡す（クライアントの「満腹でも食べ始められるか」の判定にも要る）。 */
@Mixin(Player.class)
public abstract class MashimashiFoodOwnerBindMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riceToMeetYou$bindFoodOwner(CallbackInfo ci) {
        MashimashiFoodOwner.bind((Player) (Object) this);
    }
}
