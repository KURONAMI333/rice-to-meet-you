package com.kuronami.ricetomeetyou.skillcheck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BooleanSupplier;

import com.kuronami.ricetomeetyou.work.HandWorkType;

import org.junit.jupiter.api.Test;

class CookingPlateGameTest {

    @Test
    void mapsEveryHandWorkTypeToExpectedMode() {
        assertEquals(CookingPlateGame.Mode.PINCH, CookingPlateGame.modeFor(HandWorkType.GRIP));
        assertEquals(CookingPlateGame.Mode.RHYTHM, CookingPlateGame.modeFor(HandWorkType.CUT));
        assertEquals(CookingPlateGame.Mode.RHYTHM, CookingPlateGame.modeFor(HandWorkType.POUND));
        assertEquals(CookingPlateGame.Mode.SWEEP, CookingPlateGame.modeFor(HandWorkType.TURN));
        assertEquals(CookingPlateGame.Mode.SWEEP, CookingPlateGame.modeFor(HandWorkType.MIX));
        assertEquals(CookingPlateGame.Mode.HOLD_RELEASE, CookingPlateGame.modeFor(HandWorkType.LIFT));
        assertEquals(CookingPlateGame.Mode.SPEED_KEEP, CookingPlateGame.modeFor(HandWorkType.SPIN));
    }

    @Test
    void pickModeFollowsWeightedMixPerWorkType() {
        assertDistribution(HandWorkType.GRIP,
                Map.of(CookingPlateGame.Mode.PINCH, 55, CookingPlateGame.Mode.HOLD_RELEASE, 25,
                        CookingPlateGame.Mode.RHYTHM, 20));
        assertDistribution(HandWorkType.CUT,
                Map.of(CookingPlateGame.Mode.RHYTHM, 55, CookingPlateGame.Mode.PINCH, 25,
                        CookingPlateGame.Mode.SWEEP, 20));
        assertDistribution(HandWorkType.POUND,
                Map.of(CookingPlateGame.Mode.RHYTHM, 55, CookingPlateGame.Mode.PINCH, 25,
                        CookingPlateGame.Mode.SWEEP, 20));
        assertDistribution(HandWorkType.TURN,
                Map.of(CookingPlateGame.Mode.SWEEP, 55, CookingPlateGame.Mode.RHYTHM, 25,
                        CookingPlateGame.Mode.PINCH, 20));
        assertDistribution(HandWorkType.MIX,
                Map.of(CookingPlateGame.Mode.SWEEP, 55, CookingPlateGame.Mode.RHYTHM, 25,
                        CookingPlateGame.Mode.PINCH, 20));
        assertDistribution(HandWorkType.LIFT,
                Map.of(CookingPlateGame.Mode.HOLD_RELEASE, 55, CookingPlateGame.Mode.SPEED_KEEP, 25,
                        CookingPlateGame.Mode.SWEEP, 20));
        assertDistribution(HandWorkType.SPIN,
                Map.of(CookingPlateGame.Mode.SPEED_KEEP, 55, CookingPlateGame.Mode.RHYTHM, 25,
                        CookingPlateGame.Mode.SWEEP, 20));
        assertTrue(java.util.Set.of(CookingPlateGame.Mode.PINCH, CookingPlateGame.Mode.HOLD_RELEASE,
                        CookingPlateGame.Mode.RHYTHM)
                .contains(CookingPlateGame.pickMode(null, new Random(1L))));
    }

    private static void assertDistribution(HandWorkType type, Map<CookingPlateGame.Mode, Integer> expectedPercents) {
        int samples = 10000;
        Random random = new Random(12345L + type.ordinal());
        Map<CookingPlateGame.Mode, Integer> counts = new EnumMap<>(CookingPlateGame.Mode.class);
        for (CookingPlateGame.Mode mode : CookingPlateGame.Mode.values()) {
            counts.put(mode, 0);
        }
        for (int i = 0; i < samples; i++) {
            CookingPlateGame.Mode mode = CookingPlateGame.pickMode(type, random);
            assertNotNull(mode);
            counts.merge(mode, 1, Integer::sum);
        }
        for (CookingPlateGame.Mode mode : CookingPlateGame.Mode.values()) {
            int expected = expectedPercents.getOrDefault(mode, 0) * samples / 100;
            assertEquals(expected, counts.get(mode), samples * 0.03, type + " " + mode);
        }
    }

    @Test
    void noModeAutoMissesWhenIdleBeforeInput() {
        for (CookingPlateGame.Mode mode : CookingPlateGame.Mode.values()) {
            CookingPlateGame game = new CookingPlateGame(HandWorkType.GRIP, mode, 3, 3000L, new Random(9L));
            game.tick(-1.0F);
            game.tick(Float.NaN);
            game.tick(Float.POSITIVE_INFINITY);
            tickSteps(game, 200, 0.05F); // 10 full seconds without pressing
            assertFalse(game.isFinished(), mode + " must keep looping until player acts");
            assertEquals(0, game.completedSteps(), mode + " must never auto-miss while idle");
            assertTrue(game.cursorPos() >= 0.0F && game.cursorPos() <= 1.0F);
        }
    }

