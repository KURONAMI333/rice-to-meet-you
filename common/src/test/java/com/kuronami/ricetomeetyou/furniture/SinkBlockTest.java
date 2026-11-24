package com.kuronami.ricetomeetyou.furniture;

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
}
