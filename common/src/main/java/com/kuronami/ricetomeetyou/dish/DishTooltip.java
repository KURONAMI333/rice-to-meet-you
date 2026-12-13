package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class DishTooltip {

    private DishTooltip() {
    }

    /** 不出来の料理にだけ出すラベル行。ツールチップと GameTest で同じ組み立てを使う。 */
    public static List<Component> qualityLines(ItemStack stack) {
        if (ModDataComponents.getQuality(stack) == Quality.POOR) {
            return List.of(Component.translatable("quality.rice_to_meet_you.poor")
                    .withStyle(ChatFormatting.GRAY));
        }
        return List.of();
    }

    public static List<Component> lines(List<EffectApplication> effects, boolean includeShitatsuzumi) {
        List<Component> lines = new ArrayList<>();
        for (EffectApplication effect : effects) {
            String key = EffectIds.translationKey(effect.effectId());
            lines.add(Component.translatable(key).withStyle(ChatFormatting.AQUA)
                    .append(Component.literal(" (" + EffectDurations.format(effect.durationTicks()) + ")")
                            .withStyle(ChatFormatting.AQUA)));
            lines.add(Component.translatable(key + ".description").withStyle(ChatFormatting.GRAY));
        }
        if (includeShitatsuzumi) {
            String key = EffectIds.translationKey(EffectIds.SHITATSUZUMI);
            lines.add(Component.translatable(key).withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable(key + ".description").withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }
}
