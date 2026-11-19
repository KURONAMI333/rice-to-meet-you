package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.serving.ServingRules;
import com.kuronami.ricetomeetyou.serving.VesselContents;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class DummyVessel {

    public static final VesselDefinition DEFINITION = new VesselDefinition(
            "gametest_plate", 2, 3, 1,
            List.of("salmon", "cod"), "gametest_sashimi");

    private DummyVessel() {
    }

    public static VesselContents contents() {
        return new VesselContents(DEFINITION);
    }

    public static ItemStack dish(Item item) {
        return new ItemStack(item);
    }

    public static String keyOf(ItemStack stack) {
        if (stack.getItem() == Items.SALMON) {
            return "salmon";
        }
        if (stack.getItem() == Items.COD) {
            return "cod";
        }
        return "unknown";
    }

    public static List<String> keysOf(VesselContents contents) {
        List<String> keys = new ArrayList<>();
        contents.placedItems().forEach(stack -> keys.add(keyOf(stack)));
        return keys;
    }

    public static boolean matchesShadow(VesselContents contents) {
        return ServingRules.shadowMatches(DEFINITION.shadow(), keysOf(contents));
    }
}
