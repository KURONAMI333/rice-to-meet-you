package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.effect.PoisonBinder;

import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.MobEffectEvent;
import com.kuronami.ricetomeetyou.platform.fabric.Fx;

public final class PoisonBinderEvents {

    private PoisonBinderEvents() {
    }

    public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        if (PoisonBinder.blocks(event.getEntity(), Fx.effectHolder(event.getEffectInstance()))) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }
}
