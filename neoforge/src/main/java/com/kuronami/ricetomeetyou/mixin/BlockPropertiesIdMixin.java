package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.platform.registry.PendingBlockId;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;

/** 26.3: give block properties the id their DeferredRegister entry is being created for. */
@Mixin(BlockBehaviour.Properties.class)
public abstract class BlockPropertiesIdMixin {

    @ModifyReturnValue(method = "of", at = @At("RETURN"))
    private static BlockBehaviour.Properties riceToMeetYou$acceptPendingId(BlockBehaviour.Properties properties) {
        ResourceKey<Block> id = PendingBlockId.get();
        if (id == null) {
            return properties;
        }
        try {
            return (BlockBehaviour.Properties) BlockBehaviour.Properties.class
                    .getMethod("setId", ResourceKey.class).invoke(properties, id);
        } catch (ReflectiveOperationException e) {
            return properties;
        }
    }
}
