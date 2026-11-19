package com.kuronami.ricetomeetyou.client;

import java.util.function.Consumer;

import org.lwjgl.glfw.GLFW;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.config.SkillCheckConfig;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.skillcheck.SkillCheckJudge;
import com.kuronami.ricetomeetyou.skillcheck.SkillCheckSpec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
public final class SkillCheckClient {

    private static Double bandCenter;
    private static long startMillis;
    private static CheckOutcome lastOutcome;
    private static boolean warningPlayed;
    private static Consumer<CheckOutcome> outcomeSink;
    private static Runnable stopSink;

    private SkillCheckClient() {
    }

    public static void begin(double centerDegrees) {
        bandCenter = centerDegrees;
        startMillis = nowMillis() + SkillCheckConfig.WARNING_LEAD_MILLIS.get();
        lastOutcome = null;
        warningPlayed = false;
    }

    public static void stop() {
        bandCenter = null;
        warningPlayed = false;
        if (stopSink != null) {
            stopSink.run();
        }
    }

    public static boolean isActive() {
        return bandCenter != null;
    }

    public static CheckOutcome lastOutcome() {
        return lastOutcome;
    }

    public static void setOutcomeSink(Consumer<CheckOutcome> sink) {
        outcomeSink = sink;
    }

    public static void setStopSink(Runnable sink) {
        stopSink = sink;
    }

    @SubscribeEvent
    static void onKey(InputEvent.Key event) {
        if (event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }
        if (event.getKey() != SkillCheckKeyMappings.SKILL_CHECK.getKey().getValue()
                && event.getKey() != GLFW.GLFW_KEY_SPACE) {
            return;
        }
        if (!isActive() || !canOperate()) {
            return;
        }
        long elapsed = nowMillis() - SkillCheckConfig.INPUT_DELAY_COMPENSATION_MILLIS.get() - startMillis;
        if (elapsed < 0) {
            return;
        }
        lastOutcome = SkillCheckJudge.judge(elapsed, bandCenter, SkillCheckSpec.DEFAULT);
        if (outcomeSink != null) {
            outcomeSink.accept(lastOutcome);
        }
        stop();
    }

    @SubscribeEvent
    static void onMovement(MovementInputUpdateEvent event) {
        if (isActive()) {
            event.getInput().jumping = false;
        }
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Pre event) {
        if (!canOperate()) {
            if (isActive()) {
                stop();
            }
            return;
        }
        if (!isActive() || warningPlayed) {
            return;
        }
        warningPlayed = true;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F, 1.0F);
        }
    }

    @SubscribeEvent
    static void onRender(RenderGuiEvent.Post event) {
        if (!isActive()) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        int left = 20;
        int top = 20;
        int width = 100;
        graphics.fill(left, top, left + width, top + 6, 0x88000000);
        long elapsed = nowMillis() - startMillis;
        if (elapsed < 0L) {
            graphics.fill(left, top + 8, left + width, top + 12, 0xFFFF0000);
            return;
        }
        double angle = SkillCheckJudge.angleAt(elapsed, SkillCheckSpec.DEFAULT);
        int needleX = left + (int) (angle / 360.0 * width);
        graphics.fill(needleX, top - 2, needleX + 2, top + 8, 0xFFFFFFFF);
        int bandCenterX = left + (int) (bandCenter / 360.0 * width);
        graphics.fill(bandCenterX - 2, top, bandCenterX + 2, top + 6, 0xFFE0E000);
    }

    private static boolean canOperate() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null
                && !minecraft.isPaused()
                && minecraft.screen == null
                && minecraft.isWindowActive();
    }

    private static long nowMillis() {
        return (long) (GLFW.glfwGetTime() * 1000.0);
    }
}
