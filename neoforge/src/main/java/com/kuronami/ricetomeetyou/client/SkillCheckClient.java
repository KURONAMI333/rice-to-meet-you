package com.kuronami.ricetomeetyou.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.mojang.blaze3d.platform.InputConstants;
//? if >=1.21.11 {
/*import net.neoforged.neoforge.client.network.ClientPacketDistributor;
*///?} else {
import net.neoforged.neoforge.network.PacketDistributor;
//?}
//? if >=26.3 {
/*import net.minecraft.util.Util;
*///?} else {
import org.lwjgl.glfw.GLFW;
//?}
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
*///?} else {
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
//?}

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.config.SkillCheckConfig;
import com.kuronami.ricetomeetyou.network.WorkCancelPayload;
import com.kuronami.ricetomeetyou.network.WorkCompletePayload;
import com.kuronami.ricetomeetyou.network.WorkStartPayload;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.sound.SoundKit;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.skillcheck.SkillCheckJudge;
import com.kuronami.ricetomeetyou.skillcheck.SkillCheckSpec;
import com.kuronami.ricetomeetyou.work.HandWorkSoundPhase;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkMissRules;
import com.kuronami.ricetomeetyou.work.WorkProgress;
import com.kuronami.ricetomeetyou.work.WorkStartPlanner;
import com.kuronami.ricetomeetyou.work.WorkSubmissionCheck;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
public final class SkillCheckClient {

    private static final List<CheckOutcome> OUTCOMES = new ArrayList<>();
    private static final Random NEEDLE_RANDOM = new Random();

    private static final long MISS_RESET_FREEZE_MAX_MILLIS = 650L;
    private static final long GREAT_FEEDBACK_MILLIS = 320L;
    private static final long GOOD_FEEDBACK_MILLIS = 240L;
    private static final long MISS_FEEDBACK_MILLIS = 360L;

    private static final int ATLAS_SIZE = 1024;
    private static final int CELL_SIZE = 256;
    private static final int RING_DRAW_SIZE = 96;

    // Atlas coordinates in textures/gui/skillcheck_hd.png (1024x1024)
    private static final int U_BASE_RING = 0;
    private static final int V_BASE_RING = 0;
    private static final int U_GOOD_ARC = 256;
    private static final int V_GOOD_ARC = 0;
    private static final int U_GREAT_ARC = 512;
    private static final int V_GREAT_ARC = 0;
    private static final int U_NEEDLE = 768;
    private static final int V_NEEDLE = 0;

    private static final int U_DIR_CW = 0;
    private static final int V_DIR_CW = 256;
    private static final int U_DIR_CCW = 256;
    private static final int V_DIR_CCW = 256;
    private static final int U_TAIL_CW = 512;
    private static final int V_TAIL_CW = 256;
    private static final int U_TAIL_CCW = 768;
    private static final int V_TAIL_CCW = 256;

    private static final int U_FLASH_HALO = 0;
    private static final int V_FLASH_HALO = 512;

    // 1:1 ピクセル描画のマイクラ風進捗バー（textures/gui/skillcheck_bar.png 128x32）
    private static final int BAR_TEX_W = 128;
    private static final int BAR_TEX_H = 32;
    private static final int BAR_W = 110;
    private static final int BAR_H = 7;
    private static final int BAR_INNER_W = 108;
    private static final int BAR_INNER_H = 5;
    private static final int V_BAR_FRAME_NORMAL = 0;
    private static final int V_BAR_FRAME_MISS = 8;
    private static final int V_BAR_FILL_NORMAL = 16;
    private static final int V_BAR_FILL_GREAT = 22;

    private static final int U_KEYCAP = 768;
    private static final int V_KEYCAP = 512;
    private static final int SRC_KEYCAP_CAP = 24;
    private static final int SRC_KEYCAP_MID = 96;
    private static final int SRC_KEYCAP_H = 54;

    private static WorkStartPayload activeWork;
    private static List<Float> activeNeedleFractions = List.of();
    private static long heldMillis;
    private static long lastTickMillis;
    private static int nextNeedle;
    private static long frozenUntilMillis;
    private static int selectedSlotAtStart;

    private static Double bandCenter;
    private static SkillCheckSpec currentSpec = SkillCheckSpec.DEFAULT;
    private static long needleStartMillis;

