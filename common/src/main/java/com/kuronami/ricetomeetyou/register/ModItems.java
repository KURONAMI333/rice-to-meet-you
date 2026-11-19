package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

public final class ModItems {

    public static final RegistrationProvider<Item> ITEMS =
            RegistrationProvider.get(Registries.ITEM, RiceToMeetYou.MODID);

    private ModItems() {
    }

    public static void init() {
    }
}
