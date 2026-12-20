package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.client.DeviceRenderMath;
import com.kuronami.ricetomeetyou.client.PlacedModels;
import com.kuronami.ricetomeetyou.device.DeviceKind;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class DeviceRenderMathGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fluidSurfaceSpansBottomToTop(GameTestHelper helper) {
        near(helper, 0.25F, DeviceRenderMath.POT.minXBlock(), "POT min x");
        near(helper, 0.75F, DeviceRenderMath.POT.maxXBlock(), "POT max x");
        near(helper, 0.25F, DeviceRenderMath.POT.minZBlock(), "POT min z");
        near(helper, 0.75F, DeviceRenderMath.POT.maxZBlock(), "POT max z");
        near(helper, 0.0625D, DeviceRenderMath.POT.bottomYBlock(), "POT bottom");
        near(helper, 0.40625D, DeviceRenderMath.POT.topYBlock(), "POT top");
        near(helper, 0.1875F, DeviceRenderMath.FRYER.minXBlock(), "FRYER min x");
        near(helper, 0.8125F, DeviceRenderMath.FRYER.maxXBlock(), "FRYER max x");
        near(helper, 0.4375D, DeviceRenderMath.FRYER.topYBlock(), "FRYER top");

        near(helper, 0.0625D, DeviceRenderMath.surfaceY(DeviceRenderMath.POT, 0, 2000), "POT empty");
        near(helper, 0.234375D, DeviceRenderMath.surfaceY(DeviceRenderMath.POT, 1000, 2000), "POT half");
        near(helper, 0.40625D, DeviceRenderMath.surfaceY(DeviceRenderMath.POT, 2000, 2000), "POT full");
        near(helper, 0.40625D, DeviceRenderMath.surfaceY(DeviceRenderMath.POT, 3000, 2000), "POT clamped");
        near(helper, 0.0625D, DeviceRenderMath.surfaceY(DeviceRenderMath.FRYER, 0, 2000), "FRYER empty");
        near(helper, 0.15625D, DeviceRenderMath.surfaceY(DeviceRenderMath.FRYER, 500, 2000), "FRYER quarter");
        near(helper, 0.4375D, DeviceRenderMath.surfaceY(DeviceRenderMath.FRYER, 2000, 2000), "FRYER full");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void onlyPotAndFryerHaveFluidBounds(GameTestHelper helper) {
        if (DeviceRenderMath.fluidBounds(DeviceKind.POT) != DeviceRenderMath.POT) {
            helper.fail("POT has no fluid bounds");
        }
        if (DeviceRenderMath.fluidBounds(DeviceKind.FRYER) != DeviceRenderMath.FRYER) {
            helper.fail("FRYER has no fluid bounds");
        }
        for (DeviceKind kind : DeviceKind.values()) {
            if ((kind == DeviceKind.POT || kind == DeviceKind.FRYER)
                    && DeviceRenderMath.fluidBounds(kind) == null) {
                helper.fail(kind + " lost its fluid bounds");
            }
            if (kind != DeviceKind.POT && kind != DeviceKind.FRYER
                    && DeviceRenderMath.fluidBounds(kind) != null) {
                helper.fail(kind + " must not draw a fluid surface");
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void deviceModelIdUsesKindFolder(GameTestHelper helper) {
        ResourceLocation item = ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "rice");
        check(helper, DeviceRenderMath.deviceModelId(DeviceKind.POT, item),
                "rice_to_meet_you:device/pot/rice");
        check(helper, DeviceRenderMath.deviceModelId(DeviceKind.FRYER, item),
                "rice_to_meet_you:device/fryer/rice");
        check(helper, DeviceRenderMath.deviceModelId(DeviceKind.SUSHI_OKE,
                        ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "cooked_rice")),
                "rice_to_meet_you:device/sushi_oke/cooked_rice");
        check(helper, DeviceRenderMath.deviceModelId(DeviceKind.MORTAR,
                        ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "mochi")),
                "rice_to_meet_you:device/mortar/mochi");
        if (DeviceRenderMath.deviceModelId(null, item) != null) {
            helper.fail("null kind must not produce a model id");
        }
        check(helper, PlacedModels.modelId(DeviceRenderMath.deviceModelId(DeviceKind.POT, item).toString()),
                "rice_to_meet_you:placed/device/pot/rice");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void averageColorIgnoresTransparentPixels(GameTestHelper helper) {
        int[] pixels = {0xFFFF0000, 0xFF0000FF, 0x0000FF00};
        if (DeviceRenderMath.averageOpaqueColor(pixels) != 0xFF7F007F) {
            helper.fail("average of opaque red and blue is " + Integer.toHexString(
                    DeviceRenderMath.averageOpaqueColor(pixels)));
        }
        if (DeviceRenderMath.averageOpaqueColor(new int[]{0x00000000, 0x0000FF00}) != 0) {
            helper.fail("all-transparent pixels must not produce a color");
        }
        if (DeviceRenderMath.averageOpaqueColor(new int[]{0xFFFFFFFF}) != 0xFFFFFFFF) {
            helper.fail("a single opaque pixel must keep its color");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bobbingStaysWithinTwoHundredths(GameTestHelper helper) {
        for (long time = 0; time < 40; time += 3) {
            for (int slot = 0; slot < 4; slot++) {
                float bob = DeviceRenderMath.bobbingY(time, 0.5F, slot);
                if (Math.abs(bob) > 0.02F + 1.0E-6F) {
                    helper.fail("slot " + slot + " at " + time + " bobs by " + bob);
                }
            }
        }
        if (DeviceRenderMath.bobbingY(0L, 0.0F, 0) == DeviceRenderMath.bobbingY(0L, 0.0F, 1)) {
            helper.fail("slots must not share a phase");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void toolModelIdExistsOnlyForVesselsWithAHandTool(GameTestHelper helper) {
        check(helper, DeviceRenderMath.toolModelId(DeviceKind.MORTAR),
                "rice_to_meet_you:placed/tool/mortar");
        check(helper, DeviceRenderMath.toolModelId(DeviceKind.SUSHI_OKE),
                "rice_to_meet_you:placed/tool/sushi_oke");
        check(helper, DeviceRenderMath.toolModelId(DeviceKind.PAN),
                "rice_to_meet_you:placed/tool/pan");
        check(helper, DeviceRenderMath.toolModelId(DeviceKind.GRILL),
                "rice_to_meet_you:placed/tool/grill");
        check(helper, DeviceRenderMath.toolModelId(DeviceKind.POT),
                "rice_to_meet_you:placed/tool/pot");
        check(helper, DeviceRenderMath.toolModelId(DeviceKind.FRYER),
                "rice_to_meet_you:placed/tool/fryer");
        check(helper, DeviceRenderMath.toolModelId(DeviceKind.STONE_MILL),
                "rice_to_meet_you:placed/tool/stone_mill");
        check(helper, DeviceRenderMath.toolModelId(DeviceKind.KAKIGORI_SHAVER),
                "rice_to_meet_you:placed/tool/kakigori_shaver");
        check(helper, DeviceRenderMath.toolModelId(DeviceKind.TAKOYAKI_PLATE),
                "rice_to_meet_you:placed/tool/takoyaki_plate");
        check(helper, DeviceRenderMath.toolModelId(DeviceKind.TAIYAKI_MOLD),
                "rice_to_meet_you:placed/tool/taiyaki_mold");
        check(helper, DeviceRenderMath.PREP_TABLE_TOOL_MODEL,
                "rice_to_meet_you:placed/tool/prep_table");
        for (DeviceKind kind : DeviceKind.values()) {
            boolean hasTool = kind == DeviceKind.MORTAR || kind == DeviceKind.SUSHI_OKE
                    || kind == DeviceKind.PAN || kind == DeviceKind.GRILL
                    || kind == DeviceKind.POT || kind == DeviceKind.FRYER
                    || kind == DeviceKind.STONE_MILL || kind == DeviceKind.KAKIGORI_SHAVER
                    || kind == DeviceKind.TAKOYAKI_PLATE || kind == DeviceKind.TAIYAKI_MOLD;
            if (hasTool && DeviceRenderMath.toolModelId(kind) == null) {
                helper.fail(kind + " lost its hand tool model");
            }
            if (!hasTool && DeviceRenderMath.toolModelId(kind) != null) {
                helper.fail(kind + " must not draw a hand tool model");
            }
        }
        if (DeviceRenderMath.toolModelId(null) != null) {
            helper.fail("null kind must not produce a tool model id");
        }
        helper.succeed();
    }

    /** 描く側が引く id と、models/placed 以下を登録する時に付く id が一致すること。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void toolModelIdMatchesRegisteredFile(GameTestHelper helper) {
        for (DeviceKind kind : new DeviceKind[]{DeviceKind.SUSHI_OKE, DeviceKind.MORTAR, DeviceKind.PAN,
                DeviceKind.GRILL, DeviceKind.POT, DeviceKind.FRYER,
                DeviceKind.STONE_MILL, DeviceKind.KAKIGORI_SHAVER,
                DeviceKind.TAKOYAKI_PLATE, DeviceKind.TAIYAKI_MOLD}) {
            ResourceLocation fileId = PlacedModels.modelIdForFile(ResourceLocation.fromNamespaceAndPath(
                    "rice_to_meet_you", "models/placed/tool/" + kind.name().toLowerCase(java.util.Locale.ROOT)
                            + ".json"));
            check(helper, DeviceRenderMath.toolModelId(kind), fileId.toString());
        }
        ResourceLocation prepFile = PlacedModels.modelIdForFile(ResourceLocation.fromNamespaceAndPath(
                "rice_to_meet_you", "models/placed/tool/prep_table.json"));
        check(helper, DeviceRenderMath.PREP_TABLE_TOOL_MODEL, prepFile.toString());
        helper.succeed();
    }

    private static void check(GameTestHelper helper, ResourceLocation actual, String expected) {
        ResourceLocation wanted = ResourceLocation.parse(expected);
        if (!wanted.equals(actual)) {
            helper.fail("model id is " + actual + ", expected " + wanted);
        }
    }

    private static void near(GameTestHelper helper, double expected, double actual, String label) {
        if (Math.abs(expected - actual) > 1.0E-6D) {
            helper.fail(label + " is " + actual + ", expected " + expected);
        }
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nativeImageAbgrBecomesArgb(GameTestHelper helper) {
        // 赤い画素は NativeImage では 0xFF0000FF（ABGR）。ARGB の 0xFFFF0000 にならないと面の色の赤と青が入れ替わる
        int argb = com.kuronami.ricetomeetyou.client.DeviceRenderMath.abgrToArgb(0xFF0000FF);
        if (argb != 0xFFFF0000) {
            helper.fail("ABGR red converted to " + Integer.toHexString(argb));
        }
        helper.succeed();
    }
}
