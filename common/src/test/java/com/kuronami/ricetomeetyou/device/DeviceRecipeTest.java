package com.kuronami.ricetomeetyou.device;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;

class DeviceRecipeTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static DeviceRecipe recipe(List<Ingredient> ingredients, int water) {
        return new DeviceRecipe(null, null, ingredients, water,
                new ItemStack(Items.DIRT), 100, false, false);
    }

    @Test
    void matchesThreeIngredientsRegardlessOfOrder() {
        DeviceRecipe recipe = recipe(List.of(Ingredient.of(Items.WHEAT), Ingredient.of(Items.SUGAR),
                Ingredient.of(Items.COCOA_BEANS)), 0);
        assertEquals(3, recipe.ingredients().size());

        CraftingInput inOrder = CraftingInput.of(3, 1, List.of(
                new ItemStack(Items.WHEAT), new ItemStack(Items.SUGAR), new ItemStack(Items.COCOA_BEANS)));
        CraftingInput reversed = CraftingInput.of(3, 1, List.of(
                new ItemStack(Items.COCOA_BEANS), new ItemStack(Items.SUGAR), new ItemStack(Items.WHEAT)));
        assertTrue(recipe.matches(inOrder, null));
        assertTrue(recipe.matches(reversed, null));
    }

    @Test
    void needsEveryIngredientAndRejectsExtraItems() {
        DeviceRecipe recipe = recipe(List.of(Ingredient.of(Items.WHEAT), Ingredient.of(Items.SUGAR)), 0);
        assertFalse(recipe.matches(CraftingInput.of(3, 1, List.of(
                new ItemStack(Items.WHEAT), ItemStack.EMPTY, ItemStack.EMPTY)), null));
        assertFalse(recipe.matches(CraftingInput.of(3, 1, List.of(
                new ItemStack(Items.WHEAT), new ItemStack(Items.COCOA_BEANS), ItemStack.EMPTY)), null));
    }

    @Test
    void liquidOnlyRecipeMatchesEmptyInput() {
        DeviceRecipe recipe = recipe(List.of(), 1000);
        assertTrue(recipe.matches(CraftingInput.of(3, 1,
                List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY)), null));
        assertFalse(recipe.matches(CraftingInput.of(3, 1,
                List.of(new ItemStack(Items.WHEAT), ItemStack.EMPTY, ItemStack.EMPTY)), null));
    }

    @Test
    void rejectsRecipesWithoutIngredientsOrLiquid() {
        assertThrows(IllegalArgumentException.class, () -> recipe(List.of(), 0));
        assertThrows(IllegalArgumentException.class,
                () -> recipe(List.of(Ingredient.of(Items.WHEAT), Ingredient.of(Items.SUGAR),
                        Ingredient.of(Items.COCOA_BEANS), Ingredient.of(Items.DIRT)), 0));
    }

    /** 空になったタグの材料は捨てずに残し、レシピは成立しない（材料が減って簡単にならない）。 */
    @Test
    void keepsAnEmptiedIngredientAndNeverMatches() {
        DeviceRecipe recipe = recipe(List.of(Ingredient.EMPTY), 0);
        assertEquals(1, recipe.ingredients().size());
        assertFalse(recipe.matches(CraftingInput.of(3, 1,
                List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY)), null));
        assertFalse(recipe.matches(CraftingInput.of(3, 1,
                List.of(new ItemStack(Items.WHEAT), ItemStack.EMPTY, ItemStack.EMPTY)), null));

        DeviceRecipe withEmptied = recipe(List.of(Ingredient.of(Items.WHEAT), Ingredient.EMPTY), 0);
        assertFalse(withEmptied.matches(CraftingInput.of(3, 1,
                List.of(new ItemStack(Items.WHEAT), ItemStack.EMPTY, ItemStack.EMPTY)), null),
                "an emptied ingredient made the recipe need fewer items");
    }
}
