package com.kuronami.ricetomeetyou;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

//? if >=26.3 {
/*import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
*///?}

class IngredientsTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    //? if >=26.3 {
    /*@Test
    void emptyIngredientAnswersBooleanQueriesWithoutNpe() {
        Ingredient ingredient = Ingredients.empty();
        assertTrue(ingredient.isEmpty());
        assertEquals(0L, ingredient.items().count());
        assertFalse(ingredient.acceptsItem(BuiltInRegistries.ITEM.wrapAsHolder(Items.APPLE)));
    }
    *///?} else {
    /*// 古い版は Ingredient.of() が空の成分を返すので Proxy は要らない。
    *///?}
}
