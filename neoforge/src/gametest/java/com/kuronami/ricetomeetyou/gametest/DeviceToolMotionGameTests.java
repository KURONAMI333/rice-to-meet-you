package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.client.DeviceToolMotion;
import com.kuronami.ricetomeetyou.device.DeviceKind;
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
        // 4周期。fraction=0.62（progress=0.155）で最大 -38 度まで振り上げ、着地へ戻る
        near(helper, 0.0F, DeviceToolMotion.pose(HandWorkType.POUND, 0.0F).pitchDeg(), "pound start");
        near(helper, -38.0F, DeviceToolMotion.pose(HandWorkType.POUND, 0.155F).pitchDeg(), "pound peak");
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
        // 3周期。1周期の半ばで 2.0/16 浮いて 28 度起こし、周期の終わりで 0 に戻る。
        near(helper, 0.0D, DeviceToolMotion.pose(HandWorkType.TURN, 0.0F).translateY(), "turn start");
        // 1/4 周期（progress=1/12）：弧は 0.5 の位置、手首は +10 度、手前へ 0.6/16 すくう。
        DeviceToolMotion.Pose quarter = DeviceToolMotion.pose(HandWorkType.TURN, 1.0F / 12.0F);
        double quarterArc = Math.pow(0.5D, 0.85D);
        near(helper, 2.0D * SIXTEENTH * quarterArc, quarter.translateY(), "turn quarter lift");
        near(helper, 28.0F * (float) quarterArc, quarter.pitchDeg(), "turn quarter pitch");
        near(helper, 10.0F, quarter.rollDeg(), "turn quarter roll");
        near(helper, -0.6D * SIXTEENTH, quarter.translateZ(), "turn quarter scoop");
        DeviceToolMotion.Pose peak = DeviceToolMotion.pose(HandWorkType.TURN, 1.0F / 6.0F);
        near(helper, 2.0D * SIXTEENTH, peak.translateY(), "turn peak lift");
        near(helper, 28.0F, peak.pitchDeg(), "turn peak pitch");
        near(helper, 0.0F, peak.rollDeg(), "turn peak roll");
        near(helper, 0.0D, peak.translateZ(), "turn peak scoop");
        near(helper, 0.0D, DeviceToolMotion.pose(HandWorkType.TURN, 1.0F / 3.0F).translateY(), "turn back");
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
        // 3周期。湯切り2段振り上げ：前半で沈み、後半で2つの山を描いて2段に水気を切る。
        near(helper, 0.0D, DeviceToolMotion.pose(HandWorkType.LIFT, 0.0F).translateY(), "lift start");
        // 前半の山（fraction=0.16）で最も沈み、-LIFT_SINK=-1/16 になり傾きは 0。
        DeviceToolMotion.Pose sink = DeviceToolMotion.pose(HandWorkType.LIFT,
                0.16F / HandWorkMotion.LIFT_CYCLES);
        near(helper, -1.0D * SIXTEENTH, sink.translateY(), "lift sink bottom");
        near(helper, 0.0F, sink.pitchDeg(), "lift sink pitch");

        // 後半は2つの山（fraction 0.534 と 0.786、高さ 0.7804×LIFT_RISE）と、その間の谷
        // （fraction 0.66、0.58×LIFT_RISE）を持つ。
        for (double fraction : new double[]{0.534255D, 0.785745D}) {
            DeviceToolMotion.Pose peak = DeviceToolMotion.pose(HandWorkType.LIFT,
                    (float) (fraction / HandWorkMotion.LIFT_CYCLES));
            near(helper, 3.2D / 16.0D * 0.7804393D, peak.translateY(), "lift peak lift " + fraction);
            near(helper, -14.0F * 0.7804393F, peak.pitchDeg(), "lift peak pitch " + fraction);
        }
        DeviceToolMotion.Pose valley = DeviceToolMotion.pose(HandWorkType.LIFT,
                0.66F / HandWorkMotion.LIFT_CYCLES);
        near(helper, 3.2D / 16.0D * 0.58D, valley.translateY(), "lift valley between the two peaks");
        near(helper, -14.0F * 0.58F, valley.pitchDeg(), "lift valley pitch");

        // サンプル全体でも後半が 山→谷→山 の2山1谷であることを確かめる。
        int localMaxima = 0;
        int localMinima = 0;
        int samples = 300;
        double previous = Double.NaN;
        double previousPrevious = Double.NaN;
        for (int i = 0; i <= samples; i++) {
            double fraction = 0.32D + 0.68D * i / samples;
            double y = DeviceToolMotion.pose(HandWorkType.LIFT,
                    (float) (fraction / HandWorkMotion.LIFT_CYCLES)).translateY();
            if (!Double.isNaN(previous) && !Double.isNaN(previousPrevious)) {
                if (previous > previousPrevious && previous >= y && previous > 0.7D * 3.2D / 16.0D) {
                    localMaxima++;
                }
                if (previous < previousPrevious && previous <= y && previous < 0.65D * 3.2D / 16.0D) {
                    localMinima++;
                }
            }
            previousPrevious = previous;
            previous = y;
        }
        if (localMaxima != 2 || localMinima != 1) {
            helper.fail("lift must make two peaks and one valley in the second half (peaks="
                    + localMaxima + ", valleys=" + localMinima + ")");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cutChopsVerticallyWithoutHorizontalSlide(GameTestHelper helper) {
        // 6周期。包丁は横スライド(X)や前後ブレ(Z)をせず、上から縦に振り下ろす。
        DeviceToolMotion.Pose start = DeviceToolMotion.pose(HandWorkType.CUT, 0.0F);
        near(helper, 0.0D, start.translateX(), "cut start x");
        near(helper, 0.0D, start.translateY(), "cut start y");
        near(helper, 0.0D, start.translateZ(), "cut start z");
        DeviceToolMotion.Pose peak = DeviceToolMotion.pose(HandWorkType.CUT, 0.55F / 6.0F);
        near(helper, 8.0D * SIXTEENTH, peak.pivotX(), "cut pivot x centered");
        near(helper, 13.0D * SIXTEENTH, peak.pivotZ(), "cut pivot z at handle");
        near(helper, 0.0D, peak.translateX(), "cut peak x stays zero");
        near(helper, 3.5D * SIXTEENTH, peak.translateY(), "cut peak vertical raise");
        near(helper, 0.0D, peak.translateZ(), "cut peak z stays zero");
        near(helper, 18.0F, peak.pitchDeg(), "cut peak pitch");
        near(helper, 0.0F, peak.rollDeg(), "cut peak roll zero");
        DeviceToolMotion.Pose landed = DeviceToolMotion.pose(HandWorkType.CUT, 0.85F / 6.0F);
        near(helper, 0.0D, landed.translateY(), "cut landed y");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void spinTurnsOnlyTheMachineToolsAroundTheirAxis(GameTestHelper helper) {
        DeviceToolMotion.Pose kakigori = DeviceToolMotion.pose(DeviceKind.KAKIGORI_SHAVER, HandWorkType.SPIN, 0.25F);
        near(helper, 8.0D * SIXTEENTH, kakigori.pivotX(), "kakigori spin pivot x");
        near(helper, 14.0D * SIXTEENTH, kakigori.pivotY(), "kakigori spin pivot y");
        near(helper, 8.0D * SIXTEENTH, kakigori.pivotZ(), "kakigori spin pivot z");
        near(helper, 180.0F, kakigori.yawDeg(), "kakigori quarter turn");
        near(helper, 0.0F, kakigori.pitchDeg(), "kakigori spin pitch stays zero");
        near(helper, 0.0F, kakigori.rollDeg(), "kakigori spin roll stays zero");
        near(helper, 0.0D, kakigori.translateY(), "kakigori spin does not move vertically");

        DeviceToolMotion.Pose mill = DeviceToolMotion.pose(DeviceKind.STONE_MILL, HandWorkType.SPIN, 0.25F);
        near(helper, 8.0D * SIXTEENTH, mill.pivotX(), "stone mill spin pivot x");
        near(helper, 7.5D * SIXTEENTH, mill.pivotY(), "stone mill spin pivot y");
        near(helper, 8.0D * SIXTEENTH, mill.pivotZ(), "stone mill spin pivot z");
        near(helper, 180.0F, mill.yawDeg(), "stone mill quarter turn");
        near(helper, 720.0F, DeviceToolMotion.pose(DeviceKind.STONE_MILL, HandWorkType.SPIN, 1.0F).yawDeg(),
                "stone mill full spin cycles");
        near(helper, 720.0F, DeviceToolMotion.pose(DeviceKind.KAKIGORI_SHAVER, HandWorkType.SPIN, 1.0F).yawDeg(),
                "kakigori full spin cycles");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void spinOnOtherDevicesStaysAtRest(GameTestHelper helper) {
        for (DeviceKind kind : new DeviceKind[]{null, DeviceKind.MORTAR, DeviceKind.PAN, DeviceKind.SHIKOMI_DARU}) {
            for (float progress : new float[]{0.0F, 0.25F, 0.5F, 0.75F}) {
                DeviceToolMotion.Pose pose = DeviceToolMotion.pose(kind, HandWorkType.SPIN, progress);
                if (pose.translateX() != 0.0D || pose.translateY() != 0.0D || pose.translateZ() != 0.0D
                        || pose.pitchDeg() != 0.0F || pose.rollDeg() != 0.0F || pose.yawDeg() != 0.0F) {
                    helper.fail(kind + " spin at " + progress + " must not move");
                }
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void turnUsesPerDevicePivotsAndLiftHeights(GameTestHelper helper) {
        // 3周期。1/4 周期目（progress=1/12）の弧は 0.5、山（progress=1/6）で持ち上がり量いっぱいになる。
        near(helper, 3.25D * SIXTEENTH, DeviceToolMotion.pose(DeviceKind.PAN, HandWorkType.TURN, 0.0F).pivotY(),
                "pan turn pivot y");
        near(helper, 3.0D * SIXTEENTH, DeviceToolMotion.pose(DeviceKind.TAKOYAKI_PLATE, HandWorkType.TURN, 0.0F).pivotY(),
                "takoyaki turn pivot y");
        near(helper, 2.5D * SIXTEENTH, DeviceToolMotion.pose(DeviceKind.TAIYAKI_MOLD, HandWorkType.TURN, 0.0F).pivotY(),
                "taiyaki turn pivot y");
        near(helper, 7.0D * SIXTEENTH, DeviceToolMotion.pose(DeviceKind.GRILL, HandWorkType.TURN, 0.0F).pivotY(),
                "grill turn pivot y");
        near(helper, 6.75D * SIXTEENTH, DeviceToolMotion.pose(HandWorkType.TURN, 0.0F).pivotY(),
                "default turn pivot y");

        near(helper, 1.4D * SIXTEENTH, DeviceToolMotion.pose(DeviceKind.PAN, HandWorkType.TURN, 1.0F / 6.0F).translateY(),
                "pan turn peak lift");
        near(helper, 1.0D * SIXTEENTH, DeviceToolMotion.pose(DeviceKind.TAKOYAKI_PLATE, HandWorkType.TURN, 1.0F / 6.0F).translateY(),
                "takoyaki turn peak lift");
        near(helper, 1.2D * SIXTEENTH, DeviceToolMotion.pose(DeviceKind.TAIYAKI_MOLD, HandWorkType.TURN, 1.0F / 6.0F).translateY(),
                "taiyaki turn peak lift");
        near(helper, 1.8D * SIXTEENTH, DeviceToolMotion.pose(DeviceKind.GRILL, HandWorkType.TURN, 1.0F / 6.0F).translateY(),
                "grill turn peak lift");
        nearAngle(helper, 28.0F, DeviceToolMotion.pose(DeviceKind.PAN, HandWorkType.TURN, 1.0F / 6.0F).pitchDeg(),
                "pan turn peak pitch");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void liftUsesPerDeviceHandleHeights(GameTestHelper helper) {
        near(helper, 6.75D * SIXTEENTH, DeviceToolMotion.pose(DeviceKind.POT, HandWorkType.LIFT, 0.0F).pivotY(),
                "pot lift pivot y");
        near(helper, 7.75D * SIXTEENTH, DeviceToolMotion.pose(DeviceKind.FRYER, HandWorkType.LIFT, 0.0F).pivotY(),
                "fryer lift pivot y");
        near(helper, 7.0D * SIXTEENTH, DeviceToolMotion.pose(HandWorkType.LIFT, 0.0F).pivotY(),
                "default lift pivot y");
        near(helper, 14.0D * SIXTEENTH, DeviceToolMotion.pose(DeviceKind.POT, HandWorkType.LIFT, 0.0F).pivotZ(),
                "pot lift pivot z");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mixShallowsForTheSushiOke(GameTestHelper helper) {
        DeviceToolMotion.Pose oke = DeviceToolMotion.pose(DeviceKind.SUSHI_OKE, HandWorkType.MIX, 0.0F);
        near(helper, 4.25D * SIXTEENTH, oke.pivotY(), "sushi oke mix pivot y");
        near(helper, 2.2D * SIXTEENTH, oke.translateX(), "sushi oke mix radius");
        near(helper, 0.0D, oke.translateZ(), "sushi oke mix start z");

        DeviceToolMotion.Pose pot = DeviceToolMotion.pose(DeviceKind.POT, HandWorkType.MIX, 0.0F);
        near(helper, 8.0D * SIXTEENTH, pot.pivotY(), "default mix pivot y");
        near(helper, 3.0D * SIXTEENTH, pot.translateX(), "default mix radius");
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
                || HandWorkMotion.CUT_CYCLES != 6 || HandWorkMotion.SPIN_CYCLES != 2) {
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
