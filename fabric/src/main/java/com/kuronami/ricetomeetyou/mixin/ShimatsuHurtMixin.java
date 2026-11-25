package com.kuronami.ricetomeetyou.mixin;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.platform.fabric.Fx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 始末: 壊れる一手前で止まり、耐久1の道具が残る。 */
@Mixin(ItemStack.class)
public abstract class ShimatsuHurtMixin {

    //? if >=1.21 {
    @Inject(method = "hurtAndBreak", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$shimatsuKeepsLastDurability(int amount, ServerLevel level, ServerPlayer player,
                                                          Consumer<Item> onBreak, CallbackInfo ci) {
        if (player == null || !player.hasEffect(Fx.shimatsu())) {
            return;
        }
        riceToMeetYou$applyShimatsu(amount, ci);
    }
    //?} else {
    /*@Inject(method = "hurtAndBreak", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$shimatsuKeepsLastDurability(int amount, LivingEntity entity,
                                                          Consumer<LivingEntity> onBreak, CallbackInfo ci) {
        if (entity == null || !entity.hasEffect(Fx.shimatsu())) {
            return;
        }
        riceToMeetYou$applyShimatsu(amount, ci);
    }
    *///?}

    private void riceToMeetYou$applyShimatsu(int amount, CallbackInfo ci) {
        ItemStack stack = (ItemStack) (Object) this;
        if (!stack.isDamageableItem() || stack.getDamageValue() + amount < stack.getMaxDamage()) {
            return;
        }
        stack.setDamageValue(Math.max(0, stack.getMaxDamage() - EffectRules.SHIMATSU_LAST_DURABILITY));
        ci.cancel();
    }
}
