package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

class DishTooltipColorTest {

    private static final int GRAY_RGB = 0xAAAAAA;
    private static final int BLUE_RGB = 0x5555FF;

    @Test
    void regularEffectNameUsesWashokuEffectColor() {
        List<Component> lines = DishTooltip.lines(
                List.of(new EffectApplication("minecraft:luck", 600)), false);
        assertEquals(2, lines.size());
        assertEffectColor(lines.get(0).getStyle());
        assertEquals(GRAY_RGB, lines.get(1).getStyle().getColor().getValue());
    }

    @Test
    void shitatsuzumiLineUsesWashokuEffectColor() {
        List<Component> lines = DishTooltip.lines(List.of(), true);
        assertEquals(2, lines.size());
        assertEffectColor(lines.get(0).getStyle());
        assertEquals(GRAY_RGB, lines.get(1).getStyle().getColor().getValue());
    }

    @Test
    void effectStyleCarriesWashokuEffectColor() {
        assertEffectColor(DishTooltip.effectStyle());
    }

    private static void assertEffectColor(Style style) {
        assertNotNull(style.getColor(), "effect name line has no color");
        assertEquals(DishTooltip.EFFECT_COLOR, style.getColor().getValue());
        assertNotEquals(BLUE_RGB, style.getColor().getValue());
    }
}
