package com.kuronami.ricetomeetyou.client;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

//? if >=26.3 {
/*import net.minecraft.util.Util;
*///?} else {
import org.lwjgl.glfw.GLFW;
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
import com.kuronami.ricetomeetyou.work.WorkSubmissionCheck;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.GuiGraphics;
//?}
import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.world.InteractionResult;
//? if <1.21.11 {
import net.minecraft.world.InteractionResultHolder;
//?}

public final class SkillCheckClient {

    private static final List<CheckOutcome> OUTCOMES = new ArrayList<>();

    private static final float MISS_ROLLBACK_FRACTION = 0.10F; // 本人の実プレイ値で決める予定の仮値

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
    private static long lastOutcomeMillis;

    //? if >=1.21.11 {
    /*private static final Identifier COLORS = Identifier.fromNamespaceAndPath(
    *///?} else if >=1.21 {
    private static final ResourceLocation COLORS = ResourceLocation.fromNamespaceAndPath(
    //?} else {
    /*private static final ResourceLocation COLORS = com.kuronami.ricetomeetyou.compat.RL.of(
    *///?}
            RiceToMeetYou.MODID, "skillcheck/colors.json");

    //? if >=1.21.11 {
    /*private static final Identifier TEX = Identifier.fromNamespaceAndPath(
    *///?} else if >=1.21 {
    private static final ResourceLocation TEX = ResourceLocation.fromNamespaceAndPath(
    //?} else {
    /*private static final ResourceLocation TEX = com.kuronami.ricetomeetyou.compat.RL.of(
    *///?}
            RiceToMeetYou.MODID, "textures/gui/skillcheck.png");

