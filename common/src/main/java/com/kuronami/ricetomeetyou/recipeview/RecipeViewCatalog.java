package com.kuronami.ricetomeetyou.recipeview;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;

import net.minecraft.resources.ResourceLocation;

public final class RecipeViewCatalog {

    public record DeviceView(ResourceLocation typeId, ResourceLocation catalystItemId, DeviceKind kind) {
    }

    public static final ResourceLocation SERVING_TYPE_ID = id("serving");
    public static final ResourceLocation PREP_TABLE_TYPE_ID = PrepTableRecipe.TYPE_ID;
    public static final ResourceLocation GRIP_TYPE_ID = id("grip");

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
            new DeviceView(id("pounding"), id("mortar"), DeviceKind.MORTAR));

    private RecipeViewCatalog() {
    }

    public static List<DeviceView> deviceViews() {
        return DEVICE_VIEWS;
    }

    public static List<ResourceLocation> registeredRecipeTypeIds() {
        List<ResourceLocation> ids = new ArrayList<>();
        for (DeviceKind kind : DeviceKind.values()) {
            ids.add(kind.recipeTypeId());
        }
        ids.add(PREP_TABLE_TYPE_ID);
        ids.add(GRIP_TYPE_ID);
        return List.copyOf(ids);
    }

    public static List<ResourceLocation> categoryRecipeTypeIds() {
        List<ResourceLocation> ids = new ArrayList<>();
        for (DeviceView view : DEVICE_VIEWS) {
            ids.add(view.typeId());
        }
        ids.add(PREP_TABLE_TYPE_ID);
        ids.add(GRIP_TYPE_ID);
        return List.copyOf(ids);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, path);
    }
}
