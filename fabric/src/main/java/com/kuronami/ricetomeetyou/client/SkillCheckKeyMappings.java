package com.kuronami.ricetomeetyou.client;

//? if >=26.3 {
/*import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;
*///?} else {
import com.mojang.blaze3d.platform.InputConstants;
//?}

import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.minecraft.client.KeyMapping;

public final class SkillCheckKeyMappings {

    //? if >=26.3 {
    /*private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "rice_to_meet_you"));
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

}
