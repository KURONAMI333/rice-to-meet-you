package com.kuronami.ricetomeetyou.device;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class DeviceTags {

    public static final TagKey<Block> HEAT_SOURCES = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "heat_sources"));

    public static final TagKey<Item> RICE = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "rice"));
    public static final TagKey<Item> EDAMAME = itemTag("edamame");
    public static final TagKey<Item> DRIED_SOYBEAN = itemTag("dried_soybean");
    public static final TagKey<Item> SALTED_SOYBEANS = itemTag("salted_soybeans");
    public static final TagKey<Item> DRIED_TEA_LEAVES = itemTag("dried_tea_leaves");
    public static final TagKey<Item> STEAMED_GLUTINOUS_RICE = itemTag("steamed_glutinous_rice");
    public static final TagKey<Item> TSUYU_BASE = itemTag("tsuyu_base");
    public static final TagKey<Item> WHEAT = itemTag("wheat");
    public static final TagKey<Item> SUGAR = itemTag("sugar");
    public static final TagKey<Item> PORK = itemTag("pork");
    public static final TagKey<Item> SALMON = itemTag("salmon");
    public static final TagKey<Item> DRIED_KELP = itemTag("dried_kelp");
    public static final TagKey<Item> KATSUOBUSHI = itemTag("katsuobushi");
    public static final TagKey<Item> GRILLED_SALMON = itemTag("grilled_salmon");
    public static final TagKey<Item> FRYER_OILS = itemTag("fryer_oils");

    private static TagKey<Item> itemTag(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, path));
    }

    public static final TagKey<Item> NOODLE_STRAINERS = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "noodle_strainers"));

    private DeviceTags() {
    }

    public static boolean isNoodleStrainer(ItemStack stack) {
        return !stack.isEmpty() && stack.is(NOODLE_STRAINERS);
    }
}
