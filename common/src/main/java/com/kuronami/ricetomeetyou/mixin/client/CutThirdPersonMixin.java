package com.kuronami.ricetomeetyou.mixin.client;

import com.kuronami.ricetomeetyou.action.ActionRigDefinition;
import com.kuronami.ricetomeetyou.action.ActionRigEvaluator;
import com.kuronami.ricetomeetyou.action.HandWorkActionRigs;
import com.kuronami.ricetomeetyou.client.CutWorkState;
import com.kuronami.ricetomeetyou.work.HandWorkMotion;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.1 {
/*import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

@Mixin(PlayerModel.class)
public abstract class CutThirdPersonMixin {

    @Unique
    private float[] riceToMeetYou$savedAngles;

    @Inject(method = "setupAnim", at = @At("HEAD"))
    private void riceToMeetYou$restoreBeforeAnim(AvatarRenderState state, CallbackInfo ci) {
        if (this.riceToMeetYou$savedAngles != null) {
            CutThirdPersonMixin.restoreAngles((HumanoidModel<?>) (Object) this, this.riceToMeetYou$savedAngles, false);
            this.riceToMeetYou$savedAngles = null;
        }
    }

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void riceToMeetYou$cutThirdPerson(AvatarRenderState state, CallbackInfo ci) {
        if (!CutWorkState.isWorking(state.id)) {
            return;
        }
        HandWorkType workType = CutWorkState.workType(state.id);
        if (workType == null) {
            return;
        }
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        this.riceToMeetYou$savedAngles = CutThirdPersonMixin.snapshotAngles(model);
        boolean hasOffhand = CutThirdPersonMixin.hasOffhandEntity(state.id);
        CutThirdPersonMixin.applyWorkPose(model, state.id, workType, hasOffhand, false);
    }
*///?} else {
import net.minecraft.client.model.PlayerModel;

@Mixin(PlayerModel.class)
public abstract class CutThirdPersonMixin {

    @Unique
    private float[] riceToMeetYou$savedAngles;

    @Inject(method = "setupAnim", at = @At("HEAD"))
    private void riceToMeetYou$restoreBeforeAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
                                                  float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (this.riceToMeetYou$savedAngles != null) {
            CutThirdPersonMixin.restoreAngles((HumanoidModel<?>) (Object) this, this.riceToMeetYou$savedAngles, true);
            this.riceToMeetYou$savedAngles = null;
        }
    }

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void riceToMeetYou$cutThirdPerson(LivingEntity entity, float limbSwing, float limbSwingAmount,
                                              float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        int entityId = entity.getId();
        if (!CutWorkState.isWorking(entityId)) {
            return;
        }
        HandWorkType workType = CutWorkState.workType(entityId);
        if (workType == null) {
            return;
        }
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        this.riceToMeetYou$savedAngles = CutThirdPersonMixin.snapshotAngles(model);
        boolean hasOffhand = !entity.getOffhandItem().isEmpty();
        CutThirdPersonMixin.applyWorkPose(model, entityId, workType, hasOffhand, true);
    }
//?}

    @Unique
    private static boolean hasOffhandEntity(int entityId) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null
                && minecraft.level.getEntity(entityId) instanceof LivingEntity living
                && !living.getOffhandItem().isEmpty();
    }

    @Unique
    private static float[] snapshotAngles(HumanoidModel<?> model) {
        return new float[]{
                model.rightArm.xRot, model.rightArm.yRot, model.rightArm.zRot,
                model.leftArm.xRot, model.leftArm.yRot, model.leftArm.zRot,
                model.body.yRot
        };
    }

    @Unique
    private static void restoreAngles(HumanoidModel<?> model, float[] saved, boolean copySleeves) {
        model.rightArm.xRot = saved[0];
        model.rightArm.yRot = saved[1];
        model.rightArm.zRot = saved[2];
        model.leftArm.xRot = saved[3];
        model.leftArm.yRot = saved[4];
        model.leftArm.zRot = saved[5];
        model.body.yRot = saved[6];
        if (copySleeves) {
            syncLegacySleeves(model);
        }
    }

    @Unique
    private static void applyWorkPose(HumanoidModel<?> model, int entityId, HandWorkType workType,
                                      boolean hasOffhand, boolean copySleeves) {
        ActionRigDefinition rig = HandWorkActionRigs.get(workType);
        String clipName = CutWorkState.activeClipName(entityId);
        float t = CutWorkState.activeClipTimeSeconds(entityId);
        ActionRigDefinition.Clip clip = rig.clip(clipName);
        if (clip != null && clip.tracks().containsKey("third_person_right_arm")) {
            ActionRigEvaluator.EvaluatedTrackDelta right = ActionRigEvaluator.evaluateThirdPersonTrack(
                    rig, clipName, "third_person_right_arm", t);
            model.rightArm.xRot = (float) Math.toRadians(right.rx());
            model.rightArm.yRot = (float) Math.toRadians(right.ry());
            model.rightArm.zRot = (float) Math.toRadians(right.rz());
            if (!hasOffhand && clip.tracks().containsKey("third_person_left_arm")) {
                ActionRigEvaluator.EvaluatedTrackDelta left = ActionRigEvaluator.evaluateThirdPersonTrack(
                        rig, clipName, "third_person_left_arm", t);
                model.leftArm.xRot = (float) Math.toRadians(left.rx());
                model.leftArm.yRot = (float) Math.toRadians(left.ry());
                model.leftArm.zRot = (float) Math.toRadians(left.rz());
            }
            if (clip.tracks().containsKey("third_person_body_yaw")) {
                ActionRigEvaluator.EvaluatedTrackDelta bodyYaw = ActionRigEvaluator.evaluateThirdPersonTrack(
                        rig, clipName, "third_person_body_yaw", t);
                model.body.yRot = (float) Math.toRadians(bodyYaw.ry());
            }
        } else {
            applyMotionFallback(model, workType, t, "beat_snap".equals(clipName), hasOffhand);
        }
        if (copySleeves) {
            syncLegacySleeves(model);
        }
    }

    @Unique
    private static void applyMotionFallback(HumanoidModel<?> model, HandWorkType workType, float t,
                                            boolean beatSnap, boolean hasOffhand) {
        float progress = (t % 2.4F) / 2.4F;
        HandWorkMotion.Pose pose = HandWorkMotion.pose(workType, progress);
        float snapBoost = beatSnap ? -0.18F : 0.0F;
        switch (workType) {
            case GRIP -> {
                model.rightArm.xRot = -0.95F + (float) Math.toRadians(pose.pitchDeg() * 0.5F) + snapBoost;
                model.rightArm.yRot = -0.28F;
                model.rightArm.zRot = (float) Math.toRadians(pose.rollDeg());
                if (!hasOffhand) {
                    model.leftArm.xRot = -0.95F + (float) Math.toRadians(pose.pitchDeg() * 0.5F) + snapBoost;
                    model.leftArm.yRot = 0.28F;
                    model.leftArm.zRot = -(float) Math.toRadians(pose.rollDeg());
                }
            }
            case TURN -> {
                model.rightArm.xRot = -0.90F + (float) Math.toRadians(pose.pitchDeg()) + snapBoost;
                model.rightArm.yRot = -0.22F;
                model.rightArm.zRot = (float) Math.toRadians(pose.rollDeg() * 0.6F);
                if (!hasOffhand) {
                    model.leftArm.xRot = -0.65F;
                    model.leftArm.yRot = 0.22F;
                    model.leftArm.zRot = 0.0F;
                }
            }
            case LIFT -> {
                float liftRad = pose.lift() * 1.8F;
                model.rightArm.xRot = -0.95F - liftRad + (float) Math.toRadians(pose.pitchDeg() * 0.6F) + snapBoost;
                model.rightArm.yRot = -0.20F;
                model.rightArm.zRot = 0.0F;
                if (!hasOffhand) {
                    model.leftArm.xRot = -0.95F - liftRad + (float) Math.toRadians(pose.pitchDeg() * 0.6F) + snapBoost;
                    model.leftArm.yRot = 0.20F;
                    model.leftArm.zRot = 0.0F;
                }
            }
            case MIX -> {
                float swirl = (float) Math.sin(t * 10.0D) * 0.14F;
                model.rightArm.xRot = -0.90F + (float) Math.toRadians(pose.pitchDeg() * 0.6F) + snapBoost;
                model.rightArm.yRot = -0.24F + swirl;
                model.rightArm.zRot = 0.0F;
                if (!hasOffhand) {
                    model.leftArm.xRot = -0.75F;
                    model.leftArm.yRot = 0.26F;
                    model.leftArm.zRot = 0.0F;
                }
            }
            case SPIN -> {
                float phase = t * 8.0F;
                model.rightArm.xRot = -0.95F + (float) Math.sin(phase) * 0.18F + snapBoost;
                model.rightArm.yRot = -0.22F + (float) Math.cos(phase) * 0.15F;
                model.rightArm.zRot = 0.0F;
                if (!hasOffhand) {
                    model.leftArm.xRot = -0.72F;
                    model.leftArm.yRot = 0.20F;
                    model.leftArm.zRot = 0.0F;
                }
            }
            case POUND -> {
                float strike = (float) Math.toRadians(pose.pitchDeg() * 1.4F);
                model.rightArm.xRot = -0.95F + strike + snapBoost;
                model.rightArm.yRot = -0.22F;
                model.rightArm.zRot = 0.0F;
                if (!hasOffhand) {
                    model.leftArm.xRot = -0.95F + strike + snapBoost;
                    model.leftArm.yRot = 0.22F;
                    model.leftArm.zRot = 0.0F;
                }
            }
            default -> {
            }
        }
    }

    //? if <26.1 {
    @Unique
    private static void syncLegacySleeves(HumanoidModel<?> model) {
        if (model instanceof PlayerModel<?> playerModel) {
            playerModel.rightSleeve.copyFrom(model.rightArm);
            playerModel.leftSleeve.copyFrom(model.leftArm);
        }
    }
    //?} else {
    /*@Unique
    private static void syncLegacySleeves(HumanoidModel<?> model) {
    }
    *///?}
}
