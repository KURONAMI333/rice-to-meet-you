package com.kuronami.ricetomeetyou.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class QualityRulesTest {

    static Stream<Arguments> boundaryTable() {
        return Stream.of(
                Arguments.of(0, 0, 1, Quality.REGULAR),
                Arguments.of(1, 0, 1, Quality.REGULAR),
                Arguments.of(1, 0, 2, Quality.POOR),
                Arguments.of(2, 0, 2, Quality.REGULAR),
                Arguments.of(3, 0, 0, Quality.SUPERB),
                Arguments.of(1, 1, 0, Quality.FINE));
    }

    @ParameterizedTest
    @MethodSource("boundaryTable")
    void boundaryTable(int great, int good, int miss, Quality expected) {
        assertEquals(expected, QualityRules.fromResults(great, good, miss));
    }

    @Test
    void noChecksIsRegular() {
        assertEquals(Quality.REGULAR, QualityRules.fromResults(0, 0, 0));
    }

    @Test
    void twoMissesWithMoreMissesThanHitsIsPoor() {
        assertEquals(Quality.POOR, QualityRules.fromResults(0, 1, 2));
    }

    @Test
    void weakestTakesTheLowestPart() {
        assertEquals(Quality.POOR, QualityRules.weakest(Quality.FINE, Quality.POOR, Quality.SUPERB));
        assertEquals(Quality.REGULAR, QualityRules.weakest(Quality.SUPERB, Quality.REGULAR));
        assertEquals(Quality.FINE, QualityRules.weakest(Quality.FINE, Quality.SUPERB));
    }

    @Test
    void weakestIgnoresAbsentParts() {
        assertEquals(Quality.FINE, QualityRules.weakest(null, Quality.FINE, null));
    }

    @Test
    void weakestOfNothingIsRegular() {
        assertEquals(Quality.REGULAR, QualityRules.weakest());
    }

    @Test
    void ikejimeRaisesRegularOnly() {
        assertEquals(Quality.FINE, QualityRules.applyIkejime(Quality.REGULAR));
        assertEquals(Quality.FINE, QualityRules.applyIkejime(Quality.FINE));
        assertEquals(Quality.POOR, QualityRules.applyIkejime(Quality.POOR));
        assertEquals(Quality.SUPERB, QualityRules.applyIkejime(Quality.SUPERB));
    }

    @Test
    void ikejimeNeverGrantsSuperbWithoutAllGreat() {
        assertEquals(Quality.FINE, QualityRules.applyIkejime(QualityRules.fromResults(1, 1, 0)));
    }

    static Stream<Arguments> dishQualityTable() {
        return Stream.of(
                Arguments.of(Quality.REGULAR, true, Quality.FINE),
                Arguments.of(Quality.FINE, true, Quality.FINE),
                Arguments.of(Quality.SUPERB, true, Quality.SUPERB),
                Arguments.of(Quality.POOR, true, Quality.POOR),
                Arguments.of(Quality.REGULAR, false, Quality.REGULAR),
                Arguments.of(Quality.FINE, false, Quality.FINE),
                Arguments.of(Quality.SUPERB, false, Quality.SUPERB),
                Arguments.of(Quality.POOR, false, Quality.POOR));
    }

    @ParameterizedTest
    @MethodSource("dishQualityTable")
    void dishQualityTable(Quality workQuality, boolean ikejime, Quality expected) {
        assertEquals(expected, QualityRules.dishQuality(workQuality, ikejime));
    }

    @Test
    void dishQualityUsesTheWeakestPart() {
        assertEquals(Quality.FINE,
                QualityRules.dishQuality(Quality.SUPERB, true, Quality.REGULAR, Quality.FINE));
        assertEquals(Quality.FINE,
                QualityRules.dishQuality(Quality.FINE, true, Quality.SUPERB, null));
    }

    @Test
    void ingredientBonusPromotesDishByOneStepWithoutRescuingPoor() {
        assertEquals(Quality.FINE, QualityRules.applyIngredientBonus(Quality.REGULAR, Quality.FINE));
        assertEquals(Quality.FINE, QualityRules.applyIngredientBonus(Quality.REGULAR, Quality.SUPERB));
        assertEquals(Quality.SUPERB, QualityRules.applyIngredientBonus(Quality.FINE, Quality.SUPERB));
        assertEquals(Quality.FINE, QualityRules.applyIngredientBonus(Quality.FINE, Quality.FINE));
        assertEquals(Quality.POOR, QualityRules.applyIngredientBonus(Quality.POOR, Quality.SUPERB));
        assertEquals(Quality.POOR, QualityRules.applyIngredientBonus(Quality.SUPERB, Quality.POOR));
        assertEquals(Quality.POOR, QualityRules.applyIngredientBonus(Quality.FINE, Quality.POOR));
        assertEquals(Quality.REGULAR, QualityRules.applyIngredientBonus(Quality.REGULAR, Quality.REGULAR, null));
    }
}
