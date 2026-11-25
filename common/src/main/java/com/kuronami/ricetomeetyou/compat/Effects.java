//? if >=1.21.11 {
/*package com.kuronami.ricetomeetyou.compat;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public final class Effects {
    private Effects() {
    }

    public static Holder<MobEffect> holderOf(MobEffectInstance instance) {
        return instance.getEffect();
    }

    public static Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr(Object value) {
        return (Holder<net.minecraft.world.entity.ai.attributes.Attribute>) value;
    }

    public static MobEffectInstance instance(Holder<MobEffect> holder, int duration) {
        return new MobEffectInstance(holder, duration);
    }

    public static MobEffectInstance instance(Holder<MobEffect> holder, int duration, int amplifier) {
        return new MobEffectInstance(holder, duration, amplifier);
    }

    public static Holder<MobEffect> effect(Holder<MobEffect> holder) {
        return holder;
    }

    public static Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute(
            Holder<net.minecraft.world.entity.ai.attributes.Attribute> holder) {
        return holder;
    }
}
*///?} else if >=1.21 {
package com.kuronami.ricetomeetyou.compat;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public final class Effects {
    private Effects() {
    }

    public static Holder<MobEffect> holderOf(MobEffectInstance instance) {
        return instance.getEffect();
    }

    public static Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr(Object value) {
        if (value instanceof Holder<?> holder) {
            return (Holder<net.minecraft.world.entity.ai.attributes.Attribute>) holder;
        }
        return Holder.direct((net.minecraft.world.entity.ai.attributes.Attribute) value);
    }

    public static MobEffectInstance instance(Holder<MobEffect> holder, int duration) {
        return new MobEffectInstance(holder, duration);
    }

    public static MobEffectInstance instance(Holder<MobEffect> holder, int duration, int amplifier) {
        return new MobEffectInstance(holder, duration, amplifier);
    }

    public static Holder<MobEffect> effect(Holder<MobEffect> holder) {
        return holder;
    }

    public static Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute(
            Holder<net.minecraft.world.entity.ai.attributes.Attribute> holder) {
        return holder;
    }
}
//?} else {
/*package com.kuronami.ricetomeetyou.compat;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public final class Effects {
    private Effects() {
    }

    public static Holder<MobEffect> holderOf(MobEffectInstance instance) {
        return Holder.direct(instance.getEffect());
    }

    public static Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Holder<?> holder) {
            return (Holder<net.minecraft.world.entity.ai.attributes.Attribute>) holder;
        }
        return Holder.direct((net.minecraft.world.entity.ai.attributes.Attribute) value);
    }

    public static MobEffectInstance instance(Holder<MobEffect> holder, int duration) {
        return new MobEffectInstance(holder.value(), duration);
    }

    public static MobEffectInstance instance(Holder<MobEffect> holder, int duration, int amplifier) {
        return new MobEffectInstance(holder.value(), duration, amplifier);
    }

    public static MobEffect effect(Holder<MobEffect> holder) {
        return holder.value();
    }

    public static net.minecraft.world.entity.ai.attributes.Attribute attribute(
            Holder<net.minecraft.world.entity.ai.attributes.Attribute> holder) {
        return holder.value();
    }
}
*///?}
