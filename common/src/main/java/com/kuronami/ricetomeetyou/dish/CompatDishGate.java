package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.compat.RL;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 他 MOD 類型タグに基づく隠し和食 11 品の動的不可視ゲート。
 * 対象 MOD 未導入（類型タグの要素数が 0）またはタグ未バインド時は安全に非表示（locked）とする。
 */
public final class CompatDishGate {

    private static final Map<String, TagKey<Item>> TAGS = createTags();

    private CompatDishGate() {
    }

    private static Map<String, TagKey<Item>> createTags() {
        Map<String, TagKey<Item>> map = new LinkedHashMap<>();
        map.put("dragon_stone_grill", compatTag("dragon_meat"));
        map.put("botan_nabe", compatTag("wild_game"));
        map.put("crab_hamayaki", compatTag("crustacean_shellfish"));
        map.put("cheese_katsudon", compatTag("aged_cheese"));
        map.put("wafu_omurice", compatTag("tomato"));
        map.put("butter_corn_miso_ramen", compatTag("corn"));
        map.put("wagyu_wine_doteni", compatTag("wine_craft_brew"));
        map.put("choco_matcha_taiyaki", compatTag("chocolate_cacao"));
        map.put("fruit_daifuku_platter", compatTag("orchard_citrus_fruit"));
        map.put("salad_udon", compatTag("leafy_salad"));
        map.put("arcane_starlight_yokan", compatTag("arcane_spirit"));
        return Map.copyOf(map);
    }

    private static TagKey<Item> compatTag(String archetype) {
        return TagKey.create(Registries.ITEM, RL.of(RiceToMeetYou.MODID, "compat/" + archetype));
    }

    public static boolean isCompatDish(String itemIdOrPath) {
        return requiredTag(itemIdOrPath) != null;
    }

    public static boolean isCompatDish(Item item) {
        if (item == null || item == Items.AIR) {
            return false;
        }
        return isCompatDish(itemKeyPath(item));
    }

    public static TagKey<Item> requiredTag(String itemIdOrPath) {
        String path = normalizePath(itemIdOrPath);
        if (path.isEmpty()) {
            return null;
        }
        return TAGS.get(path);
    }

    public static boolean isUnlocked(Item item) {
        return isUnlocked(item, null);
    }

    public static boolean isUnlocked(Item item, HolderLookup.Provider holders) {
        if (item == null || item == Items.AIR) {
            return true;
        }
        return isUnlocked(itemKeyPath(item), holders);
    }

    public static boolean isUnlocked(String itemIdOrPath, HolderLookup.Provider holders) {
        Predicate<TagKey<Item>> tagHasElements = tag -> hasTagElements(tag, holders);
        return isUnlocked(itemIdOrPath, tagHasElements);
    }

    static boolean isUnlocked(String itemIdOrPath, Predicate<TagKey<Item>> tagHasElements) {
        TagKey<Item> tag = requiredTag(itemIdOrPath);
        if (tag == null) {
            return true;
        }
        if (tagHasElements == null) {
            return false;
        }
        try {
            return tagHasElements.test(tag);
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    public static boolean isRecipeResultUnlocked(ItemStack result, HolderLookup.Provider holders) {
        if (result == null || result.isEmpty()) {
            return true;
        }
        return isUnlocked(result.getItem(), holders);
    }

    public static List<ItemStack> lockedStacks(HolderLookup.Provider holders) {
        List<ItemStack> locked = new ArrayList<>();
        for (String path : TAGS.keySet()) {
            if (!isUnlocked(path, holders)) {
                Item item = registeredItem(path);
                if (item != Items.AIR) {
                    locked.add(new ItemStack(item));
                }
            }
        }
        return List.copyOf(locked);
    }

    private static boolean hasTagElements(TagKey<Item> tag, HolderLookup.Provider holders) {
        if (holders != null) {
            try {
                var lookup = holders.lookup(Registries.ITEM).orElse(null);
                if (lookup != null) {
                    var named = lookup.get(tag).orElse(null);
                    if (named != null) {
                        return named.size() > 0;
                    }
                }
            } catch (RuntimeException ignored) {
                // 未バインド状態ではフォールバックへ進む
            }
        }
        try {
            //? if >=1.21.11 {
            /*return BuiltInRegistries.ITEM.get(tag).map(set -> set.size() > 0).orElse(false);
            *///?} else {
            return BuiltInRegistries.ITEM.getTag(tag).map(set -> set.size() > 0).orElse(false);
            //?}
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static Item registeredItem(String path) {
        //? if >=1.21.11 {
        /*return BuiltInRegistries.ITEM.get(RL.of(RiceToMeetYou.MODID, path))
                .map(holder -> holder.value())
                .orElse(Items.AIR);
        *///?} else {
        Item item = BuiltInRegistries.ITEM.get(RL.of(RiceToMeetYou.MODID, path));
        return item == null ? Items.AIR : item;
        //?}
    }

    private static String itemKeyPath(Item item) {
        var key = BuiltInRegistries.ITEM.getKey(item);
        if (key == null || !RiceToMeetYou.MODID.equals(key.getNamespace())) {
            return "";
        }
        return key.getPath();
    }

    private static String normalizePath(String itemIdOrPath) {
        if (itemIdOrPath == null || itemIdOrPath.isEmpty()) {
            return "";
        }
        String prefix = RiceToMeetYou.MODID + ":";
        if (itemIdOrPath.startsWith(prefix)) {
            return itemIdOrPath.substring(prefix.length());
        }
        return itemIdOrPath.indexOf(':') < 0 ? itemIdOrPath : "";
    }
}
