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
    void smallCountSymmetricLayoutsAndSanpouPyramidConvergeCleanly() {
        // KURA-049: 皿（1/2/3/4個）は中央対称レイアウト、5個以上で4x2グリッド
        for (int cell = 0; cell < VesselCatalog.PLATE.capacity(); cell++) {
            float[] single = VesselCatalog.PLATE.renderPosition(cell, 0, 1);
            assertEquals(8.0F / 16.0F, single[0], 1e-4F, "single dish on plate must center X for cell " + cell);
            assertEquals(8.0F / 16.0F, single[1], 1e-4F, "single dish on plate must center Z for cell " + cell);
        }
        assertEquals(6.0F / 16.0F, VesselCatalog.PLATE.renderPosition(0, 0, 2)[0], 1e-4F);
        assertEquals(10.0F / 16.0F, VesselCatalog.PLATE.renderPosition(3, 1, 2)[0], 1e-4F);
        assertEquals(8.0F / 16.0F, VesselCatalog.PLATE.renderPosition(3, 1, 2)[1], 1e-4F);

        assertEquals(4.8F / 16.0F, VesselCatalog.PLATE.renderPosition(0, 0, 3)[0], 1e-4F);
        assertEquals(8.0F / 16.0F, VesselCatalog.PLATE.renderPosition(1, 1, 3)[0], 1e-4F);
        assertEquals(11.2F / 16.0F, VesselCatalog.PLATE.renderPosition(2, 2, 3)[0], 1e-4F);

        assertEquals(6.0F / 16.0F, VesselCatalog.PLATE.renderPosition(0, 0, 4)[0], 1e-4F);
        assertEquals(6.4F / 16.0F, VesselCatalog.PLATE.renderPosition(0, 0, 4)[1], 1e-4F);
        assertEquals(10.0F / 16.0F, VesselCatalog.PLATE.renderPosition(3, 3, 4)[0], 1e-4F);
        assertEquals(9.6F / 16.0F, VesselCatalog.PLATE.renderPosition(3, 3, 4)[1], 1e-4F);

        float[] firstOfFive = VesselCatalog.PLATE.renderPosition(0, 0, 5);
        float[] lastOfFive = VesselCatalog.PLATE.renderPosition(7, 4, 5);
        assertTrue(firstOfFive[0] < 0.45F && firstOfFive[1] < 0.45F, "5+ plate uses full 4x2 grid");
        assertTrue(lastOfFive[0] > 0.55F && lastOfFive[1] > 0.55F, "5+ plate uses full 4x2 grid");

        // KURA-049: 寿司下駄（1個中央 / 2個中央対称 / 3個均等3貫）
        assertEquals(8.0F / 16.0F, VesselCatalog.SUSHI_GETA.renderPosition(0, 0, 1)[0], 1e-4F);
        assertEquals(5.8F / 16.0F, VesselCatalog.SUSHI_GETA.renderPosition(0, 0, 2)[0], 1e-4F);
        assertEquals(10.2F / 16.0F, VesselCatalog.SUSHI_GETA.renderPosition(2, 1, 2)[0], 1e-4F);
        assertTrue(VesselCatalog.SUSHI_GETA.renderPosition(0, 0, 3)[0] < 0.35F);
        assertEquals(8.0F / 16.0F, VesselCatalog.SUSHI_GETA.renderPosition(1, 1, 3)[0], 1e-4F);
        assertTrue(VesselCatalog.SUSHI_GETA.renderPosition(2, 2, 3)[0] > 0.65F);

        // KURA-048: 丼の1品盛りも中央寄せ
        float[] singleDonburi = VesselCatalog.DONBURI.renderPosition(0, 0, 1);
        assertEquals(0.5F, singleDonburi[0], 1e-4F);
        assertEquals(0.5F, singleDonburi[1], 1e-4F);

        // KURA-048: 三方の月見団子15個ピラミッドが中央へ収束する（下3x3 -> 中2x2 -> 上2）
        float[] t0Corner = VesselCatalog.SANPOU.stackCell(0);
        float[] t0Center = VesselCatalog.SANPOU.stackCell(4);
        float[] t1First = VesselCatalog.SANPOU.stackCell(9);
        float[] t1Last = VesselCatalog.SANPOU.stackCell(12);
        float[] t2First = VesselCatalog.SANPOU.stackCell(13);
        float[] t2Second = VesselCatalog.SANPOU.stackCell(14);
        assertEquals(5.4F / 16.0F, t0Corner[0], 1e-4F);
        assertEquals(5.4F / 16.0F, t0Corner[1], 1e-4F);
        assertEquals(0.0F, t0Corner[2], 1e-4F);
        assertEquals(8.0F / 16.0F, t0Center[0], 1e-4F);
        assertEquals(6.7F / 16.0F, t1First[0], 1e-4F);
        assertEquals(6.7F / 16.0F, t1First[1], 1e-4F);
        assertEquals(2.0F / 16.0F, t1First[2], 1e-4F);
        assertEquals(9.3F / 16.0F, t1Last[0], 1e-4F);
        assertEquals(9.3F / 16.0F, t1Last[1], 1e-4F);
        assertEquals(6.7F / 16.0F, t2First[0], 1e-4F);
        assertEquals(8.0F / 16.0F, t2First[1], 1e-4F);
        assertEquals(4.0F / 16.0F, t2First[2], 1e-4F);
        assertEquals(9.3F / 16.0F, t2Second[0], 1e-4F);
        assertEquals(8.0F / 16.0F, t2Second[1], 1e-4F);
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
