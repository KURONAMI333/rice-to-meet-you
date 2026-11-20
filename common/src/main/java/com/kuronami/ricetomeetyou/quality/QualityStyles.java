package com.kuronami.ricetomeetyou.quality;

import java.util.Map;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

public final class QualityStyles {

    private static final Map<Quality, Rarity> RARITIES = Map.of(
            Quality.POOR, Rarity.COMMON,
            Quality.REGULAR, Rarity.COMMON,
            Quality.FINE, Rarity.UNCOMMON,
            Quality.SUPERB, Rarity.EPIC);

    private QualityStyles() {
    }

    public static Rarity rarityFor(Quality quality) {
        return RARITIES.get(quality);
    }

    public static void applyTo(ItemStack stack, Quality quality) {
        if (quality != Quality.POOR || stack.isEmpty()) {
            return;
        }
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        if (name == null) {
            name = stack.getItem().getName(stack);
        }
        stack.set(DataComponents.CUSTOM_NAME, name.copy().withStyle(ChatFormatting.GRAY));
    }
}
