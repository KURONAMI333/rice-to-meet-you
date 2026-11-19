package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public final class ModMobEffects {

    public static final RegistrationProvider<MobEffect> MOB_EFFECTS =
            RegistrationProvider.get(Registries.MOB_EFFECT, RiceToMeetYou.MODID);

    public static final RegistryHolder<MobEffect> UPSTREAM =
            MOB_EFFECTS.register("upstream", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x4A90D9));

    public static final RegistryHolder<MobEffect> POISON_BINDER =
            MOB_EFFECTS.register("poison_binder", () -> new SimpleMobEffect(MobEffectCategory.BENEFICIAL, 0x7BC86C));

    private static Holder<MobEffect> upstreamHolder;
    private static Holder<MobEffect> poisonBinderHolder;

    private ModMobEffects() {
    }

    public static void init() {
    }

    public static Holder<MobEffect> upstream() {
        if (upstreamHolder == null) {
            upstreamHolder = BuiltInRegistries.MOB_EFFECT.getHolder(UPSTREAM.getId()).orElseThrow();
        }
        return upstreamHolder;
    }

    public static Holder<MobEffect> poisonBinder() {
        if (poisonBinderHolder == null) {
            poisonBinderHolder = BuiltInRegistries.MOB_EFFECT.getHolder(POISON_BINDER.getId()).orElseThrow();
        }
        return poisonBinderHolder;
    }
}
