package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.client.DeviceToolMotion;
import com.kuronami.ricetomeetyou.work.HandWorkMotion;
import com.kuronami.ricetomeetyou.work.HandWorkType;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 器具の中の道具の動き。数値が変わると見た目が変わるので、型ごとの代表値を固定する。 */
@GameTestHolder("rice_to_meet_you")
public class DeviceToolMotionGameTests {

    private static final double SIXTEENTH = 1.0D / 16.0D;

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poundRaisesToThirtyDegreesThenFallsBack(GameTestHelper helper) {
        // 4周期なので、進み 0.125 でちょうど半周期＝起こし切った姿勢
        near(helper, 0.0F, DeviceToolMotion.pose(HandWorkType.POUND, 0.0F).pitchDeg(), "pound start");
        near(helper, -30.0F, DeviceToolMotion.pose(HandWorkType.POUND, 0.125F).pitchDeg(), "pound half cycle");
        near(helper, 0.0F, DeviceToolMotion.pose(HandWorkType.POUND, 0.25F).pitchDeg(), "pound one cycle");
        near(helper, 0.0F, DeviceToolMotion.pose(HandWorkType.POUND, 0.5F).pitchDeg(), "pound half way");
        DeviceToolMotion.Pose pose = DeviceToolMotion.pose(HandWorkType.POUND, 0.0F);
        near(helper, 11.5D / 16.0D, pose.pivotY(), "pound pivot y");
        near(helper, 20.0D / 16.0D, pose.pivotZ(), "pound pivot z");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mixCirclesTheVesselCenterAndFacesTheTangent(GameTestHelper helper) {
        // 5周期。進み 0 で +x 側、1/4 で +z 側、1/2 で -x 側
        DeviceToolMotion.Pose start = DeviceToolMotion.pose(HandWorkType.MIX, 0.0F);
        near(helper, 3.0D * SIXTEENTH, start.translateX(), "mix start x");
        near(helper, 0.0D, start.translateZ(), "mix start z");
        near(helper, 0.0F, start.yawDeg(), "mix start yaw");

        DeviceToolMotion.Pose quarter = DeviceToolMotion.pose(HandWorkType.MIX, 0.25F);
        near(helper, 0.0D, quarter.translateX(), "mix quarter x");
        near(helper, 3.0D * SIXTEENTH, quarter.translateZ(), "mix quarter z");
        near(helper, -90.0F, quarter.yawDeg(), "mix quarter yaw");

        DeviceToolMotion.Pose half = DeviceToolMotion.pose(HandWorkType.MIX, 0.5F);
        near(helper, -3.0D * SIXTEENTH, half.translateX(), "mix half x");
        near(helper, 0.0D, half.translateZ(), "mix half z");
        nearAngle(helper, 180.0F, half.yawDeg(), "mix half yaw");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void turnLiftsAndRaisesTheChopstickTips(GameTestHelper helper) {
        // 3周期。1周期の半ばで 1.5/16 浮いて箸先を 25 度起こし、周期の終わりで 0 に戻る。
        // 箸は z に沿って寝ているので、roll（z 軸）では見えない。回すのは pitch（x 軸）だけ。
        near(helper, 0.0D, DeviceToolMotion.pose(HandWorkType.TURN, 0.0F).translateY(), "turn start");
        DeviceToolMotion.Pose peak = DeviceToolMotion.pose(HandWorkType.TURN, 1.0F / 6.0F);
        near(helper, 1.5D * SIXTEENTH, peak.translateY(), "turn peak lift");
        near(helper, 25.0F, peak.pitchDeg(), "turn peak pitch");
        near(helper, 0.0F, peak.rollDeg(), "turn peak roll");
        near(helper, 0.0D, DeviceToolMotion.pose(HandWorkType.TURN, 1.0F / 3.0F).translateY(), "turn back");
        DeviceToolMotion.Pose quarter = DeviceToolMotion.pose(HandWorkType.TURN, 0.25F);
        near(helper, 0.75D * SIXTEENTH, quarter.translateY(), "turn quarter lift");
        near(helper, 12.5F, quarter.pitchDeg(), "turn quarter pitch");
        for (int i = 0; i <= 60; i++) {
            DeviceToolMotion.Pose pose = DeviceToolMotion.pose(HandWorkType.TURN, i / 60.0F);
            if (pose.translateY() < -1.0E-9D || pose.pitchDeg() < -1.0E-5F) {
                helper.fail("turn must not dip below the rest pose at " + (i / 60.0F));
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void liftSinksInTheFirstHalfAndRisesInTheSecond(GameTestHelper helper) {
        // 3周期。1周期の 1/4 で 1/16 沈み、3/4 で 3/16 上がって -10 度傾く。
        near(helper, 0.0D, DeviceToolMotion.pose(HandWorkType.LIFT, 0.0F).translateY(), "lift start");
        DeviceToolMotion.Pose sunk = DeviceToolMotion.pose(HandWorkType.LIFT, 1.0F / 12.0F);
        near(helper, -1.0D * SIXTEENTH, sunk.translateY(), "lift sink");
        near(helper, 0.0F, sunk.pitchDeg(), "lift sink pitch");
        DeviceToolMotion.Pose risen = DeviceToolMotion.pose(HandWorkType.LIFT, 0.25F);
        near(helper, 3.0D * SIXTEENTH, risen.translateY(), "lift rise");
        near(helper, -10.0F, risen.pitchDeg(), "lift rise pitch");
        near(helper, 0.0D, DeviceToolMotion.pose(HandWorkType.LIFT, 0.5F).translateY(), "lift cycle end");
        // 撮影で使う 0.3 / 0.6 はどちらも持ち上がりの側（沈みの側に戻らない）
        if (DeviceToolMotion.pose(HandWorkType.LIFT, 0.3F).translateY() <= 0.0D
                || DeviceToolMotion.pose(HandWorkType.LIFT, 0.6F).translateY() <= 0.0D) {
            helper.fail("lift at 0.3 and 0.6 must be raised");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cutSlidesSidewaysAndPressesDown(GameTestHelper helper) {
        // 6周期なので、進み 1/24 が押し切った位置
        near(helper, 0.0D, DeviceToolMotion.pose(HandWorkType.CUT, 0.0F).translateX(), "cut start");
        DeviceToolMotion.Pose press = DeviceToolMotion.pose(HandWorkType.CUT, 1.0F / 24.0F);
        near(helper, 2.0D * SIXTEENTH, press.translateX(), "cut press x");
        near(helper, -0.5D * SIXTEENTH, press.translateY(), "cut press down");
        DeviceToolMotion.Pose back = DeviceToolMotion.pose(HandWorkType.CUT, 1.0F / 12.0F);
        near(helper, 0.0D, back.translateX(), "cut back x");
        near(helper, 0.0D, back.translateY(), "cut back down");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void typesWithoutAToolModelDoNotMove(GameTestHelper helper) {
        for (HandWorkType type : new HandWorkType[]{HandWorkType.GRIP, HandWorkType.SPIN}) {
            for (float progress : new float[]{0.0F, 0.25F, 0.5F, 0.75F}) {
                DeviceToolMotion.Pose pose = DeviceToolMotion.pose(type, progress);
                if (pose.translateX() != 0.0D || pose.translateY() != 0.0D || pose.translateZ() != 0.0D
                        || pose.pitchDeg() != 0.0F || pose.rollDeg() != 0.0F || pose.yawDeg() != 0.0F) {
                    helper.fail(type + " at " + progress + " must not move");
                }
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void progressIsClampedAndCyclesComeFromHandWork(GameTestHelper helper) {
        near(helper, DeviceToolMotion.pose(HandWorkType.POUND, 0.0F).pitchDeg(),
                DeviceToolMotion.pose(HandWorkType.POUND, -1.0F).pitchDeg(), "negative progress");
        near(helper, DeviceToolMotion.pose(HandWorkType.POUND, 0.5F).pitchDeg(),
                DeviceToolMotion.pose(HandWorkType.POUND, 3.0F).pitchDeg(), "progress over one");
        // 周期を手の動きと別に持つと見た目がずれるので、同じ定数を使っていることを確かめる
        if (HandWorkMotion.MIX_CYCLES != 5 || HandWorkMotion.POUND_CYCLES != 4
                || HandWorkMotion.TURN_CYCLES != 3 || HandWorkMotion.LIFT_CYCLES != 3
                || HandWorkMotion.CUT_CYCLES != 6) {
            helper.fail("hand work cycles changed without the tool motion");
        }
        helper.succeed();
    }

    private static void near(GameTestHelper helper, double expected, double actual, String label) {
        if (Math.abs(expected - actual) > 1.0E-5D) {
            helper.fail(label + " is " + actual + ", expected " + expected);
        }
    }

    /** Y 回転は 180 度と -180 度が同じ向きなので、浮動小数点の符号で落とさない。 */
    private static void nearAngle(GameTestHelper helper, double expected, double actual, String label) {
        double diff = Math.abs((expected - actual) % 360.0D);
        if (Math.min(diff, 360.0D - diff) > 1.0E-5D) {
            helper.fail(label + " is " + actual + ", expected " + expected);
        }
    }

    private static void near(GameTestHelper helper, float expected, float actual, String label) {
        near(helper, (double) expected, actual, label);
    }
}
