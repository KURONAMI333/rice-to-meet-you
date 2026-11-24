package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.world.item.CreativeModeTabs;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.BuildCreativeModeTabContentsEvent;

public final class CreativeTabFiller {

    private CreativeTabFiller() {
    }

    public static void buildContents(BuildCreativeModeTabContentsEvent event) {
        var key = event.getTabKey();
        if (key == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModItems.SEA_URCHIN.get().getDefaultInstance());
            event.accept(ModItems.SCALLOP.get().getDefaultInstance());
            event.accept(ModItems.CLAM.get().getDefaultInstance());
        }
        if (key == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.ISO_CHISEL.get().getDefaultInstance());
        }
        if (key != CreativeModeTabs.INGREDIENTS && key != CreativeModeTabs.FOOD_AND_DRINKS
                && key != CreativeModeTabs.NATURAL_BLOCKS) {
            return;
        }
        for (CropData crop : ModCrops.ALL) {
            event.accept(ModCrops.seed(crop.id()).asItem().getDefaultInstance());
            event.accept(ModCrops.produce(crop.id()).asItem().getDefaultInstance());
        }
        event.accept(ModItems.AMANORI.get().getDefaultInstance());
        event.accept(ModItems.WAKAME.get().getDefaultInstance());
        event.accept(ModItems.TENGUSA.get().getDefaultInstance());
    }
}
