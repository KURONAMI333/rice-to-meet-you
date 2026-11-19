package com.kuronami.ricetomeetyou.dish;

import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** 料理の定義表に書かれた効果 ID を、登録されている効果だけに適用する。 */
public final class DishEffects {

    private DishEffects() {
    }

    public static void apply(ItemStack dish, Player player) {
        if (dish.isEmpty() || ModDataComponents.getQuality(dish) == Quality.POOR) {
            return;
        }
        String itemId = BuiltInRegistries.ITEM.getKey(dish.getItem()).toString();
        for (FixedDish fixed : DishCatalog.FIXED) {
            if (fixed.id().equals(itemId)) {
                apply(fixed, ModDataComponents.getQuality(dish), player);
                return;
            }
        }
    }

    private static void apply(FixedDish dish, Quality quality, Player player) {
        int duration = EffectDurations.forQuality(quality);
        java.util.List<EffectApplication> effects = new java.util.ArrayList<>();
        for (String effectId : dish.effects()) {
            effects.add(new EffectApplication(effectId, duration));
        }
        // 未登録の効果を飛ばす・特上の舌鼓・サーバーだけ、は本体の処理に任せる
        com.kuronami.ricetomeetyou.effect.DishEffects.onEaten(player, quality, effects);
    }
}
