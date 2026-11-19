package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;


import org.junit.jupiter.api.Test;

class PieceEffectsTest {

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
}
