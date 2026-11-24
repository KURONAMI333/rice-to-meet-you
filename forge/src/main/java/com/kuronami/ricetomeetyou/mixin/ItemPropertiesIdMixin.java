package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.platform.registry.PendingItemId;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/** 26.3: give item properties the id their DeferredRegister entry is being created for. */
@Mixin(Item.Properties.class)
public abstract class ItemPropertiesIdMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void riceToMeetYou$acceptPendingId(CallbackInfo ci) {
        ResourceKey<Item> id = PendingItemId.get();
        if (id == null) {
            return;
        }
        try {
            Item.Properties.class.getMethod("setId", ResourceKey.class).invoke(this, id);
        } catch (ReflectiveOperationException e) {
            // 1.21.1 has no setId; the pending id is only set on 26.3.
        }
    }
}
