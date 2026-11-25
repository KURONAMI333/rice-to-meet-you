package com.kuronami.ricetomeetyou.gametest;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(RiceToMeetYouGameTestMod.MOD_ID)
public class RiceToMeetYouGameTestMod {

    public static final String MOD_ID = "rice_to_meet_you_gametest";

    public RiceToMeetYouGameTestMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        GametestItems.register(bus);
    }
}
