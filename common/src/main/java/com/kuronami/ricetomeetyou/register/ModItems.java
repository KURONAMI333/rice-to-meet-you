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

    public static final RegistryHolder<Item> TOOL_RACK =
            ITEMS.register("tool_rack", () -> new BlockItem(ModBlocks.TOOL_RACK.get(), new Item.Properties()));
    public static final RegistryHolder<Item> BASKET =
            ITEMS.register("basket", () -> new BlockItem(ModBlocks.BASKET.get(), new Item.Properties()));
    public static final RegistryHolder<Item> RICE_BIN =
            ITEMS.register("rice_bin", () -> new BlockItem(ModBlocks.RICE_BIN.get(), new Item.Properties()));
    public static final RegistryHolder<Item> JAR =
            ITEMS.register("jar", () -> new BlockItem(ModBlocks.JAR.get(), new Item.Properties()));
    public static final RegistryHolder<Item> FISH_BOX =
            ITEMS.register("fish_box", () -> new BlockItem(ModBlocks.FISH_BOX.get(), new Item.Properties()));
    public static final RegistryHolder<Item> HANGING =
            ITEMS.register("hanging", () -> new BlockItem(ModBlocks.HANGING.get(), new Item.Properties()));

    private ModItems() {
    }

    public static void init() {
    }
}
