package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.event.P3cEffectBehaviors;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 立ち食い: 食べ物の使用時間を半分にする。他のアイテムの使用時間は変えない。 */
@Mixin(ItemStack.class)
public abstract class TachiguiEatSpeedMixin {

    @Inject(method = "getUseDuration", at = @At("RETURN"), cancellable = true)
    private void riceToMeetYou$tachiguiHalvesEatingTime(LivingEntity entity,
                                                        CallbackInfoReturnable<Integer> cir) {
        if (entity instanceof Player player) {
            cir.setReturnValue(P3cEffectBehaviors.tachiguiUseDuration(player, (ItemStack) (Object) this,
                    cir.getReturnValue()));
        }
    }
}
