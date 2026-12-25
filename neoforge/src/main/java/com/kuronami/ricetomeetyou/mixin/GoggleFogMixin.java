package com.kuronami.ricetomeetyou.mixin;

import com.kuronami.ricetomeetyou.gather.DiveGearRules;
import com.kuronami.ricetomeetyou.register.ModItems;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;

/** 水上でない水中の視界距離を、磯メガネ装備時だけ少し伸ばす。 */
//? if >=26.1 {
/*@Mixin(net.minecraft.client.renderer.fog.environment.WaterFogEnvironment.class)
*///?} else {
@Mixin(net.minecraft.client.renderer.FogRenderer.class)
//?}
public abstract class GoggleFogMixin {

    //? if >=26.1 {
    /*@Inject(method = "setupFog", at = @At("TAIL"))
    private void riceToMeetYou$clearWaterFogWithGoggles(net.minecraft.client.renderer.fog.FogData fogData,
            Camera camera, net.minecraft.client.multiplayer.ClientLevel level, float renderDistance,
            net.minecraft.client.DeltaTracker deltaTracker, CallbackInfo ci) {
        if (camera.entity() instanceof LocalPlayer player
                && player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ISO_GOGGLES.get())
                && !player.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)
                && !player.hasEffect(net.minecraft.world.effect.MobEffects.DARKNESS)) {
            float boosted = DiveGearRules.gogglesWaterFogEnd(fogData.environmentalEnd, renderDistance);
            fogData.environmentalEnd = boosted;
            fogData.skyEnd = boosted;
            fogData.cloudEnd = boosted;
        }
    }
    *///?} else {
    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void riceToMeetYou$clearWaterFogWithGoggles(Camera camera,
            net.minecraft.client.renderer.FogRenderer.FogMode fogMode, float renderDistance,
            boolean thickFog, float partialTick, CallbackInfo ci) {
        if (camera.getFluidInCamera() != net.minecraft.world.level.material.FogType.WATER
                || !(camera.getEntity() instanceof LocalPlayer player)
                || !player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.ISO_GOGGLES.get())
                || player.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)
                || player.hasEffect(net.minecraft.world.effect.MobEffects.DARKNESS)) {
            return;
        }
        float current = com.mojang.blaze3d.systems.RenderSystem.getShaderFogEnd();
        float boosted = DiveGearRules.gogglesWaterFogEnd(current, renderDistance);
        if (boosted > current) {
            com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(boosted);
            if (boosted >= renderDistance) {
                com.mojang.blaze3d.systems.RenderSystem.setShaderFogShape(
                        com.mojang.blaze3d.shaders.FogShape.CYLINDER);
            }
        }
    }
    //?}
}
