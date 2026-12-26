package com.kuronami.ricetomeetyou.fish;

import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.world.item.ItemStack;

public final class FishSizes {

    private FishSizes() {
    }

    public static FishSizeData data(ItemStack stack) {
        FishSizeData data = ModDataComponents.get(stack, ModDataComponents.FISH_SIZE);
        return data == null ? FishSizeData.DEFAULT : data;
    }

    public static FishTier tier(ItemStack stack) {
        return data(stack).tier();
    }

    public static FishTier effectiveTier(ItemStack stack) {
        return FishSizeRules.effective(tier(stack));
    }

    public static void attach(ItemStack stack, FishSizeData data) {
        ModDataComponents.set(stack, ModDataComponents.FISH_SIZE, data);
    }

    public static void attachFromRoll(ItemStack stack, float roll, FishSizeRules.Params params) {
        attach(stack, FishSizeRules.canonical(FishSizeRules.tierFromRoll(roll, params), params));
    }

    public static void snap(ItemStack stack, FishSizeRules.Params params) {
        FishSizeData data = data(stack);
        attach(stack, FishSizeRules.canonical(FishSizeRules.snap(data.size(), params), params));
    }
}
