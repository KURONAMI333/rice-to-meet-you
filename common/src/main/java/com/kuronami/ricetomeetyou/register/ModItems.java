package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class ModItems {

    public static final RegistrationProvider<Item> ITEMS =
            RegistrationProvider.get(Registries.ITEM, RiceToMeetYou.MODID);

    public static final RegistryHolder<Item> PREP_TABLE_ITEM = ITEMS.register("prep_table",
            () -> new BlockItem(ModBlocks.PREP_TABLE.get(), new Item.Properties()));
    public static final RegistryHolder<Item> KNIFE = ITEMS.register("knife",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryHolder<Item> SALMON_FILLET = ITEMS.register("salmon_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> PUFFERFISH_FILLET = ITEMS.register("pufferfish_fillet",
            () -> new Item(new Item.Properties()));

    private ModItems() {
    }

    public static void init() {
    }
}
