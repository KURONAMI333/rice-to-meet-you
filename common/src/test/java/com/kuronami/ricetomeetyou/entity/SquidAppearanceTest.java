package com.kuronami.ricetomeetyou.entity;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class SquidAppearanceTest {

    @AfterEach
    void reset() {
        SquidAppearance.setOverride(null);
        SquidAppearance.setConfigured(() -> SquidAppearance.DEFAULT_REPLACE);
    }

    @Test
    void defaultsToTheReplacedSquid() {
        assertTrue(SquidAppearance.DEFAULT_REPLACE);
        assertTrue(SquidAppearance.replaceVanillaSquid());
    }

    @Test
    void configuredSettingRestoresVanilla() {
        SquidAppearance.setConfigured(() -> false);
        assertFalse(SquidAppearance.replaceVanillaSquid());
        SquidAppearance.setConfigured(() -> true);
        assertTrue(SquidAppearance.replaceVanillaSquid());
    }

    @Test
    void overrideSwitchIsIndependentOfTheSupplier() {
        SquidAppearance.setConfigured(() -> true);
        SquidAppearance.setOverride(false);
        assertFalse(SquidAppearance.replaceVanillaSquid());
        SquidAppearance.setOverride(true);
        assertTrue(SquidAppearance.replaceVanillaSquid());
    }
}
