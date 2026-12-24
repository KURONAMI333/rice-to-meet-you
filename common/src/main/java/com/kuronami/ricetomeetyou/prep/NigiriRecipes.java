package com.kuronami.ricetomeetyou.prep;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
    private static final Map<String, String> EXTRA_OUTPUTS = new LinkedHashMap<>();
    /** 単体テスト等（PrepSetup 未実行）向けの既定表。実行時は registerOutput の実登録を唯一の正本にする。 */
    private static final Map<String, String> DEFAULT_OUTPUTS = defaultOutputs();

    private NigiriRecipes() {
    }

    private static Map<String, String> defaultOutputs() {
        Map<String, String> table = new LinkedHashMap<>();
        table.put("rice_to_meet_you:salmon_fillet", "rice_to_meet_you:salmon_nigiri");
        table.put("rice_to_meet_you:tuna_akami_fillet", "rice_to_meet_you:tuna_akami_nigiri");
        table.put("rice_to_meet_you:tuna_toro_fillet", "rice_to_meet_you:tuna_toro_nigiri");
        table.put("rice_to_meet_you:zuke_tuna_fillet", "rice_to_meet_you:zuke_nigiri");
        table.put("rice_to_meet_you:yellowtail_fillet", "rice_to_meet_you:hamachi_nigiri");
        table.put("rice_to_meet_you:sea_bream_fillet", "rice_to_meet_you:sea_bream_nigiri");
        table.put("rice_to_meet_you:shime_saba_fillet", "rice_to_meet_you:shime_saba_nigiri");
        table.put("rice_to_meet_you:katsuo_tataki_fillet", "rice_to_meet_you:katsuo_tataki_nigiri");
        table.put("rice_to_meet_you:raw_shrimp", "rice_to_meet_you:shrimp_nigiri");
        table.put("rice_to_meet_you:raw_squid", "rice_to_meet_you:squid_nigiri");
        table.put("rice_to_meet_you:raw_octopus", "rice_to_meet_you:octopus_nigiri");
        table.put("rice_to_meet_you:scallop", "rice_to_meet_you:scallop_nigiri");
        table.put("rice_to_meet_you:seared_salmon_fillet", "rice_to_meet_you:seared_salmon_nigiri");
        table.put("rice_to_meet_you:pufferfish_fillet", "rice_to_meet_you:pufferfish_nigiri");
        return Collections.unmodifiableMap(table);
    }

    /** 登録済みの切り身 ID → 握り ID の全一覧（JEI / EMI 用）。 */
    public static Map<String, String> allOutputs() {
        if (EXTRA_OUTPUTS.isEmpty()) {
            return DEFAULT_OUTPUTS;
        }
        Map<String, String> outputs = new LinkedHashMap<>();
        outputs.put("rice_to_meet_you:salmon_fillet", "rice_to_meet_you:salmon_nigiri");
        for (Map.Entry<String, String> entry : EXTRA_OUTPUTS.entrySet()) {
            outputs.put(normalizeId(entry.getKey()), normalizeId(entry.getValue()));
        }
        return Collections.unmodifiableMap(outputs);
    }

    private static String normalizeId(String id) {
        return id.contains(":") ? id : NAMESPACE + ":" + id;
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
