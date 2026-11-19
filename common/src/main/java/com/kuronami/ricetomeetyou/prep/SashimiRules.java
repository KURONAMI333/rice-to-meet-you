package com.kuronami.ricetomeetyou.prep;

import java.util.List;

import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/** 切り身を包丁で切った刺身の具。具のIDをデータ成分に持ち、出来は切る作業と活け締めから決まる。 */
public final class SashimiRules {

    private SashimiRules() {
    }

    public static String sourceFor(ItemStack fillet) {
        List<Ingredient> known = ModDataComponents.getIngredients(fillet);
        if (!known.isEmpty()) {
            return known.get(0).id();
        }
        String id = BuiltInRegistries.ITEM.getKey(fillet.getItem()).toString();
        return switch (id) {
            case "rice_to_meet_you:tuna_akami_fillet" -> "rice_to_meet_you:tuna_akami";
            case "rice_to_meet_you:tuna_toro_fillet" -> "rice_to_meet_you:tuna_toro";
            case "rice_to_meet_you:salmon_fillet" -> "minecraft:salmon";
            case "rice_to_meet_you:pufferfish_fillet" -> "minecraft:pufferfish";
            default -> id;
        };
    }

    public static ItemStack create(ItemStack fillet, Quality workQuality) {
        Quality quality = QualityRules.dishQuality(workQuality, LiveFish.hasIkejime(fillet));
        ItemStack piece = new ItemStack(quality == Quality.POOR
                ? ModItems.BROKEN_SASHIMI_PIECE.get() : ModItems.SASHIMI_PIECE.get(), fillet.getCount());
        piece.set(ModDataComponents.INGREDIENTS,
                new IngredientListData(List.of(new Ingredient(sourceFor(fillet)))));
        piece.set(ModDataComponents.QUALITY, new QualityData(quality));
        return piece;
    }

    public static boolean isPiece(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(ModItems.SASHIMI_PIECE.get())
                || stack.is(ModItems.BROKEN_SASHIMI_PIECE.get()));
    }
}
