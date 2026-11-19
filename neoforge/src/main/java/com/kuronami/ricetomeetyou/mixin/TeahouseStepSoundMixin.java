package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.event.EffectBehaviors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(LivingEntity.class)
public abstract class TeahouseStepSoundMixin {

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$teahouseSilencesSteps(BlockPos pos, BlockState state, CallbackInfo ci) {
        if (EffectBehaviors.teahouseQuiets((LivingEntity) (Object) this)) {
            ci.cancel();
        }
    }
}
