package com.kuronami.ricetomeetyou.event;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCrops;

//? if >=1.21.11 {
/* import net.minecraft.world.item.trading.VillagerTrades;
*///?} else {
import net.minecraft.world.entity.npc.VillagerTrades;
//?}
import net.neoforged.neoforge.event.village.WandererTradesEvent;

public final class WandererTrades {

    private WandererTrades() {
    }

    public static List<VillagerTrades.ItemListing> seedListings() {
        List<VillagerTrades.ItemListing> listings = new ArrayList<>();
        for (CropData crop : ModCrops.ALL) {
            listings.add(new VillagerTrades.ItemsForEmeralds(
                    ModCrops.seed(crop.id()).asItem(), 1, 2, 12, 1));
        }
        return listings;
    }

    public static void onWandererTrades(WandererTradesEvent event) {
        event.getGenericTrades().addAll(seedListings());
    }
}
