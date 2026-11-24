package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.event.P5EffectBehaviors;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
//? if >=26.1 {
/*import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
*///?} else {
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
//?}

/**
 * ぷるぷる: 着地で跳ねる。バニラは着地の後でブロックが縦の速さを 0 にする（スライムブロックはここで跳ね返す）ので、
 * その処理の後で上向きの速さを入れる。落下ダメージの判定はこの前に済んでいる。
 */
@Mixin(Entity.class)
public abstract class PurupuuBounceMixin {

    //? if >=26.1 {
    /*@WrapOperation(method = "checkFallDamage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;fallOn(Lnet/minecraft/world/level/Level;"
                    + "Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;"
                    + "Lnet/minecraft/world/entity/Entity;D)V"))
    private void riceToMeetYou$purupuuBounces(net.minecraft.world.level.block.Block block, Level level,
            BlockState state, BlockPos pos, Entity entity, double fallDistance, Operation<Void> original) {
        Vec3 falling = entity.getDeltaMovement();
        original.call(block, level, state, pos, entity, fallDistance);
        if (P5EffectBehaviors.purupuuBounces(entity)) {
            entity.setDeltaMovement(P5EffectBehaviors.bounceMotion(falling, entity.getDeltaMovement(), true));
        }
    }
    *///?} else {
    @WrapOperation(method = "move", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/Block;updateEntityAfterFallOn(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;)V"))
    private void riceToMeetYou$purupuuBounces(Block block, BlockGetter level, Entity entity, Operation<Void> original) {
        Vec3 falling = entity.getDeltaMovement();
        original.call(block, level, entity);
        if (P5EffectBehaviors.purupuuBounces(entity)) {
            entity.setDeltaMovement(P5EffectBehaviors.bounceMotion(falling, entity.getDeltaMovement(), true));
        }
    }
    //?}
}
