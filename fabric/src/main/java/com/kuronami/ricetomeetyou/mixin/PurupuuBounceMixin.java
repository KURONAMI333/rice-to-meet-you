package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.event.P5EffectBehaviors;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;

/**
 * ぷるぷる: 着地で跳ねる。バニラは着地の後でブロックが縦の速さを 0 にする（スライムブロックはここで跳ね返す）ので、
 * その処理の後で上向きの速さを入れる。落下ダメージの判定はこの前に済んでいる。
 */
@Mixin(Entity.class)
public abstract class PurupuuBounceMixin {

    @WrapOperation(method = "move", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;updateEntityAfterFallOn(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;)V"))
    private void riceToMeetYou$purupuuBounces(Block block, BlockGetter level, Entity entity, Operation<Void> original) {
        Vec3 falling = entity.getDeltaMovement();
        original.call(block, level, entity);
        if (P5EffectBehaviors.purupuuBounces(entity)) {
            entity.setDeltaMovement(P5EffectBehaviors.bounceMotion(falling, entity.getDeltaMovement(), true));
        }
    }
}
