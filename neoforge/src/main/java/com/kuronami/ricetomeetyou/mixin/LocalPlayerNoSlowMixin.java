package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.prep.PrepTags;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.player.LocalPlayer;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerNoSlowMixin {

    //? if >=26.1 {
    /*@WrapOperation(method = "isSlowDueToUsingItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z", ordinal = 0))
    *///?} else {
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z", ordinal = 0))
    //?}
    private boolean riceToMeetYou$onigiriDoesNotSlow(LocalPlayer player, Operation<Boolean> original) {
        if (player.isUsingItem() && player.getUseItem().is(PrepTags.ONIGIRI)) {
            return false;
        }
        return original.call(player);
    }
}