    private static CheckOutcome lastOutcome;
    private static long lastOutcomeMillis;
    private static Double lastRingBandCenter;
    private static SkillCheckSpec lastRingSpec;
    private static double lastRingAngle;

    // 最終針で Space を押したまま作業完了してもジャンプが漏れないよう、物理的に離すまで＋1tick抑止するラッチ
    private static boolean suppressJumpUntilRelease;
    private static int jumpReleaseGraceTicks;

    //? if >=1.21.11 {
    /*private static final Identifier TEX_HD = Identifier.fromNamespaceAndPath(
            RiceToMeetYou.MODID, "textures/gui/skillcheck_hd.png");
    private static final Identifier TEX_BAR = Identifier.fromNamespaceAndPath(
            RiceToMeetYou.MODID, "textures/gui/skillcheck_bar.png");
    *///?} else {
    private static final ResourceLocation TEX_HD = ResourceLocation.fromNamespaceAndPath(
            RiceToMeetYou.MODID, "textures/gui/skillcheck_hd.png");
    private static final ResourceLocation TEX_BAR = ResourceLocation.fromNamespaceAndPath(
            RiceToMeetYou.MODID, "textures/gui/skillcheck_bar.png");
    //?}

    private SkillCheckClient() {
    }

    /**
     * 作業中に同じブロックへの右クリックが繰り返し届かないようにする。押し続けるとバニラは数 tick ごとに
     * 使用を送り直し、そのたびにサーバーが作業を開き直すため。
     */
    @SubscribeEvent
    static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        if (activeWork == null || !event.isUseItem()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(activeWork.pos())) {
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    public static void receiveStart(WorkStartPayload payload) {
        if (activeWork != null) {
            cancelActive();
        }
        activeWork = payload;
        activeNeedleFractions = List.copyOf(payload.needleFractions());
        heldMillis = 0L;
        lastTickMillis = 0L;
        nextNeedle = 0;
        frozenUntilMillis = 0L;
        OUTCOMES.clear();
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=1.21.11 {
        /*selectedSlotAtStart = minecraft.player != null ? minecraft.player.getInventory().getSelectedSlot() : 0;
        *///?} else {
        selectedSlotAtStart = minecraft.player != null ? minecraft.player.getInventory().selected : 0;
        //?}
        stopNeedle();
    }

    public static void begin(double centerDegrees) {
        begin(centerDegrees, SkillCheckSpec.DEFAULT);
    }

    public static void begin(double clockwiseCenterDegrees, SkillCheckSpec spec) {
        currentSpec = spec != null ? spec : SkillCheckSpec.DEFAULT;
        bandCenter = SkillCheckJudge.bandCenterForDirection(clockwiseCenterDegrees, currentSpec);
        needleStartMillis = nowMillis() + SkillCheckConfig.WARNING_LEAD_MILLIS.get();
        lastOutcome = null;
        playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.55F, currentSpec.clockwise() ? 1.85F : 1.55F);
        playWorkSound(HandWorkSoundPhase.NEEDLE);
    }

    public static void stopNeedle() {
        bandCenter = null;
    }

    public static boolean isActive() {
        return bandCenter != null;
    }

    public static boolean isWorking() {
        return activeWork != null;
    }

    public static SkillCheckSpec currentSpec() {
        return currentSpec;
    }

    public static HandWorkType workingType() {
        return activeWork == null ? null : activeWork.work();
    }

    public static BlockPos workingPos() {
        return activeWork == null ? null : activeWork.pos();
    }

    public static float workProgress() {
        if (activeWork == null) {
            return 0.0F;
        }
        long total = totalMillis();
        return total <= 0L ? 0.0F : (float) Math.max(0.0D, Math.min(1.0D, (double) heldMillis / total));
    }

    public static CheckOutcome lastOutcome() {
        return lastOutcome;
    }

    public static boolean suppressesJump() {
        return isActive() || activeWork != null || suppressJumpUntilRelease || jumpReleaseGraceTicks > 0;
    }

    private static void armJumpSuppression() {
        suppressJumpUntilRelease = true;
        jumpReleaseGraceTicks = 2;
    }

    private static long totalMillis() {
        return activeWork == null ? WorkProgress.DEFAULT_TOTAL_MILLIS : activeWork.totalMillis();
    }

    private static void recordNeedleOutcome(CheckOutcome outcome) {
        long now = nowMillis();
        lastOutcomeMillis = now;
        if (outcome == CheckOutcome.MISS) {
            long freeze = Math.min(MISS_RESET_FREEZE_MAX_MILLIS, SkillCheckConfig.MISS_FREEZE_MILLIS.get());
            WorkMissRules.Penalty penalty = WorkMissRules.restartFromBeginning(now, freeze);
            heldMillis = penalty.elapsedAfterRollback();
            nextNeedle = 0;
            if (activeWork != null) {
                activeNeedleFractions = WorkStartPlanner.randomFractions(
                        activeWork.needleFractions().size(), NEEDLE_RANDOM);
            }
            OUTCOMES.clear();
            frozenUntilMillis = penalty.frozenUntilMillis();
            playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.9F, 0.65F);
            return;
        }
        OUTCOMES.add(outcome);
        if (outcome == CheckOutcome.GREAT) {
            long advance = Math.round((double) totalMillis() * WorkSubmissionCheck.GREAT_ADVANCE_FRACTION);
            heldMillis = Math.min(totalMillis(), heldMillis + advance);
            playNeedleSuccess(0.75F, 1.45F);
        } else {
            playNeedleSuccess(0.50F, 1.05F);
        }
    }

