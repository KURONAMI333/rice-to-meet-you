package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.kuronami.ricetomeetyou.event.P3cEffectBehaviors;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 立ち食い: 食べ物の使用時間を半分にする。他のアイテムの使用時間は変えない。 */
@Mixin(LivingEntity.class)
public abstract class TachiguiEatSpeedMixin {

    @Redirect(method = "startUsingItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getUseDuration()I"))
    private int riceToMeetYou$tachiguiHalvesEatingTime(ItemStack stack) {
        int base = stack.getUseDuration();
        if ((Object) this instanceof Player player) {
            return P3cEffectBehaviors.tachiguiUseDuration(player, stack, base);
        }
        return base;
    }
}
