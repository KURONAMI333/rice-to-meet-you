package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.event.P3cEffectBehaviors;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 立ち食い: 食べ物の使用時間を半分にする。他のアイテムの使用時間は変えない。 */
//? if >=1.21 {
@Mixin(ItemStack.class)
//?} else {
/*@Mixin(LivingEntity.class)
*///?}
public abstract class TachiguiEatSpeedMixin {

    //? if >=1.21 {
    @Inject(method = "getUseDuration", at = @At("RETURN"), cancellable = true)
    private void riceToMeetYou$tachiguiHalvesEatingTime(LivingEntity entity,
                                                        CallbackInfoReturnable<Integer> cir) {
        if (entity instanceof Player player) {
            cir.setReturnValue(P3cEffectBehaviors.tachiguiUseDuration(player, (ItemStack) (Object) this,
                    cir.getReturnValue()));
        }
    }
    //?} else {
    /*@Shadow
    protected int useItemRemaining;

    @Inject(method = "startUsingItem", at = @At("TAIL"))
    private void riceToMeetYou$tachiguiHalvesEatingTime(InteractionHand hand, CallbackInfo ci) {
        if ((Object) this instanceof Player player && player.getUsedItemHand() == hand) {
            ItemStack stack = player.getItemInHand(hand);
            int base = stack.getUseDuration();
            if (!stack.isEmpty() && player.getUseItemRemainingTicks() == base) {
                int adjusted = P3cEffectBehaviors.tachiguiUseDuration(player, stack, base);
                if (adjusted != base) {
                    this.useItemRemaining = adjusted;
                }
            }
        }
    }
    *///?}
}