    @Test
    void pinchLoopsAndGradesGreatGoodMissWithoutResettingProgress() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.GRIP, CookingPlateGame.Mode.PINCH,
                3, 3000L, new Random(1L));

        // Let it loop past one full bounce before pressing on the second pass
        tickSteps(game, 30, 0.05F);
        assertEquals(0, game.completedSteps());

        tickUntil(game, () -> Math.abs(0.5F - game.cursorPos()) <= 0.02F, 400, 0.005F);
        game.onPress();
        assertEquals(CheckOutcome.GREAT, game.lastOutcome());
        assertEquals(1, game.greatStreak());
        assertEquals(1, game.completedSteps());
        assertTrue(game.greatFlashSeconds() > 0.0F);
        assertEquals(0.0F, game.missShakeSeconds(), 1.0E-4F);

        tickSteps(game, 3, 0.05F);
        tickUntil(game, () -> {
            float d = Math.abs(0.5F - game.cursorPos());
            return d > 0.055F && d < 0.090F;
        }, 400, 0.005F);
        game.onPress();
        assertEquals(CheckOutcome.GOOD, game.lastOutcome());
        assertEquals(0, game.greatStreak());
        assertEquals(2, game.completedSteps());

        tickSteps(game, 3, 0.05F);
        tickUntil(game, () -> Math.abs(0.5F - game.cursorPos()) > 0.25F, 400, 0.005F);
        game.onPress();
        assertEquals(CheckOutcome.MISS, game.lastOutcome());
        assertTrue(game.isFinished());
        assertEquals(List.of(CheckOutcome.GREAT, CheckOutcome.GOOD, CheckOutcome.MISS),
                game.finalOutcomesForServer());
        assertEquals(1.0F, game.visualProgress(), 1.0E-4F);
        assertTrue(game.missShakeSeconds() > 0.0F);

        tickSteps(game, 10, 0.05F);
        assertEquals(0.0F, game.missShakeSeconds(), 1.0E-4F);
    }

    @Test
    void greatFlashDecaysAfterGreat() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.GRIP, CookingPlateGame.Mode.PINCH,
                1, 3000L, new Random(2L));
        tickUntil(game, () -> Math.abs(0.5F - game.cursorPos()) <= 0.015F, 400, 0.005F);
        game.onPress();
        assertEquals(CheckOutcome.GREAT, game.lastOutcome());
        float fullFlash = game.greatFlashSeconds();
        assertTrue(fullFlash > 0.0F && fullFlash <= 0.22F + 1.0E-4F);

        game.tick(0.05F);
        assertTrue(game.greatFlashSeconds() < fullFlash && game.greatFlashSeconds() > 0.0F);
        tickSteps(game, 5, 0.05F);
        assertEquals(0.0F, game.greatFlashSeconds(), 1.0E-4F);
    }

    @Test
    void rhythmLoopsWithoutAutoMissAndGradesInBothDirections() {
        boolean testedForward = false;
        boolean testedReversed = false;
        for (long seed = 0L; seed < 200L && !(testedForward && testedReversed); seed++) {
            CookingPlateGame game = new CookingPlateGame(HandWorkType.CUT, CookingPlateGame.Mode.RHYTHM,
                    3, 3000L, new Random(seed * 0x9E3779B97F4A7C15L + 13L));
            boolean reversed = game.isReversed();
            if ((reversed && testedReversed) || (!reversed && testedForward)) {
                continue;
            }
            List<Float> markers = game.markers();
            // Let cursor pass first marker and bounce back — must NOT auto-miss
            tickSteps(game, 40, 0.05F);
            assertEquals(0, game.completedSteps());

            tickUntil(game, () -> Math.abs(game.cursorPos() - markers.get(0)) <= 0.015F, 1200, 0.005F);
            game.onPress();
            assertEquals(CheckOutcome.GREAT, game.outcomes().get(0));
            assertEquals(markers.get(1), game.zoneCenter(), 1.0E-5F);

            tickSteps(game, 2, 0.05F);
            tickUntil(game, () -> {
                float d = Math.abs(game.cursorPos() - markers.get(1));
                return d > 0.055F && d < 0.090F;
            }, 1200, 0.005F);
            game.onPress();
            assertEquals(CheckOutcome.GOOD, game.outcomes().get(1));

            tickSteps(game, 2, 0.05F);
            tickUntil(game, () -> Math.abs(game.cursorPos() - markers.get(2)) > 0.20F, 1200, 0.005F);
            game.onPress();
            assertEquals(CheckOutcome.MISS, game.outcomes().get(2));
            assertTrue(game.isFinished());
            assertEquals(3, game.finalOutcomesForServer().size());
            if (reversed) {
                testedReversed = true;
            } else {
                testedForward = true;
            }
        }
        assertTrue(testedForward, "expected a forward rhythm seed");
        assertTrue(testedReversed, "expected a reversed rhythm seed");
    }

    @Test
    void sweepLoopsAndGradesConsistently() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.TURN, CookingPlateGame.Mode.SWEEP,
                2, 3000L, new Random(7L));
        assertTrue(game.zoneCenter() >= 0.24F && game.zoneCenter() <= 0.76F);
        float firstZone = game.zoneCenter();
        // Wait 2 seconds before pressing — loops without auto-miss
        tickSteps(game, 40, 0.05F);
        assertEquals(0, game.completedSteps());

        tickUntil(game, () -> Math.abs(game.cursorPos() - game.zoneCenter()) <= 0.015F, 1200, 0.002F);
        game.onPress();
        assertEquals(CheckOutcome.GREAT, game.outcomes().get(0));
        assertEquals(1, game.greatStreak());

        tickSteps(game, 3, 0.05F);
        assertTrue(Math.abs(game.zoneCenter() - firstZone) >= 0.18F - 1.0E-4F);
        tickUntil(game, () -> Math.abs(game.cursorPos() - game.zoneCenter()) <= 0.015F, 1200, 0.002F);
        game.onPress();
        assertEquals(CheckOutcome.GREAT, game.outcomes().get(1));
        assertEquals(2, game.greatStreak());
        assertTrue(game.isFinished());
    }

    @Test
    void holdReleaseBouncesAtTopWithoutAutoMissAndGradesOnRelease() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.LIFT, CookingPlateGame.Mode.HOLD_RELEASE,
                2, 3000L, new Random(11L));
        game.onPress();
        assertTrue(game.isHolding());
        // Hold for 3 full seconds past top — bounces cleanly, no auto-miss
        tickSteps(game, 60, 0.05F);
        assertEquals(0, game.completedSteps());
        assertTrue(game.isHolding());

        tickUntil(game, () -> game.cursorPos() >= 0.10F
                && Math.abs(game.releaseLandingPos() - game.zoneCenter()) <= 0.015F, 1000, 0.005F);
        game.onRelease();
        assertFalse(game.isHolding());
        assertEquals(CheckOutcome.GREAT, game.outcomes().get(0));

        // Second step: press and release far outside zone -> MISS
        tickSteps(game, 3, 0.05F);
        game.onPress();
        tickUntil(game, () -> game.cursorPos() >= 0.08F
                && Math.abs(game.releaseLandingPos() - game.zoneCenter()) > 0.20F, 1000, 0.005F);
        game.onRelease();
        assertEquals(CheckOutcome.MISS, game.outcomes().get(1));
        assertTrue(game.isFinished());
    }

    @Test
    void speedKeepWaitsForFirstPressThenGradesCheckpoints() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.SPIN, CookingPlateGame.Mode.SPEED_KEEP,
                2, 2600L, new Random(3L));
        // Idle before first press: timer stays at 0
        tickSteps(game, 60, 0.05F);
        assertFalse(game.isSpinStarted());
        assertEquals(0.0F, game.stepTimerFraction(), 1.0E-5F);
        assertEquals(0, game.completedSteps());

        // Start pumping
        game.onPress();
        assertTrue(game.isSpinStarted());
        for (int i = 0; i < 6000 && !game.isFinished(); i++) {
            if (game.cursorPos() <= game.zoneCenter() - 0.075F) {
                game.onPress();
            }
            game.tick(0.001F);
        }
        assertTrue(game.isFinished(), "pumping should complete both checkpoints");
        for (CheckOutcome outcome : game.outcomes()) {
            assertNotEquals(CheckOutcome.MISS, outcome, "pumped checkpoint must stay inside the band");
        }
    }

    @Test
    void allModesHaveBalancedZoneWidths() {
        for (CookingPlateGame.Mode mode : CookingPlateGame.Mode.values()) {
            CookingPlateGame game = new CookingPlateGame(HandWorkType.GRIP, mode, 2, 3000L, new Random(5L));
            assertTrue(game.greatHalfWidth() >= 0.044F && game.greatHalfWidth() <= 0.055F,
                    mode + " greatHalfWidth out of balanced range: " + game.greatHalfWidth());
            assertTrue(game.zoneHalfWidth() >= 0.095F && game.zoneHalfWidth() <= 0.120F,
                    mode + " zoneHalfWidth out of balanced range: " + game.zoneHalfWidth());
        }
    }

    @Test
    void nullTypeFallsBackToGrip() {
        CookingPlateGame game = new CookingPlateGame(null, CookingPlateGame.Mode.PINCH, 1, 1000L, new Random(1L));
        assertEquals(HandWorkType.GRIP, game.workType());
        assertEquals(CookingPlateGame.Mode.PINCH, game.mode());
        assertEquals(1, game.stepCount());
    }

    private static void tickSteps(CookingPlateGame game, int count, float dt) {
        for (int i = 0; i < count; i++) {
            game.tick(dt);
        }
    }

    private static void tickUntil(CookingPlateGame game, BooleanSupplier cond, int maxSteps, float dt) {
        for (int i = 0; i < maxSteps && !cond.getAsBoolean(); i++) {
            game.tick(dt);
        }
    }
}
