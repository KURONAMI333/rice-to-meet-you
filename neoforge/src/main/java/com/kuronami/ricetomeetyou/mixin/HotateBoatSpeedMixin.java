package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.kuronami.ricetomeetyou.event.P2_7cBehaviors;

//? if >=26.3 {
/*import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.Boat;
*///?} else {
//? if >=1.21.11 {
/*import net.minecraft.world.entity.vehicle.boat.Boat;
*///?} else {
import net.minecraft.world.entity.vehicle.Boat;
//?}
//?}

/** 帆立: ボートの前進の加速（controlBoat の 0.04F）だけを速くする。後退・旋回は変えない。 */
//? if >=26.3 {
/*@Mixin(AbstractBoat.class)
*///?} else {
@Mixin(Boat.class)
//?}
public abstract class HotateBoatSpeedMixin {

    @ModifyConstant(method = "controlBoat", constant = @Constant(floatValue = 0.04F))
    private float riceToMeetYou$hotateSpeedsUp(float base) {
        return P2_7cBehaviors.hotateBoatAcceleration((Boat) (Object) this, base);
    }
}
