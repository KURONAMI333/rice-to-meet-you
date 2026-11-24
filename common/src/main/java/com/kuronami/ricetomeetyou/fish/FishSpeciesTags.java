package com.kuronami.ricetomeetyou.fish;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 生の魚がこちらのどの魚種（マグロ・鮭…）かを、魚種タグ（{@link FishTags}）への所属で引く。
 *
 * <p>「同じ魚」の判定は魚の ID ではなくこの所属で行う（DESIGN l.905）。他MODの魚でも、こちらの魚種タグに
 * 入っていれば（例: {@code #c:foods/raw_tuna} 経由のマグロ）こちらの同じ魚として握り・効果・名前に効く。
 * 握り・効果に効くのは、その魚種の捌き方（切り身の作り方）を登録してある魚種だけ
 * （{@link com.kuronami.ricetomeetyou.prep.FilletRegistry#hasSpeciesProducer}）。魚種タグに入っているだけで
 * 捌き方が無い魚は、今まで通り知らない魚として扱う。
 */
public final class FishSpeciesTags {

    /** こちらの魚種1つ。{@code id} はログや表示のための短い名前。 */
    public record Species(String id, TagKey<Item> tag) {
    }

    private static final List<Species> SPECIES = List.of(
            new Species("tuna", FishTags.RAW_TUNA),
            new Species("shrimp", FishTags.RAW_SHRIMP),
            new Species("bonito", FishTags.RAW_BONITO),
            new Species("squid", FishTags.RAW_SQUID),
            new Species("sea_bream", FishTags.RAW_SEA_BREAM),
            new Species("mackerel", FishTags.RAW_MACKEREL),
            new Species("yellowtail", FishTags.RAW_YELLOWTAIL),
            new Species("octopus", FishTags.RAW_OCTOPUS),
            new Species("eel", FishTags.RAW_EEL));

    private FishSpeciesTags() {
    }

    /** 魚のアイテムが入っている魚種。どの魚種タグにも入っていなければ null。 */
    public static Species of(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (Species species : SPECIES) {
            if (stack.is(species.tag())) {
                return species;
            }
        }
        return null;
    }

    /** 魚のアイテム ID が入っている魚種。ゲーム外（タグが無い単体テスト）や未登録の ID では null。 */
    public static Species ofId(String itemId) {
        //? if >=1.21.11 {
        /*Identifier id = Identifier.tryParse(itemId);
        *///?} else {
        ResourceLocation id = ResourceLocation.tryParse(itemId);
        //?}
        if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
            return null;
        }
        //? if >=1.21.11 {
        /*return of(new ItemStack(BuiltInRegistries.ITEM.get(id).map(h -> h.value()).orElseThrow()));
        *///?} else {
        return of(new ItemStack(BuiltInRegistries.ITEM.get(id)));
        //?}
    }

    /** 魚のアイテム ID がこちらのマグロの魚種タグに入っているか。 */
    public static boolean isTuna(String itemId) {
        Species species = ofId(itemId);
        return species != null && species.tag().equals(FishTags.RAW_TUNA);
    }
}
