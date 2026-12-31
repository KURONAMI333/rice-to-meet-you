package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.client.SkillCheckClient;
import com.kuronami.ricetomeetyou.client.SkillCheckKeyMappings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;

/**
 * 針の判定をキー押下の瞬間に行う。tick まで待つと針が 1 tick で約 16 度進み、
 * GREAT の幅（5.4 度）を跨いでしまう。NeoForge の InputEvent.Key と同じ時機に合わせる。
 *
 * <p>26.3 の keyPress は画面やキーバインドの処理で途中 return する経路があるため、
 * 最後の return だけを狙う TAIL ではなく RETURN（すべての return の手前）に挿す。
 * 画面を開いている間は SkillCheckClient.canOperate() が弾く。
 */
@Mixin(KeyboardHandler.class)
public abstract class SkillCheckKeyPressMixin {

    //? if >=26.3 {
    /*@Inject(method = "keyPress", at = @At("RETURN"))
    private void riceToMeetYou$judgeOnKeyPress(long window, int action,
            net.minecraft.client.input.KeyEvent event, CallbackInfo ci) {
        if (action != InputConstants.PRESS) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        boolean isJumpKey = minecraft.options != null && minecraft.options.keyJump.matches(event);
        if (!SkillCheckKeyMappings.SKILL_CHECK.matches(event)
                && event.key() != InputConstants.KEY_SPACE
                && !isJumpKey) {
            return;
        }
        SkillCheckClient.onRawKeyPress();
    }
    *///?} else {
    @Inject(method = "keyPress", at = @At("RETURN"))
    private void riceToMeetYou$judgeOnKeyPress(long window, int key, int scancode, int action, int modifiers,
            CallbackInfo ci) {
        if (action != org.lwjgl.glfw.GLFW.GLFW_PRESS) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        boolean isJumpKey = minecraft.options != null && minecraft.options.keyJump.matches(key, scancode);
        if (!SkillCheckKeyMappings.SKILL_CHECK.matches(key, scancode)
                && key != org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE
                && !isJumpKey) {
            return;
        }
        SkillCheckClient.onRawKeyPress();
    }
    //?}
}
