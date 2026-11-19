package com.kuronami.ricetomeetyou.client;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.DishTooltip;
import com.kuronami.ricetomeetyou.dish.EffectApplication;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** 料理のツールチップに、ポーションと同じ形で効果名・持続時間・何が起きるかを出す。 */
@EventBusSubscriber(modid = RiceToMeetYou.MODID, value = Dist.CLIENT)
public final class DishTooltipEvents {

    private DishTooltipEvents() {
    }

    @SubscribeEvent
    static void addEffectLines(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!DishEffects.isCatalogDish(stack)) {
            return;
        }
        List<EffectApplication> effects = DishEffects.effectsFor(stack);
        boolean superb = ModDataComponents.getQuality(stack) == Quality.SUPERB;
        List<Component> lines = DishTooltip.lines(effects, superb);
        for (int i = 0; i < lines.size(); i++) {
            // 効果名の行は青、説明の行は灰（ポーションの見た目に合わせる）
            Component line = lines.get(i);
            event.getToolTip().add(line.copy().withStyle(i % 2 == 0 ? ChatFormatting.BLUE : ChatFormatting.GRAY));
        }
    }
}
