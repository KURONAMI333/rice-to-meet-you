package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

@Mixin(Camera.class)
public abstract class TipsyCameraMixin {

    @ModifyVariable(method = "setRotation(FFF)V", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float riceToMeetYou$tipsySwaysView(float zRot) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.hasEffect(ModMobEffects.tipsy().get())) {
            double phase = (double) System.nanoTime() / 120_000_000.0D;
            return zRot + (float) Math.sin(phase) * EffectRules.TIPSY_SHAKE_AMPLITUDE;
        }
        return zRot;
    }
}
