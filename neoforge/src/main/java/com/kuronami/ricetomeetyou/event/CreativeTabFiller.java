package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class CreativeTabFiller {

    private CreativeTabFiller() {
    }

    public static void buildContents(BuildCreativeModeTabContentsEvent event) {
        var key = event.getTabKey();
        if (key != CreativeModeTabs.INGREDIENTS && key != CreativeModeTabs.FOOD_AND_DRINKS
                && key != CreativeModeTabs.NATURAL_BLOCKS) {
            return;
        }
        for (CropData crop : ModCrops.ALL) {
            event.accept(ModCrops.seed(crop.id()).asItem().getDefaultInstance());
            event.accept(ModCrops.produce(crop.id()).asItem().getDefaultInstance());
        }
        event.accept(ModItems.ARAMANO.get().getDefaultInstance());
    }
}
