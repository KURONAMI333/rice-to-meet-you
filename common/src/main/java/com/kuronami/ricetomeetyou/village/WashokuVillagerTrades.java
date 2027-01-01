package com.kuronami.ricetomeetyou.village;

import java.util.ArrayList;
import java.util.List;

//? if <26.1 {
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=1.21 {
import net.minecraft.world.item.trading.ItemCost;
//?}
import net.minecraft.world.item.trading.MerchantOffer;
//?}

/**
 * 料理人（washoku_chef）と既存3職業（農民・釣り人・肉屋）の取引定義の単一正本。
 *
 * <p>1.20.1 / 1.21.1 は各ローダーの取引イベントへ追加登録し、26.3 は
 * {@code gradle/resources-26.gradle.kts} がこの表を読んで datapack JSON（villager_trade /
 * trade_set / tags）を自動生成するため、全バージョンで内容が一致する。
 *
 * <p>既存職業（farmer / fisherman / butcher）へは常に追記のみ行い、バニラ取引を書き換えない。
 */
public final class WashokuVillagerTrades {

    public static final String PROF_CHEF = "washoku_chef";
    public static final String PROF_FARMER = "farmer";
    public static final String PROF_FISHERMAN = "fisherman";
    public static final String PROF_BUTCHER = "butcher";

    public record TradeSpec(
            String profession,
            int level,
            String key,
            String wantId,
            int wantCount,
            String giveId,
            int giveCount,
            int maxUses,
            int xp,
            float priceMultiplier) {
    }

    /**
     * 全取引一覧（gradle/resources-26.gradle.kts が {@code spec(...)} 呼び出しを正規表現で読むため、
     * 1エントリ1呼び出しの定数リテラル形を維持する）。
     */
    public static final List<TradeSpec> ALL = List.of(
            // ===== 料理人（washoku_chef）Lv1: 基本食材の買取 & 調味料・軽食 =====
            spec("washoku_chef", 1, "buy_rice", "rice_to_meet_you:rice", 18, "minecraft:emerald", 1, 16, 2, 0.05F),
            spec("washoku_chef", 1, "buy_daikon", "rice_to_meet_you:daikon", 16, "minecraft:emerald", 1, 16, 2, 0.05F),
            spec("washoku_chef", 1, "buy_wakame", "rice_to_meet_you:wakame", 16, "minecraft:emerald", 1, 16, 2, 0.05F),
            spec("washoku_chef", 1, "sell_soy_sauce", "minecraft:emerald", 1, "rice_to_meet_you:soy_sauce", 2, 12, 2, 0.05F),
            spec("washoku_chef", 1, "sell_miso", "minecraft:emerald", 1, "rice_to_meet_you:miso", 2, 12, 2, 0.05F),
            spec("washoku_chef", 1, "sell_salt_onigiri", "minecraft:emerald", 1, "rice_to_meet_you:salt_onigiri", 3, 12, 1, 0.05F),

            // ===== 料理人（washoku_chef）Lv2: 磯・魚・肉の買取 & 出汁・甘味 =====
            spec("washoku_chef", 2, "buy_clam", "rice_to_meet_you:clam", 12, "minecraft:emerald", 1, 16, 10, 0.05F),
            spec("washoku_chef", 2, "buy_mackerel", "rice_to_meet_you:raw_mackerel", 8, "minecraft:emerald", 1, 16, 10, 0.05F),
            spec("washoku_chef", 2, "buy_marbled_beef", "rice_to_meet_you:marbled_beef", 6, "minecraft:emerald", 1, 16, 10, 0.05F),
            spec("washoku_chef", 2, "sell_dashi", "minecraft:emerald", 1, "rice_to_meet_you:dashi", 2, 12, 5, 0.05F),
            spec("washoku_chef", 2, "sell_mitarashi_dango", "minecraft:emerald", 2, "rice_to_meet_you:mitarashi_dango", 2, 12, 5, 0.05F),
            spec("washoku_chef", 2, "sell_taiyaki", "minecraft:emerald", 2, "rice_to_meet_you:taiyaki", 2, 12, 5, 0.05F),

            // ===== 料理人（washoku_chef）Lv3: 定番料理の買取 & 和食器 =====
            spec("washoku_chef", 3, "buy_gyudon", "rice_to_meet_you:gyudon", 2, "minecraft:emerald", 3, 12, 20, 0.05F),
            spec("washoku_chef", 3, "buy_shoyu_ramen", "rice_to_meet_you:shoyu_ramen", 2, "minecraft:emerald", 3, 12, 20, 0.05F),
            spec("washoku_chef", 3, "buy_kake_udon", "rice_to_meet_you:kake_udon", 2, "minecraft:emerald", 2, 12, 20, 0.05F),
            spec("washoku_chef", 3, "sell_plate", "minecraft:emerald", 2, "rice_to_meet_you:plate", 4, 12, 10, 0.05F),
            spec("washoku_chef", 3, "sell_donburi", "minecraft:emerald", 2, "rice_to_meet_you:donburi", 3, 12, 10, 0.05F),
            spec("washoku_chef", 3, "sell_chawan", "minecraft:emerald", 2, "rice_to_meet_you:chawan", 3, 12, 10, 0.05F),

            // ===== 料理人（washoku_chef）Lv4: 手間のかかる料理の高価買取 & 遠方食材 =====
            spec("washoku_chef", 4, "buy_katsudon", "rice_to_meet_you:katsudon", 1, "minecraft:emerald", 4, 12, 30, 0.05F),
            spec("washoku_chef", 4, "buy_tempura_soba", "rice_to_meet_you:tempura_soba", 1, "minecraft:emerald", 4, 12, 30, 0.05F),
            spec("washoku_chef", 4, "buy_kaisendon", "rice_to_meet_you:kaisendon", 1, "minecraft:emerald", 5, 12, 30, 0.05F),
            spec("washoku_chef", 4, "sell_wasabi", "minecraft:emerald", 2, "rice_to_meet_you:wasabi", 3, 12, 15, 0.05F),
            spec("washoku_chef", 4, "sell_tea_leaves", "minecraft:emerald", 2, "rice_to_meet_you:tea_leaves", 4, 12, 15, 0.05F),
            spec("washoku_chef", 4, "sell_matcha_powder", "minecraft:emerald", 3, "rice_to_meet_you:matcha_powder", 2, 12, 15, 0.05F),

            // ===== 料理人（washoku_chef）Lv5: 店構え家具 & 看板料理 =====
            spec("washoku_chef", 5, "sell_noren_sushi", "minecraft:emerald", 4, "rice_to_meet_you:noren_sushi", 1, 8, 30, 0.05F),
            spec("washoku_chef", 5, "sell_noren_ramen", "minecraft:emerald", 4, "rice_to_meet_you:noren_ramen", 1, 8, 30, 0.05F),
            spec("washoku_chef", 5, "sell_red_lantern", "minecraft:emerald", 3, "rice_to_meet_you:red_lantern", 2, 12, 30, 0.05F),
            spec("washoku_chef", 5, "sell_sanpou", "minecraft:emerald", 4, "rice_to_meet_you:sanpou", 1, 8, 30, 0.05F),
            spec("washoku_chef", 5, "sell_tuna_nigiri", "minecraft:emerald", 5, "rice_to_meet_you:tuna_akami_nigiri", 2, 8, 30, 0.05F),
            spec("washoku_chef", 5, "sell_green_tea", "minecraft:emerald", 4, "rice_to_meet_you:green_tea", 2, 8, 30, 0.05F),
            spec("washoku_chef", 5, "sell_music_disc_rice_to_meet_you", "minecraft:emerald", 12, "rice_to_meet_you:music_disc_rice_to_meet_you", 1, 3, 30, 0.05F),

            // ===== 農民（farmer）追記のみ: 和食作物買取 & 種 =====
            spec("farmer", 1, "buy_rice", "rice_to_meet_you:rice", 20, "minecraft:emerald", 1, 16, 2, 0.05F),
            spec("farmer", 1, "buy_onion", "rice_to_meet_you:onion", 18, "minecraft:emerald", 1, 16, 2, 0.05F),
            spec("farmer", 2, "buy_daikon", "rice_to_meet_you:daikon", 16, "minecraft:emerald", 1, 16, 10, 0.05F),
            spec("farmer", 2, "sell_rice_seeds", "minecraft:emerald", 2, "rice_to_meet_you:rice_seeds", 4, 12, 5, 0.05F),
            spec("farmer", 3, "buy_edamame", "rice_to_meet_you:edamame", 16, "minecraft:emerald", 1, 16, 20, 0.05F),
            spec("farmer", 3, "sell_daikon_seeds", "minecraft:emerald", 2, "rice_to_meet_you:daikon_seeds", 4, 12, 10, 0.05F),

            // ===== 釣り人（fisherman）追記のみ: 海藻・貝・和魚買取 =====
            spec("fisherman", 1, "buy_wakame", "rice_to_meet_you:wakame", 18, "minecraft:emerald", 1, 16, 2, 0.05F),
            spec("fisherman", 2, "buy_clam", "rice_to_meet_you:clam", 14, "minecraft:emerald", 1, 16, 10, 0.05F),
            spec("fisherman", 2, "buy_shrimp", "rice_to_meet_you:raw_shrimp", 10, "minecraft:emerald", 1, 16, 10, 0.05F),
            spec("fisherman", 3, "buy_sea_bream", "rice_to_meet_you:raw_sea_bream", 6, "minecraft:emerald", 1, 16, 20, 0.05F),
            spec("fisherman", 4, "buy_tuna", "rice_to_meet_you:raw_tuna", 4, "minecraft:emerald", 1, 12, 30, 0.05F),
            spec("fisherman", 4, "buy_eel", "rice_to_meet_you:raw_eel", 5, "minecraft:emerald", 1, 12, 30, 0.05F),

            // ===== 肉屋（butcher）追記のみ: 霜降り牛肉・牛タン・鶏部位買取 =====
            spec("butcher", 1, "buy_chicken_skin", "rice_to_meet_you:chicken_skin", 14, "minecraft:emerald", 1, 16, 2, 0.05F),
            spec("butcher", 2, "buy_marbled_beef", "rice_to_meet_you:marbled_beef", 7, "minecraft:emerald", 1, 16, 10, 0.05F),
            spec("butcher", 3, "buy_beef_tongue", "rice_to_meet_you:beef_tongue", 6, "minecraft:emerald", 1, 16, 20, 0.05F),
            spec("butcher", 3, "buy_chicken_gizzard", "rice_to_meet_you:chicken_gizzard", 10, "minecraft:emerald", 1, 16, 20, 0.05F)
    );

    private WashokuVillagerTrades() {
    }

    private static TradeSpec spec(
            String profession, int level, String key,
            String wantId, int wantCount,
            String giveId, int giveCount,
            int maxUses, int xp, float priceMultiplier) {
        return new TradeSpec(profession, level, key, wantId, wantCount, giveId, giveCount, maxUses, xp, priceMultiplier);
    }

    public static List<TradeSpec> forProfessionAndLevel(String profession, int level) {
        List<TradeSpec> out = new ArrayList<>();
        for (TradeSpec s : ALL) {
            if (s.profession().equals(profession) && s.level() == level) {
                out.add(s);
            }
        }
        return out;
    }

    //? if <26.1 {
    public static List<VillagerTrades.ItemListing> listingsFor(String profession, int level) {
        List<VillagerTrades.ItemListing> out = new ArrayList<>();
        for (TradeSpec s : forProfessionAndLevel(profession, level)) {
            out.add(toListing(s));
        }
        return out;
    }

    public static VillagerTrades.ItemListing toListing(TradeSpec s) {
        return (Entity trader, RandomSource random) -> {
            Item want = resolveItem(s.wantId());
            Item give = resolveItem(s.giveId());
            if (want == Items.AIR || give == Items.AIR) {
                return null;
            }
            //? if >=1.21 {
            return new MerchantOffer(
                    new ItemCost(want, s.wantCount()),
                    new ItemStack(give, s.giveCount()),
                    s.maxUses(),
                    s.xp(),
                    s.priceMultiplier());
            //?} else {
            /*return new MerchantOffer(
                    new ItemStack(want, s.wantCount()),
                    new ItemStack(give, s.giveCount()),
                    s.maxUses(),
                    s.xp(),
                    s.priceMultiplier());
            *///?}
        };
    }

    private static Item resolveItem(String id) {
        Item item = BuiltInRegistries.ITEM.get(com.kuronami.ricetomeetyou.compat.RL.of(id));
        return item == null ? Items.AIR : item;
    }
    //?}
}
