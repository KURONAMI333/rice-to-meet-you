package com.kuronami.ricetomeetyou.gather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.TagKey;

import org.junit.jupiter.api.Test;

class DiveGearRulesTest {

    private static final TagKey<net.minecraft.world.level.block.Block> OTHER = TagKey.create(
            //? if >=1.21.11 {
            /*Registries.BLOCK, Identifier.fromNamespaceAndPath("minecraft", "logs"));
            *///?} else {
            Registries.BLOCK, com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "logs"));
            //?}

    @Test
    void shellfishTagIsRecognizedAndOtherTagsAreNot() {
        assertTrue(DiveGearRules.isShellfishTag(DiveGearRules.SHELLFISH));
        assertFalse(DiveGearRules.isShellfishTag(OTHER));
        assertEquals("rice_to_meet_you:shellfish", DiveGearRules.SHELLFISH.location().toString());
    }

    @Test
    void airSupplyIsBoostedOnlyWhenBothAreWorn() {
        assertEquals(300, DiveGearRules.airSupplyFor(false, false));
        assertEquals(300, DiveGearRules.airSupplyFor(true, false));
        assertEquals(300, DiveGearRules.airSupplyFor(false, true));
        assertEquals(900, DiveGearRules.airSupplyFor(true, true));
    }

    @Test
    void swimSpeedIsBoostedOnlyWhenBothAreWorn() {
        assertEquals(0.1D, DiveGearRules.movementSpeedFor(0.1D, false, false), 1.0E-9);
        assertEquals(0.1D, DiveGearRules.movementSpeedFor(0.1D, true, false), 1.0E-9);
        assertEquals(0.1D, DiveGearRules.movementSpeedFor(0.1D, false, true), 1.0E-9);
        assertEquals(0.13D, DiveGearRules.movementSpeedFor(0.1D, true, true), 1.0E-9);
    }
}
