package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.network.WorkNetwork;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

public class RiceToMeetYouFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricRenderLayers.register();
        DeviceRenderers.register();
        EffectParticleProviders.register();
        FishRenderers.registerLayers();
        FishRenderers.register();
        FishTankRenderers.register();
        GoggleOverlay.register();
        OrderSheetProperties.setup();
        PrepTableRenderers.register();
        SeatRenderers.register();
        SquidRenderers.registerLayers();
        SquidRenderers.register();
        StorageRenderers.register();
        VesselRenderers.register();
        VesselRenderers.registerPlacedModels();
        WagyuRenderer.register();
        DishTooltipEvents.register();
        WorkClientPackets.setup();
        ServingScreens.register();
        SkillCheckClient.registerInput();
        KeyBindingHelper.registerKeyBinding(SkillCheckKeyMappings.SKILL_CHECK);
        ClientTickEvents.END_CLIENT_TICK.register(client -> SkillCheckClient.onClientTick());
        WorkNetwork.registerClient();
    }
}
