package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.world.entity.player.Player;

/** くいだおれ: 満腹でも食べられる状態にする。満腹度の計算や実際の食事制限は変えない。 */
@Mixin(Player.class)
public abstract class KuidaoreEatMixin {

    @Inject(method = "canEat", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$kuidaoreEats(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> cir) {
        if (((Player) (Object) this).hasEffect(ModMobEffects.kuidaore().get())) {
            cir.setReturnValue(true);
        }
    }
}
