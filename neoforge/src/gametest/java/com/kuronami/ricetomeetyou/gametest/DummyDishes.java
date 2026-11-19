package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.dish.DishRules;
import com.kuronami.ricetomeetyou.dish.EffectApplication;
import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.effect.Tsunozutsumi;
import com.kuronami.ricetomeetyou.effect.TsunozutsumiCooldown;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public final class DummyDishes {

    public static final Map<String, String> EFFECTS = Map.of(
            "tuna", "minecraft:speed",
            "salmon", "minecraft:luck");
    private static final Map<String, Holder<MobEffect>> EFFECT_HOLDERS = Map.of(
            "minecraft:speed", MobEffects.MOVEMENT_SPEED,
            "minecraft:luck", MobEffects.LUCK);

    private DummyDishes() {
    }

    public static ItemStack dish(Quality quality, String... ingredientIds) {
        List<Ingredient> ingredients = new ArrayList<>();
        for (String id : ingredientIds) {
            ingredients.add(new Ingredient(id));
        }
        ItemStack stack = new ItemStack(GametestItems.DISH.get());
        stack.set(ModDataComponents.QUALITY, new QualityData(quality));
        stack.set(ModDataComponents.INGREDIENTS, new IngredientListData(ingredients));
        return stack;
    }

    public static ItemStack sashimi(String... ingredientIds) {
        return dish(Quality.REGULAR, ingredientIds);
    }

    public static void eat(ItemStack dish, LivingEntity eater) {
        dish.finishUsingItem(eater.level(), eater);
    }

    public static ItemStack finishEating(ItemStack dish, LivingEntity eater) {
        Quality quality = ModDataComponents.getQuality(dish);
        if (quality != Quality.POOR) {
            List<EffectApplication> effects = DishRules.effectsFor(
                    ModDataComponents.getIngredients(dish).stream().map(Ingredient::id).toList(),
                    EFFECTS, EffectDurations.forQuality(quality));
            for (EffectApplication effect : effects) {
                Holder<MobEffect> holder = EFFECT_HOLDERS.get(effect.effectId());
                if (holder != null) {
                    eater.addEffect(new MobEffectInstance(holder, effect.durationTicks()));
                }
            }
            if (quality == Quality.SUPERB && TsunozutsumiCooldown.canTrigger(eater, eater.level())) {
                Tsunozutsumi.apply(eater);
                TsunozutsumiCooldown.mark(eater, eater.level());
            }
        }
        return dish;
    }
}
