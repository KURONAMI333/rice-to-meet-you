package com.kuronami.ricetomeetyou.client;

import java.util.List;
import java.util.Random;

import com.mojang.blaze3d.platform.InputConstants;
//? if >=26.3 {
/*import net.minecraft.util.Util;
*///?} else {
import org.lwjgl.glfw.GLFW;
//?}

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.network.WorkCancelPayload;
import com.kuronami.ricetomeetyou.network.WorkCompletePayload;
import com.kuronami.ricetomeetyou.network.WorkStartPayload;
import com.kuronami.ricetomeetyou.register.ModSounds;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.skillcheck.CookingPlateGame;
import com.kuronami.ricetomeetyou.skillcheck.SkillCheckLayout;
import com.kuronami.ricetomeetyou.skillcheck.SkillCheckSpec;
import com.kuronami.ricetomeetyou.sound.SoundKit;
import com.kuronami.ricetomeetyou.work.HandWorkSoundPhase;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkSubmissionCheck;

//? if >=26.3 {
/*import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
*///?} else {
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//?}
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
//? if >=26.4 {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
*///?} else if >=26.1 {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
*///?} else {
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.GuiGraphics;
//?}
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
//? if <1.21.11 {
import net.minecraft.world.InteractionResultHolder;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 調理工程ごとに手触りが変わる和風「調理プレート」ミニゲームのクライアント統括（Fabric）。
 */
public final class SkillCheckClient {

    private static final Random GAME_RANDOM = new Random();

    private static final int ATLAS_W = 256;
    private static final int ATLAS_H = 128;
    private static final int PLATE_W = 148;
    private static final int PLATE_H = 36;
    private static final int TRACK_OFFSET_X = 28;
    private static final int TRACK_W = 100;

    private static final long FINISH_FLASH_MIN_MILLIS = 260L;
    private static final long SERVER_TIME_SAFETY_MILLIS = 120L;
    private static final float STAMP_DURATION_SECONDS = 0.28F;

    private static WorkStartPayload activeWork;
    private static CookingPlateGame activeGame;
    private static long workStartMillis;
    private static long lastGameUpdateMillis;
    private static long finishedAtMillis;
    private static int seenStepEvents;
    private static int selectedSlotAtStart;

    private static boolean initialUseHeld;
    private static boolean actionWasDown;
    private static boolean pendingJumpClick;
    private static CheckOutcome lastOutcome;

    private static boolean suppressJumpUntilRelease;
    private static int jumpReleaseGraceTicks;
    private static boolean suppressInteractUntilRelease;
    private static int interactReleaseGraceTicks;

    //? if >=1.21.11 {
    /*private static final Identifier TEX_PLATE = Identifier.fromNamespaceAndPath(
            RiceToMeetYou.MODID, "textures/gui/cooking_plate.png");
    *///?} else if >=1.21 {
    private static final ResourceLocation TEX_PLATE = ResourceLocation.fromNamespaceAndPath(
            RiceToMeetYou.MODID, "textures/gui/cooking_plate.png");
    //?} else {
    /*private static final ResourceLocation TEX_PLATE = com.kuronami.ricetomeetyou.compat.RL.of(
            RiceToMeetYou.MODID, "textures/gui/cooking_plate.png");
    *///?}

    private SkillCheckClient() {
    }

    public static void receiveStart(WorkStartPayload payload) {
        if (activeWork != null) {
            cancelActive();
        }
        long now = nowMillis();
        activeWork = payload;
        workStartMillis = now;
        lastGameUpdateMillis = now;
        finishedAtMillis = 0L;
        seenStepEvents = 0;
        lastOutcome = null;

        int steps = payload.needleFractions().size();
        activeGame = steps > 0
                ? new CookingPlateGame(payload.work(), steps, payload.totalMillis(), GAME_RANDOM)
                : null;

        Minecraft minecraft = Minecraft.getInstance();
        //? if >=1.21.11 {
        /*selectedSlotAtStart = minecraft.player != null ? minecraft.player.getInventory().getSelectedSlot() : 0;
        *///?} else {
        selectedSlotAtStart = minecraft.player != null ? minecraft.player.getInventory().selected : 0;
        //?}
        initialUseHeld = minecraft.options != null && minecraft.options.keyUse.isDown();
        actionWasDown = false;
        while (SkillCheckKeyMappings.SKILL_CHECK.consumeClick()) {
            // drain
        }
        playWorkSound(HandWorkSoundPhase.NEEDLE);
    }

