package com.kuronami.ricetomeetyou.slice;

import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.register.ModMobEffects;
import com.kuronami.ricetomeetyou.register.SimpleMobEffect;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class SliceMobEffects {

    public static final String POISON_BINDER_ID = "rice_to_meet_you:poison_binder";

    public static final RegistryHolder<MobEffect> POISON_BINDER =
            ModMobEffects.MOB_EFFECTS.register("poison_binder",
                    () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x7BC86C));

    private static Holder<MobEffect> poisonBinderHolder;

    private SliceMobEffects() {
    }

    public static Holder<MobEffect> poisonBinder() {
        if (poisonBinderHolder == null) {
            poisonBinderHolder = BuiltInRegistries.MOB_EFFECT.getHolder(POISON_BINDER.getId()).orElseThrow();
        }
        return poisonBinderHolder;
    }
}
