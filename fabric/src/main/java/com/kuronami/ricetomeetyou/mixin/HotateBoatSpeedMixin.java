package com.kuronami.ricetomeetyou.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.kuronami.ricetomeetyou.event.P2_7cBehaviors;

import net.minecraft.world.entity.vehicle.Boat;

/** 帆立: ボートの前進の加速（controlBoat の 0.04F）だけを速くする。後退・旋回は変えない。 */
@Mixin(Boat.class)
public abstract class HotateBoatSpeedMixin {

    @ModifyConstant(method = "controlBoat", constant = @Constant(floatValue = 0.04F))
    private float riceToMeetYou$hotateSpeedsUp(float base) {
        return P2_7cBehaviors.hotateBoatAcceleration((Boat) (Object) this, base);
    }
}
