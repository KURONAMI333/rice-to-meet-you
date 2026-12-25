package com.kuronami.ricetomeetyou.gather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.RandomSource;

import org.junit.jupiter.api.Test;

class SeaweedColumnCaptureTest {

    @Test
    void wildBonusIsZeroForNoWildSegments() {
        RandomSource random = RandomSource.create(1234L);
        for (int i = 0; i < 200; i++) {
            assertEquals(0, SeaweedColumnCapture.wildSeaweedBonusCount(0, random));
            assertEquals(0, SeaweedColumnCapture.wildSeaweedBonusCount(-3, random));
        }
    }

    @Test
    void wildBonusScalesWithWildSegmentCount() {
        RandomSource random = RandomSource.create(9876L);
        for (int i = 0; i < 200; i++) {
            int one = SeaweedColumnCapture.wildSeaweedBonusCount(1, random);
            assertTrue(one >= 1 && one <= 2);
            int four = SeaweedColumnCapture.wildSeaweedBonusCount(4, random);
            assertTrue(four >= 2 && four <= 3);
            int six = SeaweedColumnCapture.wildSeaweedBonusCount(6, random);
            assertTrue(six >= 3 && six <= 4);
        }
    }
}
