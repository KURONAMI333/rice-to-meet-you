package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.network.WorkNetwork;


public final class WorkClientPackets {

    private WorkClientPackets() {
    }
    public static void setup() {
        WorkNetwork.setClientStartHandler(SkillCheckClient::receiveStart);
        WorkNetwork.setClientPoseSyncHandler(
                payload -> CutWorkState.setRemote(payload.entityId(), payload.active(), payload.work()));
    }
}
