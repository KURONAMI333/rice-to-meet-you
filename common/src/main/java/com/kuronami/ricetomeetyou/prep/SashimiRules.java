package com.kuronami.ricetomeetyou.prep;

import java.util.List;
import java.util.Map;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.fish.FishSpeciesTags;
import com.kuronami.ricetomeetyou.fish.FishTags;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 切り身を包丁で切った刺身の具。具のIDをデータ成分に持ち、出来は切る作業と活け締めから決まる。 */
public final class SashimiRules {

    /**
     * 切り身アイテム → 刺身の具の source ID。切り身が加工前の魚 ID の INGREDIENTS を持っていても、
     * 握りと同じネタの効果になるように、加工後のネタ ID を先に返す（BRIEF「加工したネタの扱い」）。
     */
    private static final Map<String, String> SOURCE_BY_FILLET = Map.ofEntries(
            Map.entry("rice_to_meet_you:tuna_akami_fillet", "rice_to_meet_you:tuna_akami"),
            Map.entry("rice_to_meet_you:tuna_toro_fillet", "rice_to_meet_you:tuna_toro"),
            Map.entry("rice_to_meet_you:salmon_fillet", "minecraft:salmon"),
            Map.entry("rice_to_meet_you:pufferfish_fillet", "minecraft:pufferfish"),
            Map.entry("rice_to_meet_you:zuke_tuna_fillet", "rice_to_meet_you:zuke"),
            Map.entry("rice_to_meet_you:yellowtail_fillet", "rice_to_meet_you:yellowtail"),
            Map.entry("rice_to_meet_you:sea_bream_fillet", "rice_to_meet_you:sea_bream"),
            Map.entry("rice_to_meet_you:shime_saba_fillet", "rice_to_meet_you:shime_saba"),
            Map.entry("rice_to_meet_you:katsuo_tataki_fillet", "rice_to_meet_you:katsuo_tataki"),
            Map.entry("rice_to_meet_you:seared_salmon_fillet", "rice_to_meet_you:seared_salmon"),
            Map.entry("rice_to_meet_you:raw_shrimp", "rice_to_meet_you:raw_shrimp"),
            Map.entry("rice_to_meet_you:raw_squid", "rice_to_meet_you:raw_squid"),
            Map.entry("rice_to_meet_you:raw_octopus", "rice_to_meet_you:raw_octopus"),
            Map.entry("rice_to_meet_you:scallop", "rice_to_meet_you:scallop"));

    /**
     * 魚種タグの魚 → こちらの代表のネタ ID。他MODの魚が具の ID のまま残っていても、名前・効果・握りが
     * 同じ魚種として同じ判定になるように寄せる（マグロは赤身を代表にする。{@code TunaCutRules}）。
     * 捌き方を登録した魚種だけを載せる（{@link FilletRegistry#hasSpeciesProducer}）。
     */
    private static final Map<TagKey<Item>, String> NETA_BY_SPECIES = Map.of(
            FishTags.RAW_TUNA, "rice_to_meet_you:tuna_akami");

    private SashimiRules() {
    }

    /**
     * 具の ID が他MODの魚でも、こちらの魚種（捌き方を持つ物）なら代表のネタ ID に寄せる。
     * こちらの魚と、どの魚種タグにも入っていない魚はそのまま（null）。
     */
    public static String netaFor(String itemId) {
        if (itemId.startsWith(RiceToMeetYou.MODID + ":")) {
            return null;
        }
        FishSpeciesTags.Species species = FishSpeciesTags.ofId(itemId);
        if (species == null || !FilletRegistry.hasSpeciesProducer(species.tag())) {
            return null;
        }
        return NETA_BY_SPECIES.get(species.tag());
    }

    public static String sourceFor(ItemStack fillet) {
        String id = BuiltInRegistries.ITEM.getKey(fillet.getItem()).toString();
        // 知らない魚（#c:foods/raw_fish で受けた他MODの魚）から捌いた切り身は、切り身の種類でなく元の魚を具にする。
        // 切り身の種類（マグロなど）で数えると、その魚の効果が付いてしまう（握りは NigiriRecipes.accepts で同じ判定）。
        for (Ingredient ingredient : ModDataComponents.getIngredients(fillet)) {
            if (!FilletRegistry.isKnownSource(ingredient.id())) {
                return ingredient.id();
            }
        }
        String neta = SOURCE_BY_FILLET.get(id);
        if (neta != null) {
            return neta;
        }
        List<Ingredient> known = ModDataComponents.getIngredients(fillet);
        if (!known.isEmpty()) {
            String source = known.get(0).id();
            String speciesNeta = netaFor(source);
            return speciesNeta == null ? source : speciesNeta;
        }
        return switch (id) {
            case "rice_to_meet_you:tuna_akami_fillet" -> "rice_to_meet_you:tuna_akami";
            case "rice_to_meet_you:tuna_toro_fillet" -> "rice_to_meet_you:tuna_toro";
            case "rice_to_meet_you:salmon_fillet" -> "minecraft:salmon";
            case "rice_to_meet_you:pufferfish_fillet" -> "minecraft:pufferfish";
            default -> id;
        };
    }

    public static ItemStack create(ItemStack fillet, Quality workQuality) {
        Quality base = QualityRules.dishQuality(workQuality, LiveFish.hasIkejime(fillet));
        Quality quality = QualityRules.applyIngredientBonus(base, ModDataComponents.peekQuality(fillet));
        ItemStack piece = new ItemStack(ModItems.SASHIMI_PIECE.get(), fillet.getCount());
        ModDataComponents.set(piece, ModDataComponents.INGREDIENTS,
                new IngredientListData(List.of(new Ingredient(sourceFor(fillet)))));
        ModDataComponents.setQuality(piece, quality);
        return piece;
    }

    public static boolean isPiece(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModItems.SASHIMI_PIECE.get());
    }
}
