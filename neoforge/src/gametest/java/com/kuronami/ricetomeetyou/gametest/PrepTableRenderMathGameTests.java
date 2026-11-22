package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.client.PrepTableRenderMath;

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

    private static void check(GameTestHelper helper, String label, PrepTableRenderMath.Cell cell,
                              double expectedX, double expectedZ) {
        if (cell.x() < 0.0D || cell.x() > 1.0D || cell.z() < 0.0D || cell.z() > 1.0D) {
            helper.fail(label + " cell is outside the board: " + cell.x() + ", " + cell.z());
        }
        PrepTableRenderMath.Placement at = PrepTableRenderMath.placedOrigin(cell);
        near(helper, expectedX, at.x(), label + " origin x");
        near(helper, PrepTableRenderMath.SURFACE_Y, at.y(), label + " origin y");
        near(helper, expectedZ, at.z(), label + " origin z");
        near(helper, cell.x(), at.x() + 0.5D, label + " model center x");
        near(helper, cell.z(), at.z() + 0.5D, label + " model center z");
    }

    private static void near(GameTestHelper helper, double expected, double actual, String label) {
        if (Math.abs(expected - actual) > 1.0E-6D) {
            helper.fail(label + " is " + actual + ", expected " + expected);
        }
    }
}
