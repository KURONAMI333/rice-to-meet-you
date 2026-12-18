package com.kuronami.ricetomeetyou.prep;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.fish.FishSpeciesTags;
import com.kuronami.ricetomeetyou.fish.FishTags;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 魚の種類ごとの切り身の作り方。鮭は本体、フグは縦切り専用の source set がここへ登録する。
 * 本体はフグのアイテムを直接知らずに、登録された作り方だけを呼ぶ。
 * 他MODの魚はアイテムタグで受ける（アイテム直接の登録を優先する）。
 */
public final class FilletRegistry {

    private static final Map<Item, Function<CuttingRules.Result, List<ItemStack>>> ITEM_PRODUCERS =
            new LinkedHashMap<>();
    private static final Map<TagKey<Item>, Function<CuttingRules.Result, List<ItemStack>>> TAG_PRODUCERS =
            new LinkedHashMap<>();
    /** MODのアイテムは登録時点では未バインドなので、IDで遅延させて参照する。 */
    private static final Map<String, Function<CuttingRules.Result, List<ItemStack>>> ID_PRODUCERS =
            new LinkedHashMap<>();
    private static final Map<Item, Byproduct> BYPRODUCTS = new LinkedHashMap<>();

    private record Byproduct(double chance, java.util.function.Supplier<ItemStack> supplier) {
    }

    private FilletRegistry() {
    }

    public static void register(Item fish, Function<CuttingRules.Result, ItemStack> producer) {
        ITEM_PRODUCERS.put(fish, result -> List.of(producer.apply(result)));
    }

    public static void registerItems(Item fish, Function<CuttingRules.Result, List<ItemStack>> producer) {
        ITEM_PRODUCERS.put(fish, producer);
    }

    /** 登録時点でまだ item が未解決の MOD 内アイテムを ID で登録する（参照は分割されたレジストリの登録後に解決される）。 */
    public static void registerId(String itemId, Function<CuttingRules.Result, ItemStack> producer) {
        ID_PRODUCERS.put(itemId, result -> List.of(producer.apply(result)));
    }

    public static void registerItems(String itemId, Function<CuttingRules.Result, List<ItemStack>> producer) {
        ID_PRODUCERS.put(itemId, producer);
    }

    public static void registerTag(TagKey<Item> tag, Function<CuttingRules.Result, List<ItemStack>> producer) {
        TAG_PRODUCERS.put(tag, producer);
    }

    /** 捌いた時に切り身と一緒に出る物。元の魚を「知っている魚」にはしない（DESIGN 4.6.8 の未知の魚の扱いを保つ）。 */
    public static void registerByproduct(Item fish, java.util.function.Supplier<ItemStack> byproduct) {
        registerByproduct(fish, 1.0D, byproduct);
    }

    /** chance は 0〜1 の出現率。いくら・たらこは「時々出る」ので 0.25 で登録する。 */
    public static void registerByproduct(Item fish, double chance,
                                         java.util.function.Supplier<ItemStack> byproduct) {
        BYPRODUCTS.put(fish, new Byproduct(Math.max(0.0D, Math.min(1.0D, chance)), byproduct));
    }

    private static Function<CuttingRules.Result, List<ItemStack>> producerFor(Item fish) {
        Function<CuttingRules.Result, List<ItemStack>> producer = ITEM_PRODUCERS.get(fish);
        if (producer != null) {
            return producer;
        }
        producer = ID_PRODUCERS.get(BuiltInRegistries.ITEM.getKey(fish).toString());
        if (producer != null) {
            return producer;
        }
        ItemStack stack = new ItemStack(fish);
        for (Map.Entry<TagKey<Item>, Function<CuttingRules.Result, List<ItemStack>>> entry
                : TAG_PRODUCERS.entrySet()) {
            if (stack.is(entry.getKey())) {
                return entry.getValue();
            }
        }
        // 既に切り身になっている他MODの品は二重に切らない（#rice_to_meet_you:fillet_exclusions）。
        // これらは #c:foods/raw_fish 系タグに入っているため、この受け口を通すと
        // 1枚からマグロと同じ切り身を再生産できてしまう（実 JAR のタグで確認）。
        if (stack.is(PrepTags.FILLET_EXCLUSIONS)) {
            return null;
        }
        String fishId = BuiltInRegistries.ITEM.getKey(fish).toString();
        if (isOrnamentalExclusion(fishId)) {
            return null;
        }
        // 魚種タグへ広げるのをやめた #c:foods/raw_fish の受け口。知らない魚は切り身を経ずに直接刺身の具へする。
        // 具は元の魚 ID のままで、握り・効果には使わない（SashimiRules / NigiriRecipes）。
        if (isForeignRawFishFallback(fishId, stack.is(FishTags.COMMON_RAW_FISH))) {
            return result -> {
                ItemStack piece = new ItemStack(ModItems.SASHIMI_PIECE.get(), result.fillets());
                ModDataComponents.set(piece, ModDataComponents.INGREDIENTS,
                        new IngredientListData(List.of(new Ingredient(fishId))));
                return List.of(piece);
            };
        }
        return null;
    }

