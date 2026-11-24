package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.effect.PoisonBinder;

import net.minecraftforge.event.entity.living.MobEffectEvent;

public final class PoisonBinderEvents {

    private PoisonBinderEvents() {
    }

    public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        if (PoisonBinder.blocks(event.getEntity(), event.getEffectInstance().getEffect())) {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
        }
    }
}
