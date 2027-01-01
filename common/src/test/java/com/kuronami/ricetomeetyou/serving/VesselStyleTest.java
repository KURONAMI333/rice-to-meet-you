package com.kuronami.ricetomeetyou.serving;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.DyeColor;
//? if <1.21.11 {
import net.minecraft.world.item.DyeItem;
//?} else {
/*import net.minecraft.core.component.DataComponents;
*///?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** {@link VesselStyle} の循環・名前解決・染料マッピング・コンポーネント読み書きを検証する。 */
class VesselStyleTest {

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

    private static boolean hasNoComponents(ItemStack stack) {
        //? if >=1.21 {
        return stack.getComponentsPatch().isEmpty();
        //?} else {
        /*return stack.getTag() == null;
        *///?}
    }

    @Test
    void nextCyclesAllFourStylesAndWrapsToDefault() {
        assertEquals(VesselStyle.BLACK, VesselStyle.DEFAULT.next());
        assertEquals(VesselStyle.VERMILION, VesselStyle.BLACK.next());
        assertEquals(VesselStyle.CREAM, VesselStyle.VERMILION.next());
        assertEquals(VesselStyle.DEFAULT, VesselStyle.CREAM.next());
    }

    @Test
    void fromNameResolvesKnownNamesAndFallsBackToDefault() {
        assertEquals(VesselStyle.DEFAULT, VesselStyle.fromName("default"));
        assertEquals(VesselStyle.BLACK, VesselStyle.fromName("black"));
        assertEquals(VesselStyle.VERMILION, VesselStyle.fromName("vermilion"));
        assertEquals(VesselStyle.CREAM, VesselStyle.fromName("cream"));
        assertEquals(VesselStyle.DEFAULT, VesselStyle.fromName(null));
        assertEquals(VesselStyle.DEFAULT, VesselStyle.fromName(""));
        assertEquals(VesselStyle.DEFAULT, VesselStyle.fromName("unknown_style"));
    }

    private static ItemStack dyeStack(DyeColor color) {
        //? if >=1.21.11 {
        /*ItemStack stack = new ItemStack(Items.STICK);
        stack.set(DataComponents.DYE, color);
        return stack;
        *///?} else {
        return new ItemStack(DyeItem.byColor(color));
        //?}
    }

    @Test
    void fromDyeMapsAllSixteenDyesAndRejectsNonDyes() {
        assertEquals(VesselStyle.BLACK, VesselStyle.fromDye(dyeStack(DyeColor.BLACK)));
        assertEquals(VesselStyle.BLACK, VesselStyle.fromDye(dyeStack(DyeColor.GRAY)));
        assertEquals(VesselStyle.BLACK, VesselStyle.fromDye(dyeStack(DyeColor.BROWN)));

        assertEquals(VesselStyle.VERMILION, VesselStyle.fromDye(dyeStack(DyeColor.RED)));
        assertEquals(VesselStyle.VERMILION, VesselStyle.fromDye(dyeStack(DyeColor.ORANGE)));
        assertEquals(VesselStyle.VERMILION, VesselStyle.fromDye(dyeStack(DyeColor.PINK)));
        assertEquals(VesselStyle.VERMILION, VesselStyle.fromDye(dyeStack(DyeColor.MAGENTA)));

        assertEquals(VesselStyle.CREAM, VesselStyle.fromDye(dyeStack(DyeColor.WHITE)));
        assertEquals(VesselStyle.CREAM, VesselStyle.fromDye(dyeStack(DyeColor.LIGHT_GRAY)));
        assertEquals(VesselStyle.CREAM, VesselStyle.fromDye(dyeStack(DyeColor.YELLOW)));

        assertEquals(VesselStyle.DEFAULT, VesselStyle.fromDye(dyeStack(DyeColor.BLUE)));
        assertEquals(VesselStyle.DEFAULT, VesselStyle.fromDye(dyeStack(DyeColor.LIGHT_BLUE)));
        assertEquals(VesselStyle.DEFAULT, VesselStyle.fromDye(dyeStack(DyeColor.CYAN)));
        assertEquals(VesselStyle.DEFAULT, VesselStyle.fromDye(dyeStack(DyeColor.GREEN)));
        assertEquals(VesselStyle.DEFAULT, VesselStyle.fromDye(dyeStack(DyeColor.LIME)));
        assertEquals(VesselStyle.DEFAULT, VesselStyle.fromDye(dyeStack(DyeColor.PURPLE)));

        assertNull(VesselStyle.fromDye(ItemStack.EMPTY));
        assertNull(VesselStyle.fromDye(new ItemStack(Items.SHEARS)));
        assertNull(VesselStyle.fromDye(new ItemStack(Items.STICK)));
    }

    @Test
    void writeToAndReadFromPreserveStyleAndKeepDefaultComponentFree() {
        for (VesselStyle style : VesselStyle.values()) {
            ItemStack stack = new ItemStack(Items.STICK);
            VesselStyle.writeTo(stack, style);
            assertEquals(style, VesselStyle.readFrom(stack));
            if (style == VesselStyle.DEFAULT) {
                assertFalse(ModDataComponents.has(stack, ModDataComponents.VESSEL_STYLE));
                assertTrue(hasNoComponents(stack));
            } else {
                assertTrue(ModDataComponents.has(stack, ModDataComponents.VESSEL_STYLE));
                assertEquals(style.getSerializedName(), ModDataComponents.get(stack, ModDataComponents.VESSEL_STYLE));
            }
        }

        ItemStack reset = new ItemStack(Items.STICK);
        VesselStyle.writeTo(reset, VesselStyle.VERMILION);
        assertTrue(ModDataComponents.has(reset, ModDataComponents.VESSEL_STYLE));
        VesselStyle.writeTo(reset, VesselStyle.DEFAULT);
        assertFalse(ModDataComponents.has(reset, ModDataComponents.VESSEL_STYLE));
        assertTrue(hasNoComponents(reset));
    }
}
