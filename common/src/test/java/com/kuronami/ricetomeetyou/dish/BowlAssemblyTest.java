package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.kuronami.ricetomeetyou.quality.Quality;

class BowlAssemblyTest {

    @Test
    void weakestPartQualityTakesTheLowestPart() {
        assertEquals(Quality.POOR, BowlAssembly.weakest(
                List.of(Quality.SUPERB, Quality.POOR, Quality.FINE)));
        assertEquals(Quality.FINE, BowlAssembly.weakest(List.of(Quality.SUPERB, Quality.FINE)));
        assertEquals(Quality.REGULAR, BowlAssembly.weakest(List.of()));
    }

    @Test
    void kaedamaStateTransitionsFollowNoodleWidth() {
        assertEquals("rice_to_meet_you:tonkotsu_ramen",
                BowlAssembly.dishIdForNoodles("rice_to_meet_you:boiled_noodles_thin"));
        assertEquals("rice_to_meet_you:tonkotsu_ramen",
                BowlAssembly.dishIdForNoodles("rice_to_meet_you:boiled_noodles_thin_stretched"));
        assertEquals("rice_to_meet_you:miso_ramen",
                BowlAssembly.dishIdForNoodles("rice_to_meet_you:boiled_noodles_thick"));
        assertEquals("rice_to_meet_you:miso_ramen",
                BowlAssembly.dishIdForNoodles("rice_to_meet_you:boiled_noodles_thick_stretched"));
        assertTrue(BowlAssembly.dishIdForNoodles("minecraft:wheat").isEmpty());
    }

    @Test
    void bowlDishesKeepTheirIdRegardlessOfQuality() {
        assertTrue(BowlAssembly.BOWL_DISH_IDS.contains("rice_to_meet_you:tempura_don"));
        for (String id : RamenStyles.ALL) {
            assertTrue(BowlAssembly.BOWL_DISH_IDS.contains(id));
        }
    }

    @Test
    void ramenIdsAreRecognizedFromStringsWithoutRegistration() {
        for (String id : RamenStyles.ALL) {
            assertTrue(RamenStyles.isRamen(id));
        }
        org.junit.jupiter.api.Assertions.assertFalse(RamenStyles.isRamen("rice_to_meet_you:tempura_don"));
    }
}
