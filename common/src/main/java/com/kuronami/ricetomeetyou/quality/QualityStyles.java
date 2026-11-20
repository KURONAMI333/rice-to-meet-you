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

    /**
     * 出来で名前に色を付ける。上・特上はレアリティの色、不出来は灰色。
     * 不出来の名前を灰色にする時、既定の名前は ITEM_NAME で差し替える（CUSTOM_NAME はバニラが斜体で出し、
     * 金床で付けた名前と同じ扱いになるため使わない）。料理側が既に CUSTOM_NAME を持つ時だけ、それを灰色にする。
     */
    public static void applyTo(ItemStack stack, Quality quality) {
        if (stack.isEmpty()) {
            return;
        }
        // 並・上・特上はバニラのレアリティの色の文法で名前に色を付ける（DESIGN 2.x「見分け方は名前の色」）
        stack.set(DataComponents.RARITY, rarityFor(quality));
        if (quality != Quality.POOR) {
            return;
        }
        Component custom = stack.get(DataComponents.CUSTOM_NAME);
        if (custom != null) {
            stack.set(DataComponents.CUSTOM_NAME, custom.copy().withStyle(ChatFormatting.GRAY));
            return;
        }
        Component name = stack.getOrDefault(DataComponents.ITEM_NAME, stack.getItem().getName(stack));
        stack.set(DataComponents.ITEM_NAME, name.copy().withStyle(ChatFormatting.GRAY));
    }
}
