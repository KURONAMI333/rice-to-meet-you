package com.kuronami.ricetomeetyou.mixin;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 始末: 壊れる一手前で止まり、耐久1の道具が残る。 */
@Mixin(ItemStack.class)
public abstract class ShimatsuHurtMixin {

    @Inject(method = "hurtAndBreak", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$shimatsuKeepsLastDurability(int amount, LivingEntity entity,
                                                          Consumer<Item> onBreak, CallbackInfo ci) {
        if (!(entity instanceof Player player) || !player.hasEffect(ModMobEffects.shimatsu().get())) {
            return;
        }
        ItemStack stack = (ItemStack) (Object) this;
        if (!stack.isDamageableItem() || stack.getDamageValue() + amount < stack.getMaxDamage()) {
            return;
        }
        stack.setDamageValue(Math.max(0, stack.getMaxDamage() - EffectRules.SHIMATSU_LAST_DURABILITY));
        ci.cancel();
    }
}
