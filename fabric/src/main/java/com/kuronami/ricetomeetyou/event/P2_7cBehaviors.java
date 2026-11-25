package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.platform.fabric.Fx;

import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
//? if >=1.21.11 {
/* import net.minecraft.world.entity.vehicle.boat.Boat;
*///?} else {
//? if >=1.21.11 {
/*import net.minecraft.world.entity.vehicle.boat.Boat;
*///?} else {
//? if >=1.21.11 {
/*import net.minecraft.world.entity.vehicle.boat.Boat;
*///?} else {
import net.minecraft.world.entity.vehicle.Boat;
//?}
//?}
//?}

/** P2-7c: 鯛・タコ・ホタテの握りの効果の中身。Mixin と GameTest の両方から同じ判定を呼ぶ。 */
public final class P2_7cBehaviors {

    private P2_7cBehaviors() {
    }

    public static boolean medetaiShortensCooldown(Player breeder, AgeableMob parentA, AgeableMob parentB) {
        if (breeder == null || !breeder.hasEffect(Fx.medetai()) || parentA == null || parentB == null) {
            return false;
        }
        parentA.setAge(EffectRules.MEDETAI_BREED_COOLDOWN_TICKS);
        parentB.setAge(EffectRules.MEDETAI_BREED_COOLDOWN_TICKS);
        return true;
    }

    public static boolean kyubanCanClimb(LivingEntity entity) {
        return entity instanceof Player player
                && !player.isSpectator()
                && player.hasEffect(Fx.kyuban())
                && player.horizontalCollision;
    }

    public static float hotateBoatAcceleration(Boat boat, float base) {
        if (boat == null) {
            return base;
        }
        for (var passenger : boat.getPassengers()) {
            if (passenger instanceof Player player && player.hasEffect(Fx.hotate())) {
                return (float) (base * EffectRules.HOTATE_SPEED_MULTIPLIER);
            }
        }
        return base;
    }
}
