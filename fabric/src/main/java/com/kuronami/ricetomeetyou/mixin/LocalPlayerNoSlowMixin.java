package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.prep.PrepTags;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.client.player.LocalPlayer;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerNoSlowMixin {

    //? if >=26.1 {
    /*@Invoker("isSlowDueToUsingItem")
    abstract boolean riceToMeetYou$originalSlowCheck();

    @Redirect(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isSlowDueToUsingItem()Z", ordinal = 0))
    *///?} else {
    @Redirect(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z", ordinal = 0))
    //?}
    private boolean riceToMeetYou$onigiriDoesNotSlow(LocalPlayer player) {
        if (player.isUsingItem() && player.getUseItem().is(PrepTags.ONIGIRI)) {
            return false;
        }
        //? if >=26.1 {
        /*return ((LocalPlayerNoSlowMixin) (Object) player).riceToMeetYou$originalSlowCheck();
        *///?} else {
        return player.isUsingItem();
        //?}
    }
}
