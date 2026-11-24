package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.register.ModMenus;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.world.inventory.MenuType;

public final class ServingScreens {

    private ServingScreens() {
    }

    public static void register() {
        for (VesselDefinition definition : VesselCatalog.ALL) {
            MenuType<ServingVesselMenu> type = ModMenus.menuType(definition);
            if (type != null) {
                MenuScreens.register(type, ServingVesselScreen::new);
            }
        }
    }
}
