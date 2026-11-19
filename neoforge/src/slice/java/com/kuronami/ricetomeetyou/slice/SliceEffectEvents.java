package com.kuronami.ricetomeetyou.slice;

import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

public final class SliceEffectEvents {

    private SliceEffectEvents() {
    }

    public static void onMobEffectApplicable(MobEffectEvent.Applicable event) {
        if (SlicePoisonBinderRule.blocks(event.getEntity(), event.getEffectInstance().getEffect())) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }
}
