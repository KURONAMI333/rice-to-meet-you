package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.register.ModMenus;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

//? if >=26.4 {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
*///?} else {
import net.minecraft.client.gui.screens.MenuScreens;
//?}
import net.minecraft.world.inventory.MenuType;

public final class ServingScreens {

    private ServingScreens() {
    }

    public static void register() {
        for (VesselDefinition definition : VesselCatalog.ALL) {
            MenuType<ServingVesselMenu> type = ModMenus.menuType(definition);
            if (type != null) {
                //? if >=26.4 {
                /*MenuScreens.ScreenConstructor<ServingVesselMenu, ServingVesselScreen> constructor =
                        new MenuScreens.ScreenConstructor<>() {
                            @Override
                            public ServingVesselScreen create(ServingVesselMenu menu,
                                    net.minecraft.world.entity.player.Inventory inv,
                                    net.minecraft.network.chat.Component title) {
                                return new ServingVesselScreen(menu, inv, title);
                            }
                        };
                Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                        ResourceKey.create(ClientRegistries.MENU_SCREEN,
                                java.util.Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type))),
                        constructor);
                *///?} else {
                MenuScreens.register(type, ServingVesselScreen::new);
                //?}
            }
        }
    }
}
