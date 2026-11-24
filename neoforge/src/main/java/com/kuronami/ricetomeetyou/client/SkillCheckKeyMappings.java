package com.kuronami.ricetomeetyou.client;

//? if >=26.3 {
/*import com.mojang.blaze3d.platform.InputConstants;
*///?} else {
import org.lwjgl.glfw.GLFW;
//?}

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.minecraft.client.KeyMapping;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SkillCheckKeyMappings {

    public static final KeyMapping SKILL_CHECK = new KeyMapping(
            "key.rice_to_meet_you.skill_check",
            //? if >=26.3 {
            /*InputConstants.KEY_SPACE,
            *///?} else {
            GLFW.GLFW_KEY_SPACE,
            //?}
            "key.categories.rice_to_meet_you");

    private SkillCheckKeyMappings() {
    }

    @SubscribeEvent
    static void onRegister(RegisterKeyMappingsEvent event) {
        event.register(SKILL_CHECK);
    }
}
