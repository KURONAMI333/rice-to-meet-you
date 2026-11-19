package com.kuronami.ricetomeetyou;

import com.kuronami.ricetomeetyou.config.DevFastForwardConfig;
import com.kuronami.ricetomeetyou.config.FishConfig;
import com.kuronami.ricetomeetyou.config.SkillCheckConfig;
import com.kuronami.ricetomeetyou.fish.FishParams;
import com.kuronami.ricetomeetyou.loot.FishSizeLootModifier;
import com.kuronami.ricetomeetyou.event.CreativeTabFiller;
import com.kuronami.ricetomeetyou.event.WandererTrades;
import com.kuronami.ricetomeetyou.device.DeviceCapabilities;
import com.kuronami.ricetomeetyou.platform.ItemPortHandler;
import com.kuronami.ricetomeetyou.network.WorkNetwork;
import com.kuronami.ricetomeetyou.platform.registry.NeoForgeRegistrationProvider;
import com.kuronami.ricetomeetyou.register.ModBlockEntities;
import com.kuronami.ricetomeetyou.register.ModRegistries;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@Mod(RiceToMeetYou.MODID)
public class RiceToMeetYouNeoForge {

    public RiceToMeetYouNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        ModRegistries.init();
        try {
            Class.forName("com.kuronami.ricetomeetyou.slice.SliceRegistration")
                    .getMethod("register").invoke(null);
        } catch (ReflectiveOperationException ignored) {
        }
        com.kuronami.ricetomeetyou.register.NeoForgeMenus.register();
        NeoForgeRegistrationProvider.registerAll(modEventBus);
        modContainer.registerConfig(ModConfig.Type.CLIENT, SkillCheckConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, FishConfig.SPEC, "rice_to_meet_you-fish-server.toml");
        modContainer.registerConfig(ModConfig.Type.SERVER, DevFastForwardConfig.SPEC, "rice_to_meet_you-dev-server.toml");
        modEventBus.addListener(WorkNetwork::register);
        modEventBus.addListener(FishSizeLootModifier::register);
        modEventBus.addListener(CreativeTabFiller::buildContents);
        NeoForge.EVENT_BUS.addListener(WandererTrades::onWandererTrades);
        modEventBus.addListener(DeviceCapabilities::register);
        com.kuronami.ricetomeetyou.device.WaitTime.setConfiguredMultiplier(
                () -> DevFastForwardConfig.SPEC.isLoaded() ? DevFastForwardConfig.fermentMultiplier() : 1.0D);
        FishParams.set(FishConfig::params);
        modEventBus.addListener(this::registerCapabilities);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.FOOD_STORAGE.get(),
                (blockEntity, side) -> new ItemPortHandler(blockEntity.itemPort()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.TOOL_RACK.get(),
                (blockEntity, side) -> new ItemPortHandler(blockEntity.itemPort()));
    }
}