    /** KeyboardHandler.keyPress から押下の瞬間に呼ぶ。 */
    public static void onRawKeyPress() {
        if (activeWork == null) {
            return;
        }
        armJumpSuppression();
        if (canOperate()) {
            syncGameAndInput(Minecraft.getInstance(), nowMillis());
        }
        while (SkillCheckKeyMappings.SKILL_CHECK.consumeClick()) {
            // drain
        }
    }

    public static boolean suppressesJump() {
        return activeWork != null || suppressJumpUntilRelease || jumpReleaseGraceTicks > 0;
    }

    public static boolean isJumpingBlocked() {
        return suppressesJump();
    }

    private static boolean suppressesInteract() {
        return activeWork != null || suppressInteractUntilRelease || interactReleaseGraceTicks > 0;
    }

    private static void armJumpSuppression() {
        suppressJumpUntilRelease = true;
        jumpReleaseGraceTicks = 2;
    }

    private static void armInteractSuppression(Minecraft minecraft) {
        if (minecraft.options != null
                && (minecraft.options.keyUse.isDown() || minecraft.options.keyAttack.isDown())) {
            suppressInteractUntilRelease = true;
        }
        interactReleaseGraceTicks = 4;
    }

    public static boolean isActive() {
        return activeGame != null && !activeGame.isFinished();
    }

    public static boolean isWorking() {
        return activeWork != null;
    }

    public static SkillCheckSpec currentSpec() {
        return SkillCheckSpec.DEFAULT;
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
        if (activeGame != null) {
            return activeGame.visualProgress();
        }
        long total = Math.max(1L, activeWork.totalMillis());
        long elapsed = Math.max(0L, nowMillis() - workStartMillis);
        return (float) Math.max(0.0D, Math.min(1.0D, (double) elapsed / total));
    }

    public static CheckOutcome lastOutcome() {
        return lastOutcome;
    }

    private static long requiredServerMillis() {
        if (activeWork == null) {
            return 0L;
        }
        int steps = activeWork.needleFractions().size();
        if (steps <= 0) {
            return Math.max(1L, activeWork.totalMillis());
        }
        long total = Math.max(1L, activeWork.totalMillis());
        return WorkSubmissionCheck.shortestWaitMillis(steps, total) + SERVER_TIME_SAFETY_MILLIS;
    }

