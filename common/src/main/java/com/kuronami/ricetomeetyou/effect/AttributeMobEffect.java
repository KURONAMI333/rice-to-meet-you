package com.kuronami.ricetomeetyou.effect;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** A marker effect that also grants a single attribute modifier while active. */
public class AttributeMobEffect extends MobEffect {

    public AttributeMobEffect(MobEffectCategory category, int color, Holder<Attribute> attribute,
                              ResourceLocation modifierId, double amount, AttributeModifier.Operation operation) {
        super(category, color);
        this.addAttributeModifier(attribute, modifierId, amount, operation);
    }
}
