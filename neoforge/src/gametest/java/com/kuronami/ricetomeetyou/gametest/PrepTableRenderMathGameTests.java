package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.client.PrepTableRenderMath;
import com.kuronami.ricetomeetyou.client.PrepTableRenderMath.Cell;
import com.kuronami.ricetomeetyou.client.PrepTableRenderMath.Placement;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class PrepTableRenderMathGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void placedOriginSitsOnBoardInsideCell(GameTestHelper helper) {
        near(helper, 1.0D, PrepTableRenderMath.SURFACE_Y, "board surface");
        check(helper, "material", PrepTableRenderMath.MATERIAL, 0.0D, 0.125D);
        check(helper, "second", PrepTableRenderMath.SECOND, 0.0D, 0.375D);
        check(helper, "tool", PrepTableRenderMath.TOOL, 0.0D, -0.375D);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void placedMaterialIsScaledAndCentered(GameTestHelper helper) {
        near(helper, 1.0D, PrepTableRenderMath.PLACED_SCALE, "placed scale");
        Cell center = PrepTableRenderMath.PLACED_CENTER;
        near(helper, 0.5D, center.x(), "placed center x");
        near(helper, 0.5D, center.z(), "placed center z");
        scaledBoundsInsideBoard(helper, "placed center", center);
        Placement at = PrepTableRenderMath.placedOrigin(center, PrepTableRenderMath.PLACED_SCALE);
        near(helper, PrepTableRenderMath.SURFACE_Y, at.y(), "scaled origin y");
        near(helper, PrepTableRenderMath.PLACED_SCALE, at.scale(), "scaled origin scale");
        near(helper, center.x(), at.x() + 0.5D * at.scale(), "scaled model center x");
        near(helper, center.z(), at.z() + 0.5D * at.scale(), "scaled model center z");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void pairedPlacedMaterialsFitBoardWithoutOverlap(GameTestHelper helper) {
        Cell first = PrepTableRenderMath.PLACED_MATERIAL;
        Cell second = PrepTableRenderMath.PLACED_SECOND;
        scaledBoundsInsideBoard(helper, "placed material", first);
        scaledBoundsInsideBoard(helper, "placed second", second);
        double half = PrepTableRenderMath.MODEL_HALF_WIDTH * PrepTableRenderMath.PLACED_SCALE;
        double span = 2.0D * half;
        if (Math.abs(first.x() - second.x()) < span) {
            helper.fail("placed material and second are not side by side");
        }
        if (Math.abs(first.x() - second.x()) < span && Math.abs(first.z() - second.z()) < span) {
            helper.fail("placed material and second overlap");
        }
        Cell tool = PrepTableRenderMath.TOOL;
        if (Math.abs(first.z() - tool.z()) < half || Math.abs(second.z() - tool.z()) < half) {
            helper.fail("placed material overlaps the knife cell");
        }
        helper.succeed();
    }

    private static void scaledBoundsInsideBoard(GameTestHelper helper, String label, Cell cell) {
        double half = PrepTableRenderMath.MODEL_HALF_WIDTH * PrepTableRenderMath.PLACED_SCALE;
        if (cell.x() - half < 0.0D || cell.x() + half > 1.0D
                || cell.z() - half < 0.0D || cell.z() + half > 1.0D) {
            helper.fail(label + " scaled bounds leave the board: " + cell.x() + ", " + cell.z());
        }
    }

    private static void check(GameTestHelper helper, String label, Cell cell,
                              double expectedX, double expectedZ) {
        if (cell.x() < 0.0D || cell.x() > 1.0D || cell.z() < 0.0D || cell.z() > 1.0D) {
            helper.fail(label + " cell is outside the board: " + cell.x() + ", " + cell.z());
        }
        Placement at = PrepTableRenderMath.placedOrigin(cell);
        near(helper, expectedX, at.x(), label + " origin x");
        near(helper, PrepTableRenderMath.SURFACE_Y, at.y(), label + " origin y");
        near(helper, expectedZ, at.z(), label + " origin z");
        near(helper, cell.x(), at.x() + 0.5D * at.scale(), label + " model center x");
        near(helper, cell.z(), at.z() + 0.5D * at.scale(), label + " model center z");
        near(helper, 1.0D, at.scale(), label + " flat scale");
    }

    private static void near(GameTestHelper helper, double expected, double actual, String label) {
        if (Math.abs(expected - actual) > 1.0E-6D) {
            helper.fail(label + " is " + actual + ", expected " + expected);
        }
    }
}
