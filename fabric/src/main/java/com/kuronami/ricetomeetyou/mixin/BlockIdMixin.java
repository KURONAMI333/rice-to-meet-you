package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.platform.registry.FabricRegistrationProvider;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** 26.x では Block 生成前に Properties へ id を入れる必要がある（effectiveDrops が id を要求する）。 */
@Mixin(Block.class)
public abstract class BlockIdMixin {

    @Inject(method = "<init>", at = @At("HEAD"))
    private static void riceToMeetYou$blockId(BlockBehaviour.Properties properties, CallbackInfo ci) {
        //? if >=26.1 {
        /*var id = FabricRegistrationProvider.pendingBlockId();
        if (id != null) {
            properties.setId(id);
        }
        *///?}
    }
}
