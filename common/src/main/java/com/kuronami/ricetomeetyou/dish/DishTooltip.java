package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.effect.EffectIds;

import net.minecraft.network.chat.Component;

public final class DishTooltip {

    private DishTooltip() {
    }

    public static List<Component> lines(List<EffectApplication> effects, boolean includeTsunozutsumi) {
        List<Component> lines = new ArrayList<>();
        for (EffectApplication effect : effects) {
            String key = EffectIds.translationKey(effect.effectId());
            lines.add(Component.translatable(key)
                    .append(Component.literal(" (" + EffectDurations.format(effect.durationTicks()) + ")")));
            lines.add(Component.translatable(key + ".description"));
        }
        if (includeTsunozutsumi) {
            String key = EffectIds.translationKey(EffectIds.TSUNOZUTSUMI);
            lines.add(Component.translatable(key));
            lines.add(Component.translatable(key + ".description"));
        }
        return lines;
    }
}
