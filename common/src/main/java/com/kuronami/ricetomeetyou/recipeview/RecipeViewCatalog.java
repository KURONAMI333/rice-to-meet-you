package com.kuronami.ricetomeetyou.recipeview;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.dish.BowlAssembly;
import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.prep.NigiriRecipes;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

public final class RecipeViewCatalog {

    //? if >=1.21.11 {
    /*public record DeviceView(Identifier typeId, Identifier catalystItemId, DeviceKind kind) {
    *///?} else {
    public record DeviceView(ResourceLocation typeId, ResourceLocation catalystItemId, DeviceKind kind) {
    //?}
    }

    /** 盛り付け画面の1件。料理の定義は DishCatalog を唯一の出所にする。 */
    public record ServingView(String id, String vesselId, List<String> ingredientIds,
                              String resultId, String workId) {
        public ServingView {
            ingredientIds = List.copyOf(ingredientIds);
        }
    }

    /** 魚を捌く・刺身に引くなど、MOD 側で結果を組み立てる調理台レシピの表示用。 */
    public record DynamicPrepView(String id, String inputId, String toolTagId,
                                  String resultId, int resultCount, String byproductId,
                                  int byproductChancePercent) {
        public DynamicPrepView(String id, String inputId, String toolTagId,
                               String resultId, int resultCount, String byproductId) {
            this(id, inputId, toolTagId, resultId, resultCount, byproductId,
                    byproductId == null || byproductId.isEmpty() ? 0 : 100);
        }
    }

    /** 切り身から握りを作る、結果を組み立てる握りレシピの表示用。 */
    public record DynamicGripView(String id, String firstTagId, String secondItemId, String resultId) {
    }

    //? if >=1.21.11 {
    /*public static final Identifier SERVING_TYPE_ID = id("serving");
    *///?} else {
    public static final ResourceLocation SERVING_TYPE_ID = id("serving");
    //?}
    //? if >=1.21.11 {
    /*public static final Identifier PREP_TABLE_TYPE_ID = PrepTableRecipe.TYPE_ID;
    *///?} else {
    public static final ResourceLocation PREP_TABLE_TYPE_ID = PrepTableRecipe.TYPE_ID;
    //?}
    //? if >=1.21.11 {
    /*public static final Identifier GRIP_TYPE_ID = id("grip");
    *///?} else {
    public static final ResourceLocation GRIP_TYPE_ID = id("grip");
    //?}

    private static final List<DeviceView> DEVICE_VIEWS = List.of(
            new DeviceView(id("kamado"), id("kama"), DeviceKind.KAMA),
            new DeviceView(id("fermentation"), id("shikomi_daru"), DeviceKind.SHIKOMI_DARU),
            new DeviceView(id("sushi_mixing"), id("sushi_oke"), DeviceKind.SUSHI_OKE),
            new DeviceView(id("pot"), id("pot"), DeviceKind.POT),
            new DeviceView(id("pan"), id("pan"), DeviceKind.PAN),
            new DeviceView(id("takoyaki"), id("takoyaki_plate"), DeviceKind.TAKOYAKI_PLATE),
            new DeviceView(id("fryer"), id("fryer"), DeviceKind.FRYER),
            new DeviceView(id("grill"), id("grill"), DeviceKind.GRILL),
            new DeviceView(id("grinding"), id("stone_mill"), DeviceKind.STONE_MILL),
            new DeviceView(id("drying"), id("drying_basket"), DeviceKind.DRYING_BASKET),
            new DeviceView(id("steaming"), id("steamer"), DeviceKind.STEAMER),
            new DeviceView(id("pounding"), id("mortar"), DeviceKind.MORTAR),
            new DeviceView(id("shaving"), id("kakigori_shaver"), DeviceKind.KAKIGORI_SHAVER),
            new DeviceView(id("taiyaki"), id("taiyaki_mold"), DeviceKind.TAIYAKI_MOLD));

    private RecipeViewCatalog() {
    }

    public static List<DeviceView> deviceViews() {
        return DEVICE_VIEWS;
    }

