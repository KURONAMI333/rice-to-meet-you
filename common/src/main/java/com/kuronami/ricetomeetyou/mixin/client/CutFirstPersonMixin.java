package com.kuronami.ricetomeetyou.mixin.client;

import com.kuronami.ricetomeetyou.client.CutFirstPersonRenderer;
import com.kuronami.ricetomeetyou.client.CutWorkState;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.1 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.item.ItemStack;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class CutFirstPersonMixin {

    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$cutFirstPerson(PlayerRenderState playerState,
            FirstPersonHandsAndItemsRenderState state, float partialTicks, float xRot,
            InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight,
            PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, CallbackInfo ci) {
        AvatarRenderState avatar = playerState.avatarRenderState;
        if (avatar == null || !CutWorkState.isWorking(avatar.id)) {
            return;
        }
        Minecraft invisibleCheck = Minecraft.getInstance();
        if (invisibleCheck.player != null && invisibleCheck.player.isInvisible()) {
            return;
        }
        HandWorkType workType = CutWorkState.workType(avatar.id);
        if (workType == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        boolean hasOffhand = minecraft.player != null && !minecraft.player.getOffhandItem().isEmpty();
        if (hasOffhand && hand == InteractionHand.OFF_HAND) {
            return;
        }
        ci.cancel();
        if (hand == InteractionHand.MAIN_HAND) {
            CutFirstPersonRenderer.renderModern(playerState, poseStack, collector, lightCoords,
                    partialTicks, state.mainHandItem, workType, hasOffhand);
        }
    }
}
*///?} else {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;

@Mixin(ItemInHandRenderer.class)
public abstract class CutFirstPersonMixin {

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void riceToMeetYou$cutFirstPerson(AbstractClientPlayer player, float partialTicks, float pitch,
            InteractionHand hand, float swingProgress, ItemStack stack, float equippedProgress,
            PoseStack poseStack, MultiBufferSource buffer, int combinedLight, CallbackInfo ci) {
        if (player == null || player.isInvisible() || !CutWorkState.isWorking(player.getId())) {
            return;
        }
        HandWorkType workType = CutWorkState.workType(player.getId());
        if (workType == null) {
            return;
        }
        boolean hasOffhand = !player.getOffhandItem().isEmpty();
        if (hasOffhand && hand == InteractionHand.OFF_HAND) {
            return;
        }
        ci.cancel();
        if (hand == InteractionHand.MAIN_HAND) {
            CutFirstPersonRenderer.renderLegacy(player, player.getMainHandItem(), poseStack, buffer,
                    combinedLight, workType, hasOffhand);
        }
    }
}
//?}
