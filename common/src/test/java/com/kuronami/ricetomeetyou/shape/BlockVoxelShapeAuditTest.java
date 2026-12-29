package com.kuronami.ricetomeetyou.shape;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

class BlockVoxelShapeAuditTest {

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

    /** BlockModelVoxelShapes.forModel に移行したブロックのモデル（DeviceBlock・TableFurnitureBlock 経由を含む）。 */
    private static final List<String> MIGRATED_MODELS = List.of(
            "kama", "shikomi_daru", "sushi_oke", "pot", "pan", "takoyaki_plate", "fryer", "grill",
            "stone_mill", "stone_mill_shape", "drying_basket", "steamer", "mortar", "kakigori_shaver", "taiyaki_mold",
            "basket", "rice_bin", "jar", "fish_box", "hanging", "dish_cabinet", "tool_rack",
            "sushi_geta", "plate", "donburi", "chawan", "isshobin", "sanpou", "donabe",
            "endai", "yatai", "sushi_counter", "ramen_counter", "partition", "sink",
            "red_lantern", "red_lantern_hanging", "zataku", "zabuton", "tatami", "nodate_gasa",
            "noren_plain", "noren_ramen", "noren_sushi", "noren_sweets",
            "iso_tub", "fishing_net", "octopus_pot",
            "sea_urchin", "scallop", "clam",
            "clam_1", "clam_2", "clam_3",
            "scallop_1", "scallop_2", "scallop_3",
            "sea_urchin_1", "sea_urchin_2", "sea_urchin_3",
            "sushi_counter_conn_left", "sushi_counter_conn_right", "sushi_counter_conn_both",
            "ramen_counter_conn_left", "ramen_counter_conn_right", "ramen_counter_conn_both",
            "endai_conn_left", "endai_conn_right", "endai_conn_both",
            "partition_conn_left", "partition_conn_right", "partition_conn_both",
            "noren_plain_conn_left", "noren_plain_conn_right", "noren_plain_conn_both",
            "noren_ramen_conn_left", "noren_ramen_conn_right", "noren_ramen_conn_both",
            "noren_sushi_conn_left", "noren_sushi_conn_right", "noren_sushi_conn_both",
            "noren_sweets_conn_left", "noren_sweets_conn_right", "noren_sweets_conn_both",
            "zataku_top", "zataku_leg_nw", "zataku_leg_ne", "zataku_leg_sw", "zataku_leg_se");

    @Test
    void connectedVariantsKeepTheSeamOpen() {
        // 連結側は端まで広がる。端は conn_left で東 (x=16)、conn_right で西 (x=0)。
        assertEquals(1.0D, BlockModelVoxelShapes.forModel("endai_conn_left").bounds().maxX, 1.0E-9D);
        assertEquals(0.0D, BlockModelVoxelShapes.forModel("endai_conn_right").bounds().minX, 1.0E-9D);
        assertEquals(1.0D, BlockModelVoxelShapes.forModel("endai_conn_both").bounds().maxX, 1.0E-9D);
        // 座卓の脚は 2x2 で、高さは天板の下面 (6/16) まで。
        VoxelShape single = BlockModelVoxelShapes.forModel("zataku_leg_nw");
        assertEquals(1.0D / 16.0D, single.bounds().minX, 1.0E-9D);
        assertEquals(6.0D / 16.0D, single.bounds().maxY, 1.0E-9D);
    }

    @Test
    void fishTankModularModelsHaveValidElementsInsideTheBlock() {
        for (String model : List.of("fish_tank", "fish_tank_bottom_sand", "fish_tank_rim_bottom",
                "fish_tank_rim_top", "fish_tank_post", "fish_tank_glass_side")) {
            assertTrue(BlockModelVoxelShapes.hasElements(model), model + " has no usable elements");
            VoxelShape shape = BlockModelVoxelShapes.forModel(model);
            assertFalse(shape.isEmpty(), model + " produced an empty shape");
            AABB bounds = shape.bounds();
            assertTrue(bounds.minX >= 0.0D && bounds.minY >= 0.0D && bounds.minZ >= 0.0D
                            && bounds.maxX <= 1.0D && bounds.maxY <= 1.0D && bounds.maxZ <= 1.0D,
                    model + " escapes the block: " + bounds);
        }
        assertBounds("fish_tank", new AABB(0, 0, 0, 1, 1, 1));
    }