    /**
     * 右クリックを離した場合のみ中断（MISS）にする。
     * 右クリックを押し続けている間は針が何周でも回り続け、プレイヤーが Space を押した瞬間に判定する。
     */
    private static void failNeedleIfReleased(long now) {
        if (!isActive() || bandCenter == null) {
            return;
        }
        long elapsed = now - needleStartMillis;
        if (elapsed < 0L) {
            return;
        }
        if (!Minecraft.getInstance().options.keyUse.isDown()) {
            lastRingBandCenter = bandCenter;
            lastRingSpec = currentSpec;
            lastRingAngle = SkillCheckJudge.angleAt(elapsed, currentSpec);
            lastOutcome = CheckOutcome.MISS;
            recordNeedleOutcome(lastOutcome);
            stopNeedle();
        }
    }

    private static void cancelActive() {
        if (activeWork == null) {
            return;
        }
        if (isJumpKeyPhysicallyDown(Minecraft.getInstance())) {
            armJumpSuppression();
        }
        BlockPos pos = activeWork.pos();
        long workId = activeWork.workId();
        stopNeedle();
        activeWork = null;
        activeNeedleFractions = List.of();
        OUTCOMES.clear();
        heldMillis = 0L;
        nextNeedle = 0;
        frozenUntilMillis = 0L;
        lastTickMillis = 0L;
        sendIfConnected(new WorkCancelPayload(pos, workId));
    }

    private static void completeActive() {
        if (activeWork == null) {
            return;
        }
        if (isJumpKeyPhysicallyDown(Minecraft.getInstance())) {
            armJumpSuppression();
        }
        BlockPos pos = activeWork.pos();
        List<CheckOutcome> results = List.copyOf(OUTCOMES);
        activeWork = null;
        activeNeedleFractions = List.of();
        OUTCOMES.clear();
        stopNeedle();
        heldMillis = 0L;
        nextNeedle = 0;
        frozenUntilMillis = 0L;
        lastTickMillis = 0L;
        playWorkSound(HandWorkSoundPhase.COMPLETE);
        sendIfConnected(new WorkCompletePayload(pos, results));
    }

    /** After a disconnect the next client tick cancels the work; there is no connection to send on then. */
    private static void sendIfConnected(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
        if (Minecraft.getInstance().getConnection() != null) {
            //? if >=1.21.11 {
            /*ClientPacketDistributor.sendToServer(payload);
            *///?} else {
            PacketDistributor.sendToServer(payload);
            //?}
        }
    }

    /** Leaving a world drops the work locally; the server forgets it with the player. */
    @SubscribeEvent
    static void onLoggingOut(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
        activeWork = null;
        activeNeedleFractions = List.of();
        OUTCOMES.clear();
        stopNeedle();
        heldMillis = 0L;
        nextNeedle = 0;
        frozenUntilMillis = 0L;
        lastTickMillis = 0L;
        lastOutcome = null;
        lastRingBandCenter = null;
        lastRingSpec = null;
        suppressJumpUntilRelease = false;
        jumpReleaseGraceTicks = 0;
        MachineSoundPool.clear();
    }

