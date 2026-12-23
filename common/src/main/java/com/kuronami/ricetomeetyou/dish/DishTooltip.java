package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;

public final class DishTooltip {

    /** 和食の効果名に使う山吹黄金色。暗いツールチップ背景でも一目で効果行と分かる。 */
    public static final int EFFECT_COLOR = 0xFFCC4D;

    private DishTooltip() {
    }

    /** 効果名の行に付ける共通スタイル。 */
    public static Style effectStyle() {
        return Style.EMPTY.withColor(EFFECT_COLOR);
    }

    /** 不出来の料理にだけ出すラベル行。ツールチップと GameTest で同じ組み立てを使う。 */
    public static List<Component> qualityLines(ItemStack stack) {
        if (ModDataComponents.getQuality(stack) == Quality.POOR) {
            return List.of(Component.translatable("quality.rice_to_meet_you.poor")
                    .withStyle(ChatFormatting.GRAY));
        }
        return List.of();
    }

    /** 切り身など料理以外の中間素材に品質が乗っている時、出来の段階を1行で示す。 */
    public static List<Component> ingredientQualityLines(ItemStack stack) {
        Quality quality = ModDataComponents.peekQuality(stack);
        if (quality == null || quality == Quality.REGULAR) {
            return List.of();
        }
        return switch (quality) {
            case POOR -> List.of(Component.translatable("quality.rice_to_meet_you.poor")
                    .withStyle(ChatFormatting.GRAY));
            case FINE -> List.of(Component.translatable("quality.rice_to_meet_you.fine_ingredient")
                    .withStyle(ChatFormatting.YELLOW));
            case SUPERB -> List.of(Component.translatable("quality.rice_to_meet_you.superb_ingredient")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
            default -> List.of();
        };
    }

    public static List<Component> lines(List<EffectApplication> effects, boolean includeShitatsuzumi) {
        List<Component> lines = new ArrayList<>();
        for (EffectApplication effect : effects) {
            String key = EffectIds.translationKey(effect.effectId());
            lines.add(Component.translatable(key).withStyle(effectStyle())
                    .append(Component.literal(" (" + EffectDurations.format(effect.durationTicks()) + ")")
                            .withStyle(effectStyle())));
            lines.add(Component.translatable(key + ".description").withStyle(ChatFormatting.GRAY));
        }
        if (includeShitatsuzumi) {
            String key = EffectIds.translationKey(EffectIds.SHITATSUZUMI);
            lines.add(Component.translatable(key).withStyle(effectStyle()));
            lines.add(Component.translatable(key + ".description").withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }
}
