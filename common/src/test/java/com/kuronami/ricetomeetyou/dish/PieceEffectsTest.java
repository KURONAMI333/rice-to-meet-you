package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;


import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

class PieceEffectsTest {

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
    void onlyOneKindOfPieceKeepsTheWholeDuration() {
        List<EffectApplication> tekka = PieceEffects.split(List.of("rice_to_meet_you:tuna_akami",
                "rice_to_meet_you:tuna_akami", "rice_to_meet_you:tuna_akami"), 9600);
        assertEquals(List.of(new EffectApplication("rice_to_meet_you:migration", 9600)), tekka);
    }

    @Test
    void morePiecesMakeEachEffectShorter() {
        List<EffectApplication> mixed = PieceEffects.split(List.of("rice_to_meet_you:tuna_akami",
                "minecraft:salmon", "minecraft:salmon", "rice_to_meet_you:tuna_toro"), 9600);
        assertEquals(List.of(new EffectApplication("rice_to_meet_you:migration", 2400),
                new EffectApplication("rice_to_meet_you:upstream", 4800),
                new EffectApplication("rice_to_meet_you:marbled", 2400)), mixed);
    }

    @Test
    void piecesWithoutAnEffectStillCountTowardsTheTotal() {
        List<EffectApplication> withCod = PieceEffects.split(List.of("minecraft:salmon", "minecraft:cod"), 9600);
        assertEquals(List.of(new EffectApplication("rice_to_meet_you:upstream", 4800)), withCod);
        assertTrue(PieceEffects.split(List.of("minecraft:cod"), 9600).isEmpty());
        assertTrue(PieceEffects.split(List.of(), 9600).isEmpty());
    }

    @Test
    void everySashimiFishUsesTheSameEffectAsItsNigiri() {
        assertEquals("rice_to_meet_you:migration", PieceEffects.BY_SOURCE.get("rice_to_meet_you:tuna_akami"));
        assertEquals("rice_to_meet_you:marbled", PieceEffects.BY_SOURCE.get("rice_to_meet_you:tuna_toro"));
        assertEquals("rice_to_meet_you:upstream", PieceEffects.BY_SOURCE.get("minecraft:salmon"));
        assertEquals("rice_to_meet_you:zuke", PieceEffects.BY_SOURCE.get("rice_to_meet_you:zuke"));
        assertEquals("rice_to_meet_you:shusse", PieceEffects.BY_SOURCE.get("rice_to_meet_you:yellowtail"));
        assertEquals("rice_to_meet_you:medetai", PieceEffects.BY_SOURCE.get("rice_to_meet_you:sea_bream"));
        assertEquals("rice_to_meet_you:sujime", PieceEffects.BY_SOURCE.get("rice_to_meet_you:shime_saba"));
        assertEquals("rice_to_meet_you:hatsumono", PieceEffects.BY_SOURCE.get("rice_to_meet_you:katsuo_tataki"));
        assertEquals("rice_to_meet_you:aburi", PieceEffects.BY_SOURCE.get("rice_to_meet_you:seared_salmon"));
        assertEquals("rice_to_meet_you:bountiful", PieceEffects.BY_SOURCE.get("rice_to_meet_you:raw_shrimp"));
        assertEquals("rice_to_meet_you:ink", PieceEffects.BY_SOURCE.get("rice_to_meet_you:raw_squid"));
        assertEquals("rice_to_meet_you:kyuban", PieceEffects.BY_SOURCE.get("rice_to_meet_you:raw_octopus"));
        assertEquals("rice_to_meet_you:hotate", PieceEffects.BY_SOURCE.get("rice_to_meet_you:scallop"));
    }

    @Test
    void processedPiecesSplitLikeTheUnprocessedOnes() {
        List<EffectApplication> mixed = PieceEffects.split(
                List.of("rice_to_meet_you:sea_bream", "minecraft:salmon"), 9600);
        assertEquals(List.of(new EffectApplication("rice_to_meet_you:medetai", 4800),
                new EffectApplication("rice_to_meet_you:upstream", 4800)), mixed);
        assertTrue(PieceEffects.split(List.of("rice_to_meet_you:mackerel_fillet"), 9600).isEmpty());
    }
}
