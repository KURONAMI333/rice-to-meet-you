package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.fish.FishBucketItem;
import com.kuronami.ricetomeetyou.fish.FishSpawnEggItem;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;

public final class ModItems {

    public static final RegistrationProvider<Item> ITEMS =
            RegistrationProvider.get(Registries.ITEM, RiceToMeetYou.MODID);

    public static final RegistryHolder<Item> AMANORI =
            ITEMS.register("amanori", () -> new BlockItem(ModBlocks.AMANORI.get(), new Item.Properties()));
    public static final RegistryHolder<Item> KAMADO = ITEMS.register("kamado",
            () -> new BlockItem(ModBlocks.KAMADO.get(), new Item.Properties()));
    public static final RegistryHolder<Item> KAMA = ITEMS.register("kama",
            () -> new BlockItem(ModBlocks.KAMA.get(), new Item.Properties()));
    public static final RegistryHolder<Item> SHIKOMI_DARU = ITEMS.register("shikomi_daru",
            () -> new BlockItem(ModBlocks.SHIKOMI_DARU.get(), new Item.Properties()));
    public static final RegistryHolder<Item> SUSHI_OKE = ITEMS.register("sushi_oke",
            () -> new BlockItem(ModBlocks.SUSHI_OKE.get(), new Item.Properties()));
    public static final RegistryHolder<Item> POT = ITEMS.register("pot",
            () -> new BlockItem(ModBlocks.POT.get(), new Item.Properties()));
    public static final RegistryHolder<Item> FRYER = ITEMS.register("fryer",
            () -> new BlockItem(ModBlocks.FRYER.get(), new Item.Properties()));
    public static final RegistryHolder<Item> GRILL = ITEMS.register("grill",
            () -> new BlockItem(ModBlocks.GRILL.get(), new Item.Properties()));
    public static final RegistryHolder<Item> STONE_MILL = ITEMS.register("stone_mill",
            () -> new BlockItem(ModBlocks.STONE_MILL.get(), new Item.Properties()));
    public static final RegistryHolder<Item> DRYING_BASKET = ITEMS.register("drying_basket",
            () -> new BlockItem(ModBlocks.DRYING_BASKET.get(), new Item.Properties()));
    public static final RegistryHolder<Item> STEAMER = ITEMS.register("steamer",
            () -> new BlockItem(ModBlocks.STEAMER.get(), new Item.Properties()));
    public static final RegistryHolder<Item> MORTAR = ITEMS.register("mortar",
            () -> new BlockItem(ModBlocks.MORTAR.get(), new Item.Properties()));
    public static final RegistryHolder<Item> PLATE = ITEMS.register("plate",
            () -> new BlockItem(ModBlocks.PLATE.get(), new Item.Properties()));
    public static final RegistryHolder<Item> DONBURI = ITEMS.register("donburi",
            () -> new BlockItem(ModBlocks.DONBURI.get(), new Item.Properties()));
    public static final RegistryHolder<Item> CHAWAN = ITEMS.register("chawan",
            () -> new BlockItem(ModBlocks.CHAWAN.get(), new Item.Properties()));
    public static final RegistryHolder<Item> ISSHOBIN = ITEMS.register("isshobin",
            () -> new BlockItem(ModBlocks.ISSHOBIN.get(), new Item.Properties()));
    public static final RegistryHolder<Item> COOKED_RICE = ITEMS.register("cooked_rice",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SAKE = ITEMS.register("sake",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> VINEGAR = ITEMS.register("vinegar",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SUSHI_RICE = ITEMS.register("sushi_rice",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TOOL_RACK =
            ITEMS.register("tool_rack", () -> new BlockItem(ModBlocks.TOOL_RACK.get(), new Item.Properties()));
    public static final RegistryHolder<Item> BASKET =
            ITEMS.register("basket", () -> new BlockItem(ModBlocks.BASKET.get(), new Item.Properties()));
    public static final RegistryHolder<Item> RICE_BIN =
            ITEMS.register("rice_bin", () -> new BlockItem(ModBlocks.RICE_BIN.get(), new Item.Properties()));
    public static final RegistryHolder<Item> JAR =
            ITEMS.register("jar", () -> new BlockItem(ModBlocks.JAR.get(), new Item.Properties()));
    public static final RegistryHolder<Item> FISH_BOX =
            ITEMS.register("fish_box", () -> new BlockItem(ModBlocks.FISH_BOX.get(), new Item.Properties()));
    public static final RegistryHolder<Item> HANGING =
            ITEMS.register("hanging", () -> new BlockItem(ModBlocks.HANGING.get(), new Item.Properties()));
    public static final RegistryHolder<Item> PREP_TABLE_ITEM = ITEMS.register("prep_table",
            () -> new BlockItem(ModBlocks.PREP_TABLE.get(), new Item.Properties()));
    public static final RegistryHolder<Item> KNIFE = ITEMS.register("knife",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryHolder<Item> NOODLE_STRAINER = ITEMS.register("noodle_strainer",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryHolder<Item> SALMON_FILLET = ITEMS.register("salmon_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> PUFFERFISH_FILLET = ITEMS.register("pufferfish_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_TUNA = ITEMS.register("raw_tuna",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_SHRIMP = ITEMS.register("raw_shrimp",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_BONITO = ITEMS.register("raw_bonito",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_SQUID = ITEMS.register("raw_squid",
            () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> TUNA_BUCKET = ITEMS.register("tuna_bucket",
            () -> new FishBucketItem(ModEntities.TUNA, FishSpecies.TUNA));
    public static final RegistryHolder<Item> SHRIMP_BUCKET = ITEMS.register("shrimp_bucket",
            () -> new FishBucketItem(ModEntities.SHRIMP, FishSpecies.SHRIMP));
    public static final RegistryHolder<Item> BONITO_BUCKET = ITEMS.register("bonito_bucket",
            () -> new FishBucketItem(ModEntities.BONITO, FishSpecies.BONITO));

    public static final RegistryHolder<Item> TUNA_SPAWN_EGG = ITEMS.register("tuna_spawn_egg",
            () -> new FishSpawnEggItem(ModEntities.TUNA, FishSpecies.TUNA));
    public static final RegistryHolder<Item> SHRIMP_SPAWN_EGG = ITEMS.register("shrimp_spawn_egg",
            () -> new FishSpawnEggItem(ModEntities.SHRIMP, FishSpecies.SHRIMP));
    public static final RegistryHolder<Item> BONITO_SPAWN_EGG = ITEMS.register("bonito_spawn_egg",
            () -> new FishSpawnEggItem(ModEntities.BONITO, FishSpecies.BONITO));

    private ModItems() {
    }

    public static void init() {
        for (CropData crop : ModCrops.ALL) {
            RegistryHolder<Item> seed =
                    ITEMS.register(crop.seedId(), () -> new ItemNameBlockItem(
                            ModCrops.BLOCKS.get(crop.id()).get(), new Item.Properties()));
            RegistryHolder<Item> produce =
                    ITEMS.register(crop.produceId(), () -> new Item(new Item.Properties()));
            ModCrops.SEEDS.put(crop.id(), seed);
            ModCrops.PRODUCE.put(crop.id(), produce);
        }
    }
}
