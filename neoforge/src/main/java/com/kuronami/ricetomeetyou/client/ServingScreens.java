package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModMenus;
import com.kuronami.ricetomeetyou.serving.ServingVesselMenu;
import com.kuronami.ricetomeetyou.serving.VesselCatalog;
import com.kuronami.ricetomeetyou.serving.VesselDefinition;

import net.minecraft.world.inventory.MenuType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
//? if <26.4 {
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
//?}

//? if >=1.21.11 {
/*@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
*///?} else {
@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD)
//?}
public final class ServingScreens {

    private ServingScreens() {
    }

    //? if >=26.4 {
    /*public static void register() {
        for (VesselDefinition definition : VesselCatalog.ALL) {
            var holder = ModMenus.menuHolder(definition);
            if (holder != null) {
                NeoForgeClientRegistrar.menuScreen(holder,
                        new net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<ServingVesselMenu, ServingVesselScreen>() {
                            @Override
                            public ServingVesselScreen create(ServingVesselMenu menu,
                                    net.minecraft.world.entity.player.Inventory inv,
                                    net.minecraft.network.chat.Component title) {
                                return new ServingVesselScreen(menu, inv, title);
                            }
                        });
            }
        }
    }
    *///?} else {
    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event) {
        for (VesselDefinition definition : VesselCatalog.ALL) {
            MenuType<ServingVesselMenu> type = ModMenus.menuType(definition);
            if (type != null) {
                event.register(type, ServingVesselScreen::new);
            }
        }
    }
    //?}
}
