package com.kuronami.ricetomeetyou.client;

import org.lwjgl.glfw.GLFW;

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.client.KeyMapping;

public final class SkillCheckKeyMappings {

    public static final KeyMapping SKILL_CHECK = new KeyMapping(
            "key.rice_to_meet_you.skill_check",
            GLFW.GLFW_KEY_SPACE,
            "key.categories.rice_to_meet_you");

    private SkillCheckKeyMappings() {
    }

}
