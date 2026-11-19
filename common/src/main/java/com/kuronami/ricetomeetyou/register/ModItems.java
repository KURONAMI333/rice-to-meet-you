package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

public final class ModItems {

    public static final RegistrationProvider<Item> ITEMS =
            RegistrationProvider.get(Registries.ITEM, RiceToMeetYou.MODID);

    public static final RegistryHolder<Item> AMANORI =
            ITEMS.register("amanori", () -> new Item(new Item.Properties()));

    private ModItems() {
    }

    public static void init() {
        for (CropData crop : ModCrops.ALL) {
            RegistryHolder<Item> seed =
                    ITEMS.register(crop.seedId(), () -> new Item(new Item.Properties()));
            RegistryHolder<Item> produce =
                    ITEMS.register(crop.produceId(), () -> new Item(new Item.Properties()));
            ModCrops.SEEDS.put(crop.id(), seed);
            ModCrops.PRODUCE.put(crop.id(), produce);
        }
    }
}
