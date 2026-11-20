package com.kuronami.ricetomeetyou.event;

import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.DishFood;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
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
@EventBusSubscriber(modid = RiceToMeetYou.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class DishDefaultComponents {

    /** タグ dishes と同じ並び。縦切り専用の pufferfish_nigiri は登録されている時だけ効く。 */
    public static final List<String> DISH_PATHS = List.of(
            "salmon_nigiri", "salmon_nigiri_broken",
            "matcha", "matcha_broken",
            "tonkotsu_ramen", "miso_ramen",
            "shrimp_tempura", "tempura_don",
            "yakitori_momo",
            "salt_grilled_salmon",
            "tuna_akami_nigiri", "tuna_akami_nigiri_broken",
            "tuna_toro_nigiri", "tuna_toro_nigiri_broken",
            "salt_onigiri", "salt_onigiri_broken",
            "salmon_onigiri", "salmon_onigiri_broken",
            "sanshoku_dango", "sanshoku_dango_broken",
            "daifuku", "daifuku_broken",
            "sashimi", "sashimi_broken",
            "kaisendon", "kaisendon_broken",
            "sake",
            "tonkotsu_ramen_poor", "miso_ramen_poor",
            "shrimp_tempura_burnt", "tempura_don_burnt",
            "yakitori_momo_burnt",
            "yakitori_momo_tare", "yakitori_momo_tare_burnt",
            "salt_grilled_salmon_burnt",
            "pufferfish_nigiri", "pufferfish_nigiri_broken",
            "tekka_maki", "tekka_maki_broken",
            "temaki", "temaki_broken",
            "inari", "inari_broken",
            "ikura_gunkan", "ikura_gunkan_broken",
            "uni_gunkan", "uni_gunkan_broken",
            "tarako_gunkan", "tarako_gunkan_broken",
            "tunamayo_gunkan", "tunamayo_gunkan_broken",
            "tamago_nigiri", "tamago_nigiri_broken",
            "zuke_nigiri", "zuke_nigiri_broken",
            "hamachi_nigiri", "hamachi_nigiri_broken",
            "sea_bream_nigiri", "sea_bream_nigiri_broken",
            "shime_saba_nigiri", "shime_saba_nigiri_broken",
            "katsuo_tataki_nigiri", "katsuo_tataki_nigiri_broken",
            "shrimp_nigiri", "shrimp_nigiri_broken",
            "squid_nigiri", "squid_nigiri_broken",
            "octopus_nigiri", "octopus_nigiri_broken",
            "scallop_nigiri", "scallop_nigiri_broken",
            "seared_salmon_nigiri", "seared_salmon_nigiri_broken",
            "seared_wagyu_nigiri", "seared_wagyu_nigiri_broken",
            "negitoro_gunkan", "negitoro_gunkan_broken",
            "eel_nigiri", "eel_nigiri_broken");

    private DishDefaultComponents() {
    }

    @SubscribeEvent
    static void addFood(ModifyDefaultComponentsEvent event) {
        for (String path : DISH_PATHS) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, path);
            BuiltInRegistries.ITEM.getOptional(id).ifPresent(item ->
                    event.modify(item, builder -> builder.set(DataComponents.FOOD, DishFood.PROPERTIES)));
        }
    }
}
