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
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 丼の固定メニューを、載せた部品から組み立てる。替え玉は麺の出来を引き継ぐ。 */
public final class BowlAssembly {

    public static final Set<String> BOWL_DISH_IDS = bowlDishIds();
    private static final TagKey<Item> CHEESE_TAG = TagKey.create(
            Registries.ITEM, com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", "cheese"));

    private BowlAssembly() {
    }

    private static Set<String> bowlDishIds() {
        Set<String> ids = new HashSet<>(RamenStyles.IDS);
        ids.add("rice_to_meet_you:tempura_don");
        ids.add("rice_to_meet_you:unadon");
        for (FixedDish dish : P3cDishes.ALL) {
            ids.add(dish.id());
        }
        // 皿の上で部品から組み立てる料理（match は器の種類も見るので、皿の料理も同じ集合で扱える）。
        for (FixedDish dish : P4bDishes.ALL) {
            ids.add(dish.id());
        }
        // 皿の上で部品から組み立てる料理。match は器の種類も見るので皿の料理も同じ集合で扱える。
        // 器具が料理そのもののアイテムを作る品（料理 ID が部品に含まれる）は入れない。
        ids.add(P4cDishes.OKONOMIYAKI.id());
        // 湯葉刺しは ID が部品と異なり、器具が直接作らないので皿の上で部品から組み上がる。
        // かつ・揚げ出し豆腐は揚げた中間品を器の上で添えと合わせる。天ぷら・かき揚げは器具が料理そのものを作るので入れない。
        ids.add(P4dDishes.YUBA_SASHI.id());
        ids.add(P4dDishes.TONKATSU.id());
        ids.add(P4dDishes.GYUKATSU.id());
        ids.add(P4dDishes.AGEDASHI_TOFU.id());
        // 焼き魚2品は焼き網が焼いた中間品を作り、皿の上で大根おろしと合わせる。
        ids.add(P4cDishes.SALT_GRILLED_MACKEREL.id());
        ids.add(P4cDishes.SAIKYO_GRILLED_SALMON.id());
        // 器の上で部品から組み上がる P4-E の料理。器具が料理そのものを作る品（おにぎり・太巻き・汁物）は入れない。
        ids.add(P4eDishes.HIAYAYAKKO.id());
        ids.add(P4eDishes.GYUDON.id());
        ids.add(P4eDishes.OYAKODON.id());
        ids.add(P4eDishes.SALMON_CHAZUKE.id());
        ids.add(P4eDishes.MENTAIKO_CHAZUKE.id());
        ids.add(P4eDishes.KATSUDON.id());
        // 0.5 P5-2: 皿・汁椀で部品から組み上がる料理。三方の月見団子は15個をそのまま載せるので入れない。
        for (FixedDish dish : P5bDishes.ALL) {
            if (!dish.id().equals(P5bDishes.TSUKIMI_DANGO.id())) {
                ids.add(dish.id());
            }
        }
        // 0.5 P5-C: 茶碗の上で部品から組み上がる茶3品。甘酒は鍋が料理そのものを作るので入れない。
        for (FixedDish dish : P5cDishes.ALL) {
            if (!dish.id().equals(P5cDishes.AMAZAKE.id())) {
                ids.add(dish.id());
            }
        }
        // 0.5 P5-3: チェックのある手の作業で作った料理を皿に1つ載せる。
        for (FixedDish dish : P5dDishes.ALL) {
            ids.add(dish.id());
        }
        // 0.5 P5-5: 器の上で部品から組み上がるかき氷3品・羊羹・あんみつ・わらび餅。
        for (FixedDish dish : P5eDishes.ALL) {
            ids.add(dish.id());
        }
        // 丼の上で組み上げる追加メニュー（ウニ丼・ねぎ塩牛タン丼）。
        for (FixedDish dish : R12Dishes.BOWL_ASSEMBLED) {
            ids.add(dish.id());
        }
        // 0.2.0: 丼・茶碗の上で部品から組み上がる4品。
        for (FixedDish dish : W020Dishes.BOWL_ASSEMBLED) {
            ids.add(dish.id());
        }
        return Collections.unmodifiableSet(ids);
    }

    public static String idOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return "";
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static FixedDish match(String vesselId, List<ItemStack> placed) {
        FixedDish direct = matchIds(vesselId, ids(placed));
        if (direct != null) {
            return direct;
        }
        if (placed.size() >= 2) {
            List<String> expanded = expandSingleUpgradeBase(vesselId, placed);
            if (expanded != null) {
                return matchIds(vesselId, expanded);
            }
        }
        return null;
    }

    private static FixedDish matchIds(String vesselId, List<String> actual) {
        for (FixedDish dish : DishCatalog.FIXED) {
            if (!BOWL_DISH_IDS.contains(dish.id()) || !dish.vessel().equals(vesselId)) {
                continue;
            }
            if (sameItems(dish.ingredients(), actual)) {
                return dish;
            }
        }
        return null;
    }

    /**
     * 器の上で既に組み上がった基本料理（釜揚げうどん・ざるそば・緑茶など）を元の部品へ展開し、
     * 追い具による上位料理への変化（月見うどん・天ざる・玄米茶など）を判定できるようにする。
     */
    private static List<String> expandSingleUpgradeBase(String vesselId, List<ItemStack> placed) {
        for (int i = 0; i < placed.size(); i++) {
            String itemId = idOf(placed.get(i));
            FixedDish base = upgradeBaseFor(vesselId, itemId);
            if (base == null) {
                continue;
            }
            List<String> expanded = new ArrayList<>(placed.size() - 1 + base.ingredients().size());
            for (int j = 0; j < placed.size(); j++) {
                if (j == i) {
                    expanded.addAll(base.ingredients());
                } else {
                    expanded.add(normalizeStack(placed.get(j)));
                }
            }
            return expanded;
        }
        return null;
    }

    private static FixedDish upgradeBaseFor(String vesselId, String itemId) {
        if (!BOWL_DISH_IDS.contains(itemId)) {
            return null;
        }
        for (FixedDish dish : DishCatalog.FIXED) {
            if (dish.id().equals(itemId) && dish.vessel().equals(vesselId)) {
                // 自分自身を部品に持つ品（焼き餅など）は展開せずそのまま照合する。
                if (dish.ingredients().size() == 1 && dish.ingredients().get(0).equals(itemId)) {
                    return null;
                }
                return dish;
            }
        }
        return null;
    }

    /**
     * 丼・茶碗など1杯用の器に既に完成料理が入っている時、追加の具を足して上位料理へ変化させられるか。
     * 直接の部品（例: 緑茶＋ご飯＋焼き鮭＝鮭茶漬け）と、基本料理の展開（例: 釜揚げ＋つゆ＋卵＝月見うどん）の両方を見る。
     */
    public static boolean canExtendFinishedDish(String vesselId, List<ItemStack> current, ItemStack candidate) {
        List<ItemStack> combined = new ArrayList<>(current.size() + 1);
        combined.addAll(current);
        combined.add(candidate);
        if (isSubsetOfAnyBowlDish(vesselId, ids(combined))) {
            return true;
        }
        List<String> expanded = expandSingleUpgradeBase(vesselId, combined);
        return expanded != null && isSubsetOfAnyBowlDish(vesselId, expanded);
    }

    private static boolean isSubsetOfAnyBowlDish(String vesselId, List<String> haveIds) {
        Map<String, Integer> have = tally(haveIds);
        for (FixedDish dish : DishCatalog.FIXED) {
            if (!BOWL_DISH_IDS.contains(dish.id()) || !dish.vessel().equals(vesselId)) {
                continue;
            }
            if (haveIds.size() > dish.ingredients().size()) {
                continue;
            }
            Map<String, Integer> need = tally(dish.ingredients());
            boolean fits = true;
            for (Map.Entry<String, Integer> entry : have.entrySet()) {
                if (need.getOrDefault(entry.getKey(), 0) < entry.getValue()) {
                    fits = false;
                    break;
                }
            }
            if (fits) {
                return true;
            }
        }
        return false;
    }

    /**
     * 器のメニューで選んだ品 {@code selectedId} を作る途中か。置いた物が選んだ品の部品にすべて含まれ、まだ足りない時に真。
     * 途中の形がたまたま別の品（釜揚げ⊂かけうどん、ざる⊂天ざる、釜玉⊂月見）と一致しても、選んだ品を待つために使う。
     */
    public static boolean isPartwayTo(String selectedId, List<ItemStack> placed) {
        if (selectedId == null || selectedId.isEmpty()) {
            return false;
        }
        for (FixedDish dish : DishCatalog.FIXED) {
            if (!dish.id().equals(selectedId) || !BOWL_DISH_IDS.contains(dish.id())) {
                continue;
            }
            Map<String, Integer> need = tally(dish.ingredients());
            Map<String, Integer> have = tally(ids(placed));
            if (have.size() == 0 || placed.size() >= dish.ingredients().size()) {
                return false;
            }
            for (Map.Entry<String, Integer> entry : have.entrySet()) {
                if (need.getOrDefault(entry.getKey(), 0) < entry.getValue()) {
                    return false;
                }
            }
            return true;
        }
        return false;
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
        //? if >=1.21.11 {
        /*Item item = BuiltInRegistries.ITEM.get(net.minecraft.resources.Identifier.parse(dishId)).map(h -> h.value()).orElse(net.minecraft.world.item.Items.AIR);
        *///?} else {
        Item item = BuiltInRegistries.ITEM.get(com.kuronami.ricetomeetyou.compat.RL.of(dishId));
        //?}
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
            result.add(normalizeStack(stack));
        }
        return result;
    }

    public static String canonicalPartId(ItemStack stack) {
        return normalizeStack(stack);
    }

    private static String normalizeStack(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            try {
                if (stack.is(CHEESE_TAG)) {
                    return "rice_to_meet_you:cheese";
                }
            } catch (RuntimeException ignored) {
                // タグ未バインド状態では例外を出さずそのまま ID を返す
            }
        }
        return normalizePart(idOf(stack));
    }

    private static String normalizePart(String id) {
        return id;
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
