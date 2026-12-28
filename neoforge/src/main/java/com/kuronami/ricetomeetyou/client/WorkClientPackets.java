package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.network.WorkNetwork;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

//? if >=1.21.11 {
/*@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
*///?} else {
@EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
//?}
public final class WorkClientPackets {

    private WorkClientPackets() {
    }

    @SubscribeEvent
    static void setup(FMLClientSetupEvent event) {
        WorkNetwork.setClientStartHandler(SkillCheckClient::receiveStart);
        WorkNetwork.setClientPoseSyncHandler(
                payload -> CutWorkState.setRemote(payload.entityId(), payload.active(), payload.work()));
    }
}
