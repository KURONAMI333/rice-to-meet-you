package com.kuronami.ricetomeetyou.client;

//? if >=26.3 {
/*import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;
*///?} else {
import com.mojang.blaze3d.platform.InputConstants;
//?}

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraft.client.KeyMapping;

//? if >=1.21.11 {
/*@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
*///?} else {
@Mod.EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
//?}
public final class SkillCheckKeyMappings {

    //? if >=26.3 {
    /*private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "rice_to_meet_you"));
    *///?}

    public static final KeyMapping SKILL_CHECK = new KeyMapping(
            "key.rice_to_meet_you.skill_check",
            //? if >=26.3 {
            /*InputConstants.UNKNOWN.getValue(), CATEGORY);
            *///?} else {
            InputConstants.UNKNOWN.getValue(),
            "key.categories.rice_to_meet_you");
            //?}

    private SkillCheckKeyMappings() {
    }

    @SubscribeEvent
    static void onRegister(RegisterKeyMappingsEvent event) {
        //? if >=26.3 {
        /*event.registerCategory(CATEGORY);
        *///?}
        event.register(SKILL_CHECK);
    }
}
