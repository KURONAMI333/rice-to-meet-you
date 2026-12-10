package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.prep.PrepTags;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.minecraft.client.player.LocalPlayer;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerNoSlowMixin {

    // Forge 1.20.1 は MixinExtras を同梱せず、ビルドにも依存が無い。@WrapOperation は使えないので @Redirect のまま。
    //? if >=26.3 {
    /*@Redirect(method = "isSlowDueToUsingItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z", ordinal = 0))
    *///?} else {
    @Redirect(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z", ordinal = 0))
    //?}
    private boolean riceToMeetYou$onigiriDoesNotSlow(LocalPlayer player) {
        if (player.isUsingItem() && player.getUseItem().is(PrepTags.ONIGIRI)) {
            return false;
        }
        return player.isUsingItem();
    }
}
