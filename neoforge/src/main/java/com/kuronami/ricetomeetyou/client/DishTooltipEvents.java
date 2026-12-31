package com.kuronami.ricetomeetyou.client;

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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** 料理のツールチップに、ポーションと同じ形で効果名・持続時間・何が起きるかを出す。 */
@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
public final class DishTooltipEvents {

    /** 説明の行を折り返す幅（GUI の px）。バニラのアイテム名が収まる幅に合わせる。 */
    private static final int DESCRIPTION_WIDTH = 180;

    private DishTooltipEvents() {
    }

    @SubscribeEvent
    static void addEffectLines(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        WashokuItemTooltips.append(stack, event.getToolTip());
        if (!DishEffects.isCatalogDish(stack)) {
            event.getToolTip().addAll(DishTooltip.ingredientQualityLines(stack));
            return;
        }
        List<EffectApplication> effects = DishEffects.effectsFor(stack);
        Quality quality = ModDataComponents.getQuality(stack);
        event.getToolTip().addAll(DishTooltip.qualityLines(stack));
        boolean superb = quality == Quality.SUPERB;
        List<Component> lines = DishTooltip.lines(effects, superb);
        Font font = Minecraft.getInstance().font;
        for (int i = 0; i < lines.size(); i++) {
            // 効果名の行は DishTooltip が付けた山吹黄金色をそのまま使う
            Component line = lines.get(i);
            if (i % 2 == 0) {
                event.getToolTip().add(line);
                continue;
            }
            // 説明は長いと画面の端で切れる（2026-11-20 ツアー v2 のスクショ）ので、幅で折り返す
            for (FormattedText part : font.getSplitter().splitLines(line, DESCRIPTION_WIDTH, Style.EMPTY)) {
                //? if >=26.4 {
                /*String text = part.getString(1024);
                *///?} else {
                String text = part.getString();
                //?}
                event.getToolTip().add(Component.literal(text).withStyle(ChatFormatting.GRAY));
            }
        }
        event.getToolTip().addAll(DishTooltip.bonusLines(stack));
        event.getToolTip().addAll(DishTooltip.vesselLines(stack));
    }
}
