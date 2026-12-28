package com.kuronami.ricetomeetyou.client;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.dish.DishTooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.effect.MobEffectInstance;
//? if >=26.1 {
/*import net.minecraft.locale.Language;
*///?} else {
import java.util.stream.Collectors;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Vector2i;
import org.joml.Vector2ic;
//?}

/** 和食 MOD の効果の説明文（effect.rice_to_meet_you.&lt;path&gt;.description）を効果ツールチップ用の行に組み立てる。 */
public final class WashokuEffectTooltip {

    private static final int DESCRIPTION_WIDTH = 180;
    private static final String NAMESPACE = "rice_to_meet_you";

    private WashokuEffectTooltip() {
    }

    /** 和食 MOD が登録した効果か。効果名を山吹黄金色にするかの判定に使う。 */
    public static boolean isWashokuEffect(MobEffectInstance instance) {
        if (instance == null) {
            return false;
        }
        //? if >=1.21 {
        var effect = instance.getEffect().value();
        //?} else {
        /*var effect = instance.getEffect();
        *///?}
        var id = BuiltInRegistries.MOB_EFFECT.getKey(effect);
        return id != null && NAMESPACE.equals(id.getNamespace());
    }

    /** コンパクト表示の先頭行（効果名）を、和食の効果なら山吹黄金色にする。 */
    public static Component styleWashokuTitle(MobEffectInstance instance, Component title) {
        if (title == null || !isWashokuEffect(instance)) {
            return title;
        }
        return title.copy().withStyle(DishTooltip.effectStyle());
    }

    /** ワイド表示用。先頭に山吹黄金色の効果名、続けて灰色の説明行を返す。 */
    public static List<Component> wideTooltipLines(MobEffectInstance instance, Font font) {
        List<Component> description = descriptionLines(instance, font);
        if (description.isEmpty()) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>();
        lines.add(effectName(instance).withStyle(DishTooltip.effectStyle()));
        lines.addAll(description);
        return lines;
    }

    private static MutableComponent effectName(MobEffectInstance instance) {
        //? if >=1.21 {
        MutableComponent name = instance.getEffect().value().getDisplayName().copy();
        //?} else {
        /*MutableComponent name = instance.getEffect().getDisplayName().copy();
        *///?}
        if (instance.getAmplifier() >= 1 && instance.getAmplifier() <= 9) {
            name.append(CommonComponents.SPACE)
                    .append(Component.translatable("enchantment.level." + (instance.getAmplifier() + 1)));
        }
        return name;
    }

    /** 効果に対応する説明文の翻訳がある時だけ、折り返した灰色の行を返す。 */
    public static List<Component> descriptionLines(MobEffectInstance instance, Font font) {
        if (!isWashokuEffect(instance)) {
            return List.of();
        }
        //? if >=1.21 {
        var effect = instance.getEffect().value();
        //?} else {
        /*var effect = instance.getEffect();
        *///?}
        var id = BuiltInRegistries.MOB_EFFECT.getKey(effect);
        if (id == null || !NAMESPACE.equals(id.getNamespace())) {
            return List.of();
        }
        String key = "effect." + NAMESPACE + "." + id.getPath() + ".description";
        if (!hasTranslation(key)) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>();
        for (FormattedText part : font.getSplitter().splitLines(Component.translatable(key), DESCRIPTION_WIDTH, Style.EMPTY)) {
            //? if >=26.4 {
            /*lines.add(Component.literal(part.getString(Integer.MAX_VALUE)).withStyle(ChatFormatting.GRAY));
            *///?} else {
            lines.add(Component.literal(part.getString()).withStyle(ChatFormatting.GRAY));
            //?}
        }
        return lines;
    }

    //? if <26.1 {
    /**
     * 効果説明のツールチップを、効果パネルのラベルに重ならない位置へ出す。
     * パネルの右に収まらなければ左側へ置き、画面の外へはみ出さないよう上下左右を丸める。
     */
    public static void renderClamped(GuiGraphics graphics, Font font, List<Component> lines,
                                     int panelLeft, int panelWidth, int rowTop) {
        if (lines.isEmpty()) {
            return;
        }
        List<FormattedCharSequence> ordered = lines.stream()
                .map(Component::getVisualOrderText)
                .collect(Collectors.toList());
        ClientTooltipPositioner positioner = new ClientTooltipPositioner() {
            @Override
            public Vector2ic positionTooltip(int screenWidth, int screenHeight, int mouseX, int mouseY,
                                             int tooltipWidth, int tooltipHeight) {
                int margin = 4;
                int right = panelLeft + panelWidth + margin;
                int left = panelLeft - tooltipWidth - margin;
                int x;
                if (right + tooltipWidth <= screenWidth - margin) {
                    x = right;
                } else if (left >= margin) {
                    x = left;
                } else {
                    x = Math.max(margin, Math.min(left, screenWidth - tooltipWidth - margin));
                }
                int maxX = Math.max(margin, screenWidth - tooltipWidth - margin);
                x = Math.max(margin, Math.min(x, maxX));
                int maxY = Math.max(margin, screenHeight - tooltipHeight - margin);
                int y = Math.max(margin, Math.min(rowTop, maxY));
                return new Vector2i(x, y);
            }
        };
        graphics.renderTooltip(font, ordered, positioner, panelLeft, rowTop);
    }
    //?}

    private static boolean hasTranslation(String key) {
        //? if >=26.1 {
        /*return Language.getInstance().has(key);
        *///?} else {
        return I18n.exists(key);
        //?}
    }
}
