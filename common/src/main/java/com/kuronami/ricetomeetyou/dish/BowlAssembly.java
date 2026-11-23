package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 丼の固定メニューを、載せた部品から組み立てる。替え玉は麺の出来を引き継ぐ。 */
public final class BowlAssembly {

    public static final Set<String> BOWL_DISH_IDS = bowlDishIds();

    private BowlAssembly() {
    }

    private static Set<String> bowlDishIds() {
        Set<String> ids = new HashSet<>(RamenStyles.IDS);
        ids.add("rice_to_meet_you:tempura_don");
        ids.add("rice_to_meet_you:unadon");
        return Collections.unmodifiableSet(ids);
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
        RamenOrderData order = ModDataComponents.getRamenOrder(broth);
        String dishId = order != null && !order.dishId().isEmpty()
                ? order.dishId()
                : dishIdForNoodles(idOf(noodles));
        if (!RamenStyles.matches(dishId, idOf(noodles))) {
            return ItemStack.EMPTY;
        }
        Quality quality = ModDataComponents.peekQuality(noodles);
        return create(dishId, quality == null ? Quality.REGULAR : quality, order);
    }

    public static String dishIdForNoodles(String noodleId) {
        return RamenStyles.dishIdForNoodles(noodleId);
    }

    public static boolean isBowlDish(ItemStack stack) {
        return BOWL_DISH_IDS.contains(idOf(stack));
    }

    public static boolean isRamen(ItemStack stack) {
        return RamenStyles.isRamen(idOf(stack));
    }

    public static boolean isBroth(ItemStack stack) {
        return idOf(stack).equals("rice_to_meet_you:ramen_broth");
    }

    public static boolean isBrothOnly(List<ItemStack> placed) {
        return placed.size() == 1 && isBroth(placed.get(0));
    }

    public static boolean isBoiledNoodles(ItemStack stack) {
        return !RamenStyles.widthOfNoodle(idOf(stack)).isEmpty();
    }

    public static ItemStack brothRemnant(ItemStack ramen) {
        ItemStack broth = new ItemStack(ModItems.RAMEN_BROTH.get());
        RamenOrderData order = ModDataComponents.getRamenOrder(ramen);
        String form = order == null ? "" : order.form();
        int[] values = order == null ? new int[0] : order.values();
        ModDataComponents.setRamenOrder(broth, new RamenOrderData(idOf(ramen), form, values));
        return broth;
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
        return create(dishId, quality, null);
    }

    private static ItemStack create(String dishId, Quality quality, RamenOrderData order) {
        Item item = BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(dishId));
        ItemStack stack = item == net.minecraft.world.item.Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
        if (!stack.isEmpty()) {
            ModDataComponents.setQuality(stack, quality);
            if (order != null && !order.form().isEmpty()) {
                ModDataComponents.setRamenOrder(stack, new RamenOrderData(dishId, order.form(), order.values()));
            }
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
