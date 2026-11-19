package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

public final class ModItems {

    public static final RegistrationProvider<Item> ITEMS =
            RegistrationProvider.get(Registries.ITEM, RiceToMeetYou.MODID);

    public static final RegistryHolder<Item> COOKED_RICE = ITEMS.register("cooked_rice",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SAKE = ITEMS.register("sake",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> VINEGAR = ITEMS.register("vinegar",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SUSHI_RICE = ITEMS.register("sushi_rice",
            () -> new Item(new Item.Properties()));

    private ModItems() {
    }

    public static void init() {
    }
}
