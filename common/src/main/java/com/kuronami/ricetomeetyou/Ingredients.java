package com.kuronami.ricetomeetyou;

import net.minecraft.world.item.crafting.Ingredient;

/** Empty ingredient across versions: 26.3 rejects the no-arg Ingredient.of(). */
public final class Ingredients {

    private Ingredients() {
    }

    public static Ingredient empty() {
        //? if >=26.3 {
        /* java.lang.reflect.InvocationHandler handler = (proxy, method, args) -> switch (method.getName()) {
            case "size" -> 0;
            case "contains", "isBound", "canSerializeIn", "isImmediatelyResolvable" -> false;
            case "get" -> null;
            case "unwrap" -> com.mojang.datafixers.util.Either.left(net.minecraft.tags.TagKey.create(
                    net.minecraft.core.registries.Registries.ITEM,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("minecraft", "empty")));
            case "iterator" -> java.util.List.<net.minecraft.core.Holder<net.minecraft.world.item.Item>>of().iterator();
            case "stream" -> java.util.stream.Stream.empty();
            case "getRandomElement", "unwrapKey" -> java.util.Optional.empty();
            case "toString" -> "empty";
            case "hashCode" -> 0;
            case "equals" -> proxy == args[0];
            default -> null;
        };
        @SuppressWarnings("unchecked")
        net.minecraft.core.HolderSet<net.minecraft.world.item.Item> set =
                (net.minecraft.core.HolderSet<net.minecraft.world.item.Item>) java.lang.reflect.Proxy.newProxyInstance(
                        net.minecraft.core.HolderSet.class.getClassLoader(),
                        new Class<?>[]{net.minecraft.core.HolderSet.class}, handler);
        return Ingredient.of(set);
        *///?} else {
        return Ingredient.of();
        //?}
    }
}
