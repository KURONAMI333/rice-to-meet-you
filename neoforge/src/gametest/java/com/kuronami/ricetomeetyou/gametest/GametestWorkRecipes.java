package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class GametestWorkRecipes {

    public static final ResourceLocation GRIP =
            ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "gametest_grip");

    private GametestWorkRecipes() {
    }

    public static DummyWorkSite gripSite() {
        return new DummyWorkSite(
                List.of(new ItemStack(Items.WHEAT, 2)),
                new ItemStack(Items.COOKED_SALMON));
    }
}
