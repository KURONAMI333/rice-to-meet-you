package com.kuronami.ricetomeetyou.platform.fabric;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/** 属性 modifier の版差（Identifier キーと UUID キー）を吸収する。 */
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

    //? if >=1.21.11 {
    /*public static AttributeModifier modifier(Identifier id, double amount, AttributeModifier.Operation operation) {
    *///?} else {
    public static AttributeModifier modifier(ResourceLocation id, double amount, AttributeModifier.Operation operation) {
    //?}
        //? if >=1.21 {
        return new AttributeModifier(id, amount, operation);
        //?} else {
        /*return new AttributeModifier(uuid(id), id.toString(), amount, operation);
        *///?}
    }

    //? if >=1.21.11 {
    /*public static AttributeModifier get(AttributeInstance instance, Identifier id) {
    *///?} else {
    public static AttributeModifier get(AttributeInstance instance, ResourceLocation id) {
    //?}
        //? if >=1.21 {
        return instance.getModifier(id);
        //?} else {
        /*return instance.getModifier(uuid(id));
        *///?}
    }

    //? if >=1.21.11 {
    /*public static boolean has(AttributeInstance instance, Identifier id) {
    *///?} else {
    public static boolean has(AttributeInstance instance, ResourceLocation id) {
    //?}
        return get(instance, id) != null;
    }

    //? if >=1.21.11 {
    /*public static void remove(AttributeInstance instance, Identifier id) {
    *///?} else {
    public static void remove(AttributeInstance instance, ResourceLocation id) {
    //?}
        //? if >=1.21 {
        instance.removeModifier(id);
        //?} else {
        /*instance.removeModifier(uuid(id));
        *///?}
    }

    //? if >=1.21.11 {
    /*public static void addTransient(AttributeInstance instance, Identifier id, double amount,
    AttributeModifier.Operation operation) {
    *///?} else {
    public static void addTransient(AttributeInstance instance, ResourceLocation id, double amount,
            AttributeModifier.Operation operation) {
    //?}
        instance.addTransientModifier(modifier(id, amount, operation));
    }

    //? if >=1.21.11 {
    /*public static void replacePermanent(AttributeInstance instance, Identifier id, double amount,
    AttributeModifier.Operation operation) {
    *///?} else {
    public static void replacePermanent(AttributeInstance instance, ResourceLocation id, double amount,
            AttributeModifier.Operation operation) {
    //?}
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

    //? if >=1.21.11 {
    /*private static UUID uuid(Identifier id) {
    *///?} else {
    private static UUID uuid(ResourceLocation id) {
    //?}
        return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
    }
}
