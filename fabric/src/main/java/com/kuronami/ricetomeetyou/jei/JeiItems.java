package com.kuronami.ricetomeetyou.jei;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class JeiItems {

    private JeiItems() {
    }

    static Item item(String id) {
        ResourceLocation location = id.contains(":")
                ? com.kuronami.ricetomeetyou.compat.RL.of(id)
                : com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", id);
        Item item = BuiltInRegistries.ITEM.get(location);
        return item == null ? Items.AIR : item;
    }

    static ItemStack stack(String id) {
        Item item = item(id);
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }
}
