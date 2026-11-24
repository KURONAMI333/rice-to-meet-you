package com.kuronami.ricetomeetyou.event;

//? if >=26.1 {
/* import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCrops;

public final class WandererTrades {

    private WandererTrades() {
    }

    // 26.3 は TradeOfferHelper が無く、取引は VILLAGER_TRADE レジストリで与える（1.21.1 と同じ条件）。
    public static void register() {
        for (CropData crop : ModCrops.ALL) {
            net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.fromNamespaceAndPath(
                    RiceToMeetYou.MODID, "seed_" + crop.id());
            net.minecraft.world.item.trading.VillagerTrade trade =
                    net.minecraft.world.item.trading.VillagerTrade.builder(
                            new net.minecraft.world.item.trading.TradeCost(
                                    net.minecraft.world.item.Items.EMERALD, 2),
                            net.minecraft.world.item.ItemStackTemplate.fromStack(
                                    new net.minecraft.world.item.ItemStack(ModCrops.seed(crop.id()).asItem())),
                            12, 1, 0.0F).build();
            @SuppressWarnings("unchecked")
            net.minecraft.core.Registry<net.minecraft.world.item.trading.VillagerTrade> registry =
                    (net.minecraft.core.Registry<net.minecraft.world.item.trading.VillagerTrade>)
                    (net.minecraft.core.Registry<?>) net.minecraft.core.registries.BuiltInRegistries.REGISTRY
                            .getOptional(net.minecraft.core.registries.Registries.VILLAGER_TRADE.identifier())
                            .orElseThrow();
            net.minecraft.core.Registry.register(registry, id, trade);
        }
    }
}
*///?} else {
import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.world.entity.npc.VillagerTrades;
import com.kuronami.ricetomeetyou.platform.fabric.EventAdapters.WandererTradesEvent;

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
//?}