    @Test
    void everyMigratedModelHasElementsAndANonEmptyShapeInsideTheBlock() {
        for (String model : MIGRATED_MODELS) {
            assertTrue(BlockModelVoxelShapes.hasElements(model), model + " has no usable elements");
            VoxelShape shape = BlockModelVoxelShapes.forModel(model);
            assertFalse(shape.isEmpty(), model + " produced an empty shape");
            AABB bounds = shape.bounds();
            assertTrue(bounds.minX >= 0.0D && bounds.minY >= 0.0D && bounds.minZ >= 0.0D
                            && bounds.maxX <= 1.0D && bounds.maxY <= 1.0D && bounds.maxZ <= 1.0D,
                    model + " escapes the block: " + bounds);
        }
    }

    @Test
    void modelsThatDifferFromTheirOldHandShapesKeepTheModelBounds() {
        // 旧手書き当たり判定とモデル由来で違う5つ。モデルJSONの要素の外接矩形（0〜16を16で割る）。
        assertBounds("takoyaki_plate", new AABB(3.0D / 16, 0, 3.0D / 16, 1.0D, 2.0D / 16, 13.0D / 16));
        assertBounds("mortar", new AABB(2.0D / 16, 0, 2.0D / 16, 14.0D / 16, 10.0D / 16, 14.0D / 16));
        assertBounds("basket", new AABB(2.0D / 16, 0, 2.0D / 16, 14.0D / 16, 14.0D / 16, 14.0D / 16));
        assertBounds("octopus_pot", new AABB(3.0D / 16, 0, 3.0D / 16, 13.0D / 16, 10.5D / 16, 13.0D / 16));
        assertBounds("taiyaki_mold", new AABB(3.0D / 16, 0, 2.0D / 16, 13.0D / 16, 2.5D / 16, 1.0D));
    }

    @Test
    void facingRotatesTheShapeAroundY() {
        // partition は北向きで z=7..9 の板。東向きでは x=7..9 の板になる。
        assertBounds("partition", Direction.NORTH,
                new AABB(0, 0, 7.0D / 16, 1.0D, 1.0D, 9.0D / 16));
        assertBounds("partition", Direction.EAST,
                new AABB(7.0D / 16, 0, 0, 9.0D / 16, 1.0D, 1.0D));
    }

    @Test
    void shapeIsCachedAndMissingModelFallsBackToFullBlock() {
        VoxelShape first = BlockModelVoxelShapes.forModel("kama", Direction.NORTH);
        VoxelShape second = BlockModelVoxelShapes.forModel("kama", Direction.NORTH);
        assertTrue(first == second, "forModel must return cached VoxelShape instance");
        assertEquals(new AABB(0, 0, 0, 1, 1, 1),
                BlockModelVoxelShapes.forModel("nonexistent_model_for_fallback_test").bounds());
    }

    private static void assertBounds(String model, AABB expected) {
        assertBounds(model, Direction.NORTH, expected);
    }

    private static void assertBounds(String model, Direction facing, AABB expected) {
        AABB actual = BlockModelVoxelShapes.forModel(model, facing).bounds();
        assertEquals(expected.minX, actual.minX, 1.0E-9D, model + " minX");
        assertEquals(expected.minY, actual.minY, 1.0E-9D, model + " minY");
        assertEquals(expected.minZ, actual.minZ, 1.0E-9D, model + " minZ");
        assertEquals(expected.maxX, actual.maxX, 1.0E-9D, model + " maxX");
        assertEquals(expected.maxY, actual.maxY, 1.0E-9D, model + " maxY");
        assertEquals(expected.maxZ, actual.maxZ, 1.0E-9D, model + " maxZ");
    }
}
