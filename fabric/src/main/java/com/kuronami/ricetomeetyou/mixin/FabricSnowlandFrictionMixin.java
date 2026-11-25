package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.event.EffectBehaviors;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;

/** 雪国: 氷と雪の上を滑らず、速く走る。NeoForge の拡張 getFriction の代わりに vanilla の呼び出しへ当てる。 */
@Mixin(LivingEntity.class)
public abstract class FabricSnowlandFrictionMixin {

    //? if >=26.1 {
    /*@Redirect(method = "travelInAir", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
    *///?} else {
    @Redirect(method = "travel", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;getFriction()F"))
    //?}
    private float riceToMeetYouSnowlandFriction(Block block) {
        LivingEntity self = (LivingEntity) (Object) this;
        BlockPos pos = BlockPos.containing(self.getX(), self.getY() - 0.5000001D, self.getZ());
        return EffectBehaviors.snowlandFriction(self, self.level().getBlockState(pos), block.getFriction());
    }

    //? if >=1.21 {
    @Inject(method = "getFrictionInfluencedSpeed", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYouSnowlandRunsFast(float friction, CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.onGround() && EffectBehaviors.snowlandActive(self,
                self.level().getBlockState(BlockPos.containing(self.getX(), self.getY() - 0.5000001D, self.getZ())))) {
            cir.setReturnValue(EffectRules.snowlandSpeed(self.getSpeed()));
        }
    }
    //?}
}
