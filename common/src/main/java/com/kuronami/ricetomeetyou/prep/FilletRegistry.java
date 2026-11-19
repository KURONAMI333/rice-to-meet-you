package com.kuronami.ricetomeetyou.prep;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 魚の種類ごとの切り身の作り方。鮭は本体、フグは縦切り専用の source set がここへ登録する。
 * 本体はフグのアイテムを直接知らずに、登録された作り方だけを呼ぶ。
 */
public final class FilletRegistry {

    private static final Map<Item, Function<CuttingRules.Result, ItemStack>> PRODUCERS = new HashMap<>();

    private FilletRegistry() {
    }

    public static void register(Item fish, Function<CuttingRules.Result, ItemStack> producer) {
        PRODUCERS.put(fish, producer);
    }

    public static ItemStack produce(Item fish, CuttingRules.Result result) {
        Function<CuttingRules.Result, ItemStack> producer = PRODUCERS.get(fish);
        return producer == null ? ItemStack.EMPTY : producer.apply(result).copy();
    }

    public static boolean canProduce(Item fish) {
        return PRODUCERS.containsKey(fish);
    }
}