    public static List<ServingView> servingViews() {
        List<ServingView> views = new ArrayList<>();
        for (FixedDish dish : DishCatalog.FIXED) {
            boolean bowl = BowlAssembly.BOWL_DISH_IDS.contains(dish.id());
            if (!bowl && !dish.id().equals(DishCatalog.MATCHA.id())) {
                continue;
            }
            // 料理そのものを材料に載せるだけの固定料理（握り・おにぎり・焼き鳥など）は
            // 盛り付けで作らず、器具や別の手作業が作る。盛り付けのカードにしない。
            if (selfReferentialOnly(dish)) {
                continue;
            }
            // 手作業の表示は料理を作る時ではなく盛り付け時の作業。抹茶だけは茶碗で立てる手作業が盛り付け。
            String work = dish.id().equals(DishCatalog.MATCHA.id()) ? "mix" : "";
            views.add(new ServingView(dish.id(), dish.vessel(), dish.ingredients(), dish.id(), work));
        }
        views.add(new ServingView("sample/sashimi", "plate",
                List.of("rice_to_meet_you:sashimi_piece"), "rice_to_meet_you:sashimi", ""));
        views.add(new ServingView("sample/kaisendon", "donburi",
                List.of("rice_to_meet_you:cooked_rice", "rice_to_meet_you:sashimi_piece"),
                "rice_to_meet_you:kaisendon", ""));
        views.add(new ServingView("sample/chirashi", "donburi",
                List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:sashimi_piece"),
                "rice_to_meet_you:chirashi", ""));
        return List.copyOf(views);
    }

    private static boolean selfReferentialOnly(FixedDish dish) {
        if (dish.ingredients().isEmpty()) {
            return false;
        }
        for (String ingredient : dish.ingredients()) {
            if (!ingredient.equals(dish.id())) {
                return false;
            }
        }
        return true;
    }

    /** 包丁で魚を捌く8種と、切り身を刺身・てっさに引く12種。 */
    public static List<DynamicPrepView> dynamicPrepViews() {
        String knives = "rice_to_meet_you:knives";
        List<DynamicPrepView> views = new ArrayList<>();
        views.add(new DynamicPrepView("fish/salmon", "minecraft:salmon", knives,
                "rice_to_meet_you:salmon_fillet", 2, "rice_to_meet_you:ikura", 25));
        views.add(new DynamicPrepView("fish/cod", "minecraft:cod", knives,
                "rice_to_meet_you:sashimi_piece", 2, "rice_to_meet_you:ara", 100));
        views.add(new DynamicPrepView("fish/pufferfish", "minecraft:pufferfish", knives,
                "rice_to_meet_you:pufferfish_fillet", 2, "", 0));
        views.add(new DynamicPrepView("fish/tuna", "rice_to_meet_you:raw_tuna", knives,
                "rice_to_meet_you:tuna_akami_fillet", 2, "rice_to_meet_you:tuna_toro_fillet", 100));
        views.add(new DynamicPrepView("fish/yellowtail", "rice_to_meet_you:raw_yellowtail", knives,
                "rice_to_meet_you:yellowtail_fillet", 2, "", 0));
        views.add(new DynamicPrepView("fish/sea_bream", "rice_to_meet_you:raw_sea_bream", knives,
                "rice_to_meet_you:sea_bream_fillet", 2, "", 0));
        views.add(new DynamicPrepView("fish/mackerel", "rice_to_meet_you:raw_mackerel", knives,
                "rice_to_meet_you:mackerel_fillet", 2, "", 0));
        views.add(new DynamicPrepView("fish/eel", "rice_to_meet_you:raw_eel", knives,
                "rice_to_meet_you:eel_fillet", 2, "rice_to_meet_you:eel_liver", 25));
        views.add(new DynamicPrepView("sashimi/salmon", "rice_to_meet_you:salmon_fillet", knives,
                "rice_to_meet_you:sashimi_piece", 1, "", 0));
        views.add(new DynamicPrepView("sashimi/tuna_akami", "rice_to_meet_you:tuna_akami_fillet", knives,
                "rice_to_meet_you:sashimi_piece", 1, "", 0));
        views.add(new DynamicPrepView("sashimi/tuna_toro", "rice_to_meet_you:tuna_toro_fillet", knives,
                "rice_to_meet_you:sashimi_piece", 1, "", 0));
        views.add(new DynamicPrepView("sashimi/zuke_tuna", "rice_to_meet_you:zuke_tuna_fillet", knives,
                "rice_to_meet_you:sashimi_piece", 1, "", 0));
        views.add(new DynamicPrepView("sashimi/yellowtail", "rice_to_meet_you:yellowtail_fillet", knives,
                "rice_to_meet_you:sashimi_piece", 1, "", 0));
        views.add(new DynamicPrepView("sashimi/sea_bream", "rice_to_meet_you:sea_bream_fillet", knives,
                "rice_to_meet_you:sashimi_piece", 1, "", 0));
        views.add(new DynamicPrepView("sashimi/mackerel", "rice_to_meet_you:mackerel_fillet", knives,
                "rice_to_meet_you:sashimi_piece", 1, "", 0));
        views.add(new DynamicPrepView("sashimi/shime_saba", "rice_to_meet_you:shime_saba_fillet", knives,
                "rice_to_meet_you:sashimi_piece", 1, "", 0));
        views.add(new DynamicPrepView("sashimi/katsuo_tataki", "rice_to_meet_you:katsuo_tataki_fillet", knives,
                "rice_to_meet_you:sashimi_piece", 1, "", 0));
        views.add(new DynamicPrepView("sashimi/seared_salmon", "rice_to_meet_you:seared_salmon_fillet", knives,
                "rice_to_meet_you:sashimi_piece", 1, "", 0));
        views.add(new DynamicPrepView("sashimi/eel", "rice_to_meet_you:eel_fillet", knives,
                "rice_to_meet_you:sashimi_piece", 1, "", 0));
        views.add(new DynamicPrepView("sashimi/pufferfish", "rice_to_meet_you:pufferfish_fillet", knives,
                "rice_to_meet_you:tessa", 1, "", 0));
        return List.copyOf(views);
    }

