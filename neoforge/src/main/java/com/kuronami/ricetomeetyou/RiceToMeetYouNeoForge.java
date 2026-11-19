package com.kuronami.ricetomeetyou;

import com.kuronami.ricetomeetyou.platform.registry.NeoForgeRegistrationProvider;
import com.kuronami.ricetomeetyou.register.ModRegistries;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(RiceToMeetYou.MODID)
public class RiceToMeetYouNeoForge {

    public RiceToMeetYouNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        ModRegistries.init();
        NeoForgeRegistrationProvider.registerAll(modEventBus);
    }
}
