package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.register.ModCreativeTab;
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
        //? if >=1.21.2 {
        if (key.equals(ModCreativeTab.MAIN_KEY)) {
            ModCreativeTab.forEachDisplayStack(event.getParameters().holders(), event::accept);
        }
        //?}
        if (key.equals(CreativeModeTabs.NATURAL_BLOCKS)) {
            for (CropData crop : ModCrops.ALL) {
                event.accept(ModCrops.seed(crop.id()).asItem().getDefaultInstance());
            }
            event.accept(ModItems.AMANORI.get().getDefaultInstance());
            event.accept(ModItems.WAKAME.get().getDefaultInstance());
            event.accept(ModItems.TENGUSA.get().getDefaultInstance());
            event.accept(ModItems.SEA_URCHIN.get().getDefaultInstance());
            event.accept(ModItems.SCALLOP.get().getDefaultInstance());
            event.accept(ModItems.CLAM.get().getDefaultInstance());
        } else if (key.equals(CreativeModeTabs.FOOD_AND_DRINKS)) {
            for (CropData crop : ModCrops.ALL) {
                event.accept(ModCrops.produce(crop.id()).asItem().getDefaultInstance());
            }
        }
    }
}
