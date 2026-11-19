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
    /** 調理台に道具として置ける物（包丁・茶筅・てぼなど）。切る作業ができるのは KNIVES だけ。 */
    public static final TagKey<Item> PREP_TABLE_TOOLS = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "prep_table_tools"));
    public static final TagKey<Item> DISHES = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "dishes"));
    public static final TagKey<Item> FISHES = TagKey.create(Registries.ITEM,
            ResourceLocation.parse("minecraft:fishes"));
    public static final TagKey<Item> SUSHI_RICE = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "sushi_rice"));
    public static final TagKey<Item> FILLETS = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "fillets"));

    private PrepTags() {
    }

    public static boolean isKnife(ItemStack stack) {
        return !stack.isEmpty() && stack.is(KNIVES);
    }

    public static boolean isPlaceableTool(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(PREP_TABLE_TOOLS) || stack.is(KNIVES));
    }

    public static boolean isFish(ItemStack stack) {
        return !stack.isEmpty() && stack.is(FISHES);
    }

    public static boolean isDish(ItemStack stack) {
        return !stack.isEmpty() && stack.is(DISHES);
    }

    public static boolean isSushiRice(ItemStack stack) {
        return !stack.isEmpty() && stack.is(SUSHI_RICE);
    }

    public static boolean isFillet(ItemStack stack) {
        return !stack.isEmpty() && stack.is(FILLETS);
    }

    public static boolean isSushiRiceOrFillet(ItemStack stack) {
        return isSushiRice(stack) || isFillet(stack);
    }
}
