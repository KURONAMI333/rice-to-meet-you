package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.gather.DiveGearRules;
import com.kuronami.ricetomeetyou.register.ModItems;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

/** 磯メガネと磯着を両方着けた時だけ息の上限を延ばす。 */
@Mixin(Entity.class)
public abstract class DiveGearAirMixin {

    @Inject(method = "getMaxAirSupply", at = @At("RETURN"), cancellable = true)
    private void riceToMeetYou$diveGearMaxAir(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof Player player && player.getInventory() != null
                && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ISO_GOGGLES.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ISO_WETSUIT.get())) {
            cir.setReturnValue(DiveGearRules.BOOSTED_AIR_TICKS);
        }
    }
}
