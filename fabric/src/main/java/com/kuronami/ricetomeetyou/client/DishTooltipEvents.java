package com.kuronami.ricetomeetyou.client;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.DishTooltip;
import com.kuronami.ricetomeetyou.dish.EffectApplication;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** 料理のツールチップに、ポーションと同じ形で効果名・持続時間・何が起きるかを出す。 */
public final class DishTooltipEvents {

    /** 説明の行を折り返す幅（GUI の px）。バニラのアイテム名が収まる幅に合わせる。 */
    private static final int DESCRIPTION_WIDTH = 180;

    private DishTooltipEvents() {
    }

    public static void register() {
        //? if >=1.21 {
        ItemTooltipCallback.EVENT.register((stack, context, flag, tooltip) -> addEffectLines(stack, tooltip));
        //?} else {
        /*ItemTooltipCallback.EVENT.register((stack, flag, tooltip) -> addEffectLines(stack, tooltip));
        *///?}
    }

    public static void addEffectLines(ItemStack stack, java.util.List<net.minecraft.network.chat.Component> tooltip) {
        WashokuItemTooltips.append(stack, tooltip);
        if (!DishEffects.isCatalogDish(stack)) {
            tooltip.addAll(DishTooltip.ingredientQualityLines(stack));
            return;
        }
        List<EffectApplication> effects = DishEffects.effectsFor(stack);
        Quality quality = ModDataComponents.getQuality(stack);
        tooltip.addAll(DishTooltip.qualityLines(stack));
        boolean superb = quality == Quality.SUPERB;
        List<Component> lines = DishTooltip.lines(effects, superb);
        Font font = Minecraft.getInstance().font;
        for (int i = 0; i < lines.size(); i++) {
            // 効果名の行は DishTooltip が付けた山吹黄金色をそのまま使う
            Component line = lines.get(i);
            if (i % 2 == 0) {
                tooltip.add(line);
                continue;
            }
            // 説明は長いと画面の端で切れる（2026-11-20 ツアー v2 のスクショ）ので、幅で折り返す
            for (FormattedText part : font.getSplitter().splitLines(line, DESCRIPTION_WIDTH, Style.EMPTY)) {
                //? if >=26.4 {
                /*tooltip.add(Component.literal(part.getString(1024)).withStyle(ChatFormatting.GRAY));
                *///?} else {
                tooltip.add(Component.literal(part.getString()).withStyle(ChatFormatting.GRAY));
                //?}
            }
        }
        tooltip.addAll(DishTooltip.bonusLines(stack));
        tooltip.addAll(DishTooltip.vesselLines(stack));
    }
}
