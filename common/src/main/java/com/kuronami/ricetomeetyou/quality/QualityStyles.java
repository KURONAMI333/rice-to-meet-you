package com.kuronami.ricetomeetyou.quality;

import java.util.Map;

import net.minecraft.core.component.DataComponents;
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
        stack.set(DataComponents.RARITY, rarityFor(quality));
    }
}
