package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.event.MashimashiFoodOwner;
import com.kuronami.ricetomeetyou.event.P3cEffectBehaviors;

//? if >=26.3 {
/*import net.minecraft.server.level.ServerPlayer;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;

/**
 * マシマシ: 効果中だけ満腹度の上限を 20 から上げる。食べた分が上限を超えて溜まり、満腹でも食べられる。
 * 効果が切れても溜まった分は残り、普段どおり減っていく。
 */
@Mixin(FoodData.class)
public abstract class MashimashiFoodCapMixin implements MashimashiFoodOwner {

    @Unique
    private Player riceToMeetYou$owner;

    @Override
    public void riceToMeetYou$setOwner(Player player) {
        this.riceToMeetYou$owner = player;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    //? if >=26.3 {
    /* private void riceToMeetYou$rememberOwner(ServerPlayer player, CallbackInfo ci) {
    *///?} else {
    private void riceToMeetYou$rememberOwner(Player player, CallbackInfo ci) {
    //?}
        this.riceToMeetYou$owner = player;
    }

    //? if >=1.21 {
    /*@ModifyConstant(method = {"add", "needsFood"}, constant = @Constant(intValue = 20))
    *///?} else {
    @ModifyConstant(method = {"eat", "needsFood"}, constant = @Constant(intValue = 20))
    //?}
    private int riceToMeetYou$mashimashiFoodCap(int vanillaCap) {
        Player owner = this.riceToMeetYou$owner;
        return owner == null ? vanillaCap : P3cEffectBehaviors.mashimashiFoodCap(owner);
    }
}
