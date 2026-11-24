package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.network.WorkNetwork;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

public class RiceToMeetYouFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricRenderLayers.register();
        WorkNetwork.registerClient();
        WorkNetwork.setClientStartHandler(SkillCheckClient::receiveStart);
        ServingScreens.register();
        KeyBindingHelper.registerKeyBinding(SkillCheckKeyMappings.SKILL_CHECK);
    }
}
