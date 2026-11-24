package com.kuronami.ricetomeetyou.mixin;

import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** 酔っ払い: vanilla 1.21.1 のカメラは z 回転を 0 で固定しているので、その値を揺らす。 */
@Mixin(Camera.class)
public abstract class FabricTipsyCameraMixin {

    @Redirect(method = "setRotation", at = @At(value = "INVOKE",
            target = "Lorg/joml/Quaternionf;rotationYXZ(FFF)Lorg/joml/Quaternionf;"))
    private Quaternionf riceToMeetYouTipsySwaysView(Quaternionf rotation, float yRot, float xRot, float zRot) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.hasEffect(ModMobEffects.tipsy())) {
            double phase = (double) System.nanoTime() / 120_000_000.0D;
            zRot += (float) Math.sin(phase) * EffectRules.TIPSY_SHAKE_AMPLITUDE;
        }
        return rotation.rotationYXZ(yRot, xRot, zRot);
    }
}
