package com.kuronami.ricetomeetyou.dish;

import java.util.List;

public final class OrderSheet {

    /** 用紙の1項目。表示名は lang の {@link #itemKey}・{@link #levelKey} から引く。 */
    public record Item(String key, int levels) {
    }

    /** lang キーの頭。画面のタイトル・決定ボタン・型の名前もこの下に置く。 */
    public static final String LANG_PREFIX = "screen.rice_to_meet_you.order_sheet";

    public static final List<Item> JIRO_ITEMS = List.of(
            new Item("yasai", 3),
            new Item("garlic", 3),
            new Item("abura", 3),
            new Item("karame", 3));

    public static final List<Item> ICHIRAN_ITEMS = List.of(
            new Item("flavor", 3),
            new Item("richness", 5),
            new Item("garlic", 5),
            new Item("negi", 3),
            new Item("secret_sauce", 5));

    private OrderSheet() {
    }

    public static List<Item> itemsFor(String dishId) {
        if (RamenStyles.JIRO.equals(dishId)) {
            return JIRO_ITEMS;
        }
        if (RamenStyles.ICHIRAN.equals(dishId)) {
            return ICHIRAN_ITEMS;
        }
        return List.of();
    }

    public static String formKey(String form) {
        if (RamenStyles.JIRO.equals(form)) {
            return "jiro";
        }
        if (RamenStyles.ICHIRAN.equals(form)) {
            return "ichiran";
        }
        return "";
    }

    public static String formLangKey(String dishId) {
        return LANG_PREFIX + ".form." + formKey(dishId);
    }

    public static int clamp(String dishId, int index, int value) {
        List<Item> items = itemsFor(dishId);
        if (index < 0 || index >= items.size()) {
            return 0;
        }
        int levels = items.get(index).levels();
        return Math.max(0, Math.min(value, levels - 1));
    }

    public static int[] clampAll(String dishId, int[] raw) {
        List<Item> items = itemsFor(dishId);
        int[] result = new int[items.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = i < raw.length ? clamp(dishId, i, raw[i]) : 0;
        }
        return result;
    }

    public static String itemKey(String dishId, int index) {
        List<Item> items = itemsFor(dishId);
        return index < 0 || index >= items.size() ? ""
                : LANG_PREFIX + "." + formKey(dishId) + "." + items.get(index).key();
    }

    public static String levelKey(String dishId, int index, int level) {
        List<Item> items = itemsFor(dishId);
        if (index < 0 || index >= items.size() || level < 0 || level >= items.get(index).levels()) {
            return "";
        }
        return itemKey(dishId, index) + "." + level;
    }
}
