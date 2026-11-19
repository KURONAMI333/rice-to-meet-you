package com.kuronami.ricetomeetyou.slice;

import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.world.item.Item;

public final class SliceItems {

    public static final RegistryHolder<Item> PUFFERFISH_NIGIRI =
            ModItems.ITEMS.register("pufferfish_nigiri", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_PUFFERFISH_NIGIRI =
            ModItems.ITEMS.register("pufferfish_nigiri_broken", () -> new Item(new Item.Properties()));

    private SliceItems() {
    }
}
