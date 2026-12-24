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
    void pinchGradesGreatGoodMissWithoutResettingProgress() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.GRIP, CookingPlateGame.Mode.PINCH,
                3, 3000L, new Random(1L));

        tickUntil(game, () -> game.cursorPos() >= 0.47F, 400, 0.01F);
        game.onPress();
        assertEquals(CheckOutcome.GREAT, game.lastOutcome());
        assertEquals(1, game.greatStreak());
        assertEquals(1, game.completedSteps());
        assertTrue(game.greatFlashSeconds() > 0.0F);
        assertEquals(0.0F, game.missShakeSeconds(), 1.0E-4F);

        tickSteps(game, 2, 0.05F);
        tickUntil(game, () -> game.cursorPos() >= 0.44F, 400, 0.01F);
        game.onPress();
        assertEquals(CheckOutcome.GOOD, game.lastOutcome());
        assertEquals(0, game.greatStreak());
        assertEquals(2, game.completedSteps());

        tickSteps(game, 2, 0.05F);
        game.onPress();
        assertEquals(CheckOutcome.MISS, game.lastOutcome());
        assertTrue(game.isFinished());
        assertEquals(List.of(CheckOutcome.GREAT, CheckOutcome.GOOD, CheckOutcome.MISS),
                game.finalOutcomesForServer());
        assertEquals(1.0F, game.visualProgress(), 1.0E-4F);
        assertTrue(game.missShakeSeconds() > 0.0F);
    }

    @Test
    void pinchAutoMissesWhenWindowClosesAndEffectsDecay() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.GRIP, CookingPlateGame.Mode.PINCH,
                1, 3000L, new Random(4L));
        tickUntil(game, game::isFinished, 400, 0.01F);
        assertTrue(game.isFinished());
        assertEquals(CheckOutcome.MISS, game.lastOutcome());
        assertEquals(1, game.finalOutcomesForServer().size());
        assertTrue(game.missShakeSeconds() > 0.0F);
        assertEquals(0.28F, game.missShakeSeconds(), 0.03F);

        tickSteps(game, 10, 0.05F);
        assertEquals(0.0F, game.missShakeSeconds(), 1.0E-4F);
    }

    @Test
    void greatFlashDecaysAfterGreat() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.GRIP, CookingPlateGame.Mode.PINCH,
                1, 3000L, new Random(2L));
        tickUntil(game, () -> game.cursorPos() >= 0.49F, 400, 0.01F);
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
    void rhythmMarkersRespectRangeAndDirectionAcrossSeeds() {
        boolean sawForward = false;
        boolean sawReversed = false;
        for (long seed = 0L; seed < 60L && !(sawForward && sawReversed); seed++) {
            for (int steps = 1; steps <= 4; steps++) {
                CookingPlateGame game = new CookingPlateGame(HandWorkType.CUT, CookingPlateGame.Mode.RHYTHM,
                        steps, 3000L, new Random(seed * 0x9E3779B97F4A7C15L + steps));
                List<Float> markers = game.markers();
                assertEquals(steps, markers.size());
                for (int i = 0; i < markers.size(); i++) {
                    float marker = markers.get(i);
                    assertTrue(marker >= 0.12F && marker <= 0.88F, "marker out of range: " + marker);
                    if (i > 0) {
                        if (game.isReversed()) {
                            assertTrue(markers.get(i - 1) > marker, "reversed markers must descend");
                        } else {
                            assertTrue(markers.get(i - 1) < marker, "forward markers must ascend");
                        }
                    }
                }
                if (steps == 1) {
                    if (game.isReversed()) {
                        sawReversed = true;
                        assertTrue(markers.get(0) >= 0.32F && markers.get(0) <= 0.58F);
                    } else {
                        sawForward = true;
                        assertTrue(markers.get(0) >= 0.42F && markers.get(0) <= 0.68F);
                    }
                }
                if (!game.isReversed()) {
                    assertEquals(markers.get(0), game.zoneCenter(), 1.0E-5F);
                }
            }
        }
        assertTrue(sawForward, "expected at least one forward rhythm seed");
        assertTrue(sawReversed, "expected at least one reversed rhythm seed");
    }

    @Test
    void rhythmAdvancesPastMissedMarkersAndGradesInBothDirections() {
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
            if (!reversed) {
                tickUntil(game, () -> game.cursorPos() >= markers.get(0) - 0.01F, 3000, 0.005F);
            } else {
                tickUntil(game, () -> game.cursorPos() <= markers.get(0) + 0.01F, 3000, 0.005F);
            }
            game.onPress();
            assertEquals(CheckOutcome.GREAT, game.outcomes().get(0));
            assertEquals(markers.get(1), game.zoneCenter(), 1.0E-5F);

            tickUntil(game, () -> game.completedSteps() >= 2, 3000, 0.005F);
            assertEquals(CheckOutcome.MISS, game.outcomes().get(1));
            assertEquals(markers.get(2), game.zoneCenter(), 1.0E-5F);

            if (!reversed) {
                tickUntil(game, () -> game.cursorPos() >= markers.get(2) - 0.055F, 3000, 0.005F);
            } else {
                tickUntil(game, () -> game.cursorPos() <= markers.get(2) + 0.055F, 3000, 0.005F);
            }
            game.onPress();
            assertEquals(CheckOutcome.GOOD, game.outcomes().get(2));
            assertTrue(game.isFinished());
            assertEquals(3, game.finalOutcomesForServer().size());
            if (reversed) {
                testedReversed = true;
            } else {
                testedForward = true;
            }
        }
        assertTrue(testedForward, "expected a forward rhythm seed to exercise");
        assertTrue(testedReversed, "expected a reversed rhythm seed to exercise");
    }

    @Test
    void sweepGradesAndNeverSoftlocks() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.TURN, CookingPlateGame.Mode.SWEEP,
                2, 3000L, new Random(7L));
        assertTrue(game.zoneCenter() >= 0.25F && game.zoneCenter() <= 0.75F);
        float firstZone = game.zoneCenter();
        tickUntil(game, () -> Math.abs(game.cursorPos() - game.zoneCenter()) <= 0.01F, 3000, 0.002F);
        game.onPress();
        assertEquals(CheckOutcome.GREAT, game.outcomes().get(0));
        assertEquals(1, game.greatStreak());

        tickSteps(game, 3, 0.05F);
        assertTrue(Math.abs(game.zoneCenter() - firstZone) >= 0.18F - 1.0E-4F);
        tickUntil(game, () -> Math.abs(game.cursorPos() - game.zoneCenter()) <= 0.01F, 3000, 0.002F);
        game.onPress();
        assertEquals(CheckOutcome.GREAT, game.outcomes().get(1));
        assertEquals(2, game.greatStreak());
        assertTrue(game.isFinished());
    }

    @Test
    void sweepAutoMissesWhenRoundTripCompletes() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.MIX, CookingPlateGame.Mode.SWEEP,
                1, 3000L, new Random(5L));
        tickUntil(game, game::isFinished, 400, 0.05F);
        assertTrue(game.isFinished());
        assertEquals(CheckOutcome.MISS, game.lastOutcome());
        assertEquals(1, game.finalOutcomesForServer().size());
    }

    @Test
    void holdReleaseGradesOnLandingAndAutoMissesOnOverhold() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.LIFT, CookingPlateGame.Mode.HOLD_RELEASE,
                2, 3000L, new Random(11L));
        game.onPress();
        assertTrue(game.isHolding());
        tickUntil(game, () -> game.cursorPos() >= 0.10F
                && Math.abs(game.releaseLandingPos() - game.zoneCenter()) <= 0.015F, 1000, 0.005F);
        float cursorBeforeRelease = game.cursorPos();
        assertEquals(Math.min(1.0F, cursorBeforeRelease + 0.035F), game.releaseLandingPos(), 1.0E-5F);
        game.onRelease();
        assertFalse(game.isHolding());
        assertEquals(CheckOutcome.GREAT, game.outcomes().get(0));

        game.onPress();
        assertTrue(game.isHolding());
        tickSteps(game, 5, 0.05F);
        assertTrue(game.cursorPos() >= 0.05F, "holding pressed during cooldown must rise after cooldown");
        tickUntil(game, game::isFinished, 400, 0.05F);
        assertEquals(CheckOutcome.MISS, game.outcomes().get(1));
        assertEquals(2, game.finalOutcomesForServer().size());
    }

    @Test
    void holdReleaseTimesOutWhenUnused() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.LIFT, CookingPlateGame.Mode.HOLD_RELEASE,
                1, 3000L, new Random(12L));
        tickUntil(game, game::isFinished, 400, 0.05F);
        assertTrue(game.isFinished());
        assertEquals(CheckOutcome.MISS, game.outcomes().get(0));
    }

    @Test
    void holdReleaseRiseSpeedDependsOnHoldTimeNotWaitTime() {
        CookingPlateGame immediate = new CookingPlateGame(HandWorkType.LIFT, CookingPlateGame.Mode.HOLD_RELEASE,
                1, 3000L, new Random(21L));
        CookingPlateGame delayed = new CookingPlateGame(HandWorkType.LIFT, CookingPlateGame.Mode.HOLD_RELEASE,
                1, 3000L, new Random(21L));
        tickSteps(delayed, 40, 0.05F); // wait 2.0s before pressing
        immediate.onPress();
        delayed.onPress();
        tickSteps(immediate, 10, 0.02F);
        tickSteps(delayed, 10, 0.02F);
        assertEquals(immediate.cursorPos(), delayed.cursorPos(), 1.0E-4F);
    }

    @Test
    void speedKeepGradesSweetBandAndLowSpeed() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.SPIN, CookingPlateGame.Mode.SPEED_KEEP,
                2, 2200L, new Random(3L));
        for (int i = 0; i < 6000 && !game.isFinished(); i++) {
            if (game.cursorPos() <= game.zoneCenter() - 0.080F) {
                game.onPress();
            }
            game.tick(0.001F);
        }
        assertTrue(game.isFinished(), "pumping should complete both checkpoints");
        List<CheckOutcome> outcomes = game.outcomes();
        assertEquals(2, outcomes.size());
        for (CheckOutcome outcome : outcomes) {
            assertNotEquals(CheckOutcome.MISS, outcome, "pumped checkpoint must stay inside the band");
        }

        CookingPlateGame idle = new CookingPlateGame(HandWorkType.SPIN, CookingPlateGame.Mode.SPEED_KEEP,
                2, 2200L, new Random(3L));
        tickUntil(idle, idle::isFinished, 400, 0.05F);
        assertTrue(idle.isFinished());
        assertEquals(CheckOutcome.MISS, idle.outcomes().get(0));
        assertEquals(CheckOutcome.MISS, idle.outcomes().get(1));
    }

    @Test
    void speedKeepZoneStaysWithinBounds() {
        for (long seed = 0L; seed < 20L; seed++) {
            CookingPlateGame game = new CookingPlateGame(HandWorkType.SPIN, CookingPlateGame.Mode.SPEED_KEEP,
                    3, 2600L, new Random(seed));
            for (int i = 0; i < 400 && !game.isFinished(); i++) {
                assertTrue(game.zoneCenter() >= 0.20F && game.zoneCenter() <= 0.80F,
                        "zone out of bounds: " + game.zoneCenter());
                float timer = game.stepTimerFraction();
                assertTrue(timer >= 0.0F && timer <= 1.0F);
                game.tick(0.05F);
            }
        }
    }

    @Test
    void idleTickingAlwaysTerminatesWithExactServerCountAndValidProgress() {
        for (HandWorkType type : HandWorkType.values()) {
            for (int steps = 1; steps <= 4; steps++) {
                CookingPlateGame game = new CookingPlateGame(type, steps, 3200L, new Random(steps * 31L));
                game.tick(-1.0F);
                game.tick(Float.NaN);
                game.tick(Float.POSITIVE_INFINITY);
                float prevProgress = 0.0F;
                for (int i = 0; i < 600 && !game.isFinished(); i++) {
                    game.tick(0.05F);
                    float p = game.visualProgress();
                    assertTrue(p >= prevProgress - 1.0E-5F && p <= 1.0F,
                            type + " progress out of bounds: " + p + " prev=" + prevProgress);
                    prevProgress = p;
                }
                assertTrue(game.isFinished(), type + " (" + steps + ") failed to finish when idle");
                List<CheckOutcome> out = game.finalOutcomesForServer();
                assertEquals(steps, out.size(), type + " result count mismatch");
                for (CheckOutcome o : out) {
                    assertNotNull(o);
                    assertEquals(CheckOutcome.MISS, o, type + " idle step should miss");
                }
                assertEquals(1.0F, game.visualProgress(), 1.0E-4F);
            }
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
