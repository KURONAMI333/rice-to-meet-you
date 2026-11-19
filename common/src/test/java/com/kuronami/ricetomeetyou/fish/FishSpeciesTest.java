package com.kuronami.ricetomeetyou.fish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.minecraft.util.RandomSource;

class FishSpeciesTest {

    @Test
    void rolledSizeStaysInsideSpeciesRange() {
        for (FishSpecies species : FishSpecies.values()) {
            for (int seed = 0; seed < 40; seed++) {
                FishSizeData data = species.rollSize(RandomSource.create(seed));
                assertTrue(data.size() >= 0.45f, species.id() + " rolled below the shared minimum");
                assertTrue(data.size() <= 2.20f, species.id() + " rolled above the shared maximum");
                assertEquals(FishSizeRules.tierFor(data.size(), FishParams.get()), data.tier(),
                        species.id() + " tier does not follow the individual size");
            }
        }
    }

    @Test
    void speciesUseDifferentSpawnGroups() {
        assertEquals(FishSpecies.TUNA.maxSchoolSize(), 2);
        assertEquals(FishSpecies.BONITO.maxSchoolSize(), 3);
        assertEquals(FishSpecies.SHRIMP.maxSchoolSize(), 4);
    }
}
