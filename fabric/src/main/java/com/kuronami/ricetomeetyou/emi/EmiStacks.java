package com.kuronami.ricetomeetyou.emi;

import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class EmiStacks {

    private EmiStacks() {
    }

    static Item item(String id) {
        ResourceLocation location = id.contains(":")
                ? com.kuronami.ricetomeetyou.compat.RL.of(id)
                : com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", id);
        Item item = BuiltInRegistries.ITEM.get(location);
        return item == null ? Items.AIR : item;
    }

    static EmiStack stack(String id) {
        Item item = item(id);
        return item == Items.AIR ? EmiStack.EMPTY : EmiStack.of(new ItemStack(item));
    }
}
