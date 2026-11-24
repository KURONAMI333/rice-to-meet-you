package com.kuronami.ricetomeetyou.event;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCrops;

//? if >=1.21.11 {
/* import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.tags.VillagerTradeTags;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class WandererTrades {

    private WandererTrades() {
    }

    private static ResourceKey<VillagerTrade> tradeKey(CropData crop) {
        return ResourceKey.create(Registries.VILLAGER_TRADE,
                Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "seed_" + crop.id()));
    }

    // 26.3 は WandererTradesEvent が無く、取引は VILLAGER_TRADE レジストリとタグで与える。
    public static void register(RegisterEvent event) {
        event.register(Registries.VILLAGER_TRADE, helper -> {
            for (CropData crop : ModCrops.ALL) {
                helper.register(tradeKey(crop), VillagerTrade.builder(
                        new TradeCost(Items.EMERALD, 2),
                        ItemStackTemplate.fromStack(new ItemStack(ModCrops.seed(crop.id()).asItem())),
                        12, 1, 0.0F).build());
            }
        });
    }

    public static final class TagGen extends TagsProvider<VillagerTrade> {
        public TagGen(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
            super(output, Registries.VILLAGER_TRADE, lookup);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            List<ResourceKey<VillagerTrade>> keys = new ArrayList<>();
            for (CropData crop : ModCrops.ALL) {
                keys.add(tradeKey(crop));
            }
            tag(VillagerTradeTags.WANDERING_TRADER_COMMON).addAll(keys);
        }
    }
}
*///?} else {
import net.minecraft.world.entity.npc.VillagerTrades;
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
//?}