    @SubscribeEvent
    static void onKey(InputEvent.Key event) {
        //? if >=26.3 {
        /*if (event.getAction() != InputConstants.PRESS) {
        *///?} else {
        if (event.getAction() != GLFW.GLFW_PRESS) {
        //?}
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        int key = event.getKey();
        //? if >=26.3 {
        /*boolean isSpace = key == InputConstants.KEY_SPACE;
        *///?} else {
        boolean isSpace = key == GLFW.GLFW_KEY_SPACE;
        //?}
        boolean isSkillKey = key == SkillCheckKeyMappings.SKILL_CHECK.getKey().getValue() || isSpace;
        boolean isJumpKey = minecraft.options != null
                && key == minecraft.options.keyJump.getKey().getValue();

        if ((isActive() || activeWork != null) && (isSkillKey || isJumpKey)) {
            armJumpSuppression();
        }
        if (!isSkillKey || !isActive() || !canOperate()) {
            return;
        }
        long elapsed = nowMillis() - SkillCheckConfig.INPUT_DELAY_COMPENSATION_MILLIS.get() - needleStartMillis;
        if (elapsed < 0L) {
            return;
        }
        lastRingBandCenter = bandCenter;
        lastRingSpec = currentSpec;
        lastRingAngle = SkillCheckJudge.angleAt(elapsed, currentSpec);
        lastOutcome = SkillCheckJudge.judge(elapsed, bandCenter, currentSpec);
        recordNeedleOutcome(lastOutcome);
        stopNeedle();
    }

    @SubscribeEvent
    static void onMovement(MovementInputUpdateEvent event) {
        if (suppressesJump()) {
            //? if >=1.21.11 {
            /*var input = event.getInput();
            var keys = input.keyPresses;
            input.keyPresses = new net.minecraft.world.entity.player.Input(
                    keys.forward(), keys.backward(), keys.left(), keys.right(),
                    false, keys.shift(), keys.sprint());
            *///?} else {
            event.getInput().jumping = false;
            //?}
            drainJumpClicks(Minecraft.getInstance());
        }
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        updateJumpSuppression(minecraft);

        if (activeWork == null) {
            if (!canOperate() && isActive()) {
                stopNeedle();
            }
            return;
        }

        long now = nowMillis();
        long delta = lastTickMillis == 0L ? 0L : now - lastTickMillis;
        lastTickMillis = now;

        Player player = minecraft.player;
        boolean lookingAtTarget = minecraft.hitResult instanceof BlockHitResult hit
                && hit.getBlockPos().equals(activeWork.pos());
        //? if >=1.21.11 {
        /*boolean sameSlot = player != null && player.getInventory().getSelectedSlot() == selectedSlotAtStart;
        *///?} else {
        boolean sameSlot = player != null && player.getInventory().selected == selectedSlotAtStart;
        //?}
        if (!canOperate() || player == null || !sameSlot || !lookingAtTarget) {
            cancelActive();
            return;
        }

        if (isActive()) {
            failNeedleIfReleased(now);
            return;
        }

        if (WorkMissRules.remainingFreeze(frozenUntilMillis, now) <= 0L
                && nextNeedle >= activeNeedleFractions.size()
                && heldMillis >= totalMillis()) {
            completeActive();
            return;
        }

        if (!minecraft.options.keyUse.isDown()
                || WorkMissRules.remainingFreeze(frozenUntilMillis, now) > 0L) {
            return;
        }

        heldMillis = Math.min(totalMillis(), heldMillis + delta);
        if (nextNeedle < activeNeedleFractions.size()
                && heldMillis >= activeNeedleFractions.get(nextNeedle) * totalMillis()) {
            double center = nextNeedle < activeWork.bandCenters().size()
                    ? activeWork.bandCenters().get(nextNeedle) : 180.0D;
            SkillCheckSpec spec = SkillCheckSpec.forNeedle(NEEDLE_RANDOM, nextNeedle);
            begin(center, spec);
            nextNeedle++;
            return;
        }
        if (heldMillis >= totalMillis()) {
            completeActive();
        }
    }

    private static void updateJumpSuppression(Minecraft minecraft) {
        boolean working = isActive() || activeWork != null;
        boolean jumpHeld = isJumpKeyPhysicallyDown(minecraft);
        if (working) {
            if (jumpHeld) {
                armJumpSuppression();
            }
            drainJumpClicks(minecraft);
            return;
        }
        if (!suppressJumpUntilRelease && jumpReleaseGraceTicks <= 0) {
            return;
        }
        drainJumpClicks(minecraft);
        if (jumpHeld) {
            suppressJumpUntilRelease = true;
            jumpReleaseGraceTicks = 2;
        } else {
            suppressJumpUntilRelease = false;
            if (jumpReleaseGraceTicks > 0) {
                jumpReleaseGraceTicks--;
            }
        }
    }

    private static void drainJumpClicks(Minecraft minecraft) {
        if (minecraft.options == null) {
            return;
        }
        while (minecraft.options.keyJump.consumeClick()) {
            // drain
        }
    }

    private static boolean isJumpKeyPhysicallyDown(Minecraft minecraft) {
        if (minecraft.options == null) {
            return false;
        }
        if (minecraft.options.keyJump.isDown() || isSpaceDown(minecraft)) {
            return true;
        }
        InputConstants.Key jumpKey = minecraft.options.keyJump.getKey();
        //? if >=26.3 {
        /*boolean isKeyboardKey = jumpKey.getType() == InputConstants.Type.KEYBOARD;
        *///?} else {
        boolean isKeyboardKey = jumpKey.getType() == InputConstants.Type.KEYSYM;
        //?}
        if (isKeyboardKey && jumpKey.getValue() != InputConstants.UNKNOWN.getValue()) {
            return isPhysicalKeyDown(minecraft, jumpKey.getValue());
        }
        return false;
    }

    private static boolean isSpaceDown(Minecraft minecraft) {
        //? if >=26.3 {
        /*return isPhysicalKeyDown(minecraft, InputConstants.KEY_SPACE);
        *///?} else {
        return isPhysicalKeyDown(minecraft, GLFW.GLFW_KEY_SPACE);
        //?}
    }

    private static boolean isPhysicalKeyDown(Minecraft minecraft, int keyCode) {
        //? if >=26.3 {
        /*return InputConstants.isKeyDown(keyCode);
        *///?} else {
        return InputConstants.isKeyDown(minecraft.getWindow().getWindow(), keyCode);
        //?}
    }

    @SubscribeEvent
    static void onRender(RenderGuiEvent.Post event) {
        long now = nowMillis();
        long feedbackDuration = feedbackDurationFor(lastOutcome);
        long feedbackElapsed = now - lastOutcomeMillis;
        boolean hasHitFeedback = lastOutcome != null && lastRingBandCenter != null && lastRingSpec != null
                && feedbackElapsed >= 0L && feedbackElapsed < feedbackDuration;

        if (activeWork == null && !isActive() && !hasHitFeedback) {
            return;
        }
        //? if >=26.1 {
        /*GuiGraphicsExtractor graphics = event.getGuiGraphics();
        *///?} else {
        GuiGraphics graphics = event.getGuiGraphics();
        //?}
        Minecraft minecraft = Minecraft.getInstance();
        int centerX = minecraft.getWindow().getGuiScaledWidth() / 2;
        int centerY = minecraft.getWindow().getGuiScaledHeight() / 2 + 24;

        if (isActive() && bandCenter != null) {
            long elapsed = now - needleStartMillis;
            if (elapsed >= 0L) {
                float intro = Math.min(1.0F, elapsed / 75.0F);
                float introScale = 0.93F + 0.07F * easeOutCubic(intro);
                int alpha = Math.round(255.0F * (0.45F + 0.55F * intro));
                double angle = SkillCheckJudge.angleAt(elapsed, currentSpec);
                float tailAlpha = Math.min(1.0F, elapsed / 110.0F) * (alpha / 255.0F);
                drawSkillCheckRing(graphics, centerX, centerY, bandCenter, currentSpec, angle,
                        introScale, alpha, tailAlpha);
                drawKeyBadge(graphics, centerX, centerY);
            }
        } else if (hasHitFeedback) {
            drawHitFeedbackRing(graphics, centerX, centerY, feedbackElapsed, feedbackDuration);
        }

        if (activeWork != null) {
            drawProgressGauge(graphics, centerX, centerY + 54, now);
        }
    }

    private static long feedbackDurationFor(CheckOutcome outcome) {
        if (outcome == CheckOutcome.GREAT) {
            return GREAT_FEEDBACK_MILLIS;
        }
        if (outcome == CheckOutcome.GOOD) {
            return GOOD_FEEDBACK_MILLIS;
        }
        if (outcome == CheckOutcome.MISS) {
            return MISS_FEEDBACK_MILLIS;
        }
        return 0L;
    }

    //? if >=26.1 {
    /*private static void drawSkillCheckRing(GuiGraphicsExtractor graphics, float cx, float cy,
                                           double center, SkillCheckSpec spec, double needleDeg,
                                           float scale, int alpha, float tailStrength) {
    *///?} else {
    private static void drawSkillCheckRing(GuiGraphics graphics, float cx, float cy,
                                           double center, SkillCheckSpec spec, double needleDeg,
                                           float scale, int alpha, float tailStrength) {
    //?}
        int tint = withAlpha(0x00FFFFFF, alpha);
        float goodStart = (float) SkillCheckJudge.goodStartDegrees(center, spec);
        float greatStart = (float) SkillCheckJudge.greatStartDegrees(center, spec);

        blitRotatedCell(graphics, cx, cy, 0.0F, scale, U_BASE_RING, V_BASE_RING, tint);
        if (spec.clockwise()) {
            blitRotatedCell(graphics, cx, cy, 0.0F, scale, U_DIR_CW, V_DIR_CW, tint);
        } else {
            blitRotatedCell(graphics, cx, cy, 0.0F, scale, U_DIR_CCW, V_DIR_CCW, tint);
        }
        blitRotatedCell(graphics, cx, cy, goodStart, scale, U_GOOD_ARC, V_GOOD_ARC, tint);
        blitRotatedCell(graphics, cx, cy, greatStart, scale, U_GREAT_ARC, V_GREAT_ARC, tint);

        if (tailStrength > 0.02F) {
            int tailTint = withAlpha(0x00FFFFFF, Math.round(255.0F * tailStrength));
            if (spec.clockwise()) {
                blitRotatedCell(graphics, cx, cy, (float) needleDeg, scale, U_TAIL_CW, V_TAIL_CW, tailTint);
            } else {
                blitRotatedCell(graphics, cx, cy, (float) needleDeg, scale, U_TAIL_CCW, V_TAIL_CCW, tailTint);
            }
        }
        blitRotatedCell(graphics, cx, cy, (float) needleDeg, scale, U_NEEDLE, V_NEEDLE, tint);
    }

    //? if >=26.1 {
    /*private static void drawHitFeedbackRing(GuiGraphicsExtractor graphics, int cx, int cy,
                                            long elapsed, long duration) {
    *///?} else {
    private static void drawHitFeedbackRing(GuiGraphics graphics, int cx, int cy,
                                            long elapsed, long duration) {
    //?}
        float t = Math.max(0.0F, Math.min(1.0F, (float) elapsed / (float) duration));
        float fade = 1.0F - t * t;
        int ringAlpha = Math.round(255.0F * fade);
        float drawX = cx;
        float scale = 1.0F;
        int haloRgb = 0x00FFFFFF;
        float haloScale = 1.0F;
        int haloAlpha = Math.round(230.0F * (1.0F - t));

        if (lastOutcome == CheckOutcome.GREAT) {
            // 金色フラッシュ＋一瞬膨張して収束
            float pop = (float) Math.sin(Math.min(1.0F, t * 1.45F) * Math.PI);
            scale = 1.0F + 0.14F * pop;
            haloScale = 1.02F + 0.22F * easeOutCubic(t);
            haloRgb = 0x00FFE178;
            haloAlpha = Math.round(245.0F * (1.0F - t));
        } else if (lastOutcome == CheckOutcome.GOOD) {
            // クリーンな白フラッシュ
            scale = 1.0F + 0.05F * (float) Math.sin(t * Math.PI);
            haloScale = 1.0F + 0.10F * easeOutCubic(t);
            haloRgb = 0x00FFFBF0;
            haloAlpha = Math.round(195.0F * (1.0F - t));
        } else if (lastOutcome == CheckOutcome.MISS) {
            // 赤シェイク
            drawX = cx + (float) (Math.sin(t * Math.PI * 7.0D) * (1.0D - t) * 5.0D);
            scale = 1.0F - 0.03F * (float) Math.sin(t * Math.PI);
            haloScale = 1.0F + 0.06F * t;
            haloRgb = 0x00FF362E;
            haloAlpha = Math.round(220.0F * (1.0F - t));
        }

        drawSkillCheckRing(graphics, drawX, cy, lastRingBandCenter, lastRingSpec, lastRingAngle,
                scale, ringAlpha, 0.0F);
        if (haloAlpha > 4) {
            blitRotatedCell(graphics, drawX, cy, 0.0F, haloScale, U_FLASH_HALO, V_FLASH_HALO,
                    withAlpha(haloRgb, haloAlpha));
        }
    }

    //? if >=26.1 {
    /*private static void drawProgressGauge(GuiGraphicsExtractor graphics, int cx, int y, long now) {
    *///?} else {
    private static void drawProgressGauge(GuiGraphics graphics, int cx, int y, long now) {
    //?}
        int frameX = cx - BAR_W / 2;
        boolean missFrozen = WorkMissRules.remainingFreeze(frozenUntilMillis, now) > 0L;
        int frameV = missFrozen ? V_BAR_FRAME_MISS : V_BAR_FRAME_NORMAL;
        blitBar(graphics, frameX, y, 0, frameV, BAR_W, BAR_H);

        int filled = (int) Math.round(BAR_INNER_W * (double) heldMillis / totalMillis());
        if (filled > 0 && !missFrozen) {
            int clamped = Math.min(BAR_INNER_W, filled);
            boolean greatFlash = lastOutcome == CheckOutcome.GREAT && now - lastOutcomeMillis < 420L;
            int fillV = greatFlash ? V_BAR_FILL_GREAT : V_BAR_FILL_NORMAL;
            blitBar(graphics, frameX + 1, y + 1, 1, fillV, clamped, BAR_INNER_H);
        }
    }

    //? if >=26.1 {
    /*private static void drawKeyBadge(GuiGraphicsExtractor graphics, int cx, int cy) {
    *///?} else {
    private static void drawKeyBadge(GuiGraphics graphics, int cx, int cy) {
    //?}
        var font = Minecraft.getInstance().font;
        var label = keyLabel();
        int textW = font.width(label);
        int capW = 8;
        int badgeW = Math.max(32, textW + 14);
        int badgeH = 16;
        int x = cx - badgeW / 2;
        int y = cy - badgeH / 2;
        int midW = Math.max(1, badgeW - capW * 2);

        blitHd(graphics, x, y, capW, badgeH,
                U_KEYCAP, V_KEYCAP, SRC_KEYCAP_CAP, SRC_KEYCAP_H, 0xFFFFFFFF);
        blitHd(graphics, x + capW, y, midW, badgeH,
                U_KEYCAP + SRC_KEYCAP_CAP, V_KEYCAP, SRC_KEYCAP_MID, SRC_KEYCAP_H, 0xFFFFFFFF);
        blitHd(graphics, x + capW + midW, y, capW, badgeH,
                U_KEYCAP + SRC_KEYCAP_CAP + SRC_KEYCAP_MID, V_KEYCAP, SRC_KEYCAP_CAP, SRC_KEYCAP_H, 0xFFFFFFFF);

        drawKeyText(graphics, cx - textW / 2, y + 4);
    }

    //? if >=26.1 {
    /*private static void blitRotatedCell(GuiGraphicsExtractor graphics, float cx, float cy,
                                        float angleDeg, float scale, int u, int v, int argb) {
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(cx, cy);
        if (scale != 1.0F) {
            pose.scale(scale, scale);
        }
        if (angleDeg != 0.0F) {
            pose.rotate((float) Math.toRadians(angleDeg));
        }
        int half = RING_DRAW_SIZE / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEX_HD,
                -half, -half, (float) u, (float) v,
                RING_DRAW_SIZE, RING_DRAW_SIZE, CELL_SIZE, CELL_SIZE, ATLAS_SIZE, ATLAS_SIZE, argb);
        pose.popMatrix();
    }

    private static void blitHd(GuiGraphicsExtractor graphics, int x, int y, int w, int h,
                               int u, int v, int srcW, int srcH, int argb) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEX_HD,
                x, y, (float) u, (float) v, w, h, srcW, srcH, ATLAS_SIZE, ATLAS_SIZE, argb);
    }

    private static void blitBar(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int w, int h) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEX_BAR,
                x, y, (float) u, (float) v, w, h, w, h, BAR_TEX_W, BAR_TEX_H, 0xFFFFFFFF);
    }
    *///?} else {
    private static void blitRotatedCell(GuiGraphics graphics, float cx, float cy,
                                        float angleDeg, float scale, int u, int v, int argb) {
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(cx, cy, 0.0F);
        if (scale != 1.0F) {
            pose.scale(scale, scale, 1.0F);
        }
        if (angleDeg != 0.0F) {
            pose.mulPose(Axis.ZP.rotationDegrees(angleDeg));
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        setTint(graphics, argb);
        int half = RING_DRAW_SIZE / 2;
        graphics.blit(TEX_HD, -half, -half, RING_DRAW_SIZE, RING_DRAW_SIZE,
                (float) u, (float) v, CELL_SIZE, CELL_SIZE, ATLAS_SIZE, ATLAS_SIZE);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        pose.popPose();
    }

    private static void blitHd(GuiGraphics graphics, int x, int y, int w, int h,
                               int u, int v, int srcW, int srcH, int argb) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        setTint(graphics, argb);
        graphics.blit(TEX_HD, x, y, w, h, (float) u, (float) v, srcW, srcH, ATLAS_SIZE, ATLAS_SIZE);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void blitBar(GuiGraphics graphics, int x, int y, int u, int v, int w, int h) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(TEX_BAR, x, y, w, h, (float) u, (float) v, w, h, BAR_TEX_W, BAR_TEX_H);
    }

    private static void setTint(GuiGraphics graphics, int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255.0F;
        float r = ((argb >>> 16) & 0xFF) / 255.0F;
        float g = ((argb >>> 8) & 0xFF) / 255.0F;
        float b = (argb & 0xFF) / 255.0F;
        graphics.setColor(r, g, b, a);
    }
    //?}

    //? if >=26.1 {
    /*private static void drawKeyText(GuiGraphicsExtractor graphics, int x, int y) {
    *///?} else {
    private static void drawKeyText(GuiGraphics graphics, int x, int y) {
    //?}
        var font = Minecraft.getInstance().font;
        var label = keyLabel();
        //? if >=26.1 {
        /*graphics.text(font, label, x, y, 0xFFFFFCF5, false);
        *///?} else {
        graphics.drawString(font, label, x, y, 0xFFFFFCF5, false);
        //?}
    }

    private static int withAlpha(int rgb, int alpha) {
        int clamped = Math.max(0, Math.min(255, alpha));
        return (clamped << 24) | (rgb & 0x00FFFFFF);
    }

    private static float easeOutCubic(float t) {
        float inv = 1.0F - Math.max(0.0F, Math.min(1.0F, t));
        return 1.0F - inv * inv * inv;
    }

    /** 未設定の既定キーでも画面には操作できるキー（Space）を出す。実際の判定も Space を受ける。 */
    private static Component keyLabel() {
        if (SkillCheckKeyMappings.SKILL_CHECK.isUnbound()) {
            return Component.translatable("key.keyboard.space");
        }
        return SkillCheckKeyMappings.SKILL_CHECK.getTranslatedKeyMessage();
    }

    private static boolean canOperate() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null
                && !minecraft.isPaused()
                //? if >=26.2 {
                /*&& minecraft.gui.screen() == null
                *///?} else {
                && minecraft.screen == null
                //?}
                && minecraft.isWindowActive();
    }

    private static void playSound(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.playSound(sound, volume, pitch);
        }
    }

    private static void playWorkSound(HandWorkSoundPhase phase) {
        HandWorkType type = workingType();
        Minecraft minecraft = Minecraft.getInstance();
        if (type == null || minecraft.player == null) {
            return;
        }
        for (SoundKit.Layer layer : ModSounds.handWorkLayers(type, phase)) {
            SoundKit.playLocal(minecraft.player.level(), minecraft.player.blockPosition(),
                    layer.event(), SoundSource.BLOCKS, 1.0F, 1.0F, SoundKit.SPREAD_MECHANISM);
        }
    }

    private static void playNeedleSuccess(float volume, float pitch) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        SoundKit.playLocal(minecraft.player.level(), minecraft.player.blockPosition(),
                ModSounds.HYOSHIGI_COMPLETE.get(), SoundSource.BLOCKS, volume, pitch,
                SoundKit.SPREAD_UI);
    }

    private static long nowMillis() {
        //? if >=26.3 {
        /*return Util.getMillis();
        *///?} else {
        return (long) (GLFW.glfwGetTime() * 1000.0);
        //?}
    }
}
