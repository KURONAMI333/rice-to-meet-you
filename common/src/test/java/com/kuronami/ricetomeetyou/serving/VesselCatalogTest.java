package com.kuronami.ricetomeetyou.serving;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.VariableDish;
import com.kuronami.ricetomeetyou.work.HandWorkType;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

class VesselCatalogTest {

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
    void allVesselsCarryTheirGridAndCapacity() {
        assertDefinition(VesselCatalog.SUSHI_GETA, "sushi_geta", 3, 3, 1);
        assertDefinition(VesselCatalog.PLATE, "plate", 8, 4, 2);
        assertDefinition(VesselCatalog.DONBURI, "donburi", 6, 3, 3);
        assertDefinition(VesselCatalog.CHAWAN, "chawan", 3, 2, 2);
        assertDefinition(VesselCatalog.ISSHOBIN, "isshobin", 1, 1, 1);
        assertDefinition(VesselCatalog.SANPOU, "sanpou", 15, 3, 5);
        assertDefinition(VesselCatalog.DONABE, "donabe", 4, 2, 2);
        assertEquals(7, VesselCatalog.ALL.size());
    }

    @Test
    void everyVesselCanBeCrafted() {
        for (VesselDefinition definition : VesselCatalog.ALL) {
            String path = "/data/rice_to_meet_you/recipe/" + definition.id() + ".json";
            assertNotNull(VesselCatalogTest.class.getResourceAsStream(path),
                    "missing crafting recipe for vessel: " + definition.id());
        }
    }

    @Test
    void gridAcceptsUpToCapacityAndRejectsBeyond() {
        for (VesselDefinition definition : VesselCatalog.ALL) {
            PlacementGrid grid = definition.grid();
            assertTrue(grid.accepts(definition.capacity() - 1), definition.id());
            assertFalse(grid.accepts(definition.capacity()), definition.id());
            assertTrue(definition.capacity() <= grid.totalCells(), definition.id());
        }
    }

    @Test
    void menuContainsOnlyDishesRegisteredForThatVessel() {
        FixedDish plateDish = new FixedDish("plate_sashimi", "plate", HandWorkType.CUT,
                List.of("salmon"), List.of());
        FixedDish bowlDish = new FixedDish("donburi_don", "donburi", HandWorkType.GRIP,
                List.of("tuna"), List.of());
        VariableDish variable = new VariableDish("plate_chirashi", "plate", List.of());

        assertEquals(List.of("plate_sashimi", "plate_chirashi"),
                VesselCatalog.menuFor("plate", List.of(plateDish, bowlDish), List.of(variable)));
        assertEquals(List.of("donburi_don"),
                VesselCatalog.menuFor("donburi", List.of(plateDish, bowlDish), List.of(variable)));
        assertTrue(VesselCatalog.menuFor("chawan", List.of(plateDish, bowlDish), List.of(variable)).isEmpty());
    }

    @Test
    void everyVesselCanBeFoundById() {
        for (VesselDefinition definition : VesselCatalog.ALL) {
            assertEquals(definition, VesselCatalog.byId(definition.id()));
        }
        assertNotNull(VesselCatalog.byId("plate"));
    }

