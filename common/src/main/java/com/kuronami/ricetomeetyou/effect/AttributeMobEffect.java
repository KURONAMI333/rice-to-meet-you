package com.kuronami.ricetomeetyou.effect;

import net.minecraft.core.Holder;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** A marker effect that also grants a single attribute modifier while active. */
public class AttributeMobEffect extends MobEffect {

    public AttributeMobEffect(MobEffectCategory category, int color, Holder<Attribute> attribute,
                              //? if >=1.21.11 {
                              /*Identifier modifierId, double amount, AttributeModifier.Operation operation) {
                              *///?} else {
                              ResourceLocation modifierId, double amount, AttributeModifier.Operation operation) {
                              //?}
        super(category, color);
        //? if >=1.21 {
        this.addAttributeModifier(com.kuronami.ricetomeetyou.compat.Effects.attribute(attribute), modifierId, amount, operation);
        //?} else {
        /*if (attribute != null) {
            this.addAttributeModifier(com.kuronami.ricetomeetyou.compat.Effects.attribute(attribute),
                    java.util.UUID.nameUUIDFromBytes(modifierId.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString(),
                    amount, operation);
        }
        *///?}
    }
}
