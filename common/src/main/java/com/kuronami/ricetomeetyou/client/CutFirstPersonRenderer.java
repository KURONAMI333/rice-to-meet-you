package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.action.ActionRigDefinition;
import com.kuronami.ricetomeetyou.action.ActionRigEvaluator;
import com.kuronami.ricetomeetyou.action.HandWorkActionRigs;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

//? if >=26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
*///?} else {
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
//?}

/**
 * 実スキンの両手を全 7 所作リグ（mc_fp_v1）どおりに一人称描画する。
 * CUT の {@link #mountKnife} は承認済みの腕ローカル配置をそのまま温存する。
 */
public final class CutFirstPersonRenderer {

    private static final float ARM_ALIGN_X_ABS = 0.3125F;
    private static final float ARM_ALIGN_Y = -0.48F;

    private CutFirstPersonRenderer() {
    }

    //? if >=26.1 {
    /*public static void renderModern(PlayerRenderState playerState, PoseStack poseStack,
            SubmitNodeCollector collector, int lightCoords, float partialTicks, ItemStack knife) {
        renderModern(playerState, poseStack, collector, lightCoords, partialTicks, knife, HandWorkType.CUT, false);
    }

    public static void renderModern(PlayerRenderState playerState, PoseStack poseStack,
            SubmitNodeCollector collector, int lightCoords, float partialTicks, ItemStack heldItem,
            HandWorkType workType, boolean singleArm) {
        AvatarRenderState avatar = playerState.avatarRenderState;
        if (avatar == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        AvatarRenderer<?> renderer = minecraft.getEntityRenderDispatcher().getRenderer(avatar);
        Identifier skinTexture = avatar.skin.body().texturePath();
        ItemStackRenderState toolState = new ItemStackRenderState();
        ItemStack effectiveItem = showsRightHandTool(workType) ? heldItem : ItemStack.EMPTY;
        if (!effectiveItem.isEmpty()) {
            minecraft.getItemModelResolver().updateForTopItem(toolState, effectiveItem, ItemDisplayContext.NONE,
                    null, null, 0);
        }
        String clip = CutWorkState.activeClipName(avatar.id);
        float clipTime = CutWorkState.activeClipTimeSeconds(avatar.id);
        ActionRigDefinition rig = HandWorkActionRigs.get(workType);
        if (!singleArm) {
            ActionRigEvaluator.EvaluatedArmPose left = ActionRigEvaluator.evaluateArmPose(rig, false, clip, clipTime);
            renderSingleModern(poseStack, collector, renderer, skinTexture, avatar, toolState, false,
                    workType, rig, left, lightCoords);
        }
        ActionRigEvaluator.EvaluatedArmPose right = ActionRigEvaluator.evaluateArmPose(rig, true, clip, clipTime);
        renderSingleModern(poseStack, collector, renderer, skinTexture, avatar, toolState, true,
                workType, rig, right, lightCoords);
    }

    private static void renderSingleModern(PoseStack poseStack, SubmitNodeCollector collector,
            AvatarRenderer<?> renderer, Identifier skinTexture, AvatarRenderState avatar,
            ItemStackRenderState toolState, boolean isRight, HandWorkType workType, ActionRigDefinition rig,
            ActionRigEvaluator.EvaluatedArmPose pose, int lightCoords) {
        poseStack.pushPose();
        applyRig(poseStack, pose);
        poseStack.pushPose();
        poseStack.translate(isRight ? ARM_ALIGN_X_ABS : -ARM_ALIGN_X_ABS, ARM_ALIGN_Y, 0.0F);
        poseStack.scale(1.0F, pose.armLenScale(), 1.0F);
        drawModernArm(poseStack, collector, renderer, skinTexture, avatar, isRight, lightCoords);
        poseStack.popPose();
        if (isRight && !toolState.isEmpty()) {
            poseStack.pushPose();
            boolean slim = "SLIM".equalsIgnoreCase(String.valueOf(avatar.skin.model()));
            mountTool(poseStack, workType, rig, pose, slim);
            toolState.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
    *///?} else {
    public static void renderLegacy(AbstractClientPlayer player, ItemStack knife, PoseStack poseStack,
            MultiBufferSource buffers, int packedLight) {
        renderLegacy(player, knife, poseStack, buffers, packedLight, HandWorkType.CUT, false);
    }

