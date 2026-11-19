package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class PrepTags {

    public static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "knives"));
    public static final TagKey<Item> DISHES = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "dishes"));
    public static final TagKey<Item> FISHES = TagKey.create(Registries.ITEM,
            ResourceLocation.parse("minecraft:fishes"));

    private PrepTags() {
    }

    public static boolean isKnife(ItemStack stack) {
        return !stack.isEmpty() && stack.is(KNIVES);
    }

    public static boolean isFish(ItemStack stack) {
        return !stack.isEmpty() && stack.is(FISHES);
    }

    public static boolean isDish(ItemStack stack) {
        return !stack.isEmpty() && stack.is(DISHES);
    }
}
