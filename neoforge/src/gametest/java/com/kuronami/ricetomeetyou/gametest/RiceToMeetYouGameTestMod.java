package com.kuronami.ricetomeetyou.gametest;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(RiceToMeetYouGameTestMod.MOD_ID)
public class RiceToMeetYouGameTestMod {

    public static final String MOD_ID = "rice_to_meet_you_gametest";

    public RiceToMeetYouGameTestMod(IEventBus bus) {
        GametestItems.register(bus);
    }
}
