package com.kuronami.ricetomeetyou.furniture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** 流しが水を出してよい次元の判定。ゲームテストではネザー相当の次元を用意しにくいので、ここで確かめる。 */
class SinkBlockTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    @Test
    void ultraWarmDimensionGetsNoWater() {
        assertFalse(SinkBlock.canPour(true), "a sink poured water in an ultra warm dimension");
    }

    @Test
    void normalDimensionGetsWater() {
        assertTrue(SinkBlock.canPour(false), "a sink refused water in a normal dimension");
    }

    @Test
    void partForMatchesNeighborPresence() {
        assertEquals(SinkBlock.SinkPart.SINGLE, SinkBlock.partFor(false, false));
        assertEquals(SinkBlock.SinkPart.LEFT, SinkBlock.partFor(false, true));
        assertEquals(SinkBlock.SinkPart.MIDDLE, SinkBlock.partFor(true, true));
        assertEquals(SinkBlock.SinkPart.RIGHT, SinkBlock.partFor(true, false));
    }

    @Test
    void hasFaucetAtPlacesExactlyOneFaucetPerRun() {
        for (int len = 1; len <= 5; len++) {
            int count = 0;
            for (int i = 0; i < len; i++) {
                boolean expected = (i == len / 2);
                assertEquals(expected, SinkBlock.hasFaucetAt(i, len),
                        "unexpected faucet state for index " + i + " in run length " + len);
                if (SinkBlock.hasFaucetAt(i, len)) {
                    count++;
                }
            }
            assertEquals(1, count, "run length " + len + " must have exactly one faucet");
        }
        assertFalse(SinkBlock.hasFaucetAt(-1, 3));
        assertFalse(SinkBlock.hasFaucetAt(3, 3));
        assertFalse(SinkBlock.hasFaucetAt(0, 0));
    }
}
