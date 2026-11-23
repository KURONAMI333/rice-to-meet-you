package com.kuronami.ricetomeetyou.dish;

import java.util.List;

public final class OrderSheet {

    public record Item(String key, String label, List<String> levelNames) {
        public int levels() {
            return this.levelNames.size();
        }
    }

    private static final List<String> JIRO_LEVELS = List.of("Normal", "Mashi", "Mashimashi");

    public static final List<Item> JIRO_ITEMS = List.of(
            new Item("yasai", "Yasai", JIRO_LEVELS),
            new Item("garlic", "Garlic", JIRO_LEVELS),
            new Item("abura", "Abura", JIRO_LEVELS),
            new Item("karame", "Karame", JIRO_LEVELS));

    public static final List<Item> ICHIRAN_ITEMS = List.of(
            new Item("flavor", "Flavor", List.of("Mild", "Basic", "Rich")),
            new Item("richness", "Richness", List.of("None", "Light", "Basic", "Rich", "Extra Rich")),
            new Item("garlic", "Garlic", List.of("None", "Little", "Basic", "Half Clove", "One Clove")),
            new Item("negi", "Negi", List.of("None", "White", "Green")),
            new Item("secret_sauce", "Chili Sauce", List.of("None", "Half", "Basic", "Double", "Triple Plus")));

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

    public static String formLabel(String dishId) {
        return RamenStyles.JIRO.equals(dishId) ? "Jiro" : "Ichiran";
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

    public static String itemLabel(String dishId, int index) {
        List<Item> items = itemsFor(dishId);
        return index < 0 || index >= items.size() ? "" : items.get(index).label();
    }

    public static String levelLabel(String dishId, int index, int level) {
        List<Item> items = itemsFor(dishId);
        if (index < 0 || index >= items.size()) {
            return "";
        }
        List<String> names = items.get(index).levelNames();
        return level < 0 || level >= names.size() ? "" : names.get(level);
    }
}