    private static int needleColor = 0xFFFFFDF5;
    private static int bandColor = 0xFFE8B848;
    private static int greatColor = 0xFFE84A3A;
    private static int gaugeColor = 0xFFE0A638;
    private static int backgroundColor = 0xCC241816;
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
            needleColor = 0xFFFFFDF5;
            bandColor = 0xFFE8B848;
            greatColor = 0xFFE84A3A;
            gaugeColor = 0xFFE0A638;
            backgroundColor = 0xCC241816;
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
        //? if >=1.21.11 {
        /*selectedSlotAtStart = minecraft.player != null ? minecraft.player.getInventory().getSelectedSlot() : 0;
        *///?} else {
        selectedSlotAtStart = minecraft.player != null ? minecraft.player.getInventory().selected : 0;
        //?}
        stopNeedle();
    }

    public static void begin(double centerDegrees) {
        bandCenter = centerDegrees;
        needleStartMillis = nowMillis() + SkillCheckConfig.WARNING_LEAD_MILLIS.get();
        lastOutcome = null;
        warningPlayed = false;
        // 針が出る前の押下を持ち越さない。押しっぱなしのキーは離してからでないと判定しない
        while (SkillCheckKeyMappings.SKILL_CHECK.consumeClick()) {
            // drain
        }
        spaceWasDown = isSpaceDown();
        playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.55F, 1.85F);
        playWorkSound(HandWorkSoundPhase.NEEDLE);
    }

    /** KeyboardHandler.keyPress から押下の瞬間に呼ぶ。NeoForge の InputEvent.Key と同じ時機で判定する。 */
    public static void onRawKeyPress() {
        if (!isActive() || !canOperate()) {
            return;
        }
        long elapsed = nowMillis() - SkillCheckConfig.INPUT_DELAY_COMPENSATION_MILLIS.get() - needleStartMillis;
        if (elapsed < 0) {
            return;
        }
        lastOutcome = SkillCheckJudge.judge(elapsed, bandCenter, SkillCheckSpec.DEFAULT);
        recordNeedleOutcome(lastOutcome);
        stopNeedle();
        // 同じ押下を tick 側の pollKey が拾い直さないようにカウンタを空にする
        while (SkillCheckKeyMappings.SKILL_CHECK.consumeClick()) {
            // drain
        }
    }

    public static void stopNeedle() {
        bandCenter = null;
        warningPlayed = false;
    }

    /** 手作業中は跳ばせない。SPACE は判定のキーでもあり、跳ぶと視線が台から外れて作業が切れる（NeoForge の onMovement と同じ） */
    public static boolean suppressesJump() {
        return isActive() || activeWork != null;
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
        lastOutcomeMillis = nowMillis();
        if (outcome == CheckOutcome.MISS) {
            WorkMissRules.Penalty penalty = WorkMissRules.apply(
                    heldMillis, totalMillis(), MISS_ROLLBACK_FRACTION,
                    nowMillis(), SkillCheckConfig.MISS_FREEZE_MILLIS.get());
            heldMillis = penalty.elapsedAfterRollback();
            frozenUntilMillis = penalty.frozenUntilMillis();
            playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.9F, 0.65F);
        } else if (outcome == CheckOutcome.GREAT) {
            long advance = Math.round((double) totalMillis() * WorkSubmissionCheck.GREAT_ADVANCE_FRACTION);
            heldMillis = Math.min(totalMillis(), heldMillis + advance);
            playNeedleSuccess(0.75F, 1.45F);
        } else {
            playNeedleSuccess(0.50F, 1.05F);
        }
    }

    /** 針が成功帯を抜け切るか、右クリックを離したら自動で MISS にする（DbD と同じ）。 */
    private static void failNeedleIfTimedOutOrReleased(long now) {
        if (!isActive() || bandCenter == null) {
            return;
        }
        long elapsed = now - needleStartMillis;
        if (elapsed < 0L) {
            return;
        }
        boolean released = !Minecraft.getInstance().options.keyUse.isDown();
        if (released || SkillCheckJudge.hasPassedBand(elapsed, bandCenter, SkillCheckSpec.DEFAULT)) {
            lastOutcome = CheckOutcome.MISS;
            recordNeedleOutcome(lastOutcome);
            stopNeedle();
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
    //? if >=1.21 {
    private static void sendIfConnected(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
        if (Minecraft.getInstance().getConnection() != null) {
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(payload);
        }
    }
    //?} else {
    /*private static void sendIfConnected(WorkCancelPayload payload) {
        if (Minecraft.getInstance().getConnection() != null) {
            net.minecraft.network.FriendlyByteBuf buf = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
            payload.write(buf);
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(WorkCancelPayload.ID, buf);
        }
    }

    private static void sendIfConnected(WorkCompletePayload payload) {
        if (Minecraft.getInstance().getConnection() != null) {
            net.minecraft.network.FriendlyByteBuf buf = net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create();
            payload.write(buf);
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(WorkCompletePayload.ID, buf);
        }
    }
    *///?}

    /** Leaving a world drops the work locally; the server forgets it with the player. */





    //? if >=26.1 {
    /*private static void blitTex(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int w, int h, int srcW, int srcH) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEX, x, y, (float) u, (float) v, w, h, srcW, srcH, 128, 128);
    *///?} else {
    private static void blitTex(GuiGraphics graphics, int x, int y, int u, int v, int w, int h, int srcW, int srcH) {
        graphics.blit(TEX, x, y, w, h, (float) u, (float) v, srcW, srcH, 128, 128);
    //?}
    }

    //? if >=26.1 {
    /*private static void drawRing(GuiGraphicsExtractor graphics, int cx, int cy, int radius, int color) {
    *///?} else {
    private static void drawRing(GuiGraphics graphics, int cx, int cy, int radius, int color) {
    //?}
        for (double degrees = 0.0; degrees < 360.0; degrees += 1.5) {
            double radians = Math.toRadians(degrees - 90.0);
            int x = cx + (int) Math.round(Math.cos(radians) * radius);
            int y = cy + (int) Math.round(Math.sin(radians) * radius);
            graphics.fill(x, y, x + 2, y + 2, color);
        }
    }

    //? if >=26.1 {
    /*private static void drawArc(GuiGraphicsExtractor graphics, int cx, int cy, int radius,
                                double fromDegrees, double toDegrees, int color) {
    *///?} else {
    private static void drawArc(GuiGraphics graphics, int cx, int cy, int radius,
                                double fromDegrees, double toDegrees, int color) {
    //?}
        for (double degrees = fromDegrees; degrees <= toDegrees; degrees += 1.5) {
            double radians = Math.toRadians(degrees - 90.0);
            int x = cx + (int) Math.round(Math.cos(radians) * radius);
            int y = cy + (int) Math.round(Math.sin(radians) * radius);
            graphics.fill(x, y, x + 2, y + 2, color);
        }
    }

    //? if >=26.1 {
    /*private static void drawNeedle(GuiGraphicsExtractor graphics, int cx, int cy, int radius,
                                   double angleDegrees, int color) {
    *///?} else {
    private static void drawNeedle(GuiGraphics graphics, int cx, int cy, int radius,
                                   double angleDegrees, int color) {
    //?}
        double radians = Math.toRadians(angleDegrees - 90.0);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        for (int step = 26; step <= radius; step++) {
            int x = cx + (int) Math.round(cos * step);
            int y = cy + (int) Math.round(sin * step);
            graphics.fill(x, y, x + 2, y + 2, color);
        }
        for (int step = 26; step <= radius; step++) {
            int x = cx + (int) Math.round(cos * step);
            int y = cy + (int) Math.round(sin * step);
            graphics.fill(x, y, x + 1, y + 1, 0xFFFF8878);
        }
    }

    //? if >=26.1 {
    /*private static void drawSkillCheckRing(GuiGraphicsExtractor graphics, int cx, int cy) {
    *///?} else {
    private static void drawSkillCheckRing(GuiGraphics graphics, int cx, int cy) {
    //?}
        SkillCheckSpec spec = SkillCheckSpec.DEFAULT;
        double start = SkillCheckJudge.bandStartDegrees(bandCenter, spec);
        double greatEnd = SkillCheckJudge.greatEndDegrees(bandCenter, spec);
        double end = SkillCheckJudge.bandEndDegrees(bandCenter, spec);
        drawArcBand(graphics, cx, cy, 0.0, 360.0, 35, 37, 0xAA0D0D10);
        drawRing(graphics, cx, cy, 36, 0xFFF5F0E6);
        drawArcBand(graphics, cx, cy, greatEnd, end, 33, 39, 0x99121216);
        drawArc(graphics, cx, cy, 39, greatEnd, end, 0xFFF5F0E6);
        drawArc(graphics, cx, cy, 33, greatEnd, end, 0xFFF5F0E6);
        drawRadialLine(graphics, cx, cy, greatEnd, 33, 39, 0xFFF5F0E6);
        drawRadialLine(graphics, cx, cy, end, 33, 39, 0xFFF5F0E6);
        drawArcBand(graphics, cx, cy, start, greatEnd, 33, 39, 0xFFFFFFFF);
    }

    //? if >=26.1 {
    /*private static void drawArcBand(GuiGraphicsExtractor graphics, int cx, int cy,
                                    double fromDegrees, double toDegrees, int innerRadius, int outerRadius, int color) {
    *///?} else {
    private static void drawArcBand(GuiGraphics graphics, int cx, int cy,
                                    double fromDegrees, double toDegrees, int innerRadius, int outerRadius, int color) {
    //?}
        for (double degrees = fromDegrees; degrees <= toDegrees; degrees += 1.5) {
            double radians = Math.toRadians(degrees - 90.0);
            double cos = Math.cos(radians);
            double sin = Math.sin(radians);
            for (int radius = innerRadius; radius <= outerRadius; radius++) {
                int x = cx + (int) Math.round(cos * radius);
                int y = cy + (int) Math.round(sin * radius);
                graphics.fill(x, y, x + 2, y + 2, color);
            }
        }
    }

    //? if >=26.1 {
    /*private static void drawRadialLine(GuiGraphicsExtractor graphics, int cx, int cy,
                                       double degrees, int innerRadius, int outerRadius, int color) {
    *///?} else {
    private static void drawRadialLine(GuiGraphics graphics, int cx, int cy,
                                       double degrees, int innerRadius, int outerRadius, int color) {
    //?}
        double radians = Math.toRadians(degrees - 90.0);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        for (int radius = innerRadius; radius <= outerRadius; radius++) {
            int x = cx + (int) Math.round(cos * radius);
            int y = cy + (int) Math.round(sin * radius);
            graphics.fill(x, y, x + 2, y + 2, color);
        }
    }

    //? if >=26.1 {
    /*private static void drawKeyBadge(GuiGraphicsExtractor graphics, int cx, int cy) {
    *///?} else {
    private static void drawKeyBadge(GuiGraphics graphics, int cx, int cy) {
    //?}
        var font = Minecraft.getInstance().font;
        var label = keyLabel();
        int badgeWidth = font.width(label) + 10;
        int badgeHeight = 14;
        int x = cx - badgeWidth / 2;
        int y = cy - badgeHeight / 2;
        graphics.fill(x, y, x + badgeWidth, y + badgeHeight, 0xCC14161C);
        graphics.fill(x, y, x + badgeWidth, y + 1, 0xFFF5F0E6);
        graphics.fill(x, y + badgeHeight - 1, x + badgeWidth, y + badgeHeight, 0xFFF5F0E6);
        graphics.fill(x, y, x + 1, y + badgeHeight, 0xFFF5F0E6);
        graphics.fill(x + badgeWidth - 1, y, x + badgeWidth, y + badgeHeight, 0xFFF5F0E6);
        drawKeyText(graphics, x + 5, y + 3);
    }

    //? if >=26.1 {
    /*private static void drawKeyText(GuiGraphicsExtractor graphics, int x, int y) {
    *///?} else {
    private static void drawKeyText(GuiGraphics graphics, int x, int y) {
    //?}
        var font = Minecraft.getInstance().font;
        var label = keyLabel();
        //? if >=26.1 {
        /*graphics.text(font, label, x, y, 0xFFFFFFFF, false);
        *///?} else {
        graphics.drawString(font, label, x, y, 0xFFFFFFFF, false);
        //?}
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

    private static void playSound(net.minecraft.sounds.SoundEvent sound) {
        playSound(sound, 1.0F, 1.0F);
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

    private static boolean spaceWasDown;

    /** Fabric の入力・HUD・切断のフックを登録する（NeoForge の @EventBusSubscriber と同じ役割）。 */
    public static void registerInput() {
        //? if >=26.1 {
        /*HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "skill_check_hud"),
                SkillCheckClient::onRender);
        *///?} else {
        HudRenderCallback.EVENT.register((gui, delta) -> onRender(gui, delta));
        //?}
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            activeWork = null;
            OUTCOMES.clear();
            stopNeedle();
            heldMillis = 0L;
            nextNeedle = 0;
            frozenUntilMillis = 0L;
            lastTickMillis = 0L;
            MachineSoundPool.clear();
        });
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> blocksUseAt(hit.getBlockPos())
                ? InteractionResult.CONSUME : InteractionResult.PASS);
        UseItemCallback.EVENT.register((player, level, hand) -> {
            //? if >=1.21.11 {
            /*return activeWork == null || !isActive() ? InteractionResult.PASS : InteractionResult.CONSUME;
            *///?} else {
            if (activeWork == null || !isActive()) {
                return InteractionResultHolder.pass(player.getItemInHand(hand));
            }
            return InteractionResultHolder.consume(player.getItemInHand(hand));
            //?}
        });
    }

    private static boolean blocksUseAt(BlockPos pos) {
        return activeWork != null && activeWork.pos().equals(pos);
    }

    public static boolean isJumpingBlocked() {
        return isActive() || activeWork != null;
    }

    public static void onClientTick() {
        if (activeWork == null) {
            if (!canOperate() && isActive()) {
                stopNeedle();
            }
            pollKey();
            return;
        }

        long now = nowMillis();
        long delta = lastTickMillis == 0L ? 0L : now - lastTickMillis;
        lastTickMillis = now;

        Minecraft minecraft = Minecraft.getInstance();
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

        // 針が出ている間は押下を毎 tick 拾う（Mixin が押下瞬間に判定するので、ここは補助経路）
        if (isActive()) {
            failNeedleIfTimedOutOrReleased(now);
            pollKey();
            return;
        }

        if (WorkMissRules.remainingFreeze(frozenUntilMillis, now) <= 0L
                && nextNeedle >= activeWork.needleFractions().size()
                && heldMillis >= totalMillis()) {
            completeActive();
            return;
        }

        if (!minecraft.options.keyUse.isDown()
                || WorkMissRules.remainingFreeze(frozenUntilMillis, now) > 0L) {
            return;
        }
        heldMillis = Math.min(totalMillis(), heldMillis + delta);
        if (nextNeedle < activeWork.needleFractions().size()
                && heldMillis >= activeWork.needleFractions().get(nextNeedle) * totalMillis()) {
            double center = nextNeedle < activeWork.bandCenters().size()
                    ? activeWork.bandCenters().get(nextNeedle) : 180.0D;
            begin(center);
            nextNeedle++;
            return;
        }
        if (heldMillis >= totalMillis()) {
            completeActive();
        }
    }

    private static void pollKey() {
        if (!isActive() || !canOperate()) {
            spaceWasDown = false;
            return;
        }
        boolean spaceDown = isSpaceDown();
        boolean pressed = SkillCheckKeyMappings.SKILL_CHECK.consumeClick() || (spaceDown && !spaceWasDown);
        spaceWasDown = spaceDown;
        if (!pressed) {
            return;
        }
        long elapsed = nowMillis() - SkillCheckConfig.INPUT_DELAY_COMPENSATION_MILLIS.get() - needleStartMillis;
        if (elapsed < 0) {
            return;
        }
        lastOutcome = SkillCheckJudge.judge(elapsed, bandCenter, SkillCheckSpec.DEFAULT);
        recordNeedleOutcome(lastOutcome);
        stopNeedle();
    }

    private static boolean isSpaceDown() {
        //? if >=26.3 {
        /*return InputConstants.isKeyDown(InputConstants.KEY_SPACE);
        *///?} else {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_KEY_SPACE);
        //?}
    }

    //? if >=26.1 {
    /*public static void onRender(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker tickDelta) {
    *///?} else if >=1.21 {
    public static void onRender(GuiGraphics graphics, net.minecraft.client.DeltaTracker tickDelta) {
    //?} else {
    /*public static void onRender(GuiGraphics graphics, float tickDelta) {
    *///?}
        if (activeWork == null && !isActive()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        int centerX = minecraft.getWindow().getGuiScaledWidth() / 2;
        int centerY = minecraft.getWindow().getGuiScaledHeight() / 2 + 24;
        int radius = 36;

        ensureColors();

        if (isActive() && bandCenter != null) {
            long elapsed = nowMillis() - needleStartMillis;
            if (elapsed >= 0L) {
                drawSkillCheckRing(graphics, centerX, centerY);
                double angle = SkillCheckJudge.angleAt(elapsed, SkillCheckSpec.DEFAULT);
                drawNeedle(graphics, centerX, centerY, 44, angle, 0xFFFF2626);
                drawKeyBadge(graphics, centerX, centerY);
            }
        }

        int gaugeWidth = 120;
        int gaugeX = centerX - gaugeWidth / 2;
        int gaugeY = centerY + radius + 16;
        blitTex(graphics, gaugeX - 2, gaugeY - 2, 0, 80, 124, 12, 124, 12);
        int filled = activeWork == null ? 0 : (int) (gaugeWidth * heldMillis / totalMillis());
        if (filled > 0) {
            boolean greatFlash = lastOutcome == CheckOutcome.GREAT && nowMillis() - lastOutcomeMillis < 400L;
            blitTex(graphics, gaugeX, gaugeY, 0, greatFlash ? 100 : 92, filled, 8, filled, 8);
        }
    }

}
