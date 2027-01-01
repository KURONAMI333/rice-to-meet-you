package com.kuronami.ricetomeetyou.serving;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.RamenStyles;
import com.kuronami.ricetomeetyou.dish.VariableDish;

public final class VesselCatalog {

    public static final VesselDefinition SUSHI_GETA = define("sushi_geta", 3, 3, 1,
            new VesselShape(1, 0, 4, 15, 3, 12, 3.0D / 16.0D, 3, 8, 13, 8));
    public static final VesselDefinition PLATE = define("plate", 8, 4, 2,
            new VesselShape(1, 0, 2, 15, 3, 14, 2.0D / 16.0D, 4.2D, 5.2D, 11.8D, 10.8D));
    public static final VesselDefinition DONBURI = define("donburi", 6, 3, 3,
            new VesselShape(2, 0, 2, 14, 7, 14, 2.0D / 16.0D, 4, 4, 12, 12));
    public static final VesselDefinition CHAWAN = define("chawan", 3, 2, 2,
            new VesselShape(4, 0, 4, 12, 6, 12, 2.0D / 16.0D, 6, 6, 10, 10));
    public static final VesselDefinition ISSHOBIN = define("isshobin", 1, 1, 1,
            new VesselShape(6, 0, 3, 10, 16, 7, 0, 8, 12, 8, 12));
    /** 三方。月見団子だけを15個（9・4・2）まで積む。other vessels are untouched. */
    public static final VesselDefinition SANPOU = new VesselDefinition("sanpou", 15, 3, 5,
            List.of(), "", liveMenu("sanpou"),
            new VesselShape(2, 0, 2, 14, 4, 14, 2.0D / 16.0D, 3, 3, 13, 13),
            "rice_to_meet_you:tsukimi_dango", List.of(9, 4, 2));

    /** 土鍋。蓋を開けた時だけ完成料理を4杯分まで受け付ける。同じ料理だけを重ねられる。 */
    public static final VesselDefinition DONABE = define("donabe", 4, 2, 2,
            new VesselShape(2, 0, 2, 14, 6, 14, 2.2D / 16.0D, 4, 4, 12, 12));

    private static final Set<String> DONABE_DISHES = Set.of(
            "rice_to_meet_you:tonjiru",
            "rice_to_meet_you:sukiyaki",
            "rice_to_meet_you:shabu_shabu",
            "rice_to_meet_you:oden",
            "rice_to_meet_you:magma_braised_pork",
            "rice_to_meet_you:nether_wart_yakuzen_nabe",
            "rice_to_meet_you:botan_nabe",
            "rice_to_meet_you:wagyu_wine_doteni",
            "rice_to_meet_you:zombie_miso_doteni");

    public static final List<VesselDefinition> ALL =
            List.of(SUSHI_GETA, PLATE, DONBURI, CHAWAN, ISSHOBIN, SANPOU, DONABE);

    private VesselCatalog() {
    }

    private static VesselDefinition define(String id, int capacity, int columns, int rows, VesselShape shape) {
        return new VesselDefinition(id, capacity, columns, rows, List.of(), "", liveMenu(id), shape);
    }

    private static List<String> liveMenu(String vesselId) {
        return new AbstractList<>() {
            public String get(int index) {
                return menuFor(vesselId, DishCatalog.FIXED, DishCatalog.VARIABLE).get(index);
            }

            public int size() {
                return menuFor(vesselId, DishCatalog.FIXED, DishCatalog.VARIABLE).size();
            }
        };
    }

    public static List<String> menuFor(String vesselId, List<FixedDish> fixed, List<VariableDish> variable) {
        List<String> result = new ArrayList<>();
        for (FixedDish dish : fixed) {
            if (dish.vessel().equals(vesselId)) {
                result.add(dish.id());
            }
        }
        for (VariableDish dish : variable) {
            if (dish.vessel().equals(vesselId)) {
                result.add(dish.id());
            }
        }
        return List.copyOf(result);
    }

    public static List<String> menuFor(VesselDefinition definition) {
        return menuFor(definition.id(), DishCatalog.FIXED, DishCatalog.VARIABLE);
    }

    public static VesselDefinition byId(String id) {
        for (VesselDefinition definition : ALL) {
            if (definition.id().equals(id)) {
                return definition;
            }
        }
        return null;
    }

    /** カタログ料理に対応する主たる器 ID を返す。料理でない場合は null。 */
    public static String preferredVesselIdForDish(String itemId) {
        if (itemId == null || itemId.isEmpty()) {
            return null;
        }
        if (SANPOU.acceptedItem().equals(itemId)) {
            return SANPOU.id();
        }
        if ("rice_to_meet_you:cooked_rice".equals(itemId) || "rice_to_meet_you:sushi_rice".equals(itemId)) {
            return DONBURI.id();
        }
        for (FixedDish dish : DishCatalog.FIXED) {
            if (dish.id().equals(itemId)) {
                return dish.vessel();
            }
        }
        for (VariableDish dish : DishCatalog.VARIABLE) {
            if (dish.id().equals(itemId)) {
                return dish.vessel();
            }
        }
        return null;
    }

    /**
     * 指定の器が受け付けてよいアイテム ID か。
     * 各器は「その器専用の完成料理」と「その器の上で組み立てる料理の材料」だけを受け付ける。
     * 異なる器の料理（例: 茶碗のぜんざいを寿司げた・皿・丼へ載せる）や無関係なアイテムは拒否する。
     */
    public static boolean acceptsItem(String vesselId, String itemId) {
        if (vesselId == null || vesselId.isEmpty() || itemId == null || itemId.isEmpty()) {
            return false;
        }
        VesselDefinition def = byId(vesselId);
        if (def != null && !def.acceptedItem().isEmpty()) {
            return def.acceptedItem().equals(itemId);
        }
        for (FixedDish dish : DishCatalog.FIXED) {
            if (!dish.vessel().equals(vesselId)) {
                continue;
            }
            if (dish.id().equals(itemId)) {
                return true;
            }
            if (BowlAssembly.BOWL_DISH_IDS.contains(dish.id()) && dish.ingredients().contains(itemId)) {
                return true;
            }
        }
        for (VariableDish dish : DishCatalog.VARIABLE) {
            if (dish.vessel().equals(vesselId) && dish.id().equals(itemId)) {
                return true;
            }
        }
        if ("plate".equals(vesselId)) {
            return "rice_to_meet_you:sashimi_piece".equals(itemId);
        }
        if ("donburi".equals(vesselId)) {
            return "rice_to_meet_you:sashimi_piece".equals(itemId)
                    || "rice_to_meet_you:cooked_rice".equals(itemId)
                    || "rice_to_meet_you:sushi_rice".equals(itemId)
                    || !RamenStyles.widthOfNoodle(itemId).isEmpty();
        }
        if ("chawan".equals(vesselId)) {
            return "rice_to_meet_you:matcha_powder".equals(itemId)
                    || "rice_to_meet_you:hot_water".equals(itemId)
                    || "rice_to_meet_you:cooked_rice".equals(itemId);
        }
        if ("donabe".equals(vesselId)) {
            return DONABE_DISHES.contains(itemId);
        }
        return false;
    }
}