    /** 観賞魚など、見た目が魚でも捌いて食べる対象にしないもの。 */
    static boolean isOrnamentalExclusion(String itemId) {
        return "minecraft:tropical_fish".equals(itemId);
    }

    /** 他MODの {@code #c:foods/raw_fish} を、元の魚を具にした刺身へ直接受けるか。 */
    static boolean isForeignRawFishFallback(String itemId, boolean inCommonRawFishTag) {
        return inCommonRawFishTag
                && !itemId.startsWith(com.kuronami.ricetomeetyou.RiceToMeetYou.MODID + ":");
    }

    public static List<ItemStack> produceAll(Item fish, CuttingRules.Result result) {
        Function<CuttingRules.Result, List<ItemStack>> producer = producerFor(fish);
        if (producer == null) {
            return List.of();
        }
        List<ItemStack> produced = new ArrayList<>();
        if (producer != null) {
            for (ItemStack stack : producer.apply(result)) {
                if (!stack.isEmpty()) {
                    produced.add(stack.copy());
                }
            }
        }
        Byproduct byproduct = BYPRODUCTS.get(fish);
        if (byproduct != null && net.minecraft.util.RandomSource.create().nextDouble() < byproduct.chance()) {
            ItemStack stack = byproduct.supplier().get();
            if (!stack.isEmpty()) {
                produced.add(stack.copy());
            }
        }
        return List.copyOf(produced);
    }

    public static ItemStack produce(Item fish, CuttingRules.Result result) {
        List<ItemStack> produced = produceAll(fish, result);
        return produced.isEmpty() ? ItemStack.EMPTY : produced.get(0);
    }

    /**
     * 切り身の元の魚が、この MOD が知っている魚か。この MOD の魚と、捌き方をアイテムで個別に登録した魚（鮭・フグ）、
     * 魚種タグに捌き方を登録した魚種（例: {@code #c:foods/raw_tuna} のマグロ）が該当する。
     * 魚種タグに入っているだけでは足りない（捌き方を持たない魚種は、握り・効果に使わない）。
     * 知らない魚は刺身・海鮮丼・ちらしにだけ載る（DESIGN 4.6.8）。
     */
    public static boolean isKnownSource(String itemId) {
        if (itemId.startsWith(com.kuronami.ricetomeetyou.RiceToMeetYou.MODID + ":")) {
            return true;
        }
        FishSpeciesTags.Species species = FishSpeciesTags.ofId(itemId);
        if (species != null && hasSpeciesProducer(species.tag())) {
            return true;
        }
        for (Item item : ITEM_PRODUCERS.keySet()) {
            if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).toString().equals(itemId)) {
                return true;
            }
        }
        return false;
    }

    /** この魚種タグに捌き方（切り身の作り方）を登録してあるか。握り・効果に魚種を使えるかの判定に使う。 */
    public static boolean hasSpeciesProducer(TagKey<Item> speciesTag) {
        return TAG_PRODUCERS.containsKey(speciesTag);
    }

    /**
     * 包丁で捌ける魚か。この MOD の魚は個別の捌き方が登録されている物だけを切る（広いタグの受け口で
     * カツオ等が「捌く」へ入り鰹節のレシピを奪わないようにする）。他 MOD の魚はタグの受け口で認める。
     */
    public static boolean canProduce(Item fish) {
        if (ITEM_PRODUCERS.containsKey(fish)) {
            return true;
        }
        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(fish).toString();
        if (ID_PRODUCERS.containsKey(id)) {
            return true;
        }
        if (id.startsWith(com.kuronami.ricetomeetyou.RiceToMeetYou.MODID + ":")) {
            return false;
        }
        return producerFor(fish) != null;
    }
}
