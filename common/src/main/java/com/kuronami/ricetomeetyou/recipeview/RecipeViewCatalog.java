package com.kuronami.ricetomeetyou.recipeview;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.FixedDish;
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
            String work = dish.workType() == null ? "" : dish.workType().id();
            views.add(new ServingView(dish.id(), dish.vessel(), dish.ingredients(), dish.id(), work));
        }
        views.add(new ServingView("sample/sashimi", "plate",
                List.of("rice_to_meet_you:sashimi_piece"), "rice_to_meet_you:sashimi", "cut"));
        views.add(new ServingView("sample/kaisendon", "donburi",
                List.of("rice_to_meet_you:cooked_rice", "rice_to_meet_you:sashimi_piece"),
                "rice_to_meet_you:kaisendon", "cut"));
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
