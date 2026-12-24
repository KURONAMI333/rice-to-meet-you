package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.fish.FishTags;

import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class PrepTags {

    public static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "knives"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "knives"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "knives"));
            //?}
            //?}
    public static final TagKey<Item> MAKISU = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "makisu"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "makisu"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "makisu"));
            //?}
            //?}
    /** かき氷削り器。氷を調理台で削る「回す」作業にだけ効く手の道具。 */
    public static final TagKey<Item> SHAVERS = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "tools/shavers"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "tools/shavers"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "tools/shavers"));
            //?}
            //?}
    /** 調理台に道具として置ける物（包丁・茶筅・てぼなど）。切る作業ができるのは KNIVES だけ。 */
    public static final TagKey<Item> PREP_TABLE_TOOLS = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "prep_table_tools"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "prep_table_tools"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "prep_table_tools"));
            //?}
            //?}
    public static final TagKey<Item> DISHES = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "dishes"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "dishes"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "dishes"));
            //?}
            //?}
    /** 料理だが、調理台の2つ目の材料としては置ける物（太巻きのえび天など）。 */
    public static final TagKey<Item> PREP_SECOND_DISHES = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "prep_second_dishes"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "prep_second_dishes"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "prep_second_dishes"));
            //?}
            //?}
    public static final TagKey<Item> FISHES = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.parse("minecraft:fishes"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.parse("minecraft:fishes"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of("minecraft:fishes"));
            //?}
            //?}
    public static final TagKey<Item> SUSHI_RICE = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "sushi_rice"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "sushi_rice"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "sushi_rice"));
            //?}
            //?}
    public static final TagKey<Item> FILLETS = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "fillets"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "fillets"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "fillets"));
            //?}
            //?}
    /** 他MODの切り身そのもの。このMODでは捌かずそのまま切り身として扱う（データ駆動の除外タグ）。 */
    public static final TagKey<Item> FILLET_EXCLUSIONS = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "fillet_exclusions"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "fillet_exclusions"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "fillet_exclusions"));
            //?}
            //?}
    public static final TagKey<Item> COOKED_RICE = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "cooked_rice"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "cooked_rice"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "cooked_rice"));
            //?}
            //?}
    public static final TagKey<Item> GRILLED_SALMON = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "grilled_salmon"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "grilled_salmon"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "grilled_salmon"));
            //?}
            //?}
    public static final TagKey<Item> ADZUKI_PASTE = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "adzuki_paste"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "adzuki_paste"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "adzuki_paste"));
            //?}
            //?}
    public static final TagKey<Item> DANGO = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "dango"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "dango"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "dango"));
            //?}
            //?}
    public static final TagKey<Item> MOCHI = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "mochi"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "mochi"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "mochi"));
            //?}
            //?}
    public static final TagKey<Item> ONIGIRI = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "onigiri"));
            *///?} else {
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "onigiri"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "onigiri"));
            //?}
            //?}
    public static final TagKey<Item> ICE = TagKey.create(Registries.ITEM,
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "ice"));
            *///?} else {
            com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "ice"));
            //?}

    private PrepTags() {
    }

    public static boolean isKnife(ItemStack stack) {
        return !stack.isEmpty() && stack.is(KNIVES);
    }

    public static boolean isMakisu(ItemStack stack) {
        return !stack.isEmpty() && stack.is(MAKISU);
    }

    public static boolean isShaver(ItemStack stack) {
        return !stack.isEmpty() && stack.is(SHAVERS);
    }

    public static boolean isPlaceableTool(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(PREP_TABLE_TOOLS) || stack.is(KNIVES));
    }

    public static boolean isFish(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(FISHES) || stack.is(FishTags.RAW_TUNA)
                || stack.is(FishTags.RAW_SHRIMP) || stack.is(FishTags.RAW_BONITO)
                || stack.is(FishTags.RAW_SQUID) || stack.is(FishTags.RAW_SEA_BREAM)
                || stack.is(FishTags.RAW_MACKEREL) || stack.is(FishTags.RAW_YELLOWTAIL)
                || stack.is(FishTags.RAW_OCTOPUS) || stack.is(FishTags.RAW_EEL)
                || stack.is(FishTags.COMMON_RAW_FISH));
    }

    public static boolean isDish(ItemStack stack) {
        return !stack.isEmpty() && stack.is(DISHES);
    }

    public static boolean isPrepSecondDish(ItemStack stack) {
        return !stack.isEmpty() && stack.is(PREP_SECOND_DISHES);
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

    public static boolean isCookedRice(ItemStack stack) {
        return !stack.isEmpty() && stack.is(COOKED_RICE);
    }

    public static boolean isGrilledSalmon(ItemStack stack) {
        return !stack.isEmpty() && stack.is(GRILLED_SALMON);
    }

    public static boolean isAdzukiPaste(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ADZUKI_PASTE);
    }

    public static boolean isDango(ItemStack stack) {
        return !stack.isEmpty() && stack.is(DANGO);
    }

    public static boolean isMochi(ItemStack stack) {
        return !stack.isEmpty() && stack.is(MOCHI);
    }

    public static boolean isIce(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ICE);
    }
}
