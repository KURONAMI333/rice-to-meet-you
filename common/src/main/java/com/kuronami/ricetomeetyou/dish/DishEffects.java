package com.kuronami.ricetomeetyou.dish;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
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
        int duration = switch (quality) {
            case SUPERB -> 1200;
            case FINE -> 900;
            default -> 600;
        };
        for (String effectId : dish.effects()) {
            ResourceLocation id = ResourceLocation.tryParse(effectId);
            if (id == null) {
                continue;
            }
            Holder<MobEffect> holder = BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
            if (holder == null) {
                continue;
            }
            player.addEffect(new MobEffectInstance(holder, duration));
        }
    }
}
