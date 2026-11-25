package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.platform.registry.FabricRegistrationProvider;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;

/** 26.x では Item 生成前に Properties へ id を入れる必要がある。 */
@Mixin(Item.class)
public abstract class ItemIdMixin {

    @Inject(method = "<init>", at = @At("HEAD"))
    private static void riceToMeetYou$itemId(Properties properties, CallbackInfo ci) {
        //? if >=26.1 {
        /*var id = FabricRegistrationProvider.pendingItemId();
        if (id != null) {
            properties.setId(id);
        }
        *///?}
    }
}
