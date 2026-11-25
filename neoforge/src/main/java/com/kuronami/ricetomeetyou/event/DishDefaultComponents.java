package com.kuronami.ricetomeetyou.event;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.DishFood;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/**
 * 料理アイテムの既定の成分に食物を持たせる。
 *
 * <p>手で右クリックした時だけ食物成分を付けると、付いた枠と付いていない枠で成分が違い、
 * 同じ料理がインベントリやチェストで重ならない。既定に持たせれば、どの経路で出来た料理も同じ成分になる。
 * 器に向けた右クリックはブロックの処理が先に走るので、盛る・置く操作は変わらない。
 *
 * <p>既定の成分はタグの読み込みより前に決まるのでタグ {@code rice_to_meet_you:dishes} を引けない。
 * ここに同じ一覧を持ち、タグとの一致は GameTest（DishDefaultFoodGameTests）で確かめる。
 */
//? if >=26.1 {
/* @EventBusSubscriber(modid = RiceToMeetYou.MODID)
*///?} else {
@EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = EventBusSubscriber.Bus.MOD)
//?}
public final class DishDefaultComponents {

    /** タグ dishes と同じ品を別の順で持つ。並びに依存する処理は無く、縦切り専用の pufferfish_nigiri は登録されている時だけ効く。 */
    public static final List<String> DISH_PATHS = List.of(
            "salmon_nigiri", "matcha", "tonkotsu_ramen",
            "miso_ramen", "shrimp_tempura", "tempura_don",
            "yakitori_momo", "salt_grilled_salmon", "tuna_akami_nigiri",
            "tuna_toro_nigiri", "salt_onigiri", "salmon_onigiri",
            "sanshoku_dango", "daifuku", "sashimi",
            "kaisendon", "sake", "yakitori_momo_tare",
            "pufferfish_nigiri", "tekka_maki", "temaki",
            "inari", "ikura_gunkan", "uni_gunkan",
            "tarako_gunkan", "tunamayo_gunkan", "tamago_nigiri",
            "zuke_nigiri", "hamachi_nigiri", "sea_bream_nigiri",
            "shime_saba_nigiri", "katsuo_tataki_nigiri", "shrimp_nigiri",
            "squid_nigiri", "octopus_nigiri", "scallop_nigiri",
            "seared_salmon_nigiri", "seared_wagyu_nigiri", "negitoro_gunkan",
            "eel_nigiri", "unadon", "chirashi", "tessa", "ara_jiru", "chawanmushi",
            "asari_miso", "itawasa", "kimo_sui", "ika_shiozuke",
            "takoyaki", "negitako", "cheese_mentaiko_takoyaki",
            "yakitori_negima", "yakitori_negima_tare",
            "yakitori_tsukune", "yakitori_tsukune_tare",
            "yakitori_kawa", "yakitori_kawa_tare",
            "yakitori_reba", "yakitori_reba_tare",
            "yakitori_bonjiri", "yakitori_bonjiri_tare",
            "yakitori_sunagimo", "yakitori_sunagimo_tare",
            "yakitori_hatsu", "yakitori_hatsu_tare",
            "salt_grilled_mackerel", "saikyo_grilled_salmon",
            "dashimaki_tamago", "grilled_beef_tongue", "okonomiyaki",
            "squid_tempura", "pumpkin_tempura", "kakiage", "tonkatsu",
            "gyukatsu", "agedashi_tofu", "yuba_sashi",
            "tunamayo_onigiri", "mentaiko_onigiri", "kombu_onigiri", "okaka_onigiri",
            "shigure_onigiri", "yaki_onigiri", "futomaki", "hiyayakko", "gyudon", "oyakodon",
            "miso_soup", "tonjiru", "salmon_chazuke", "mentaiko_chazuke", "katsudon",
            "yaki_mochi", "isobe_yaki", "zouni", "mitarashi_dango", "kinako_dango",
            "an_dango", "matcha_dango", "tsukimi_dango", "ohagi", "zenzai",
            "green_tea", "hojicha", "genmaicha", "amazake",
            "nerikiri_sakura", "nerikiri_asagao", "nerikiri_momiji", "nerikiri_tsubaki",
            "taiyaki", "dorayaki", "ichigo_daifuku", "sakura_mochi",
            "kakigori_matcha", "kakigori_azuki", "kakigori_ichigo", "youkan", "anmitsu", "warabi_mochi"
    );

    private DishDefaultComponents() {
    }

    @SubscribeEvent
    static void addFood(ModifyDefaultComponentsEvent event) {
        for (String path : DISH_PATHS) {
            //? if >=1.21.11 {
            /* Identifier id = Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, path);
            *///?} else {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, path);
            //?}
            //? if >=26.1 {
            /* BuiltInRegistries.ITEM.getOptional(id).ifPresent(item ->
                    event.modify(item, (builder, registries, holder) -> {
                        builder.set(DataComponents.FOOD, DishFood.PROPERTIES);
                        DishFood.setConsumable(builder);
                    }));
            *///?} else {
            BuiltInRegistries.ITEM.getOptional(id).ifPresent(item ->
                    event.modify(item, builder -> builder.set(DataComponents.FOOD, DishFood.PROPERTIES)));
            //?}
        }
    }
}