    @Test
    void vesselsOnlyAcceptTheirOwnDishesAndAssemblyParts() {
        assertTrue(VesselCatalog.SUSHI_GETA.acceptsItem("rice_to_meet_you:salmon_nigiri"));
        assertTrue(VesselCatalog.SUSHI_GETA.acceptsItem("rice_to_meet_you:tuna_toro_nigiri"));
        assertFalse(VesselCatalog.SUSHI_GETA.acceptsItem("rice_to_meet_you:zenzai"));
        assertFalse(VesselCatalog.SUSHI_GETA.acceptsItem("rice_to_meet_you:tonkotsu_ramen"));
        assertFalse(VesselCatalog.SUSHI_GETA.acceptsItem("minecraft:cobblestone"));

        assertTrue(VesselCatalog.PLATE.acceptsItem("rice_to_meet_you:salt_onigiri"));
        assertTrue(VesselCatalog.PLATE.acceptsItem("rice_to_meet_you:sashimi_piece"));
        assertFalse(VesselCatalog.PLATE.acceptsItem("rice_to_meet_you:tuna_toro_nigiri"));
        assertFalse(VesselCatalog.PLATE.acceptsItem("rice_to_meet_you:zenzai"));

        assertTrue(VesselCatalog.DONBURI.acceptsItem("rice_to_meet_you:tonkotsu_ramen"));
        assertTrue(VesselCatalog.DONBURI.acceptsItem("rice_to_meet_you:sushi_rice"));
        assertTrue(VesselCatalog.DONBURI.acceptsItem("rice_to_meet_you:cooked_rice"));
        assertTrue(VesselCatalog.DONBURI.acceptsItem("rice_to_meet_you:sashimi_piece"));
        assertEquals("donburi", VesselCatalog.preferredVesselIdForDish("rice_to_meet_you:cooked_rice"));
        assertEquals("donburi", VesselCatalog.preferredVesselIdForDish("rice_to_meet_you:sushi_rice"));
        assertTrue(VesselCatalog.CHAWAN.acceptsItem("rice_to_meet_you:cooked_rice"));
        assertFalse(VesselCatalog.PLATE.acceptsItem("rice_to_meet_you:cooked_rice"));
        assertFalse(VesselCatalog.PLATE.acceptsItem("rice_to_meet_you:sushi_rice"));
        assertFalse(VesselCatalog.DONBURI.acceptsItem("rice_to_meet_you:zenzai"));
        assertFalse(VesselCatalog.DONBURI.acceptsItem("rice_to_meet_you:salmon_nigiri"));

        assertTrue(VesselCatalog.CHAWAN.acceptsItem("rice_to_meet_you:matcha"));
        assertTrue(VesselCatalog.CHAWAN.acceptsItem("rice_to_meet_you:matcha_powder"));
        assertTrue(VesselCatalog.CHAWAN.acceptsItem("rice_to_meet_you:hot_water"));
        assertFalse(VesselCatalog.CHAWAN.acceptsItem("rice_to_meet_you:salmon_nigiri"));

        assertTrue(VesselCatalog.ISSHOBIN.acceptsItem("rice_to_meet_you:sake"));
        assertFalse(VesselCatalog.ISSHOBIN.acceptsItem("rice_to_meet_you:matcha"));

        assertTrue(VesselCatalog.SANPOU.acceptsItem("rice_to_meet_you:tsukimi_dango"));
        assertFalse(VesselCatalog.SANPOU.acceptsItem("rice_to_meet_you:sanshoku_dango"));

        assertTrue(VesselCatalog.DONABE.acceptsItem("rice_to_meet_you:tonjiru"));
        assertTrue(VesselCatalog.DONABE.acceptsItem("rice_to_meet_you:sukiyaki"));
        assertTrue(VesselCatalog.DONABE.acceptsItem("rice_to_meet_you:shabu_shabu"));
        assertTrue(VesselCatalog.DONABE.acceptsItem("rice_to_meet_you:oden"));
        assertFalse(VesselCatalog.DONABE.acceptsItem("rice_to_meet_you:zenzai"));
        assertFalse(VesselCatalog.DONABE.acceptsItem("rice_to_meet_you:tonkotsu_ramen"));
        assertFalse(VesselCatalog.DONABE.acceptsItem("rice_to_meet_you:matcha"));
        assertFalse(VesselCatalog.DONABE.acceptsItem("minecraft:cobblestone"));
    }

    @Test
    void singleItemOnEvenGridPlateRendersAtVesselCenter() {
        for (int cell = 0; cell < VesselCatalog.PLATE.capacity(); cell++) {
            float[] single = VesselCatalog.PLATE.renderPosition(cell, 1);
            assertEquals(0.5F, single[0], 1e-4F, "single dish on plate must center X for cell " + cell);
            assertEquals(0.5F, single[1], 1e-4F, "single dish on plate must center Z for cell " + cell);
        }
        float[] firstOfTwo = VesselCatalog.PLATE.renderPosition(0, 2);
        float[] lastOfTwo = VesselCatalog.PLATE.renderPosition(7, 2);
        assertTrue(firstOfTwo[0] < 0.5F && firstOfTwo[1] < 0.5F, "multi-dish plate uses distinct cells");
        assertTrue(lastOfTwo[0] > 0.5F && lastOfTwo[1] > 0.5F, "multi-dish plate uses distinct cells");

        // 寿司下駄（3x1・奇数グリッド）は1貫だけでも狙った升目（左・中・右）を保つ。
        float[] leftNigiri = VesselCatalog.SUSHI_GETA.renderPosition(0, 1);
        assertTrue(leftNigiri[0] < 0.4F, "single nigiri on sushi geta keeps chosen cell");
    }

    @Test
    void donabeAcceptsFourConsecutiveServingsAtSameHitAndRejectsFifthOrDifferentDish() {
        Map<Item, String> ids = Map.of(
                Items.MUSHROOM_STEW, "rice_to_meet_you:tonjiru",
                Items.RABBIT_STEW, "rice_to_meet_you:sukiyaki");
        VesselContents contents = new VesselContents(
                VesselCatalog.DONABE, stack -> ids.getOrDefault(stack.getItem(), "minecraft:air"));
        ItemStack tonjiru = new ItemStack(Items.MUSHROOM_STEW);
        ItemStack sukiyaki = new ItemStack(Items.RABBIT_STEW);

        assertTrue(contents.place(0.5F, 0.5F, tonjiru), "1st serving should fit");
        assertTrue(contents.place(0.5F, 0.5F, tonjiru), "2nd serving at same (u, v) should fall back to free cell");
        assertFalse(contents.place(0.5F, 0.5F, sukiyaki), "different dish must be rejected while tonjiru is inside");
        assertTrue(contents.place(0.5F, 0.5F, tonjiru), "3rd serving at same (u, v) should fit");
        assertTrue(contents.place(0.5F, 0.5F, tonjiru), "4th serving at same (u, v) should fit");
        assertEquals(4, contents.count());
        assertFalse(contents.place(0.5F, 0.5F, tonjiru), "5th serving must be rejected at capacity");
    }

    private static void assertDefinition(VesselDefinition definition, String id,
                                         int capacity, int columns, int rows) {
        assertEquals(id, definition.id());
        assertEquals(capacity, definition.capacity());
        assertEquals(columns, definition.columns());
        assertEquals(rows, definition.rows());
    }
}