    /** 副産物が出現確率付き（100%未満）の動的調理レシピか。該当しなければ 0。 */
    public static int dynamicByproductChancePercent(String resultId, String byproductId) {
        if (resultId == null || byproductId == null || byproductId.isEmpty()) {
            return 0;
        }
        for (DynamicPrepView view : dynamicPrepViews()) {
            if (view.resultId().equals(resultId) && view.byproductId().equals(byproductId)
                    && view.byproductChancePercent() > 0 && view.byproductChancePercent() < 100) {
                return view.byproductChancePercent();
            }
        }
        return 0;
    }

    /** 酢飯に切り身を載せて握る全品（握りレシピの表から作る）。 */
    public static List<DynamicGripView> dynamicGripViews() {
        List<DynamicGripView> views = new ArrayList<>();
        for (Map.Entry<String, String> entry : NigiriRecipes.allOutputs().entrySet()) {
            String resultId = entry.getValue();
            String path = resultId.startsWith(RiceToMeetYou.MODID + ":")
                    ? resultId.substring(RiceToMeetYou.MODID.length() + 1)
                    : resultId;
            views.add(new DynamicGripView("nigiri/" + path, "rice_to_meet_you:sushi_rice",
                    entry.getKey(), resultId));
        }
        return List.copyOf(views);
    }

    //? if >=1.21.11 {
    /*public static List<Identifier> registeredRecipeTypeIds() {
    *///?} else {
    public static List<ResourceLocation> registeredRecipeTypeIds() {
    //?}
        //? if >=1.21.11 {
        /*List<Identifier> ids = new ArrayList<>();
        *///?} else {
        List<ResourceLocation> ids = new ArrayList<>();
        //?}
        for (DeviceKind kind : DeviceKind.values()) {
            ids.add(kind.recipeTypeId());
        }
        ids.add(PREP_TABLE_TYPE_ID);
        ids.add(GRIP_TYPE_ID);
        return List.copyOf(ids);
    }

    //? if >=1.21.11 {
    /*public static List<Identifier> categoryRecipeTypeIds() {
    *///?} else {
    public static List<ResourceLocation> categoryRecipeTypeIds() {
    //?}
        //? if >=1.21.11 {
        /*List<Identifier> ids = new ArrayList<>();
        *///?} else {
        List<ResourceLocation> ids = new ArrayList<>();
        //?}
        for (DeviceView view : DEVICE_VIEWS) {
            ids.add(view.typeId());
        }
        ids.add(PREP_TABLE_TYPE_ID);
        ids.add(GRIP_TYPE_ID);
        return List.copyOf(ids);
    }

    //? if >=1.21.11 {
    /*private static Identifier id(String path) {
    *///?} else {
    private static ResourceLocation id(String path) {
    //?}
        //? if >=1.21.11 {
        /*return Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, path);
        *///?} else {
        return com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, path);
        //?}
    }
}
