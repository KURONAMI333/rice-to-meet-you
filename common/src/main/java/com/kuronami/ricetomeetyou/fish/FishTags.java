package com.kuronami.ricetomeetyou.fish;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
//? if >=1.21.11 {
/* import net.minecraft.world.entity.EntitySpawnReason;
*///?} else {
import net.minecraft.world.entity.MobSpawnType;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class FishTags {

    public static final TagKey<Item> RAW_TUNA = item("fish/tuna");
    public static final TagKey<Item> RAW_SHRIMP = item("fish/shrimp");
    public static final TagKey<Item> RAW_BONITO = item("fish/bonito");
    public static final TagKey<Item> RAW_SQUID = item("fish/squid");
    public static final TagKey<Item> RAW_SEA_BREAM = item("fish/sea_bream");
    public static final TagKey<Item> RAW_MACKEREL = item("fish/mackerel");
    public static final TagKey<Item> RAW_YELLOWTAIL = item("fish/yellowtail");
    public static final TagKey<Item> RAW_OCTOPUS = item("fish/octopus");
    public static final TagKey<Item> RAW_EEL = item("fish/eel");
    public static final TagKey<Item> LIVE_FISH_BUCKETS = item("live_fish_buckets");

    public static final TagKey<Item> COMMON_RAW_FISH =
            //? if >=1.21.11 {
            /*TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "foods/raw_fish"));
            *///?} else {
            TagKey.create(Registries.ITEM, com.kuronami.ricetomeetyou.compat.RL.of("c", "foods/raw_fish"));
            //?}

    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_TUNA = biome("spawns_tuna");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_BONITO = biome("spawns_bonito");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_SHRIMP = biome("spawns_shrimp");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_SEA_BREAM = biome("spawns_sea_bream");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_MACKEREL = biome("spawns_mackerel");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_YELLOWTAIL = biome("spawns_yellowtail");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_OCTOPUS = biome("spawns_octopus");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_EEL = biome("spawns_eel");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_SALMON = biome("spawns_salmon");
    public static final TagKey<net.minecraft.world.level.biome.Biome> SPAWNS_COD = biome("spawns_cod");

    private FishTags() {
    }

    private static TagKey<Item> item(String path) {
        //? if >=1.21.11 {
        /*return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("rice_to_meet_you", path));
        *///?} else {
        return TagKey.create(Registries.ITEM, com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", path));
        //?}
    }

    private static TagKey<net.minecraft.world.level.biome.Biome> biome(String path) {
        //? if >=1.21.11 {
        /*return TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("rice_to_meet_you", path));
        *///?} else {
        return TagKey.create(Registries.BIOME, com.kuronami.ricetomeetyou.compat.RL.of("rice_to_meet_you", path));
        //?}
    }
}
