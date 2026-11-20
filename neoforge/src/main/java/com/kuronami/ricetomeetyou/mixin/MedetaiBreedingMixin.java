package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.kuronami.ricetomeetyou.event.P2_7cBehaviors;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;

/** めでたい: 繁殖させた親の待ち時間（6000）を短くする。 */
@Mixin(Animal.class)
public abstract class MedetaiBreedingMixin {

    @Inject(method = "finalizeSpawnChildFromBreeding", at = @At("TAIL"))
    private void riceToMeetYou$medetaiShortensCooldown(ServerLevel level, Animal other, AgeableMob child,
                                                       CallbackInfo ci) {
        Animal self = (Animal) (Object) this;
        P2_7cBehaviors.medetaiShortensCooldown(self.getLoveCause() != null ? self.getLoveCause() : other.getLoveCause(),
                self, other);
    }
}