    private static void cancelActive() {
        if (activeWork == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (isJumpKeyPhysicallyDown(minecraft)) {
            armJumpSuppression();
        }
        armInteractSuppression(minecraft);
        BlockPos pos = activeWork.pos();
        long workId = activeWork.workId();
        clearWorkState();
        sendIfConnected(new WorkCancelPayload(pos, workId));
    }

    private static void completeActive() {
        if (activeWork == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (isJumpKeyPhysicallyDown(minecraft)) {
            armJumpSuppression();
        }
        armInteractSuppression(minecraft);
        BlockPos pos = activeWork.pos();
        List<CheckOutcome> results = activeGame != null ? activeGame.finalOutcomesForServer() : List.of();
        playWorkSound(HandWorkSoundPhase.COMPLETE);
        clearWorkState();
        sendIfConnected(new WorkCompletePayload(pos, results));
    }

    private static void clearWorkState() {
        activeWork = null;
        activeGame = null;
        workStartMillis = 0L;
        lastGameUpdateMillis = 0L;
        finishedAtMillis = 0L;
        seenStepEvents = 0;
        initialUseHeld = false;
        actionWasDown = false;
        pendingJumpClick = false;
    }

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

    public static void registerInput() {
        //? if >=26.4 {
        /*HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "skill_check_hud"),
                SkillCheckClient::onRender);
        *///?} else if >=26.1 {
        /*HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "skill_check_hud"),
                SkillCheckClient::onRender);
        *///?} else {
        HudRenderCallback.EVENT.register((gui, delta) -> onRender(gui, delta));
        //?}
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            clearWorkState();
            CutWorkState.clearAll();
            lastOutcome = null;
            suppressJumpUntilRelease = false;
            jumpReleaseGraceTicks = 0;
            suppressInteractUntilRelease = false;
            interactReleaseGraceTicks = 0;
            MachineSoundPool.clear();
        });
        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
                level.isClientSide() && suppressesInteract()
                        ? InteractionResult.CONSUME : InteractionResult.PASS);
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) ->
                level.isClientSide() && suppressesInteract()
                        ? InteractionResult.CONSUME : InteractionResult.PASS);
        UseItemCallback.EVENT.register((player, level, hand) -> {
            //? if >=1.21.11 {
            /*return !level.isClientSide() || !suppressesInteract()
                    ? InteractionResult.PASS : InteractionResult.CONSUME;
            *///?} else {
            if (!level.isClientSide() || !suppressesInteract()) {
                return InteractionResultHolder.pass(player.getItemInHand(hand));
            }
            return InteractionResultHolder.consume(player.getItemInHand(hand));
            //?}
        });
    }

    public static void onClientTick() {
        Minecraft minecraft = Minecraft.getInstance();
        boolean working = activeWork != null && minecraft.player != null;
        CutWorkState.set(working, working ? minecraft.player.getId() : -1,
                working ? activeWork.work() : null, working ? workProgress() : 0.0F);
        updateJumpSuppression(minecraft);
        updateInteractSuppression(minecraft);

        if (activeWork == null) {
            return;
        }

        Player player = minecraft.player;
        if (player == null) {
            cancelActive();
            return;
        }

        boolean gameFinished = activeGame != null && activeGame.isFinished();
        if (!gameFinished) {
            boolean lookingAtTarget = minecraft.hitResult instanceof BlockHitResult hit
                    && hit.getBlockPos().equals(activeWork.pos());
            //? if >=1.21.11 {
            /*boolean sameSlot = player.getInventory().getSelectedSlot() == selectedSlotAtStart;
            *///?} else {
            boolean sameSlot = player.getInventory().selected == selectedSlotAtStart;
            //?}
            if (!canOperate() || !sameSlot || !lookingAtTarget) {
                cancelActive();
                return;
            }
        }

        long now = nowMillis();
        syncGameAndInput(minecraft, now);

        if (activeGame == null) {
            long total = Math.max(1L, activeWork.totalMillis());
            if (now - workStartMillis >= total) {
                completeActive();
            }
            return;
        }

        if (activeGame.isFinished()) {
            if (finishedAtMillis == 0L) {
                finishedAtMillis = now;
            }
            boolean flashDone = now - finishedAtMillis >= FINISH_FLASH_MIN_MILLIS;
            boolean serverReady = now - workStartMillis >= requiredServerMillis();
            if (flashDone && serverReady) {
                completeActive();
            }
        }
    }

    private static void syncGameAndInput(Minecraft minecraft, long now) {
        if (activeWork == null || activeGame == null) {
            return;
        }
        long dtMillis = Math.max(0L, now - lastGameUpdateMillis);
        lastGameUpdateMillis = now;
        if (dtMillis > 0L) {
            activeGame.tick(dtMillis / 1000.0F);
            drainStepEvents();
        }
        if (minecraft.options == null) {
            return;
        }
        boolean useDown = minecraft.options.keyUse.isDown();
        if (initialUseHeld && !useDown) {
            initialUseHeld = false;
        }
        boolean effectiveUse = useDown && !initialUseHeld;
        boolean attackDown = minecraft.options.keyAttack.isDown();
        boolean jumpDown = minecraft.options.keyJump.isDown() || pendingJumpClick;
        pendingJumpClick = false;
        boolean keyDown = isSpaceDown() || SkillCheckKeyMappings.SKILL_CHECK.isDown() || jumpDown;
        boolean actionDown = effectiveUse || attackDown || keyDown;

        if (actionDown && !actionWasDown) {
            actionWasDown = true;
            activeGame.onPress();
            drainStepEvents();
        } else if (!actionDown && actionWasDown) {
            actionWasDown = false;
            activeGame.onRelease();
            drainStepEvents();
        }
        if (activeGame.isFinished() && finishedAtMillis == 0L) {
            finishedAtMillis = now;
        }
    }

    private static void drainStepEvents() {
        if (activeGame == null || activeGame.stepEventCount() <= seenStepEvents) {
            return;
        }
        seenStepEvents = activeGame.stepEventCount();
        CheckOutcome out = activeGame.lastOutcome();
        if (out == null) {
            return;
        }
        lastOutcome = out;
        if (out == CheckOutcome.GREAT || out == CheckOutcome.GOOD) {
            CutWorkState.triggerBeatSnap();
        }
        if (out == CheckOutcome.GREAT) {
            float pitch = 1.25F + Math.min(4, Math.max(0, activeGame.greatStreak() - 1)) * 0.14F;
            playNeedleSuccess(0.78F, pitch);
            playWorkSound(HandWorkSoundPhase.NEEDLE);
        } else if (out == CheckOutcome.GOOD) {
            playNeedleSuccess(0.55F, 1.05F);
            playWorkSound(HandWorkSoundPhase.NEEDLE);
        } else {
            playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 0.85F, 0.65F);
        }
    }

    private static void updateJumpSuppression(Minecraft minecraft) {
        boolean working = activeWork != null;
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

    private static void updateInteractSuppression(Minecraft minecraft) {
        if (activeWork != null) {
            return;
        }
        if (!suppressInteractUntilRelease && interactReleaseGraceTicks <= 0) {
            return;
        }
        boolean held = minecraft.options != null
                && (minecraft.options.keyUse.isDown() || minecraft.options.keyAttack.isDown());
        if (held) {
            suppressInteractUntilRelease = true;
            interactReleaseGraceTicks = 2;
        } else {
            suppressInteractUntilRelease = false;
            if (interactReleaseGraceTicks > 0) {
                interactReleaseGraceTicks--;
            }
        }
    }

    private static void drainJumpClicks(Minecraft minecraft) {
        if (minecraft.options == null) {
            return;
        }
        while (minecraft.options.keyJump.consumeClick()) {
            if (activeWork != null) {
                pendingJumpClick = true;
            }
        }
    }

    private static boolean isJumpKeyPhysicallyDown(Minecraft minecraft) {
        if (minecraft.options == null) {
            return false;
        }
        if (minecraft.options.keyJump.isDown() || isSpaceDown()) {
            return true;
        }
        //? if >=26.3 {
        /*InputConstants.Key jumpKey = KeyMappingHelper.getBoundKeyOf(minecraft.options.keyJump);
        *///?} else {
        InputConstants.Key jumpKey = KeyBindingHelper.getBoundKeyOf(minecraft.options.keyJump);
        //?}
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

    private static boolean isSpaceDown() {
        Minecraft minecraft = Minecraft.getInstance();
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

    //? if >=26.4 {
    /*public static void onRender(GuiGraphicsExtractor graphics) {
    *///?} else if >=26.1 {
    /*public static void onRender(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker tickDelta) {
    *///?} else if >=1.21 {
    public static void onRender(GuiGraphics graphics, net.minecraft.client.DeltaTracker tickDelta) {
    //?} else {
    /*public static void onRender(GuiGraphics graphics, float tickDelta) {
    *///?}
        if (activeWork == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (canOperate()) {
            syncGameAndInput(minecraft, nowMillis());
        }
        if (activeWork == null) {
            return;
        }
        int cx = minecraft.getWindow().getGuiScaledWidth() / 2;
        int plateY = computePlateY(minecraft);
        drawCookingPlate(graphics, cx, plateY);
    }

    private static int computePlateY(Minecraft minecraft) {
        int guiH = minecraft.getWindow().getGuiScaledHeight();
        var player = minecraft.player;
        if (player == null) {
            return SkillCheckLayout.plateY(guiH);
        }
        boolean survivalStatus = minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer();
        boolean showAir = player.isEyeInFluid(net.minecraft.tags.FluidTags.WATER)
                || player.getAirSupply() < player.getMaxAirSupply();
        int vehicleHearts = player.getVehicle() instanceof net.minecraft.world.entity.LivingEntity mount
                ? (int) Math.ceil(mount.getMaxHealth() / 2.0F)
                : 0;
        int clearance = SkillCheckLayout.survivalBottomClearance(
                survivalStatus,
                player.getMaxHealth(),
                player.getHealth(),
                player.getAbsorptionAmount(),
                player.getArmorValue(),
                showAir,
                vehicleHearts);
        return SkillCheckLayout.plateY(guiH, clearance);
    }

    //? if >=26.1 {
    /*private static void drawCookingPlate(GuiGraphicsExtractor graphics, int cx, int plateY) {
    *///?} else {
    private static void drawCookingPlate(GuiGraphics graphics, int cx, int plateY) {
    //?}
        CookingPlateGame game = activeGame;
        int shakeX = 0;
        int frameV = 0;
        if (game != null) {
            if (game.greatFlashSeconds() > 0.0F) {
                frameV = 40;
            }
            if (game.missShakeSeconds() > 0.0F) {
                frameV = 80;
                float t = game.missShakeSeconds() / 0.28F;
                shakeX = Math.round((float) Math.sin(t * Math.PI * 4.0D) * t * 3.0F);
            }
        }

        int plateX = cx - PLATE_W / 2 + shakeX;
        blitAtlas(graphics, plateX, plateY, 0, frameV, PLATE_W, PLATE_H);

        drawWorkIcon(graphics, plateX + 10, plateY + 12, activeWork.work());

        int trackX = plateX + TRACK_OFFSET_X;
        if (game == null) {
            blitAtlas(graphics, trackX, plateY + 10, 152, 0, TRACK_W, 16);
            int fillW = Math.max(0, Math.min(98, Math.round(workProgress() * 98.0F)));
            if (fillW > 0) {
                blitAtlas(graphics, trackX + 1, plateY + 12, 152, 50, fillW, 12);
            }
            return;
        }

        switch (game.mode()) {
            case PINCH -> drawPinchTrack(graphics, trackX, plateY, game);
            case RHYTHM -> drawRhythmTrack(graphics, trackX, plateY, game);
            case SWEEP -> drawSweepTrack(graphics, trackX, plateY, game);
            case HOLD_RELEASE -> drawHoldReleaseTrack(graphics, trackX, plateY, game);
            case SPEED_KEEP -> drawSpeedKeepTrack(graphics, trackX, plateY, game);
        }

        if (game.lastOutcome() != null && game.lastHitAgeSeconds() < STAMP_DURATION_SECONDS) {
            float t = game.lastHitAgeSeconds() / STAMP_DURATION_SECONDS;
            int popY = plateY - 14 - Math.round(t * 3.0F);
            if (game.lastOutcome() == CheckOutcome.GREAT) {
                blitAtlas(graphics, cx - 9, popY, 198, 110, 18, 14);
            } else if (game.lastOutcome() == CheckOutcome.GOOD) {
                blitAtlas(graphics, cx - 9, popY, 218, 110, 18, 14);
            } else {
                blitAtlas(graphics, cx - 8, popY, 238, 110, 16, 14);
            }
        }

        drawStepDots(graphics, cx, plateY + SkillCheckLayout.DOTS_OFFSET_Y, game);
        drawKeyHint(graphics, cx, plateY + SkillCheckLayout.KEY_HINT_OFFSET_Y, game);
    }

    //? if >=26.1 {
    /*private static void drawPinchTrack(GuiGraphicsExtractor g, int trackX, int plateY, CookingPlateGame game) {
    *///?} else {
    private static void drawPinchTrack(GuiGraphics g, int trackX, int plateY, CookingPlateGame game) {
    //?}
        blitAtlas(g, trackX, plateY + 10, 152, 0, TRACK_W, 16);
        drawZoneHighlight(g, trackX, plateY + 11, 14, 0.5F, game.zoneHalfWidth(), game.greatHalfWidth());
        g.fill(trackX + 49, plateY + 11, trackX + 51, plateY + 25, 0xCCFFF2B2);
        float p = Math.max(0.0F, Math.min(0.64F, game.cursorPos()));
        int leftX = trackX + Math.round(p * TRACK_W) - 6;
        int rightX = trackX + Math.round((1.0F - p) * TRACK_W);
        blitAtlas(g, leftX, plateY + 8, 152, 80, 6, 20);
        blitAtlas(g, rightX, plateY + 8, 160, 80, 6, 20);
    }

    //? if >=26.1 {
    /*private static void drawRhythmTrack(GuiGraphicsExtractor g, int trackX, int plateY, CookingPlateGame game) {
    *///?} else {
    private static void drawRhythmTrack(GuiGraphics g, int trackX, int plateY, CookingPlateGame game) {
    //?}
        boolean isCut = game.workType() == HandWorkType.CUT;
        if (isCut) {
            blitAtlas(g, trackX, plateY + 11, 152, 18, TRACK_W, 14);
        } else {
            blitAtlas(g, trackX, plateY + 12, 152, 64, TRACK_W, 12);
        }
        List<Float> markers = game.markers();
        List<CheckOutcome> done = game.outcomes();
        for (int i = 0; i < markers.size(); i++) {
            int mx = trackX + Math.round(markers.get(i) * TRACK_W);
            if (i < done.size()) {
                int col = done.get(i) == CheckOutcome.GREAT ? 0xEEFFE066
                        : (done.get(i) == CheckOutcome.GOOD ? 0xCC4EA874 : 0xAA8A2C24);
                g.fill(mx - 1, plateY + 11, mx + 1, plateY + 25, col);
            } else if (i == done.size()) {
                g.fill(mx - 5, plateY + 11, mx + 5, plateY + 25, 0x88E5A235);
                g.fill(mx - 2, plateY + 10, mx + 2, plateY + 26, 0xCCFFE57A);
                g.fill(mx - 1, plateY + 9, mx + 1, plateY + 27, 0xFFFFF8D0);
            } else {
                g.fill(mx - 3, plateY + 12, mx + 3, plateY + 24, 0x44B88232);
                g.fill(mx - 1, plateY + 11, mx + 1, plateY + 25, 0xAAD8C48A);
            }
        }
        int cx = trackX + Math.round(Math.max(0.0F, Math.min(1.0F, game.cursorPos())) * TRACK_W);
        if (isCut) {
            blitAtlas(g, cx - 2, plateY + 6, 168, 80, 5, 24);
        } else {
            blitAtlas(g, cx - 2, plateY + 9, 176, 80, 5, 18);
        }
    }

    //? if >=26.1 {
    /*private static void drawSweepTrack(GuiGraphicsExtractor g, int trackX, int plateY, CookingPlateGame game) {
    *///?} else {
    private static void drawSweepTrack(GuiGraphics g, int trackX, int plateY, CookingPlateGame game) {
    //?}
        boolean isTurn = game.workType() == HandWorkType.TURN;
        if (isTurn) {
            blitAtlas(g, trackX, plateY + 11, 152, 34, TRACK_W, 14);
            drawZoneHighlight(g, trackX, plateY + 12, 12, game.zoneCenter(), game.zoneHalfWidth(), game.greatHalfWidth());
        } else {
            blitAtlas(g, trackX, plateY + 10, 152, 0, TRACK_W, 16);
            drawZoneHighlight(g, trackX, plateY + 11, 14, game.zoneCenter(), game.zoneHalfWidth(), game.greatHalfWidth());
        }
        int cx = trackX + Math.round(Math.max(0.0F, Math.min(1.0F, game.cursorPos())) * TRACK_W);
        blitAtlas(g, cx - 2, plateY + 9, 176, 80, 5, 18);
    }

    //? if >=26.1 {
    /*private static void drawHoldReleaseTrack(GuiGraphicsExtractor g, int trackX, int plateY, CookingPlateGame game) {
    *///?} else {
    private static void drawHoldReleaseTrack(GuiGraphics g, int trackX, int plateY, CookingPlateGame game) {
    //?}
        blitAtlas(g, trackX, plateY + 11, 152, 34, TRACK_W, 14);
        int fillW = Math.max(0, Math.min(98, Math.round(game.cursorPos() * 98.0F)));
        if (fillW > 0) {
            blitAtlas(g, trackX + 1, plateY + 12, 152, 50, fillW, 12);
        }
        float dist = Math.abs(game.releaseLandingPos() - game.zoneCenter());
        boolean inGood = game.isHolding() && dist <= game.zoneHalfWidth();
        boolean inGreat = game.isHolding() && dist <= game.greatHalfWidth();
        int zMin = trackX + Math.max(1, Math.round((game.zoneCenter() - game.zoneHalfWidth()) * TRACK_W));
        int zMax = trackX + Math.min(99, Math.round((game.zoneCenter() + game.zoneHalfWidth()) * TRACK_W));
        int gMin = trackX + Math.max(1, Math.round((game.zoneCenter() - game.greatHalfWidth()) * TRACK_W));
        int gMax = trackX + Math.min(99, Math.round((game.zoneCenter() + game.greatHalfWidth()) * TRACK_W));
        if (inGood) {
            g.fill(zMin - 1, plateY + 9, zMax + 1, plateY + 27, inGreat ? 0x66FFF4A8 : 0x44FFD866);
        }
        int bracketCol = inGreat ? 0xFFFFF8B8 : (inGood ? 0xFFFFD859 : 0xFFE6A23C);
        int coreCol = inGreat ? 0xCCFFFFD4 : (inGood ? 0x99FFF1A0 : 0x66FFF1A0);
        g.fill(zMin, plateY + 10, zMax, plateY + 12, bracketCol);
        g.fill(zMin, plateY + 24, zMax, plateY + 26, bracketCol);
        g.fill(gMin, plateY + 10, gMax, plateY + 26, coreCol);
        int landX = trackX + Math.round(Math.max(0.0F, Math.min(1.0F, game.releaseLandingPos())) * TRACK_W);
        g.fill(landX - 1, plateY + 12, landX + 1, plateY + 24, inGood ? 0xFFFFFFFF : 0x99FFFFFF);
        int cx = trackX + Math.round(Math.max(0.0F, Math.min(1.0F, game.cursorPos())) * TRACK_W);
        if (inGood) {
            g.fill(cx - 3, plateY + 8, cx + 4, plateY + 28, inGreat ? 0x88FFF8B8 : 0x55FFE47A);
        }
        blitAtlas(g, cx - 2, plateY + 9, 176, 80, 5, 18);
    }

    //? if >=26.1 {
    /*private static void drawSpeedKeepTrack(GuiGraphicsExtractor g, int trackX, int plateY, CookingPlateGame game) {
    *///?} else {
    private static void drawSpeedKeepTrack(GuiGraphics g, int trackX, int plateY, CookingPlateGame game) {
    //?}
        blitAtlas(g, trackX, plateY + 11, 152, 34, TRACK_W, 14);
        drawZoneHighlight(g, trackX, plateY + 12, 12, game.zoneCenter(), game.zoneHalfWidth(), game.greatHalfWidth());
        int fillW = Math.max(0, Math.min(98, Math.round(game.cursorPos() * 98.0F)));
        if (fillW > 0) {
            boolean inSweet = Math.abs(game.cursorPos() - game.zoneCenter()) <= game.zoneHalfWidth();
            int barCol = inSweet ? 0xBB7AD7F0 : 0x998DA8B8;
            g.fill(trackX + 1, plateY + 14, trackX + 1 + fillW, plateY + 22, barCol);
        }
        int timerW = Math.max(0, Math.min(98, Math.round(game.stepTimerFraction() * 98.0F)));
        if (timerW > 0) {
            g.fill(trackX + 1, plateY + 23, trackX + 1 + timerW, plateY + 25, 0xFFEED37C);
        }
        int cx = trackX + Math.round(Math.max(0.0F, Math.min(1.0F, game.cursorPos())) * TRACK_W);
        blitAtlas(g, cx - 2, plateY + 9, 176, 80, 5, 18);
    }

    //? if >=26.1 {
    /*private static void drawZoneHighlight(GuiGraphicsExtractor g, int trackX, int y, int h,
                                          float center, float goodHalf, float greatHalf) {
    *///?} else {
    private static void drawZoneHighlight(GuiGraphics g, int trackX, int y, int h,
                                          float center, float goodHalf, float greatHalf) {
    //?}
        int zMin = trackX + Math.max(1, Math.round((center - goodHalf) * TRACK_W));
        int zMax = trackX + Math.min(TRACK_W - 1, Math.round((center + goodHalf) * TRACK_W));
        int gMin = trackX + Math.max(1, Math.round((center - greatHalf) * TRACK_W));
        int gMax = trackX + Math.min(TRACK_W - 1, Math.round((center + greatHalf) * TRACK_W));
        g.fill(zMin, y, zMax, y + h, 0x66D99330);
        g.fill(gMin, y, gMax, y + h, 0xAAFFE26A);
    }

    //? if >=26.1 {
    /*private static void drawWorkIcon(GuiGraphicsExtractor g, int x, int y, HandWorkType type) {
    *///?} else {
    private static void drawWorkIcon(GuiGraphics g, int x, int y, HandWorkType type) {
    //?}
        int u;
        int v;
        if (type == null) {
            u = 184;
            v = 80;
        } else {
            switch (type) {
                case GRIP -> { u = 184; v = 80; }
                case CUT -> { u = 198; v = 96; }
                case TURN -> { u = 198; v = 80; }
                case LIFT -> { u = 212; v = 80; }
                case MIX -> { u = 240; v = 80; }
                case SPIN -> { u = 184; v = 96; }
                case POUND -> { u = 226; v = 80; }
                default -> { u = 184; v = 80; }
            }
        }
        blitAtlas(g, x, y, u, v, 12, 12);
    }

    //? if >=26.1 {
    /*private static void drawStepDots(GuiGraphicsExtractor g, int cx, int y, CookingPlateGame game) {
    *///?} else {
    private static void drawStepDots(GuiGraphics g, int cx, int y, CookingPlateGame game) {
    //?}
        int count = game.stepCount();
        int spacing = 10;
        int totalW = (count - 1) * spacing + 7;
        int startX = cx - totalW / 2;
        List<CheckOutcome> done = game.outcomes();
        for (int i = 0; i < count; i++) {
            int dotU;
            if (i < done.size()) {
                CheckOutcome o = done.get(i);
                dotU = o == CheckOutcome.GREAT ? 152 : (o == CheckOutcome.GOOD ? 161 : 170);
            } else if (i == done.size()) {
                dotU = 188;
            } else {
                dotU = 179;
            }
            blitAtlas(g, startX + i * spacing, y, dotU, 112, 7, 7);
        }
    }

    //? if >=26.1 {
    /*private static void drawKeyHint(GuiGraphicsExtractor g, int cx, int y, CookingPlateGame game) {
    *///?} else {
    private static void drawKeyHint(GuiGraphics g, int cx, int y, CookingPlateGame game) {
    //?}
        Font font = Minecraft.getInstance().font;
        if (font == null) {
            return;
        }
        Component keyLabel = SkillCheckKeyMappings.SKILL_CHECK.isUnbound()
                ? Component.translatable("key.keyboard.space")
                : SkillCheckKeyMappings.SKILL_CHECK.getTranslatedKeyMessage();
        String actionKey = switch (game.mode()) {
            case HOLD_RELEASE -> "hud.rice_to_meet_you.skill_hold";
            case SPEED_KEEP -> "hud.rice_to_meet_you.skill_mash";
            case PINCH, RHYTHM, SWEEP -> "hud.rice_to_meet_you.skill_press";
        };
        Component actionLabel = Component.translatable(actionKey);
        int keyW = font.width(keyLabel);
        int actionW = font.width(actionLabel);
        int pillW = keyW + 8;
        int gap = 4;
        int totalW = pillW + gap + actionW + 6;
        int left = cx - totalW / 2;
        int top = y;
        int h = 11;
        g.fill(left, top, left + totalW, top + h, 0xB8211914);
        g.fill(left + 1, top, left + pillW + 1, top + 1, 0xFFE6C87A);
        g.fill(left + 1, top + h - 1, left + pillW + 1, top + h, 0xFF9C7B42);
        g.fill(left + 1, top + 1, left + pillW + 1, top + h - 1, 0xCC3B2D22);
        int textY = top + 2;
        //? if >=26.1 {
        /*g.text(font, keyLabel, left + 5, textY, 0xFFFFEBA8, false);
        g.text(font, actionLabel, left + pillW + gap + 2, textY, 0xFFF2E8D5, false);
        *///?} else {
        g.drawString(font, keyLabel, left + 5, textY, 0xFFFFEBA8, false);
        g.drawString(font, actionLabel, left + pillW + gap + 2, textY, 0xFFF2E8D5, false);
        //?}
    }

    //? if >=26.4 {
    /*private static void blitAtlas(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int w, int h) {
        graphics.blit(GuiPipeline.TEXTURED, TEX_PLATE,
                x, y, (float) u, (float) v, w, h, w, h, ATLAS_W, ATLAS_H, 0xFFFFFFFF);
    }
    *///?} else if >=26.1 {
    /*private static void blitAtlas(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int w, int h) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEX_PLATE,
                x, y, (float) u, (float) v, w, h, w, h, ATLAS_W, ATLAS_H, 0xFFFFFFFF);
    }
    *///?} else {
    private static void blitAtlas(GuiGraphics graphics, int x, int y, int u, int v, int w, int h) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(TEX_PLATE, x, y, w, h, (float) u, (float) v, w, h, ATLAS_W, ATLAS_H);
    }
    //?}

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
