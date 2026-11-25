package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

@Mixin(Entity.class)
public interface EntityAccessor {

    @Invoker("getBlockPosBelowThatAffectsMyMovement")
    BlockPos riceToMeetYou$blockPosBelowThatAffectsMyMovement();
}
