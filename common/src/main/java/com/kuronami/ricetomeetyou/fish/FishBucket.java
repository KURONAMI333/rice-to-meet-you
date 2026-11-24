package com.kuronami.ricetomeetyou.fish;

import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.world.item.ItemStack;

public final class FishBucket {

    private FishBucket() {
    }

    public static void capture(ItemStack bucket, FishSizeData data) {
        ModDataComponents.set(bucket, ModDataComponents.FISH_SIZE, data);
    }

    public static FishSizeData stored(ItemStack bucket) {
        FishSizeData data = ModDataComponents.get(bucket, ModDataComponents.FISH_SIZE);
        return data == null ? FishSizeData.DEFAULT : data;
    }

    public static ItemStack release(ItemStack bucket, ItemStack fish) {
        FishSizes.attach(fish, stored(bucket));
        return fish;
    }
}
