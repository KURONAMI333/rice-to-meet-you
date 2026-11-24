package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.effect.PoisonBinder;

import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.MobEffectEvent;

public final class PoisonBinderEvents {

    private PoisonBinderEvents() {
    }

    public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        if (PoisonBinder.blocks(event.getEntity(), event.getEffectInstance().getEffect())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }
}
