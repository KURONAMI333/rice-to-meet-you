package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.prep.PrepTags;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 手に持った料理を食べ切った時に効果を付ける。
 * NeoForge の LivingEntityUseItemEvent.Finish と同じく、食べる前のスタックの写しで判定する
 * （食べ切るとスタックは減るので、使用中のスタックをそのまま渡さない）。器の上で食べる経路は VesselBlock が処理する。
 */
@Mixin(LivingEntity.class)
public abstract class HeldDishEatMixin {

    @Unique
    private ItemStack riceToMeetYou$eatenDish;

    @Inject(method = "completeUsingItem", at = @At("HEAD"))
    private void riceToMeetYou$captureEatenDish(CallbackInfo ci) {
        ItemStack using = ((LivingEntity) (Object) this).getUseItem();
        this.riceToMeetYou$eatenDish = using.isEmpty() ? null : using.copy();
    }

    @Inject(method = "completeUsingItem", at = @At("RETURN"))
    private void riceToMeetYou$applyEatenDishEffects(CallbackInfo ci) {
        ItemStack dish = this.riceToMeetYou$eatenDish;
        this.riceToMeetYou$eatenDish = null;
        if (dish == null || !((Object) this instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (dish.is(PrepTags.DISHES)) {
            DishEffects.apply(dish, player);
        } else {
            DishEffects.applyPoison(dish, player);
        }
    }
}
