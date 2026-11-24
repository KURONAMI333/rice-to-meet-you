package com.kuronami.ricetomeetyou.storage;

import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public final class StackView {

    private StackView() {
    }

    public static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static Set<String> tags(ItemStack stack) {
        //? if >=1.21.11 {
        /*return stack.getItem().builtInRegistryHolder().tags()
                .map(tag -> tag.location().toString())
                .collect(Collectors.toUnmodifiableSet());
        *///?} else {
        return stack.getTags()
                .map(tag -> tag.location().toString())
                .collect(Collectors.toUnmodifiableSet());
        //?}
    }
}
