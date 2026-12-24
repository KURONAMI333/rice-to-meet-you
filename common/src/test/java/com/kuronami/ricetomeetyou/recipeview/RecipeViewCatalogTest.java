package com.kuronami.ricetomeetyou.recipeview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.Bootstrap;

class RecipeViewCatalogTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    @Test
    void everyRegisteredRecipeTypeHasACategory() {
        //? if >=1.21.11 {
        /*List<Identifier> registered = RecipeViewCatalog.registeredRecipeTypeIds();
        *///?} else {
        List<ResourceLocation> registered = RecipeViewCatalog.registeredRecipeTypeIds();
        //?}
        //? if >=1.21.11 {
        /*List<Identifier> categorized = RecipeViewCatalog.categoryRecipeTypeIds();
        *///?} else {
        List<ResourceLocation> categorized = RecipeViewCatalog.categoryRecipeTypeIds();
        //?}
        assertEquals(registered.size(), categorized.size());
        assertTrue(categorized.containsAll(registered),
                "missing categories for " + subtract(registered, categorized));
    }

    @Test
    void deviceViewsCoverEveryDeviceKind() {
        //? if >=1.21.11 {
        /*HashSet<Identifier> covered = new HashSet<>();
        *///?} else {
        HashSet<ResourceLocation> covered = new HashSet<>();
        //?}
        for (RecipeViewCatalog.DeviceView view : RecipeViewCatalog.deviceViews()) {
            covered.add(view.typeId());
        }
        assertTrue(covered.containsAll(RecipeViewCatalog.registeredRecipeTypeIds().stream()
                .filter(id -> !id.equals(RecipeViewCatalog.PREP_TABLE_TYPE_ID))
                .filter(id -> !id.equals(RecipeViewCatalog.GRIP_TYPE_ID))
                .toList()));
    }

    @Test
    void servingViewsUseMixOnlyForMatcha() {
        boolean sawMatcha = false;
        for (RecipeViewCatalog.ServingView view : RecipeViewCatalog.servingViews()) {
            if (view.id().equals("rice_to_meet_you:matcha")) {
                sawMatcha = true;
                assertEquals("mix", view.workId());
            } else {
                assertEquals("", view.workId(), view.id());
            }
        }
        assertTrue(sawMatcha, "matcha serving view missing");
    }

    @Test
    void servingViewsExcludeHandheldAndSelfReferentialDishes() {
        List<String> ids = RecipeViewCatalog.servingViews().stream()
                .map(RecipeViewCatalog.ServingView::id)
                .toList();
        for (String excluded : List.of(
                "rice_to_meet_you:salmon_nigiri",
                "rice_to_meet_you:tuna_akami_nigiri",
                "rice_to_meet_you:salt_onigiri",
                "rice_to_meet_you:salmon_onigiri",
                "rice_to_meet_you:yakitori_momo",
                "rice_to_meet_you:shrimp_tempura",
                "rice_to_meet_you:sake",
                "rice_to_meet_you:seared_wagyu_nigiri",
                "rice_to_meet_you:nerikiri_sakura",
                "rice_to_meet_you:youkan",
                "rice_to_meet_you:mochi",
                "rice_to_meet_you:mitarashi_dango")) {
            assertFalse(ids.contains(excluded), "unexpected serving view: " + excluded);
        }
    }

    @Test
    void servingViewsIncludeVariablePlateSamples() {
        Map<String, RecipeViewCatalog.ServingView> byId = new HashMap<>();
        for (RecipeViewCatalog.ServingView view : RecipeViewCatalog.servingViews()) {
            byId.put(view.id(), view);
        }

        RecipeViewCatalog.ServingView sashimi = byId.get("sample/sashimi");
        assertNotNull(sashimi);
        assertEquals("plate", sashimi.vesselId());
        assertEquals(List.of("rice_to_meet_you:sashimi_piece"), sashimi.ingredientIds());
        assertEquals("rice_to_meet_you:sashimi", sashimi.resultId());
        assertEquals("", sashimi.workId());

        RecipeViewCatalog.ServingView kaisendon = byId.get("sample/kaisendon");
        assertNotNull(kaisendon);
        assertEquals("donburi", kaisendon.vesselId());
        assertEquals(List.of("rice_to_meet_you:cooked_rice", "rice_to_meet_you:sashimi_piece"),
                kaisendon.ingredientIds());
        assertEquals("rice_to_meet_you:kaisendon", kaisendon.resultId());
        assertEquals("", kaisendon.workId());

        RecipeViewCatalog.ServingView chirashi = byId.get("sample/chirashi");
        assertNotNull(chirashi);
        assertEquals("donburi", chirashi.vesselId());
        assertEquals(List.of("rice_to_meet_you:sushi_rice", "rice_to_meet_you:sashimi_piece"),
                chirashi.ingredientIds());
        assertEquals("rice_to_meet_you:chirashi", chirashi.resultId());
        assertEquals("", chirashi.workId());
    }

    @Test
    void dynamicPrepViewsCoverFishAndSashimi() {
        List<RecipeViewCatalog.DynamicPrepView> views = RecipeViewCatalog.dynamicPrepViews();
        assertEquals(20, views.size());
        Set<String> ids = new HashSet<>();
        int fish = 0;
        int sashimi = 0;
        Map<String, RecipeViewCatalog.DynamicPrepView> byId = new HashMap<>();
        for (RecipeViewCatalog.DynamicPrepView view : views) {
            assertTrue(ids.add(view.id()), "duplicate id " + view.id());
            byId.put(view.id(), view);
            assertEquals("rice_to_meet_you:knives", view.toolTagId(), view.id());
            if (view.id().startsWith("fish/")) {
                fish++;
                assertEquals(2, view.resultCount(), view.id());
            } else if (view.id().startsWith("sashimi/")) {
                sashimi++;
                assertEquals(1, view.resultCount(), view.id());
            } else {
                assertTrue(false, "unexpected prep view id: " + view.id());
            }
        }
        assertEquals(8, fish);
        assertEquals(12, sashimi);
        assertEquals("rice_to_meet_you:tuna_toro_fillet", byId.get("fish/tuna").byproductId());
        assertEquals(100, byId.get("fish/tuna").byproductChancePercent());
        assertEquals(25, byId.get("fish/salmon").byproductChancePercent());
        assertEquals(25, byId.get("fish/eel").byproductChancePercent());
        assertEquals("rice_to_meet_you:tessa", byId.get("sashimi/pufferfish").resultId());
    }

    @Test
    void dynamicGripViewsCoverEveryNigiri() {
        List<RecipeViewCatalog.DynamicGripView> views = RecipeViewCatalog.dynamicGripViews();
        assertEquals(14, views.size());
        Set<String> ids = new HashSet<>();
        Set<String> results = new HashSet<>();
        for (RecipeViewCatalog.DynamicGripView view : views) {
            assertTrue(ids.add(view.id()), "duplicate id " + view.id());
            results.add(view.resultId());
            assertEquals("rice_to_meet_you:sushi_rice", view.firstTagId(), view.id());
        }
        assertTrue(results.containsAll(List.of(
                "rice_to_meet_you:salmon_nigiri",
                "rice_to_meet_you:tuna_akami_nigiri",
                "rice_to_meet_you:tuna_toro_nigiri",
                "rice_to_meet_you:zuke_nigiri",
                "rice_to_meet_you:hamachi_nigiri",
                "rice_to_meet_you:sea_bream_nigiri",
                "rice_to_meet_you:shime_saba_nigiri",
                "rice_to_meet_you:katsuo_tataki_nigiri",
                "rice_to_meet_you:shrimp_nigiri",
                "rice_to_meet_you:squid_nigiri",
                "rice_to_meet_you:octopus_nigiri",
                "rice_to_meet_you:scallop_nigiri",
                "rice_to_meet_you:seared_salmon_nigiri",
                "rice_to_meet_you:pufferfish_nigiri")));
        assertEquals(14, results.size());
        assertFalse(results.contains("rice_to_meet_you:seared_wagyu_nigiri"));
    }

    //? if >=1.21.11 {
    /*private static List<Identifier> subtract(List<Identifier> from, List<Identifier> remove) {
    *///?} else {
    private static List<ResourceLocation> subtract(List<ResourceLocation> from, List<ResourceLocation> remove) {
    //?}
        return from.stream().filter(id -> !remove.contains(id)).toList();
    }
}
