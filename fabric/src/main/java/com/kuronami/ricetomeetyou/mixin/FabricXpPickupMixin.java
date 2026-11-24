package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.event.P2_7bEffectEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;

import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;

/** NeoForge の PlayerXpEvent.PickupXp は ExperienceOrb#playerTouch で発火する。 */
@Mixin(ExperienceOrb.class)
public abstract class FabricXpPickupMixin {

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYouPickupXp(Player player, CallbackInfo ci) {
        P2_7bEffectEvents.onPickupXp(new EventAdapters.PlayerXpEvent.PickupXp(
                player, (ExperienceOrb) (Object) this));
    }
}
