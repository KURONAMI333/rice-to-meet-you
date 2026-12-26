package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.village.VillageFarmWorldHook;
//? if <26.1 {
import java.util.List;
import com.kuronami.ricetomeetyou.village.ModVillagers;
import com.kuronami.ricetomeetyou.village.WashokuVillagerTrades;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
//?}
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;

/**
 * Fabric 側の村人取引（1.20.1 / 1.21.1）と村畑変換フック（全バージョン）を配線する。
 * 26.3 の取引は {@code gradle/resources-26.gradle.kts} が datapack JSON として出力する。
 */
public final class WashokuVillagerEvents {

    private WashokuVillagerEvents() {
    }

    public static void register() {
        //? if <26.1 {
        registerFor(ModVillagers.WASHOKU_CHEF.get(), WashokuVillagerTrades.PROF_CHEF);
        registerFor(VillagerProfession.FARMER, WashokuVillagerTrades.PROF_FARMER);
        registerFor(VillagerProfession.FISHERMAN, WashokuVillagerTrades.PROF_FISHERMAN);
        registerFor(VillagerProfession.BUTCHER, WashokuVillagerTrades.PROF_BUTCHER);
        //?}
        //? if >=26.1 {
        /*ServerChunkEvents.CHUNK_LOAD.register((level, chunk, isNew) -> VillageFarmWorldHook.onChunkLoaded(level, chunk));
        *///?} else {
        ServerChunkEvents.CHUNK_LOAD.register(VillageFarmWorldHook::onChunkLoaded);
        //?}
    }

    //? if <26.1 {
    private static void registerFor(VillagerProfession profession, String profId) {
        for (int level = 1; level <= 5; level++) {
            List<VillagerTrades.ItemListing> listings = WashokuVillagerTrades.listingsFor(profId, level);
            if (!listings.isEmpty()) {
                TradeOfferHelper.registerVillagerOffers(profession, level, factories -> factories.addAll(listings));
            }
        }
    }
    //?}
}
