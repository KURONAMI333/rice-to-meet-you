package com.kuronami.ricetomeetyou.client;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.lwjgl.glfw.GLFW;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.config.SkillCheckConfig;
import com.kuronami.ricetomeetyou.network.WorkCancelPayload;
import com.kuronami.ricetomeetyou.network.WorkCompletePayload;
import com.kuronami.ricetomeetyou.network.WorkStartPayload;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.skillcheck.SkillCheckJudge;
import com.kuronami.ricetomeetyou.skillcheck.SkillCheckSpec;
import com.kuronami.ricetomeetyou.work.HandWorkSoundPhase;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkMissRules;
import com.kuronami.ricetomeetyou.work.WorkProgress;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public final class SkillCheckClient {

    private static final List<CheckOutcome> OUTCOMES = new ArrayList<>();

    private static final float MISS_ROLLBACK_FRACTION = 0.10F; // 本人の実プレイ値で決める予定の仮値
    private static final float HIT_ADVANCE_FRACTION = 0.02F; // 本人の実プレイ値で決める予定の仮値

    private static WorkStartPayload activeWork;
    private static long heldMillis;
    private static long lastTickMillis;
    private static int nextNeedle;
    private static long frozenUntilMillis;
    private static int selectedSlotAtStart;

    private static Double bandCenter;
    private static long needleStartMillis;
    private static boolean warningPlayed;
    private static CheckOutcome lastOutcome;

    private static final ResourceLocation COLORS = ResourceLocation.fromNamespaceAndPath(
            RiceToMeetYou.MODID, "skillcheck/colors.json");

    private static int needleColor = 0xFFFFFFFF;
    private static int bandColor = 0xFFE0E000;
    private static int greatColor = 0xFF60E060;
    private static int gaugeColor = 0xFF60A0FF;
    private static int backgroundColor = 0x88000000;
    private static boolean colorsLoaded;

    private SkillCheckClient() {
    }

    private static void ensureColors() {
        if (colorsLoaded) {
            return;
        }
        colorsLoaded = true;
        var resource = Minecraft.getInstance().getResourceManager().getResource(COLORS);
        if (resource.isEmpty()) {
            return;
        }
        try (InputStream stream = resource.get().open()) {
            JsonObject json = JsonParser.parseReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            needleColor = readColor(json, "needle", needleColor);
            bandColor = readColor(json, "band", bandColor);
            greatColor = readColor(json, "great", greatColor);
            gaugeColor = readColor(json, "gauge", gaugeColor);
            backgroundColor = readColor(json, "background", backgroundColor);
        } catch (Exception ignored) {
            needleColor = 0xFFFFFFFF;
            bandColor = 0xFFE0E000;
            greatColor = 0xFF60E060;
            gaugeColor = 0xFF60A0FF;
            backgroundColor = 0x88000000;
        }
    }

    private static int readColor(JsonObject json, String key, int fallback) {
        try {
            return Integer.parseUnsignedInt(json.get(key).getAsString().replace("#", ""), 16);
        } catch (Exception ignored) {
            return fallback;
        }
    }

    /**
     * 作業中に同じブロックへの右クリックが繰り返し届かないようにする。押し続けるとバニラは数 tick ごとに
     * 使用を送り直し、そのたびにサーバーが作業を開き直すため。
     */

    public static void receiveStart(WorkStartPayload payload) {
        if (activeWork != null) {
            cancelActive();
        }
        activeWork = payload;
        heldMillis = 0L;
        lastTickMillis = 0L;
        nextNeedle = 0;
        frozenUntilMillis = 0L;
        OUTCOMES.clear();
        Minecraft minecraft = Minecraft.getInstance();
        selectedSlotAtStart = minecraft.player != null ? minecraft.player.getInventory().selected : 0;
        stopNeedle();
    }

    public static void begin(double centerDegrees) {
        bandCenter = centerDegrees;
        needleStartMillis = nowMillis() + SkillCheckConfig.WARNING_LEAD_MILLIS.get();
        lastOutcome = null;
        warningPlayed = false;
        playSound(SoundEvents.UI_BUTTON_CLICK.value());
        playWorkSound(HandWorkSoundPhase.NEEDLE);
    }

    public static void stopNeedle() {
        bandCenter = null;
        warningPlayed = false;
    }

    public static boolean isActive() {
        return bandCenter != null;
    }

    public static boolean isWorking() {
        return activeWork != null;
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

    private static long totalMillis() {
        return activeWork == null ? WorkProgress.DEFAULT_TOTAL_MILLIS : activeWork.totalMillis();
    }

    private static void recordNeedleOutcome(CheckOutcome outcome) {
        OUTCOMES.add(outcome);
        if (outcome == CheckOutcome.MISS) {
            WorkMissRules.Penalty penalty = WorkMissRules.apply(
                    heldMillis, totalMillis(), MISS_ROLLBACK_FRACTION,
                    nowMillis(), SkillCheckConfig.MISS_FREEZE_MILLIS.get());
            heldMillis = penalty.elapsedAfterRollback();
            frozenUntilMillis = penalty.frozenUntilMillis();
            playSound(SoundEvents.NOTE_BLOCK_BASS.value());
        } else if (outcome == CheckOutcome.GREAT) {
            long advance = Math.round((double) totalMillis() * HIT_ADVANCE_FRACTION);
            heldMillis = Math.min(totalMillis(), heldMillis + advance);
        }
    }

    private static void cancelActive() {
        if (activeWork == null) {
            return;
        }
        BlockPos pos = activeWork.pos();
        long workId = activeWork.workId();
        stopNeedle();
        activeWork = null;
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
        BlockPos pos = activeWork.pos();
        List<CheckOutcome> results = List.copyOf(OUTCOMES);
        activeWork = null;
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
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(payload);
        }
    }

    /** Leaving a world drops the work locally; the server forgets it with the player. */





    private static void drawRing(GuiGraphics graphics, int cx, int cy, int radius, int color) {
        for (double degrees = 0.0; degrees < 360.0; degrees += 6.0) {
            double radians = Math.toRadians(degrees - 90.0);
            int x = cx + (int) Math.round(Math.cos(radians) * radius);
            int y = cy + (int) Math.round(Math.sin(radians) * radius);
            graphics.fill(x - 1, y - 1, x + 2, y + 2, color);
        }
    }

    private static void drawArc(GuiGraphics graphics, int cx, int cy, int radius,
                                double fromDegrees, double toDegrees, int color) {
        for (double degrees = fromDegrees; degrees <= toDegrees; degrees += 2.0) {
            double radians = Math.toRadians(degrees - 90.0);
            int x = cx + (int) Math.round(Math.cos(radians) * radius);
            int y = cy + (int) Math.round(Math.sin(radians) * radius);
            graphics.fill(x - 1, y - 1, x + 2, y + 2, color);
        }
    }

    private static void drawNeedle(GuiGraphics graphics, int cx, int cy, int radius,
                                   double angleDegrees, int color) {
        double radians = Math.toRadians(angleDegrees - 90.0);
        for (int step = 0; step <= radius; step += 2) {
            int x = cx + (int) Math.round(Math.cos(radians) * step);
            int y = cy + (int) Math.round(Math.sin(radians) * step);
            graphics.fill(x, y, x + 2, y + 2, color);
        }
    }

    private static boolean canOperate() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null
                && !minecraft.isPaused()
                && minecraft.screen == null
                && minecraft.isWindowActive();
    }

    private static void playSound(net.minecraft.sounds.SoundEvent sound) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.playSound(sound, 1.0F, 1.0F);
        }
    }

    private static void playWorkSound(HandWorkSoundPhase phase) {
        HandWorkType type = workingType();
        if (type != null) {
            playSound(ModSounds.handWorkSound(type, phase));
        }
    }

    private static long nowMillis() {
        return (long) (GLFW.glfwGetTime() * 1000.0);
    }
}
