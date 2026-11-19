package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID)
public final class WorkEvents {

    private WorkEvents() {
    }

    @SubscribeEvent
    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        WorkRecordManager.onDisconnect(event.getEntity().getUUID());
    }
}
