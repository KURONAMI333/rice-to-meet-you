package com.kuronami.ricetomeetyou.device;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public final class DeviceTags {

    public static final TagKey<Block> HEAT_SOURCES = TagKey.create(Registries.BLOCK,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "heat_sources"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "heat_sources"));
            //?}

    public static final TagKey<Item> RICE = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "rice"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "rice"));
            //?}
    public static final TagKey<Item> EDAMAME = itemTag("edamame");
    public static final TagKey<Item> DRIED_SOYBEAN = itemTag("dried_soybean");
    public static final TagKey<Item> DRIED_TEA_LEAVES = itemTag("dried_tea_leaves");
    public static final TagKey<Item> STEAMED_GLUTINOUS_RICE = itemTag("steamed_glutinous_rice");
    public static final TagKey<Item> WHEAT = itemTag("wheat");
    public static final TagKey<Item> SUGAR = itemTag("sugar");
    public static final TagKey<Item> PORK = itemTag("pork");
    public static final TagKey<Item> SALMON = itemTag("salmon");
    public static final TagKey<Item> DRIED_KELP = itemTag("dried_kelp");
    public static final TagKey<Item> KATSUOBUSHI = itemTag("katsuobushi");
    public static final TagKey<Item> GRILLED_SALMON = itemTag("grilled_salmon");
    public static final TagKey<Item> FRYER_OILS = itemTag("fryer_oils");

    private static TagKey<Item> itemTag(String path) {
        //? if >=1.21.11 {
        /*return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, path));
        *///?} else {
        return TagKey.create(Registries.ITEM, com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, path));
        //?}
    }

    public static final TagKey<Item> NOODLE_STRAINERS = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "noodle_strainers"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "noodle_strainers"));
            //?}

    private DeviceTags() {
    }

    public static boolean isNoodleStrainer(ItemStack stack) {
        return !stack.isEmpty() && stack.is(NOODLE_STRAINERS);
    }
}
