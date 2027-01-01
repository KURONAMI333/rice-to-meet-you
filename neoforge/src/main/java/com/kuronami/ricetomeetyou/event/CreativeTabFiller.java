package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.register.CreativeTabOrder.TabGroup;
import com.kuronami.ricetomeetyou.register.ModCreativeTab;

import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class CreativeTabFiller {

    private CreativeTabFiller() {
    }

    public static void buildContents(BuildCreativeModeTabContentsEvent event) {
        //? if >=26.1 {
        /*var key = event.getTabKey();
        if (key.equals(ModCreativeTab.MAIN_KEY)) {
            ModCreativeTab.forEachDisplayStack(TabGroup.MAIN, event.getParameters().holders(), event::accept);
        } else if (key.equals(ModCreativeTab.DISHES_KEY)) {
            ModCreativeTab.forEachDisplayStack(TabGroup.DISHES, event.getParameters().holders(), event::accept);
        } else if (key.equals(ModCreativeTab.INGREDIENTS_KEY)) {
            ModCreativeTab.forEachDisplayStack(TabGroup.INGREDIENTS, event.getParameters().holders(), event::accept);
        }
        *///?}
    }
}
