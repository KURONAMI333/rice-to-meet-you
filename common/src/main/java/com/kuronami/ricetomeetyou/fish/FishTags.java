package com.kuronami.ricetomeetyou.fish;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class FishTags {

    public static final TagKey<Item> RAW_TUNA = item("fish/tuna");
    public static final TagKey<Item> RAW_SHRIMP = item("fish/shrimp");
    public static final TagKey<Item> RAW_BONITO = item("fish/bonito");
    public static final TagKey<Item> RAW_SQUID = item("fish/squid");
    public static final TagKey<Item> LIVE_FISH_BUCKETS = item("live_fish_buckets");

    public static final TagKey<Item> COMMON_RAW_FISH =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "foods/raw_fish"));

    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_TUNA = biome("spawns_tuna");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_BONITO = biome("spawns_bonito");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_SHRIMP = biome("spawns_shrimp");

    private FishTags() {
    }

    private static TagKey<Item> item(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", path));
    }

    private static TagKey<net.minecraft.world.level.biome.Biome> biome(String path) {
        return TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", path));
    }
}
