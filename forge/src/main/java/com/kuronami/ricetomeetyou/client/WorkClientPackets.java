package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.network.WorkNetwork;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

//? if >=1.21.11 {
/*@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
*///?} else {
@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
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
