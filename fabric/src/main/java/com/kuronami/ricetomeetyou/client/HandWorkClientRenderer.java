package com.kuronami.ricetomeetyou.client;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.work.HandWorkMotion;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Quaternionf;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

/** First-person arm and held-tool motion while a hand-work record is in progress. */
public final class HandWorkClientRenderer {

    private HandWorkClientRenderer() {
    }

    private static void rotate(PoseStack pose, Quaternionf rotation) {
        //? if >=1.21.11 {
        /*pose.rotate(rotation);
        *///?} else {
        pose.mulPose(rotation);
        //?}
    }

    static void applyFor(PoseStack pose, BlockPos pos) {
        if (!SkillCheckClient.isWorking() || !pos.equals(SkillCheckClient.workingPos())
                || SkillCheckClient.workingType() == HandWorkType.CUT) {
            return;
        }
        apply(pose);
    }

    /**
     * 0〜1 のブロック座標で描くモデル（器具を満たすモデル・placed の立体）用。
     * 手の動きの回転をモデルの中心下 (0.5, 0, 0.5) を軸に掛ける。原点（モデルの角）で回すと、
     * 寿司桶の MIX の spin で酢飯が桶の外へ公転していた。
     * CUT 中は魚・材料をまな板上で静止させ、包丁だけを動かす。
     */
    static void applyForModel(PoseStack pose, BlockPos pos) {
        if (!SkillCheckClient.isWorking() || !pos.equals(SkillCheckClient.workingPos())
                || SkillCheckClient.workingType() == HandWorkType.CUT) {
            return;
        }
        pose.translate(0.5D, 0.0D, 0.5D);
        apply(pose);
        pose.translate(-0.5D, 0.0D, -0.5D);
    }

    /** そのブロックで自分が作業中なら、その作業の種類。他人の作業と作業外は null。 */
    static HandWorkType workingTypeAt(BlockPos pos) {
        if (pos == null || !SkillCheckClient.isWorking() || !pos.equals(SkillCheckClient.workingPos())) {
            return null;
        }
        return SkillCheckClient.workingType();
    }

    /** 器具の中に置いた道具の姿勢。translate → pivot へ移動 → 回転 → pivot を戻す。 */
    static void applyDeviceTool(PoseStack pose, HandWorkType type, float progress) {
        DeviceToolMotion.Pose motion = DeviceToolMotion.pose(type, progress);
        pose.translate(motion.translateX(), motion.translateY(), motion.translateZ());
        pose.translate(motion.pivotX(), motion.pivotY(), motion.pivotZ());
        rotate(pose, Axis.XP.rotationDegrees(motion.pitchDeg()));
        rotate(pose, Axis.YP.rotationDegrees(motion.yawDeg()));
        rotate(pose, Axis.ZP.rotationDegrees(motion.rollDeg()));
        pose.translate(-motion.pivotX(), -motion.pivotY(), -motion.pivotZ());
    }

    public static void apply(PoseStack pose) {
        HandWorkType type = SkillCheckClient.workingType();
        if (type == null) {
            return;
        }
        if (type == HandWorkType.CUT) {
            return;
        }
        HandWorkMotion.Pose motion = HandWorkMotion.pose(type, SkillCheckClient.workProgress());
        pose.translate(0.0D, motion.lift(), motion.slide());
        rotate(pose, Axis.XP.rotationDegrees(motion.pitchDeg()));
        rotate(pose, Axis.YP.rotationDegrees(motion.yawDeg()));
        rotate(pose, Axis.ZP.rotationDegrees(motion.rollDeg()));
        rotate(pose, Axis.YP.rotationDegrees(motion.spinDeg()));
    }

    static final class ToolExtensions {

        private ToolExtensions() {
        }

    }
}
