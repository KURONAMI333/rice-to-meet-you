package com.kuronami.ricetomeetyou.recipeview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;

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

    //? if >=1.21.11 {
    /*private static List<Identifier> subtract(List<Identifier> from, List<Identifier> remove) {
    *///?} else {
    private static List<ResourceLocation> subtract(List<ResourceLocation> from, List<ResourceLocation> remove) {
    //?}
        return from.stream().filter(id -> !remove.contains(id)).toList();
    }
}
