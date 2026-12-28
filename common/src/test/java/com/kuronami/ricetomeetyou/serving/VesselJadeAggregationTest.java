package com.kuronami.ricetomeetyou.serving;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Jade の器表示が土鍋の 4 杯盛りを 4→3→1→空 と合算して出すことを確かめる。 */
class VesselJadeAggregationTest {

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
    void donabeFourServingsAggregateDownToThreeOneAndEmpty() {
        VesselContents contents = new VesselContents(VesselCatalog.DONABE,
                stack -> "rice_to_meet_you:sukiyaki");
        for (int i = 0; i < 4; i++) {
            int column = i % VesselCatalog.DONABE.columns();
            int row = i / VesselCatalog.DONABE.columns();
            assertTrue(contents.place((column + 0.5F) / VesselCatalog.DONABE.columns(),
                    (row + 0.5F) / VesselCatalog.DONABE.rows(), new ItemStack(Items.COOKED_BEEF)));
        }
        assertAggregated(contents, 4);

        contents.eatNext();
        assertAggregated(contents, 3);

        contents.eatNext();
        contents.eatNext();
        assertAggregated(contents, 1);

        contents.eatNext();
        assertTrue(contents.isEmpty());
        assertTrue(VesselContentsAggregation.aggregate(contents.placedItems()).isEmpty());
    }

    @Test
    void sameDishMergesWhileDifferentDishesStaySeparate() {
        List<VesselContentsAggregation.Group> groups = VesselContentsAggregation.aggregate(List.of(
                new ItemStack(Items.COOKED_BEEF), new ItemStack(Items.COOKED_BEEF),
                new ItemStack(Items.BREAD), new ItemStack(Items.COOKED_BEEF)));
        assertEquals(2, groups.size());
        assertEquals(3, groups.get(0).count());
        assertTrue(groups.get(0).stack().is(Items.COOKED_BEEF));
        assertEquals(1, groups.get(1).count());
        assertTrue(groups.get(1).stack().is(Items.BREAD));
    }

    private static void assertAggregated(VesselContents contents, int expected) {
        List<VesselContentsAggregation.Group> groups = VesselContentsAggregation.aggregate(contents.placedItems());
        assertEquals(1, groups.size());
        assertEquals(expected, groups.get(0).count());
    }
}
