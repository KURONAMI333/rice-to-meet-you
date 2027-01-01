package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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

    public static List<Component> bonusLines(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return List.of();
        }
        String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if (ModDataComponents.getQuality(stack) == Quality.POOR) {
            List<W100Dishes.VanillaBonus> penalties = W100Dishes.poorPenaltiesFor(itemId);
            if (penalties.isEmpty()) {
                return List.of();
            }
            List<Component> lines = new ArrayList<>(penalties.size());
            for (W100Dishes.VanillaBonus penalty : penalties) {
                MutableComponent line = Component.translatable(EffectIds.translationKey(penalty.effectId()));
                if (penalty.amplifier() >= 1 && penalty.amplifier() <= 9) {
                    line.append(CommonComponents.SPACE)
                            .append(Component.translatable("enchantment.level." + (penalty.amplifier() + 1)));
                }
                line.append(Component.literal(" (" + EffectDurations.format(penalty.durationTicks()) + ")"));
                lines.add(line.withStyle(ChatFormatting.RED));
            }
            return lines;
        }
        List<W100Dishes.VanillaBonus> bonuses = W100Dishes.bonusEffectsFor(itemId);
        boolean cleanses = W100Dishes.cleansesHarmful(itemId);
        if (bonuses.isEmpty() && !cleanses) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>(bonuses.size() + (cleanses ? 1 : 0));
        for (W100Dishes.VanillaBonus bonus : bonuses) {
            MutableComponent line = Component.translatable(EffectIds.translationKey(bonus.effectId()));
            if (bonus.amplifier() >= 1 && bonus.amplifier() <= 9) {
                line.append(CommonComponents.SPACE)
                        .append(Component.translatable("enchantment.level." + (bonus.amplifier() + 1)));
            }
            line.append(Component.literal(" (" + EffectDurations.format(bonus.durationTicks()) + ")"));
            lines.add(line.withStyle(ChatFormatting.BLUE));
        }
        if (cleanses) {
            lines.add(Component.translatable("tooltip.rice_to_meet_you.cleanses_harmful")
                    .withStyle(ChatFormatting.AQUA));
        }
        return lines;
    }

    /** カタログ料理に対応する器を控えめな灰色 1 行で示す。 */
    public static List<Component> vesselLines(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return List.of();
        }
        String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        String vesselId = com.kuronami.ricetomeetyou.serving.VesselCatalog.preferredVesselIdForDish(itemId);
        if (vesselId == null || vesselId.isEmpty()) {
            return List.of();
        }
        return List.of(Component.translatable(
                "tooltip.rice_to_meet_you.vessel",
                Component.translatable("block.rice_to_meet_you." + vesselId))
                .withStyle(ChatFormatting.GRAY));
    }
}
