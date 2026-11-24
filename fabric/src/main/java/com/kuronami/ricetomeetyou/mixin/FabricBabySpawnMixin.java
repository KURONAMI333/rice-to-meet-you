package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.event.P2_7EffectEvents;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;

/** NeoForge の BabyEntitySpawnEvent は、子が作られた後で子を受け取れるフックへ当てる。 */
@Mixin(Animal.class)
public abstract class FabricBabySpawnMixin {

    @Inject(method = "finalizeSpawnChildFromBreeding", at = @At("HEAD"))
    private void riceToMeetYouBabySpawn(ServerLevel level, Animal partner, AgeableMob child, CallbackInfo ci) {
        P2_7EffectEvents.onBabySpawn(new EventAdapters.BabyEntitySpawnEvent(
                ((Animal) (Object) this).getLoveCause(), child));
    }
}
