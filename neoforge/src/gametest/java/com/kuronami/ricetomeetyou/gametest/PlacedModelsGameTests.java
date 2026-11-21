package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.client.PlacedModels;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class PlacedModelsGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void dishItemIdMapsToPlacedModelLocation(GameTestHelper helper) {
        ResourceLocation expected = ResourceLocation.fromNamespaceAndPath(
                "rice_to_meet_you", "placed/salmon_nigiri");
        ResourceLocation actual = PlacedModels.modelId("rice_to_meet_you:salmon_nigiri");
        if (!expected.equals(actual)) {
            helper.fail("placed model id is " + actual + ", expected " + expected);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void placedModelFileMapsToRegisteredId(GameTestHelper helper) {
        check(helper, "models/placed/salmon_nigiri.json", "placed/salmon_nigiri");
        check(helper, "models/placed/whole/tonkotsu_ramen.json", "placed/whole/tonkotsu_ramen");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, String file, String expected) {
        ResourceLocation actual = PlacedModels.modelIdForFile(
                ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", file));
        if (!actual.equals(ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", expected))) {
            helper.fail(file + " registered as " + actual + ", expected " + expected);
        }
        // the id a dish looks up must equal the id the file registers
        if (expected.equals("placed/salmon_nigiri")
                && !actual.equals(PlacedModels.modelId("rice_to_meet_you:salmon_nigiri"))) {
            helper.fail("lookup id and registered id differ: " + actual);
        }
    }
}
