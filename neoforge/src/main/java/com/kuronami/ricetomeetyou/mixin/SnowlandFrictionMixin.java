package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.event.EffectBehaviors;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

/** 雪国: 氷と雪の上を滑らず（通常の地面の滑りやすさで）、速く走る。 */
@Mixin(LivingEntity.class)
public abstract class SnowlandFrictionMixin {

    //? if >=26.3 {
    /*@WrapOperation(method = "travelInAir", at = @At(value = "INVOKE",
    *///?} else {
    @WrapOperation(method = "travel", at = @At(value = "INVOKE",
    //?}
            target = "Lnet/minecraft/world/level/block/state/BlockState;getFriction(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)F"))
    private float riceToMeetYou$snowlandDoesNotSlide(BlockState state, LevelReader level, BlockPos pos, Entity entity,
                                                     Operation<Float> original) {
        float friction = original.call(state, level, pos, entity);
        return EffectBehaviors.snowlandFriction((LivingEntity) (Object) this, state, friction);
    }

    @Inject(method = "getFrictionInfluencedSpeed", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$snowlandRunsFast(float friction, CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.onGround() && EffectBehaviors.snowlandActive(self,
                self.level().getBlockState(self.getBlockPosBelowThatAffectsMyMovement()))) {
            cir.setReturnValue(EffectRules.snowlandSpeed(self.getSpeed()));
        }
    }
}
