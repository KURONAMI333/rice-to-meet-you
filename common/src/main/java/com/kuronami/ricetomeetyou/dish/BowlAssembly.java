package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 丼の固定メニューを、載せた部品から組み立てる。替え玉は麺の出来を引き継ぐ。 */
public final class BowlAssembly {

    public static final Set<String> BOWL_DISH_IDS = Set.of(
            "rice_to_meet_you:tonkotsu_ramen",
            "rice_to_meet_you:miso_ramen",
            "rice_to_meet_you:tempura_don",
            "rice_to_meet_you:unadon");

    private static final Map<String, String> POOR_IDS = Map.of(
            "rice_to_meet_you:tonkotsu_ramen", "rice_to_meet_you:tonkotsu_ramen_poor",
            "rice_to_meet_you:miso_ramen", "rice_to_meet_you:miso_ramen_poor",
            "rice_to_meet_you:tempura_don", "rice_to_meet_you:tempura_don_burnt");

    private BowlAssembly() {
    }

    public static String idOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static FixedDish match(String vesselId, List<ItemStack> placed) {
        for (FixedDish dish : DishCatalog.FIXED) {
            if (!BOWL_DISH_IDS.contains(dish.id()) || !dish.vessel().equals(vesselId)) {
                continue;
            }
            if (sameItems(dish.ingredients(), ids(placed))) {
                return dish;
            }
        }
        return null;
    }

    public static ItemStack assemble(FixedDish dish, List<ItemStack> parts) {
        return create(dish.id(), weakestPartQuality(parts));
    }

    public static ItemStack refill(ItemStack broth, ItemStack noodles) {
        if (!isBroth(broth) || !isBoiledNoodles(noodles)) {
            return ItemStack.EMPTY;
        }
        String dishId = dishIdForNoodles(idOf(noodles));
        Quality quality = ModDataComponents.peekQuality(noodles);
        return create(dishId, quality == null ? Quality.REGULAR : quality);
    }

    /** 替え玉の状態遷移: 細麺なら豚骨、太麺なら味噌の丼へ戻る。文字列だけで決まる純粋な対応。 */
    public static String dishIdForNoodles(String noodleId) {
        if (noodleId.equals("rice_to_meet_you:boiled_noodles_thin")
                || noodleId.equals("rice_to_meet_you:boiled_noodles_thin_stretched")) {
            return "rice_to_meet_you:tonkotsu_ramen";
        }
        if (noodleId.equals("rice_to_meet_you:boiled_noodles_thick")
                || noodleId.equals("rice_to_meet_you:boiled_noodles_thick_stretched")) {
            return "rice_to_meet_you:miso_ramen";
        }
        return "";
    }

    public static String poorIdFor(String dishId) {
        return POOR_IDS.getOrDefault(dishId, dishId);
    }

    public static boolean isBowlDish(ItemStack stack) {
        return BOWL_DISH_IDS.contains(idOf(stack)) || POOR_IDS.containsValue(idOf(stack));
    }

    public static boolean isRamen(ItemStack stack) {
        String id = idOf(stack);
        return id.equals("rice_to_meet_you:tonkotsu_ramen") || id.equals("rice_to_meet_you:miso_ramen")
                || id.equals("rice_to_meet_you:tonkotsu_ramen_poor")
                || id.equals("rice_to_meet_you:miso_ramen_poor");
    }

    public static boolean isBroth(ItemStack stack) {
        return idOf(stack).equals("rice_to_meet_you:ramen_broth");
    }

    public static boolean isBrothOnly(List<ItemStack> placed) {
        return placed.size() == 1 && isBroth(placed.get(0));
    }

    public static boolean isBoiledNoodles(ItemStack stack) {
        String id = idOf(stack);
        return id.equals("rice_to_meet_you:boiled_noodles_thin")
                || id.equals("rice_to_meet_you:boiled_noodles_thick")
                || id.equals("rice_to_meet_you:boiled_noodles_thin_stretched")
                || id.equals("rice_to_meet_you:boiled_noodles_thick_stretched");
    }

    public static ItemStack brothRemnant() {
        return new ItemStack(ModItems.RAMEN_BROTH.get());
    }

    /** 部品の一番低い出来。出来を持たない部品は無視する。 */
    public static Quality weakestPartQuality(List<ItemStack> parts) {
        List<Quality> qualities = new ArrayList<>();
        for (ItemStack part : parts) {
            Quality quality = ModDataComponents.peekQuality(part);
            if (quality != null) {
                qualities.add(quality);
            }
        }
        return weakest(qualities);
    }

    public static Quality weakest(List<Quality> qualities) {
        if (qualities == null || qualities.isEmpty()) {
            return Quality.REGULAR;
        }
        return QualityRules.weakest(qualities.toArray(Quality[]::new));
    }

    private static ItemStack create(String dishId, Quality quality) {
        String id = quality == Quality.POOR ? poorIdFor(dishId) : dishId;
        Item item = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(id));
        ItemStack stack = item == net.minecraft.world.item.Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
        if (!stack.isEmpty()) {
            stack.set(ModDataComponents.QUALITY, new QualityData(quality));
        }
        return stack;
    }

    private static List<String> ids(List<ItemStack> stacks) {
        List<String> result = new ArrayList<>();
        for (ItemStack stack : stacks) {
            String id = idOf(stack);
            result.add(normalizePart(id));
        }
        return result;
    }

    /** 焦げ・のびた部品も同じ部品として扱う。出来は品質データ成分側で一番低い物に合わせる。 */
    private static String normalizePart(String id) {
        return switch (id) {
            case "rice_to_meet_you:shrimp_tempura_burnt" -> "rice_to_meet_you:shrimp_tempura";
            case "rice_to_meet_you:squid_tempura_burnt" -> "rice_to_meet_you:squid_tempura";
            case "rice_to_meet_you:pumpkin_tempura_burnt" -> "rice_to_meet_you:pumpkin_tempura";
            case "rice_to_meet_you:boiled_noodles_thin_stretched" -> "rice_to_meet_you:boiled_noodles_thin";
            case "rice_to_meet_you:boiled_noodles_thick_stretched" -> "rice_to_meet_you:boiled_noodles_thick";
            default -> id;
        };
    }

    private static boolean sameItems(List<String> expected, List<String> actual) {
        if (expected.size() != actual.size()) {
            return false;
        }
        return tally(expected).equals(tally(actual));
    }

    private static Map<String, Integer> tally(List<String> ids) {
        Map<String, Integer> result = new HashMap<>();
        for (String id : ids) {
            result.merge(id, 1, Integer::sum);
        }
        return result;
    }
}
