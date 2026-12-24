package com.kuronami.ricetomeetyou.skillcheck;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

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
    void pinchGradesGreatGoodMissWithoutResettingProgress() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.GRIP, 3, 3000L, new Random(1L));

        // Step 1: GREAT at center (~0.50)
        tickUntil(game, () -> game.cursorPos() >= 0.49F, 40);
        game.onPress();
        assertEquals(CheckOutcome.GREAT, game.lastOutcome());
        assertEquals(1, game.greatStreak());
        assertEquals(1, game.completedSteps());

        // Step 2: wait out cooldown, then GOOD (~0.40)
        tickSteps(game, 5, 0.05F);
        tickUntil(game, () -> game.cursorPos() >= 0.40F, 40);
        game.onPress();
        assertEquals(CheckOutcome.GOOD, game.lastOutcome());
        assertEquals(0, game.greatStreak());
        assertEquals(2, game.completedSteps());

        // Step 3: wait out cooldown, then immediate early press -> MISS (must NOT reset)
        tickSteps(game, 5, 0.05F);
        game.onPress();
        assertEquals(CheckOutcome.MISS, game.lastOutcome());
        assertTrue(game.isFinished());
        assertEquals(List.of(CheckOutcome.GREAT, CheckOutcome.GOOD, CheckOutcome.MISS),
                game.finalOutcomesForServer());
        assertEquals(1.0F, game.visualProgress(), 1.0E-4F);
    }

    @Test
    void rhythmAdvancesPastMissedMarkersAndGradesHits() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.CUT, 3, 3000L, new Random(42L));
        List<Float> markers = game.markers();
        assertEquals(3, markers.size());
        assertTrue(markers.get(0) < markers.get(1) && markers.get(1) < markers.get(2));

        // Hit marker 0 for GREAT
        tickUntil(game, () -> Math.abs(game.cursorPos() - markers.get(0)) <= 0.03F, 120);
        game.onPress();
        assertEquals(CheckOutcome.GREAT, game.outcomes().get(0));

        // Skip marker 1 -> auto MISS
        tickUntil(game, () -> game.completedSteps() >= 2, 120);
        assertEquals(CheckOutcome.MISS, game.outcomes().get(1));

        // Hit marker 2 slightly off for GOOD
        tickUntil(game, () -> game.cursorPos() >= markers.get(2) - 0.085F, 120);
        game.onPress();
        assertEquals(CheckOutcome.GOOD, game.outcomes().get(2));
        assertTrue(game.isFinished());
        assertEquals(3, game.finalOutcomesForServer().size());
    }

    @Test
    void sweepGradesAndNeverSoftlocks() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.TURN, 2, 3000L, new Random(7L));
        tickUntil(game, () -> Math.abs(game.cursorPos() - game.zoneCenter()) <= 0.03F, 120);
        game.onPress();
        assertEquals(CheckOutcome.GREAT, game.outcomes().get(0));
        assertEquals(1, game.greatStreak());

        // Cooldown then hit second center
        tickSteps(game, 5, 0.05F);
        tickUntil(game, () -> Math.abs(game.cursorPos() - game.zoneCenter()) <= 0.03F, 120);
        game.onPress();
        assertEquals(CheckOutcome.GREAT, game.outcomes().get(1));
        assertEquals(2, game.greatStreak());
        assertTrue(game.isFinished());
    }

    @Test
    void holdReleaseGradesOnReleaseAndAutoMissesOnOverhold() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.LIFT, 2, 3000L, new Random(11L));
        game.onPress();
        assertTrue(game.isHolding());
        tickUntil(game, () -> Math.abs(game.cursorPos() - game.zoneCenter()) <= 0.03F, 80);
        game.onRelease();
        assertFalse(game.isHolding());
        assertEquals(CheckOutcome.GREAT, game.outcomes().get(0));

        // Second step: press during cooldown and keep holding -> starts rising smoothly right after cooldown
        game.onPress();
        assertTrue(game.isHolding());
        tickUntil(game, CookingPlateGameTest.isCursorAtOrAbove(game, 0.25F), 40);
        assertTrue(game.cursorPos() >= 0.25F, "holding pressed during cooldown must rise after cooldown");
        tickUntil(game, game::isFinished, 120);
        assertEquals(CheckOutcome.MISS, game.outcomes().get(1));
        assertEquals(2, game.finalOutcomesForServer().size());
    }

    private static java.util.function.BooleanSupplier isCursorAtOrAbove(CookingPlateGame game, float threshold) {
        return () -> game.cursorPos() >= threshold;
    }

    @Test
    void speedKeepGradesSweetBandAndLowSpeed() {
        CookingPlateGame game = new CookingPlateGame(HandWorkType.SPIN, 2, 2200L, new Random(3L));
        // Pump to stay in the sweet band [0.54, 0.70]
        for (int i = 0; i < 60 && game.completedSteps() < 1; i++) {
            if (game.cursorPos() < 0.53F) {
                game.onPress();
            }
            game.tick(0.05F);
        }
        assertEquals(CheckOutcome.GREAT, game.outcomes().get(0));

        // Stop pumping -> decays below band -> MISS
        tickUntil(game, game::isFinished, 80);
        assertEquals(CheckOutcome.MISS, game.outcomes().get(1));
        assertTrue(game.isFinished());
    }

    @Test
    void idleTickingAlwaysTerminatesWithExactServerCountAndValidProgress() {
        for (HandWorkType type : HandWorkType.values()) {
            for (int steps = 1; steps <= 4; steps++) {
                CookingPlateGame game = new CookingPlateGame(type, steps, 3200L, new Random(steps * 31L));
                game.tick(-1.0F);
                game.tick(Float.NaN);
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
                }
                assertEquals(1.0F, game.visualProgress(), 1.0E-4F);
            }
        }
    }

    private static void tickSteps(CookingPlateGame game, int count, float dt) {
        for (int i = 0; i < count; i++) {
            game.tick(dt);
        }
    }

    private static void tickUntil(CookingPlateGame game, java.util.function.BooleanSupplier cond, int maxSteps) {
        for (int i = 0; i < maxSteps && !cond.getAsBoolean(); i++) {
            game.tick(0.03F);
        }
    }
}
