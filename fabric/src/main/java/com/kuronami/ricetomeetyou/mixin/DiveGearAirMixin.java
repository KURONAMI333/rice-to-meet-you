package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.gather.DiveGearAirState;
import com.kuronami.ricetomeetyou.gather.DiveGearRules;
import com.kuronami.ricetomeetyou.register.ModItems;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

/** 磯メガネと磯着を両方着けた時だけ息の上限を延ばし、装備切替時の空気量を即時追従させる。 */
@Mixin(Entity.class)
public abstract class DiveGearAirMixin implements DiveGearAirState {

    @Unique
    private boolean riceToMeetYou$diveGearBoosted;

    @Override
    public boolean riceToMeetYou$wasDiveGearBoosted() {
        return this.riceToMeetYou$diveGearBoosted;
    }

    @Override
    public void riceToMeetYou$setDiveGearBoosted(boolean boosted) {
        this.riceToMeetYou$diveGearBoosted = boosted;
    }

    @Inject(method = "getMaxAirSupply", at = @At("RETURN"), cancellable = true)
    private void riceToMeetYou$diveGearMaxAir(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof Player player && player.getInventory() != null
                && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ISO_GOGGLES.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ISO_WETSUIT.get())) {
            cir.setReturnValue(DiveGearRules.BOOSTED_AIR_TICKS);
        }
    }

    @Inject(method = "baseTick", at = @At("HEAD"))
    private void riceToMeetYou$syncDiveGearAirOnChange(CallbackInfo ci) {
        if (!((Object) this instanceof Player player) || player.getInventory() == null) {
            return;
        }
        boolean both = DiveGearRules.bothEquipped(
                player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ISO_GOGGLES.get()),
                player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ISO_WETSUIT.get()));
        if (both == this.riceToMeetYou$diveGearBoosted) {
            return;
        }
        boolean inWater = player.level() != null
                && player.level().getFluidState(BlockPos.containing(player.getEyePosition())).is(FluidTags.WATER);
        int current = player.getAirSupply();
        int next = DiveGearRules.airSupplyOnGearChange(current, this.riceToMeetYou$diveGearBoosted, both, inWater);
        if (next != current) {
            player.setAirSupply(next);
        }
        this.riceToMeetYou$diveGearBoosted = both;
    }
}
