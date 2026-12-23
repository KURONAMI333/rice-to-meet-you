package com.kuronami.ricetomeetyou.prep;

import java.util.HashMap;
import java.util.Map;

import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 切り身から握りの出力 ID を決める純粋な表。縦切り専用の品は ID で持つ。 */
public final class NigiriRecipes {

    private static final String NAMESPACE = "rice_to_meet_you";
    private static final Map<String, String> EXTRA_OUTPUTS = new HashMap<>();

    private NigiriRecipes() {
    }

    /**
     * この切り身を握りにできるか。知らない魚（{@code #c:foods/raw_fish} で受けた他MODの魚・バニラのタラ）の切り身は
     * 刺身・海鮮丼・ちらしにだけ載り、握りにしない（DESIGN 4.6.8。2026-11-20 W11a で、他MODのタラがマグロの切り身として
     * 握られ、マグロの握りの効果が付くのを見つけた）。元の魚の記録が無い切り身は握れる。
     */
    public static boolean accepts(ItemStack fillet) {
        for (com.kuronami.ricetomeetyou.dish.Ingredient ingredient
                : com.kuronami.ricetomeetyou.register.ModDataComponents.getIngredients(fillet)) {
            if (!FilletRegistry.isKnownSource(ingredient.id())) {
                return false;
            }
        }
        return true;
    }

    public static void registerOutput(String filletId, String outputId) {
        EXTRA_OUTPUTS.put(filletId, outputId);
    }

    public static String outputId(Item fillet) {
        String name;
        if (fillet == ModItems.SALMON_FILLET.get()) {
            name = "salmon_nigiri";
        } else {
            name = EXTRA_OUTPUTS.get(BuiltInRegistries.ITEM.getKey(fillet).toString());
        }
        if (name == null) {
            return "";
        }
        return NAMESPACE + ":" + name;
    }

    public static ItemStack create(ItemStack fillet, Quality workQuality) {
        Quality base = QualityRules.dishQuality(workQuality, LiveFish.hasIkejime(fillet));
        Quality quality = QualityRules.applyIngredientBonus(base, ModDataComponents.peekQuality(fillet));
        String id = outputId(fillet.getItem());
        if (id.isEmpty()) {
            return ItemStack.EMPTY;
        }
        //? if >=1.21.11 {
        /*Item item = BuiltInRegistries.ITEM.get(Identifier.parse(id)).map(h -> h.value()).orElse(Items.AIR);
        *///?} else {
        Item item = BuiltInRegistries.ITEM.get(com.kuronami.ricetomeetyou.compat.RL.of(id));
        //?}
        if (item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        ItemStack result = new ItemStack(item);
        ModDataComponents.setQuality(result, quality);
        PoisonMark poison = ModDataComponents.get(fillet, ModDataComponents.POISON);
        if (poison != null && poison.poisonous()) {
            ModDataComponents.set(result, ModDataComponents.POISON, new PoisonMark(true));
        }
        com.kuronami.ricetomeetyou.dish.DishFood.apply(result);
        return result;
    }
}
