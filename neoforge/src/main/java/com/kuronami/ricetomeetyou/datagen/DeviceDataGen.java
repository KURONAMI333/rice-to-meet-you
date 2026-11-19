package com.kuronami.ricetomeetyou.datagen;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class DeviceDataGen {

    private DeviceDataGen() {
    }

    @SubscribeEvent
    static void gather(GatherDataEvent event) {
        if (event.includeServer()) {
            event.addProvider(new DeviceRecipeGen(
                    event.getGenerator().getPackOutput(), event.getLookupProvider()));
        }
    }
}
