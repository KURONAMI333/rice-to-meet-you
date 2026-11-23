package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RamenStylesTest {

    @Test
    void sevenRamenDishesHaveOneWidthEach() {
        assertEquals(7, RamenStyles.ALL.size());
        assertEquals(7, RamenStyles.IDS.size());
        assertTrue(RamenStyles.matches(RamenStyles.ICHIRAN, "rice_to_meet_you:boiled_noodles_thin"));
        assertTrue(RamenStyles.matches(RamenStyles.TONKOTSU, "rice_to_meet_you:boiled_noodles_thin"));
        assertTrue(RamenStyles.matches(RamenStyles.SHOYU, "rice_to_meet_you:boiled_noodles_medium"));
        assertTrue(RamenStyles.matches(RamenStyles.SHIO, "rice_to_meet_you:boiled_noodles_medium"));
        assertTrue(RamenStyles.matches(RamenStyles.MISO, "rice_to_meet_you:boiled_noodles_thick"));
        assertTrue(RamenStyles.matches(RamenStyles.TSUKEMEN, "rice_to_meet_you:boiled_noodles_thick"));
        assertTrue(RamenStyles.matches(RamenStyles.JIRO, "rice_to_meet_you:boiled_noodles_thick"));
    }

    @Test
    void wrongWidthAndUnknownDishDoNotMatch() {
        assertFalse(RamenStyles.matches(RamenStyles.JIRO, "rice_to_meet_you:boiled_noodles_thin"));
        assertFalse(RamenStyles.matches(RamenStyles.ICHIRAN, "rice_to_meet_you:boiled_noodles_thick"));
        assertFalse(RamenStyles.matches("rice_to_meet_you:unregistered_ramen",
                "rice_to_meet_you:boiled_noodles_thin"));
        assertFalse(RamenStyles.matches(RamenStyles.TONKOTSU, "minecraft:wheat"));
    }

    @Test
    void stretchedNoodlesKeepTheirWidth() {
        assertEquals(RamenStyles.THIN,
                RamenStyles.widthOfNoodle("rice_to_meet_you:boiled_noodles_thin_stretched"));
        assertEquals(RamenStyles.MEDIUM,
                RamenStyles.widthOfNoodle("rice_to_meet_you:boiled_noodles_medium_stretched"));
        assertEquals(RamenStyles.THICK,
                RamenStyles.widthOfNoodle("rice_to_meet_you:boiled_noodles_thick_stretched"));
    }

    @Test
    void legacyNoodleWidthsKeepTheOldMapping() {
        assertEquals(RamenStyles.TONKOTSU,
                RamenStyles.dishIdForNoodles("rice_to_meet_you:boiled_noodles_thin"));
        assertEquals(RamenStyles.MISO,
                RamenStyles.dishIdForNoodles("rice_to_meet_you:boiled_noodles_thick"));
        assertEquals("", RamenStyles.dishIdForNoodles("rice_to_meet_you:boiled_noodles_medium"));
    }
}
