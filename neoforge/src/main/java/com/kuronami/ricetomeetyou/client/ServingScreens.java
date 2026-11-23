package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModMenus;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT,
        bus = EventBusSubscriber.Bus.MOD)
public final class ServingScreens {

    private ServingScreens() {
    }

    @SubscribeEvent
    public static void register(RegisterMenuScreensEvent event) {
        if (ModMenus.menuType(com.kuronami.ricetomeetyou.serving.VesselCatalog.SUSHI_GETA) != null) {
            event.register(ModMenus.menuType(com.kuronami.ricetomeetyou.serving.VesselCatalog.SUSHI_GETA),
                    ServingVesselScreen::new);
        }
        if (ModMenus.menuType(com.kuronami.ricetomeetyou.serving.VesselCatalog.DONBURI) != null) {
            event.register(ModMenus.menuType(com.kuronami.ricetomeetyou.serving.VesselCatalog.DONBURI),
                    ServingVesselScreen::new);
        }
    }
}
