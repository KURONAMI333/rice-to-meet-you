package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.network.WorkNetwork;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
/*import com.kuronami.ricetomeetyou.recipeview.ClientRecipeSync;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
*///?}
//? if >=26.3 {
/*import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
*///?} else {
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//?}

public class RiceToMeetYouFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricRenderLayers.register();
        DeviceRenderers.register();
        EffectParticleProviders.register();
        FishRenderers.registerLayers();
        FishRenderers.register();
        ThrownHarpoonRenderers.registerLayers();
        ThrownHarpoonRenderers.register();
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
        com.kuronami.ricetomeetyou.device.DeviceLoopHook.setClientTick(MachineSoundPool::tickDevice);
        com.kuronami.ricetomeetyou.device.DeviceLoopHook.setRemoved(MachineSoundPool::stopDevice);
        ServingScreens.register();
        SkillCheckClient.registerInput();
        //? if >=26.3 {
        /*KeyMappingHelper.registerKeyMapping(SkillCheckKeyMappings.SKILL_CHECK);
        *///?} else {
        KeyBindingHelper.registerKeyBinding(SkillCheckKeyMappings.SKILL_CHECK);
        //?}
        ClientTickEvents.END_CLIENT_TICK.register(client -> SkillCheckClient.onClientTick());
        ClientTickEvents.END_CLIENT_TICK.register(client -> CookingWorkParticles.onClientTick());
        //? if >=26.1 {
        /*// レシピの同期は JEI の有無に依らず必要。JEI プラグイン側で登録すると JEI 無しで空のままになる
        ClientRecipeSynchronizedEvent.EVENT.register(
                (client, synced) -> ClientRecipeSync.set(synced.recipes().stream()
                        .filter(holder -> com.kuronami.ricetomeetyou.RiceToMeetYou.MODID.equals(
                                holder.id().identifier().getNamespace()))
                        .toList()));
        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> ClientRecipeSync.clear());
        *///?}
        //? if <1.21.11 {
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register(
                (stack, tintIndex) -> com.kuronami.ricetomeetyou.register.SpawnEggColors.tintFor(
                        stack.getItem(), tintIndex),
                com.kuronami.ricetomeetyou.register.SpawnEggColors.registeredItems().toArray(new net.minecraft.world.item.Item[0]));
        //?}
        // 羊毛で作る染め直せる家具（野点傘・座布団・無地のれん・屋台・ラーメンカウンター）の色づけ。
        //? if >=1.21.11 {
        /*net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(
                FurnitureTints.blockTintSources(), FurnitureTints.blocks());
        *///?} else {
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.BLOCK.register(
                FurnitureTints.blockColor(), FurnitureTints.blocks());
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register(
                FurnitureTints.itemColor(), FurnitureTints.items());
        //?}
        WorkNetwork.registerClient();
    }
}
