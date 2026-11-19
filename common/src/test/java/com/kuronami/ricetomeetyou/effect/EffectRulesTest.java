package com.kuronami.ricetomeetyou.effect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.minecraft.util.RandomSource;

class EffectRulesTest {

    @Test
    void migrationStageGrowsInWaterAndResetsOutside() {
        assertEquals(0, EffectRules.migrationNextStage(0, 0, false));
        assertEquals(0, EffectRules.migrationNextStage(3, 200, false));
        assertEquals(1, EffectRules.migrationNextStage(0, EffectRules.MIGRATION_TICKS_PER_STAGE, true));
        assertEquals(2, EffectRules.migrationNextStage(1, EffectRules.MIGRATION_TICKS_PER_STAGE * 2, true));
        assertEquals(EffectRules.MIGRATION_MAX_STAGE,
                EffectRules.migrationNextStage(2, EffectRules.MIGRATION_TICKS_PER_STAGE * 20, true));
    }

    @Test
    void migrationSpeedBonusIsSteppedAndCapped() {
        assertEquals(0.0D, EffectRules.migrationSpeedBonus(0), 1.0E-9);
        assertEquals(0.25D, EffectRules.migrationSpeedBonus(1), 1.0E-9);
        assertEquals(1.0D, EffectRules.migrationSpeedBonus(4), 1.0E-9);
        assertEquals(1.0D, EffectRules.migrationSpeedBonus(99), 1.0E-9);
        assertEquals(0.0D, EffectRules.migrationSpeedBonus(-1), 1.0E-9);
    }

    @Test
    void strengthConstantsAreOnTheStrongSide() {
        assertEquals(10.0D, EffectRules.STOUT_ARMOR);
        assertEquals(5.0D, EffectRules.TIPSY_ATTACK_DAMAGE);
        assertEquals(3.0D, EffectRules.CLEANSING_MULTIPLIER);
        assertEquals(8, EffectRules.INK_RADIUS);
        assertEquals(2, EffectRules.DAIFUKU_BONUS_PER_LEVEL);
    }

    @Test
    void daifukuBonusNeverGoesBelowTheOriginalCount() {
        RandomSource random = RandomSource.create(2026L);
        for (int base : new int[] { 1, 2, 5 }) {
            for (int i = 0; i < 100; i++) {
                assertTrue(EffectRules.daifukuBonusCount(base, 2, random) >= base);
            }
        }
    }

    @Test
    void snowlandOutrunsPlainGround() {
        assertTrue(EffectRules.snowlandSpeed(0.1F) > 0.1F);
    }
}
