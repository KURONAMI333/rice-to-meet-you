package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.device.DeviceKind;
import com.kuronami.ricetomeetyou.gather.ShellfishBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.shape.PlacementShape;
import com.kuronami.ricetomeetyou.storage.StorageKind;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class ShapeGameTests {

    /** BaseEntityBlock を継承すると既定で INVISIBLE になり、model があっても見えない（蛸壺・網で起きた）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyBlockDrawsItsModel(GameTestHelper helper) {
        List<String> invisible = new java.util.ArrayList<>();
        for (var entry : net.minecraft.core.registries.BuiltInRegistries.BLOCK.entrySet()) {
            if (!entry.getKey().location().getNamespace().equals("rice_to_meet_you")) {
                continue;
            }
            if (entry.getValue() instanceof com.kuronami.ricetomeetyou.furniture.NodateGasaPartBlock) {
                continue;
            }
            if (entry.getValue().defaultBlockState().getRenderShape() != net.minecraft.world.level.block.RenderShape.MODEL) {
                invisible.add(entry.getKey().location().getPath());
            }
        }
        if (!invisible.isEmpty()) {
            helper.fail("blocks without a drawn model: " + invisible);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void deviceShapesFollowTheirModels(GameTestHelper helper) {
        List<Block> blocks = deviceBlocks();
        DeviceKind[] kinds = DeviceKind.values();
        for (int i = 0; i < kinds.length; i++) {
            assertShape(helper, blocks.get(i), deviceExpected(kinds[i]),
                    kinds[i] + " hitbox");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void storageShapesFollowTheirModels(GameTestHelper helper) {
        List<Block> blocks = storageBlocks();
        StorageKind[] kinds = StorageKind.values();
        for (int i = 0; i < kinds.length; i++) {
            AABB expected = kinds[i] == StorageKind.BASKET
                    ? new AABB(2, 0, 2, 14, 14, 14) : sixteenths(kinds[i].placement());
            assertShape(helper, blocks.get(i), expected, kinds[i] + " hitbox");
        }
        assertShape(helper, ModBlocks.TOOL_RACK.get(), new AABB(0, 0, 7, 16, 16, 16), "tool rack hitbox");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void gatherShapesFollowTheirModels(GameTestHelper helper) {
        assertShape(helper, ModBlocks.ISO_TUB.get(), new AABB(1, 0, 2, 15, 9, 14), "iso tub hitbox");
        assertShape(helper, ModBlocks.OCTOPUS_POT.get(), new AABB(3, 0, 3, 13, 10.5, 13), "octopus pot hitbox");
        assertShape(helper, ModBlocks.FISHING_NET.get(), new AABB(2, 0, 2, 14, 11, 14), "fishing net hitbox");
        assertShellfishShapes(helper, ModBlocks.CLAM.get(),
                new double[][]{{4.5, 0, 4.5, 11.5, 3.0, 11.5}, {2, 0, 2, 14, 3.0, 14}, {1.5, 0, 1.5, 14.5, 3.2, 14.5}},
                "clam hitboxes");
        assertShellfishShapes(helper, ModBlocks.SCALLOP.get(),
                new double[][]{{4, 0, 4, 12, 2.8, 12}, {2, 0, 2, 14, 2.6, 14}, {1.5, 0, 1.5, 14.5, 2.9, 14.5}},
                "scallop hitboxes");
        assertShellfishShapes(helper, ModBlocks.SEA_URCHIN.get(),
                new double[][]{{3, 0, 3, 13, 6, 13}, {1.5, 0, 1.5, 14.5, 4.6, 14.5}, {1, 0, 1, 15, 4, 15}},
                "sea urchin hitboxes");
        assertShape(helper, ModBlocks.FISH_TANK.get(), new AABB(0, 0, 0, 16, 16, 16), "fish tank stays a cube");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shapedBlocksDoNotOccludeTheirNeighbours(GameTestHelper helper) {
        Block[] blocks = {
                ModBlocks.KAMA.get(), ModBlocks.PAN.get(), ModBlocks.POT.get(),
                ModBlocks.BASKET.get(), ModBlocks.HANGING.get(), ModBlocks.TOOL_RACK.get(),
                ModBlocks.ISO_TUB.get(), ModBlocks.FISH_TANK.get(),
                ModBlocks.OCTOPUS_POT.get(), ModBlocks.FISHING_NET.get(), ModBlocks.SEA_URCHIN.get(),
                ModBlocks.KAKIGORI_SHAVER.get(), ModBlocks.TAIYAKI_MOLD.get()
        };
        for (Block block : blocks) {
            check(helper, !block.defaultBlockState().canOcclude(),
                    block + " still occludes neighbouring block faces");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void deviceItemsStayInsideTheirHitboxes(GameTestHelper helper) {
        List<Block> blocks = deviceBlocks();
        DeviceKind[] kinds = DeviceKind.values();
        for (int i = 0; i < kinds.length; i++) {
            assertCellsInside(helper, blocks.get(i), kinds[i].placement(), 4, 1, kinds[i] + " slots");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void storedItemsStayInsideTheirHitboxes(GameTestHelper helper) {
        List<Block> blocks = storageBlocks();
        StorageKind[] kinds = StorageKind.values();
        for (int i = 0; i < kinds.length; i++) {
            assertCellsInside(helper, blocks.get(i), kinds[i].placement(), kinds[i].stageCount(), 1,
                    kinds[i] + " stages");
        }
        helper.succeed();
    }

    private static List<Block> deviceBlocks() {
        return List.of(
                ModBlocks.KAMA.get(), ModBlocks.SHIKOMI_DARU.get(), ModBlocks.SUSHI_OKE.get(),
                ModBlocks.POT.get(), ModBlocks.PAN.get(), ModBlocks.TAKOYAKI_PLATE.get(),
                ModBlocks.FRYER.get(), ModBlocks.GRILL.get(),
                ModBlocks.STONE_MILL.get(), ModBlocks.DRYING_BASKET.get(), ModBlocks.STEAMER.get(),
                ModBlocks.MORTAR.get(), ModBlocks.KAKIGORI_SHAVER.get(), ModBlocks.TAIYAKI_MOLD.get());
    }

    private static List<Block> storageBlocks() {
        return List.of(ModBlocks.BASKET.get(), ModBlocks.RICE_BIN.get(), ModBlocks.JAR.get(),
                ModBlocks.FISH_BOX.get(), ModBlocks.HANGING.get(), ModBlocks.DISH_CABINET.get());
    }

    private static void assertCellsInside(GameTestHelper helper, Block block, PlacementShape shape,
                                          int columns, int rows, String label) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block.defaultBlockState());
        AABB bounds = helper.getBlockState(pos).getShape(helper.getLevel(), helper.absolutePos(pos)).bounds();
        for (int cell = 0; cell < columns * rows; cell++) {
            float[] at = shape.cell(cell, columns, rows);
            check(helper, at[0] >= bounds.minX + 1.0D / 16.0D && at[0] <= bounds.maxX - 1.0D / 16.0D
                            && at[1] >= bounds.minZ + 1.0D / 16.0D && at[1] <= bounds.maxZ - 1.0D / 16.0D,
                    label + " cell " + cell + " lies outside the hitbox: " + at[0] + "," + at[1]
                            + " in " + bounds);
        }
        helper.getLevel().destroyBlock(helper.absolutePos(pos), false);
    }

    /** モデル由来の当たり判定。タコヤキ鉄板・擂鉢・たい焼き器は配置用セルよりモデルが小さい／高い／長い。 */
    private static AABB deviceExpected(DeviceKind kind) {
        return switch (kind) {
            case FRYER -> new AABB(0.8, 0, 1.8, 15.2, 8.3, 14.2);
            case GRILL -> new AABB(1, 0, 4, 15, 6, 12.2);
            case TAKOYAKI_PLATE -> new AABB(3, 0, 3, 13, 2, 16);
            case TAIYAKI_MOLD -> new AABB(3, 0, 2, 13, 2.5, 16);
            default -> sixteenths(kind.placement());
        };
    }

    private static AABB sixteenths(PlacementShape shape) {
        return new AABB(shape.minX(), shape.minY(), shape.minZ(),
                shape.maxX(), shape.maxY(), shape.maxZ());
    }

    private static void assertShellfishShapes(GameTestHelper helper, Block block,
                                               double[][] expected, String label) {
        for (int count = 1; count <= expected.length; count++) {
            BlockState state = block.defaultBlockState().setValue(ShellfishBlock.COUNT, count);
            BlockPos pos = new BlockPos(1, 2, 1);
            helper.setBlock(pos, state);
            VoxelShape shape = helper.getBlockState(pos).getShape(helper.getLevel(), helper.absolutePos(pos));
            AABB actual = shape.bounds();
            double[] e = expected[count - 1];
            check(helper, near(actual.minX, e[0] / 16.0D) && near(actual.minY, e[1] / 16.0D)
                            && near(actual.minZ, e[2] / 16.0D) && near(actual.maxX, e[3] / 16.0D)
                            && near(actual.maxY, e[4] / 16.0D) && near(actual.maxZ, e[5] / 16.0D),
                    label + " count " + count + " shape is " + actual + " expected " + java.util.Arrays.toString(e));
            helper.getLevel().destroyBlock(helper.absolutePos(pos), false);
        }
    }

    private static void assertShape(GameTestHelper helper, Block block, AABB sixteenths, String label) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, block.defaultBlockState());
        VoxelShape shape = helper.getBlockState(pos).getShape(helper.getLevel(), helper.absolutePos(pos));
        AABB expected = new AABB(sixteenths.minX / 16.0D, sixteenths.minY / 16.0D, sixteenths.minZ / 16.0D,
                sixteenths.maxX / 16.0D, sixteenths.maxY / 16.0D, sixteenths.maxZ / 16.0D);
        AABB actual = shape.bounds();
        check(helper, near(actual.minX, expected.minX) && near(actual.minY, expected.minY)
                        && near(actual.minZ, expected.minZ) && near(actual.maxX, expected.maxX)
                        && near(actual.maxY, expected.maxY) && near(actual.maxZ, expected.maxZ),
                label + " shape is " + actual + " expected " + expected);
        helper.getLevel().destroyBlock(helper.absolutePos(pos), false);
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1.0E-6D;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
