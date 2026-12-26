package com.kuronami.ricetomeetyou.event;

import com.kuronami.ricetomeetyou.village.VillageFarmWorldHook;
//? if <26.1 {
import java.util.List;
import com.kuronami.ricetomeetyou.village.ModVillagers;
import com.kuronami.ricetomeetyou.village.WashokuVillagerTrades;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.level.ChunkEvent;

/**
 * NeoForge 側の村人取引（1.21.1）と村畑変換フック（全バージョン）を配線する。
 * 26.3 の取引は {@code gradle/resources-26.gradle.kts} が datapack JSON として出力する。
 */
public final class WashokuVillagerEvents {

    private WashokuVillagerEvents() {
    }

    //? if <26.1 {
    public static void onVillagerTrades(VillagerTradesEvent event) {
        VillagerProfession prof = event.getType();
        String profId = null;
        if (prof == ModVillagers.WASHOKU_CHEF.get()) {
            profId = WashokuVillagerTrades.PROF_CHEF;
        } else if (prof == VillagerProfession.FARMER) {
            profId = WashokuVillagerTrades.PROF_FARMER;
        } else if (prof == VillagerProfession.FISHERMAN) {
            profId = WashokuVillagerTrades.PROF_FISHERMAN;
        } else if (prof == VillagerProfession.BUTCHER) {
            profId = WashokuVillagerTrades.PROF_BUTCHER;
        }
        if (profId == null) {
            return;
        }
        for (int level = 1; level <= 5; level++) {
            List<VillagerTrades.ItemListing> listings = WashokuVillagerTrades.listingsFor(profId, level);
            if (!listings.isEmpty()) {
                event.getTrades().get(level).addAll(listings);
            }
        }
    }
    //?}

    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel serverLevel
                && event.getChunk() instanceof LevelChunk levelChunk) {
            VillageFarmWorldHook.onChunkLoaded(serverLevel, levelChunk);
        }
    }
}
