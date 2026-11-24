package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.kuronami.ricetomeetyou.event.P4fEffectEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/** NeoForge の PlayerEvent.BreakSpeed は Player#getDestroySpeed の戻り値を書き換える。 */
@Mixin(Player.class)
public abstract class FabricBreakSpeedMixin {

    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void riceToMeetYouBreakSpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        EventAdapters.PlayerEvent.BreakSpeed event = new EventAdapters.PlayerEvent.BreakSpeed(
                (Player) (Object) this, state, cir.getReturnValue());
        P4fEffectEvents.onBreakSpeed(event);
        cir.setReturnValue(event.getNewSpeed());
    }
}
