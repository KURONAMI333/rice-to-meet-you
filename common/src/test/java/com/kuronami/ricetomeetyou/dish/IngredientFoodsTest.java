package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.food.FoodProperties;

import org.junit.jupiter.api.Test;

class IngredientFoodsTest {

    @Test
    void ingredientsNeverOverlapFinishedDishesAndStayBelowDishNutrition() {
        Set<String> dishes = new HashSet<>(DishIds.ALL);
        Map<String, FoodProperties> all = IngredientFoods.all();
        assertTrue(all.size() >= 100, "expected full edible ingredient catalog, got " + all.size());
        for (Map.Entry<String, FoodProperties> entry : all.entrySet()) {
            String id = entry.getKey();
            FoodProperties food = entry.getValue();
            assertFalse(dishes.contains(id), "ingredient overlaps DishIds.ALL: " + id);
            //? if >=1.21 {
            int nutrition = food.nutrition();
            //?} else {
            /*int nutrition = food.getNutrition();
            *///?}
            assertTrue(nutrition >= 1 && nutrition <= 4,
                    "ingredient " + id + " nutrition out of [1..4]: " + nutrition);
        }
    }

    @Test
    void nonEdibleRawMaterialsRemainInedible() {
        for (String inedible : List.of("rice", "glutinous_rice", "adzuki", "buckwheat", "tea_leaves",
                "wheat_flour", "rice_flour", "soy_sauce", "miso", "dashi", "salt", "hot_water",
                "tempura_batter", "soba_dough", "takenoko", "chicken_carcass", "ara", "knife")) {
            assertNull(IngredientFoods.of(inedible), inedible + " should remain non-edible");
        }
        for (String edible : List.of("strawberry", "cabbage", "daikon", "onion", "raw_tuna",
                "salmon_fillet", "pufferfish_fillet", "marbled_beef", "cooked_rice", "mochi",
                "clam", "scallop", "sea_urchin", "wakame", "nori", "tofu", "boiled_egg", "chashu")) {
            assertNotNull(IngredientFoods.of(edible), edible + " should be edible");
        }
    }
}
