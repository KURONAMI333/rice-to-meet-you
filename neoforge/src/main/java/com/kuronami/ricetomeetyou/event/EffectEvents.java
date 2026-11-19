package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.effect.PoisonBinderRule;

import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

public final class EffectEvents {

    private EffectEvents() {
    }

    public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        if (PoisonBinderRule.blocks(event.getEntity(), event.getEffectInstance().getEffect())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }
}
