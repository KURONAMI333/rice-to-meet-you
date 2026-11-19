package com.kuronami.ricetomeetyou.recipeview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;

class RecipeViewCatalogTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void everyRegisteredRecipeTypeHasACategory() {
        List<ResourceLocation> registered = RecipeViewCatalog.registeredRecipeTypeIds();
        List<ResourceLocation> categorized = RecipeViewCatalog.categoryRecipeTypeIds();
        assertEquals(registered.size(), categorized.size());
        assertTrue(categorized.containsAll(registered),
                "missing categories for " + subtract(registered, categorized));
    }

    @Test
    void deviceViewsCoverEveryDeviceKind() {
        HashSet<ResourceLocation> covered = new HashSet<>();
        for (RecipeViewCatalog.DeviceView view : RecipeViewCatalog.deviceViews()) {
            covered.add(view.typeId());
        }
        assertTrue(covered.containsAll(RecipeViewCatalog.registeredRecipeTypeIds().stream()
                .filter(id -> !id.equals(RecipeViewCatalog.PREP_TABLE_TYPE_ID))
                .filter(id -> !id.equals(RecipeViewCatalog.GRIP_TYPE_ID))
                .toList()));
    }

    private static List<ResourceLocation> subtract(List<ResourceLocation> from, List<ResourceLocation> remove) {
        return from.stream().filter(id -> !remove.contains(id)).toList();
    }
}
