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
}
