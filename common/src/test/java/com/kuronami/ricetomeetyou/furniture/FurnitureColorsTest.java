package com.kuronami.ricetomeetyou.furniture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** 染め直せる家具の色の持ち方（アイテム成分）と、羊毛レシピの色判定。 */
class FurnitureColorsTest {

    private static final DyeColor DEFAULT = DyeColor.RED;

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

    private static ItemStack furniture() {
        // 家具そのものでなくても、成分の読み書きは同じ（既定色は呼び出し側が渡す）。
        return new ItemStack(Items.STICK);
    }

    private static ItemStack wool(DyeColor color) {
        //? if >=1.21.11 {
        /*return new ItemStack(Items.WOOL.pick(color));
        *///?} else {
        return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM
                .get(com.kuronami.ricetomeetyou.compat.RL.of("minecraft", color.getSerializedName() + "_wool")));
        //?}
    }

    private static boolean hasNoComponents(ItemStack stack) {
        //? if >=1.21 {
        return stack.getComponentsPatch().isEmpty();
        //?} else {
        /*return stack.getTag() == null;
        *///?}
    }

    @Test
    void everyDyeColorRoundTripsThroughTheItem() {
        Set<Integer> tints = new HashSet<>();
        for (DyeColor color : DyeColor.values()) {
            ItemStack stack = furniture();
            FurnitureColors.setColor(stack, color, DEFAULT);
            assertEquals(color, FurnitureColors.getColor(stack, DEFAULT), "color lost for " + color);
            assertEquals(color == DEFAULT, hasNoComponents(stack),
                    "only the default color may leave the stack without components: " + color);
            int rgb = FurnitureColors.tintRgb(color);
            assertEquals(0xFF, rgb >>> 24, "tint must be opaque for " + color);
            tints.add(rgb);
        }
        assertEquals(16, tints.size(), "each of the 16 colors needs its own tint");
    }

    @Test
    void defaultColorLeavesNoComponentAndStacksWithPlainItems() {
        ItemStack stack = furniture();
        FurnitureColors.setColor(stack, DEFAULT, DEFAULT);
        assertTrue(hasNoComponents(stack), "a default-colored item must carry no components");
        assertFalse(ModDataComponents.has(stack, ModDataComponents.FURNITURE_COLOR));
        //? if >=1.21 {
        assertTrue(ItemStack.isSameItemSameComponents(stack, furniture()),
        //?} else {
        /*assertTrue(ItemStack.isSameItemSameTags(stack, furniture()),
        *///?}
                "default-colored furniture must stack with a freshly crafted default item");
    }

    @Test
    void nonDefaultColorIsKeptAndResettingToDefaultClearsIt() {
        ItemStack stack = furniture();
        FurnitureColors.setColor(stack, DyeColor.BLUE, DEFAULT);
        assertTrue(ModDataComponents.has(stack, ModDataComponents.FURNITURE_COLOR));
        assertEquals("blue", ModDataComponents.get(stack, ModDataComponents.FURNITURE_COLOR));
        //? if >=1.21 {
        assertTrue(stack.has(net.minecraft.core.component.DataComponents.DYED_COLOR),
                "1.21+ also carries the vanilla dyed color for the 26.x dye tint");
        //?}
        FurnitureColors.setColor(stack, DEFAULT, DEFAULT);
        assertTrue(hasNoComponents(stack), "going back to the default color must clear every component");
    }

    @Test
    void missingOrUnknownColorFallsBackToTheDefault() {
        ItemStack stack = furniture();
        assertEquals(DEFAULT, FurnitureColors.getColor(stack, DEFAULT));
        ModDataComponents.set(stack, ModDataComponents.FURNITURE_COLOR, "not_a_color");
        assertEquals(DEFAULT, FurnitureColors.getColor(stack, DEFAULT));
    }

    @Test
    void uniformWoolOfOneColorIsAccepted() {
        List<ItemStack> grid = List.of(
                wool(DyeColor.RED), wool(DyeColor.RED), wool(DyeColor.RED),
                ItemStack.EMPTY, new ItemStack(Items.STICK), ItemStack.EMPTY,
                ItemStack.EMPTY, new ItemStack(Items.STICK), ItemStack.EMPTY);
        assertEquals(DyeColor.RED, FurnitureColors.uniformWoolColor(grid, List.of()));
        // 羊毛以外の材料（棒・板）は色の判定に関係しない。
        List<ItemStack> withPlanks = List.of(
                wool(DyeColor.BLUE), new ItemStack(Items.BIRCH_PLANKS), new ItemStack(Items.STICK));
        assertEquals(DyeColor.BLUE, FurnitureColors.uniformWoolColor(withPlanks, List.of()));
    }

    @Test
    void mixedWoolColorsAreRejected() {
        List<ItemStack> grid = List.of(
                wool(DyeColor.RED), wool(DyeColor.BLUE), wool(DyeColor.RED),
                new ItemStack(Items.STICK));
        assertNull(FurnitureColors.uniformWoolColor(grid, List.of()));
    }

    @Test
    void excludedWoolColorsAreRejected() {
        List<ItemStack> grid = List.of(
                wool(DyeColor.PINK), wool(DyeColor.PINK), wool(DyeColor.PINK),
                new ItemStack(Items.STICK));
        List<DyeColor> excluded = List.of(DyeColor.RED, DyeColor.BLUE, DyeColor.PINK);
        assertNull(FurnitureColors.uniformWoolColor(grid, excluded));
        assertEquals(DyeColor.PINK, FurnitureColors.uniformWoolColor(grid, List.of()));
        assertNotEquals(null, FurnitureColors.uniformWoolColor(
                List.of(wool(DyeColor.WHITE)), excluded));
    }

    @Test
    void gridWithoutWoolHasNoColor() {
        assertNull(FurnitureColors.uniformWoolColor(
                List.of(new ItemStack(Items.STICK), ItemStack.EMPTY), List.of()));
    }

    @Test
    void everyVanillaWoolMapsToItsOwnDyeColor() {
        for (DyeColor color : DyeColor.values()) {
            assertEquals(color, FurnitureColors.woolColor(wool(color)), "wool of " + color);
        }
    }
}
