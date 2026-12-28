package com.kuronami.ricetomeetyou.serving;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/** 器の中身を同一 dish ごとに合算する。土鍋の 4 杯盛りを 1 行へまとめるために使う。 */
public final class VesselContentsAggregation {

    public record Group(ItemStack stack, int count) {
    }

    private VesselContentsAggregation() {
    }

    public static List<Group> aggregate(List<ItemStack> placedItems) {
        List<Group> groups = new ArrayList<>();
        if (placedItems == null) {
            return groups;
        }
        for (ItemStack stack : placedItems) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            String key = idOf(stack);
            int found = -1;
            for (int i = 0; i < groups.size(); i++) {
                if (idOf(groups.get(i).stack()).equals(key)) {
                    found = i;
                    break;
                }
            }
            int added = stack.getCount();
            if (found < 0) {
                groups.add(new Group(stack.copyWithCount(1), added));
            } else {
                Group existing = groups.get(found);
                groups.set(found, new Group(existing.stack(), existing.count() + added));
            }
        }
        return groups;
    }

    private static String idOf(ItemStack stack) {
        return String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }
}
