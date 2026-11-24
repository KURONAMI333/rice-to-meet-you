package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.network.WorkNetwork;

import net.fabricmc.api.ClientModInitializer;

public class RiceToMeetYouFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        WorkNetwork.registerClient();
    }
}
