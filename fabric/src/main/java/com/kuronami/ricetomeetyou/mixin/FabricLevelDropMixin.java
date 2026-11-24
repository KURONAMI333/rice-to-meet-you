package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.platform.fabric.FabricDropCapture;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerLevel;

@Mixin(ServerLevel.class)
public abstract class FabricLevelDropMixin {

    @Inject(method = "addFreshEntity", at = @At("RETURN"))
    private void riceToMeetYouCaptureDrop(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ItemEntity item) {
            FabricDropCapture.add(item);
        }
    }
}