    public static void renderLegacy(AbstractClientPlayer player, ItemStack heldItem, PoseStack poseStack,
            MultiBufferSource buffers, int packedLight, HandWorkType workType, boolean singleArm) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer)) {
            return;
        }
        ItemStack effectiveItem = showsRightHandTool(workType) ? heldItem : ItemStack.EMPTY;
        String clip = CutWorkState.activeClipName(player.getId());
        float clipTime = CutWorkState.activeClipTimeSeconds(player.getId());
        ActionRigDefinition rig = HandWorkActionRigs.get(workType);
        if (!singleArm) {
            ActionRigEvaluator.EvaluatedArmPose left = ActionRigEvaluator.evaluateArmPose(rig, false, clip, clipTime);
            renderSingleLegacy(poseStack, buffers, renderer, player, effectiveItem, false, workType, rig, left, packedLight);
        }
        ActionRigEvaluator.EvaluatedArmPose right = ActionRigEvaluator.evaluateArmPose(rig, true, clip, clipTime);
        renderSingleLegacy(poseStack, buffers, renderer, player, effectiveItem, true, workType, rig, right, packedLight);
    }

    private static void renderSingleLegacy(PoseStack poseStack, MultiBufferSource buffers,
            PlayerRenderer renderer, AbstractClientPlayer player, ItemStack heldItem,
            boolean isRight, HandWorkType workType, ActionRigDefinition rig,
            ActionRigEvaluator.EvaluatedArmPose pose, int packedLight) {
        poseStack.pushPose();
        applyRig(poseStack, pose);
        poseStack.pushPose();
        poseStack.translate(isRight ? ARM_ALIGN_X_ABS : -ARM_ALIGN_X_ABS, ARM_ALIGN_Y, 0.0F);
        poseStack.scale(1.0F, pose.armLenScale(), 1.0F);
        if (isRight) {
            renderer.renderRightHand(poseStack, buffers, packedLight, player);
        } else {
            renderer.renderLeftHand(poseStack, buffers, packedLight, player);
        }
        poseStack.popPose();
        if (isRight && !heldItem.isEmpty()) {
            poseStack.pushPose();
            mountTool(poseStack, workType, rig, pose, isSlimLegacy(player));
            Minecraft.getInstance().getItemRenderer().renderStatic(heldItem, ItemDisplayContext.NONE,
                    packedLight, OverlayTexture.NO_OVERLAY, poseStack, buffers, player.level(), 0);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
    //?}

    //? if >=26.4 {
    /*private static void drawModernArm(PoseStack poseStack, SubmitNodeCollector collector,
            AvatarRenderer<?> renderer, Identifier skinTexture, AvatarRenderState avatar,
            boolean isRight, int lightCoords) {
        if (isRight) {
            renderer.submitRightHand(poseStack, collector, lightCoords, skinTexture, avatar.showRightSleeve);
        } else {
            renderer.submitLeftHand(poseStack, collector, lightCoords, skinTexture, avatar.showLeftSleeve);
        }
    }
    *///?} else if >=26.1 {
    /*private static void drawModernArm(PoseStack poseStack, SubmitNodeCollector collector,
            AvatarRenderer<?> renderer, Identifier skinTexture, AvatarRenderState avatar,
            boolean isRight, int lightCoords) {
        if (isRight) {
            renderer.renderRightHand(poseStack, collector, lightCoords, skinTexture, avatar.showRightSleeve);
        } else {
            renderer.renderLeftHand(poseStack, collector, lightCoords, skinTexture, avatar.showLeftSleeve);
        }
    }
    *///?}

    private static boolean showsRightHandTool(HandWorkType workType) {
        return workType != HandWorkType.GRIP;
    }

    private static void applyRig(PoseStack poseStack, ActionRigEvaluator.EvaluatedArmPose pose) {
        poseStack.translate(pose.tx(), pose.ty(), pose.tz());
        rotateDeg(poseStack, Axis.YP, pose.ry());
        rotateDeg(poseStack, Axis.XP, pose.rx());
        rotateDeg(poseStack, Axis.ZP, pose.rz());
        poseStack.scale(pose.scale(), pose.scale(), pose.scale());
    }

    private static void mountTool(PoseStack poseStack, HandWorkType workType, ActionRigDefinition rig,
            ActionRigEvaluator.EvaluatedArmPose pose, boolean isSlim) {
        if (workType == HandWorkType.CUT) {
            mountKnife(poseStack, rig, pose, isSlim);
            return;
        }
        float armCenterX = isSlim ? -0.03125F : -0.0625F;
        float fistEndY = 0.75F * pose.armLenScale() - 0.48F;
        poseStack.translate(armCenterX, fistEndY + 0.14F, -0.04F);
        rotateDeg(poseStack, Axis.YP, 65.0F);
        float rollZ = switch (workType) {
            case LIFT -> 36.0F;
            case MIX -> 54.0F;
            default -> 45.0F;
        };
        rotateDeg(poseStack, Axis.ZP, rollZ);
        float s = workType == HandWorkType.MIX ? 0.80F : 0.86F;
        poseStack.scale(s, s, s);
    }

    private static void mountKnife(PoseStack poseStack, ActionRigDefinition rig,
            ActionRigEvaluator.EvaluatedArmPose pose, boolean isSlim) {
        // applyRig ローカル空間のまま配置（Yaw も Pitch も前腕軸 +Y と完全 0.0° 一致）。
        float armCenterX = isSlim ? -0.03125F : -0.0625F;
        float fistEndY = 0.75F * pose.armLenScale() - 0.48F;
        // 拳前端中央（やや掌側 z=-0.04）から刃方向(+Y)へ +0.26 送り、木柄を腕内部中央へ完全収容して垂直銀刃だけ拳の真ん前から伸ばす。
        poseStack.translate(armCenterX, fistEndY + 0.26F, -0.04F);
        float dy = pose.ty() - rig.anchor("right_arm").ty();
        float chopPitch = Math.max(-14.0F, Math.min(14.0F, dy * 70.0F));
        rotateDeg(poseStack, Axis.YP, 65.0F);
        rotateDeg(poseStack, Axis.ZP, 45.0F - chopPitch);
        poseStack.scale(0.92F, 0.92F, 0.92F);
    }

    private static void rotateDeg(PoseStack poseStack, Axis axis, float degrees) {
        //? if >=26.1 {
        /*poseStack.rotateDegrees(axis, degrees);
        *///?} else {
        poseStack.mulPose(axis.rotationDegrees(degrees));
        //?}
    }

    //? if >=1.21 && <26.1 {
    private static boolean isSlimLegacy(AbstractClientPlayer player) {
        return player.getSkin().model() == net.minecraft.client.resources.PlayerSkin.Model.SLIM;
    }
    //?} else if <1.21 {
    /*private static boolean isSlimLegacy(AbstractClientPlayer player) {
        return "slim".equals(player.getModelName());
    }
    *///?}
}
