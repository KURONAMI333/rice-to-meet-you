package com.kuronami.ricetomeetyou.platform.fabric;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** 属性 modifier の版差（ResourceLocation キーと UUID キー）を吸収する。 */
public final class AttrMods {

    //? if >=1.21 {
    public static final AttributeModifier.Operation ADD_VALUE = AttributeModifier.Operation.ADD_VALUE;
    //?} else {
    /*public static final AttributeModifier.Operation ADD_VALUE = AttributeModifier.Operation.ADDITION;
    *///?}

    //? if >=1.21 {
    public static final AttributeModifier.Operation ADD_MULTIPLIED_BASE = AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
    //?} else {
    /*public static final AttributeModifier.Operation ADD_MULTIPLIED_BASE = AttributeModifier.Operation.MULTIPLY_BASE;
    *///?}

    private AttrMods() {
    }

    public static AttributeModifier modifier(ResourceLocation id, double amount, AttributeModifier.Operation operation) {
        //? if >=1.21 {
        return new AttributeModifier(id, amount, operation);
        //?} else {
        /*return new AttributeModifier(uuid(id), id.toString(), amount, operation);
        *///?}
    }

    public static AttributeModifier get(AttributeInstance instance, ResourceLocation id) {
        //? if >=1.21 {
        return instance.getModifier(id);
        //?} else {
        /*return instance.getModifier(uuid(id));
        *///?}
    }

    public static boolean has(AttributeInstance instance, ResourceLocation id) {
        return get(instance, id) != null;
    }

    public static void remove(AttributeInstance instance, ResourceLocation id) {
        //? if >=1.21 {
        instance.removeModifier(id);
        //?} else {
        /*instance.removeModifier(uuid(id));
        *///?}
    }

    public static void addTransient(AttributeInstance instance, ResourceLocation id, double amount,
            AttributeModifier.Operation operation) {
        instance.addTransientModifier(modifier(id, amount, operation));
    }

    public static void replacePermanent(AttributeInstance instance, ResourceLocation id, double amount,
            AttributeModifier.Operation operation) {
        //? if >=1.21 {
        instance.addOrReplacePermanentModifier(modifier(id, amount, operation));
        //?} else {
        /*instance.removeModifier(uuid(id));
        instance.addPermanentModifier(modifier(id, amount, operation));
        *///?}
    }

    public static double amount(AttributeModifier modifier) {
        //? if >=1.21 {
        return modifier.amount();
        //?} else {
        /*return modifier.getAmount();
        *///?}
    }

    private static UUID uuid(ResourceLocation id) {
        return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
    }
}
