package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.entity.WagyuSpawnEggItem;
import com.kuronami.ricetomeetyou.fish.FishBucketItem;
import com.kuronami.ricetomeetyou.fish.FishSpawnEggItem;
import com.kuronami.ricetomeetyou.gather.HarpoonItem;
import com.kuronami.ricetomeetyou.gather.IsoChiselItem;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.gather.IsoGogglesItem;
import com.kuronami.ricetomeetyou.gather.IsoWetsuitItem;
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
    public static final RegistryHolder<Item> SEA_URCHIN =
            ITEMS.register("sea_urchin", () -> new BlockItem(ModBlocks.SEA_URCHIN.get(), new Item.Properties()));
    public static final RegistryHolder<Item> SCALLOP =
            ITEMS.register("scallop", () -> new BlockItem(ModBlocks.SCALLOP.get(), new Item.Properties()));
    public static final RegistryHolder<Item> CLAM =
            ITEMS.register("clam", () -> new BlockItem(ModBlocks.CLAM.get(), new Item.Properties()));
    public static final RegistryHolder<Item> ISO_CHISEL =
            ITEMS.register("iso_chisel", () -> new IsoChiselItem(new Item.Properties()));
    public static final RegistryHolder<Item> HARPOON =
            ITEMS.register("harpoon", () -> new HarpoonItem(new Item.Properties()));
    public static final RegistryHolder<Item> OCTOPUS_POT = ITEMS.register("octopus_pot",
            () -> new BlockItem(ModBlocks.OCTOPUS_POT.get(), new Item.Properties()));
    public static final RegistryHolder<Item> FISHING_NET = ITEMS.register("fishing_net",
            () -> new BlockItem(ModBlocks.FISHING_NET.get(), new Item.Properties()));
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
    public static final RegistryHolder<Item> SALT = ITEMS.register("salt", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> NIGARI = ITEMS.register("nigari", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> DRIED_SOYBEAN = ITEMS.register("dried_soybean",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BEAN_SPROUTS = ITEMS.register("bean_sprouts",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> NORI = ITEMS.register("nori", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> WHEAT_FLOUR = ITEMS.register("wheat_flour",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RICE_FLOUR = ITEMS.register("rice_flour",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MATCHA_POWDER = ITEMS.register("matcha_powder",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> HOT_WATER = ITEMS.register("hot_water",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SOYBEAN_OIL = ITEMS.register("soybean_oil",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SOY_SAUCE = ITEMS.register("soy_sauce",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MISO = ITEMS.register("miso", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> DASHI = ITEMS.register("dashi", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TSUYU = ITEMS.register("tsuyu", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SAUCE = ITEMS.register("sauce", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TONKOTSU_BROTH = ITEMS.register("tonkotsu_broth",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHASHU = ITEMS.register("chashu", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RED_GINGER = ITEMS.register("red_ginger",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> ADZUKI_PASTE = ITEMS.register("adzuki_paste",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> STEAMED_GLUTINOUS_RICE = ITEMS.register("steamed_glutinous_rice",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MOCHI = ITEMS.register("mochi", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> STEAMED_TEA = ITEMS.register("steamed_tea",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> DRIED_TEA_LEAVES = ITEMS.register("dried_tea_leaves",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> GRILLED_SALMON = ITEMS.register("grilled_salmon",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SEARED_SALMON_FILLET = ITEMS.register("seared_salmon_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MARBLED_BEEF = ITEMS.register("marbled_beef",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SEARED_MARBLED_BEEF = ITEMS.register("seared_marbled_beef",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> WAGYU_SPAWN_EGG = ITEMS.register("wagyu_spawn_egg",
            () -> new WagyuSpawnEggItem(ModEntities.WAGYU::get));
    public static final RegistryHolder<Item> KATSUOBUSHI = ITEMS.register("katsuobushi",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHUKA_MEN_THICK = ITEMS.register("chuka_men_thick",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHUKA_MEN_MEDIUM = ITEMS.register("chuka_men_medium",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHUKA_MEN_THIN = ITEMS.register("chuka_men_thin",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_DANGO = ITEMS.register("raw_dango",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> DANGO = ITEMS.register("dango",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TEMPURA_BATTER = ITEMS.register("tempura_batter",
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
    public static final RegistryHolder<Item> FISH_TANK =
            ITEMS.register("fish_tank", () -> new BlockItem(ModBlocks.FISH_TANK.get(), new Item.Properties()));
    public static final RegistryHolder<Item> PREP_TABLE_ITEM = ITEMS.register("prep_table",
            () -> new BlockItem(ModBlocks.PREP_TABLE.get(), new Item.Properties()));
    public static final RegistryHolder<Item> KNIFE = ITEMS.register("knife",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryHolder<Item> NOODLE_STRAINER = ITEMS.register("noodle_strainer",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryHolder<Item> CHASEN = ITEMS.register("chasen",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryHolder<Item> MATCHA = ITEMS.register("matcha",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MATCHA_BROKEN = ITEMS.register("matcha_broken",
            () -> new Item(new Item.Properties()));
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
    public static final RegistryHolder<Item> RAW_SEA_BREAM = ITEMS.register("raw_sea_bream",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_MACKEREL = ITEMS.register("raw_mackerel",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_YELLOWTAIL = ITEMS.register("raw_yellowtail",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_OCTOPUS = ITEMS.register("raw_octopus",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_EEL = ITEMS.register("raw_eel",
            () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> BOILED_NOODLES_THIN = ITEMS.register("boiled_noodles_thin",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BOILED_NOODLES_THICK = ITEMS.register("boiled_noodles_thick",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BOILED_NOODLES_THIN_STRETCHED =
            ITEMS.register("boiled_noodles_thin_stretched", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BOILED_NOODLES_THICK_STRETCHED =
            ITEMS.register("boiled_noodles_thick_stretched", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAMEN_BROTH = ITEMS.register("ramen_broth",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TONKOTSU_RAMEN = ITEMS.register("tonkotsu_ramen",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MISO_RAMEN = ITEMS.register("miso_ramen",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TONKOTSU_RAMEN_POOR = ITEMS.register("tonkotsu_ramen_poor",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MISO_RAMEN_POOR = ITEMS.register("miso_ramen_poor",
            () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> BATTERED_SHRIMP = ITEMS.register("battered_shrimp",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BATTERED_SQUID = ITEMS.register("battered_squid",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BATTERED_PUMPKIN = ITEMS.register("battered_pumpkin",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SHRIMP_TEMPURA = ITEMS.register("shrimp_tempura",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SQUID_TEMPURA = ITEMS.register("squid_tempura",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> PUMPKIN_TEMPURA = ITEMS.register("pumpkin_tempura",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SHRIMP_TEMPURA_BURNT = ITEMS.register("shrimp_tempura_burnt",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SQUID_TEMPURA_BURNT = ITEMS.register("squid_tempura_burnt",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> PUMPKIN_TEMPURA_BURNT = ITEMS.register("pumpkin_tempura_burnt",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TEMPURA_CRUMBS = ITEMS.register("tempura_crumbs",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TEMPURA_DON = ITEMS.register("tempura_don",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TEMPURA_DON_BURNT = ITEMS.register("tempura_don_burnt",
            () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> YAKITORI_SKEWER_RAW = ITEMS.register("yakitori_skewer_raw",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_MOMO = ITEMS.register("yakitori_momo",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_MOMO_BURNT = ITEMS.register("yakitori_momo_burnt",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_MOMO_TARE = ITEMS.register("yakitori_momo_tare",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_MOMO_TARE_BURNT =
            ITEMS.register("yakitori_momo_tare_burnt", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SALT_GRILLED_SALMON = ITEMS.register("salt_grilled_salmon",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SALT_GRILLED_SALMON_BURNT =
            ITEMS.register("salt_grilled_salmon_burnt", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> GRATED_DAIKON = ITEMS.register("grated_daikon",
            () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> TUNA_BUCKET = ITEMS.register("tuna_bucket",
            () -> new FishBucketItem(ModEntities.TUNA, FishSpecies.TUNA));
    public static final RegistryHolder<Item> SHRIMP_BUCKET = ITEMS.register("shrimp_bucket",
            () -> new FishBucketItem(ModEntities.SHRIMP, FishSpecies.SHRIMP));
    public static final RegistryHolder<Item> BONITO_BUCKET = ITEMS.register("bonito_bucket",
            () -> new FishBucketItem(ModEntities.BONITO, FishSpecies.BONITO));
    public static final RegistryHolder<Item> SEA_BREAM_BUCKET = ITEMS.register("sea_bream_bucket",
            () -> new FishBucketItem(ModEntities.SEA_BREAM, FishSpecies.SEA_BREAM));
    public static final RegistryHolder<Item> MACKEREL_BUCKET = ITEMS.register("mackerel_bucket",
            () -> new FishBucketItem(ModEntities.MACKEREL, FishSpecies.MACKEREL));
    public static final RegistryHolder<Item> YELLOWTAIL_BUCKET = ITEMS.register("yellowtail_bucket",
            () -> new FishBucketItem(ModEntities.YELLOWTAIL, FishSpecies.YELLOWTAIL));
    public static final RegistryHolder<Item> OCTOPUS_BUCKET = ITEMS.register("octopus_bucket",
            () -> new FishBucketItem(ModEntities.OCTOPUS, FishSpecies.OCTOPUS));
    public static final RegistryHolder<Item> EEL_BUCKET = ITEMS.register("eel_bucket",
            () -> new FishBucketItem(ModEntities.EEL, FishSpecies.EEL));

    public static final RegistryHolder<Item> TUNA_SPAWN_EGG = ITEMS.register("tuna_spawn_egg",
            () -> new FishSpawnEggItem(ModEntities.TUNA, FishSpecies.TUNA));
    public static final RegistryHolder<Item> SHRIMP_SPAWN_EGG = ITEMS.register("shrimp_spawn_egg",
            () -> new FishSpawnEggItem(ModEntities.SHRIMP, FishSpecies.SHRIMP));
    public static final RegistryHolder<Item> BONITO_SPAWN_EGG = ITEMS.register("bonito_spawn_egg",
            () -> new FishSpawnEggItem(ModEntities.BONITO, FishSpecies.BONITO));
    public static final RegistryHolder<Item> SEA_BREAM_SPAWN_EGG = ITEMS.register("sea_bream_spawn_egg",
            () -> new FishSpawnEggItem(ModEntities.SEA_BREAM, FishSpecies.SEA_BREAM));
    public static final RegistryHolder<Item> MACKEREL_SPAWN_EGG = ITEMS.register("mackerel_spawn_egg",
            () -> new FishSpawnEggItem(ModEntities.MACKEREL, FishSpecies.MACKEREL));
    public static final RegistryHolder<Item> YELLOWTAIL_SPAWN_EGG = ITEMS.register("yellowtail_spawn_egg",
            () -> new FishSpawnEggItem(ModEntities.YELLOWTAIL, FishSpecies.YELLOWTAIL));
    public static final RegistryHolder<Item> OCTOPUS_SPAWN_EGG = ITEMS.register("octopus_spawn_egg",
            () -> new FishSpawnEggItem(ModEntities.OCTOPUS, FishSpecies.OCTOPUS));
    public static final RegistryHolder<Item> EEL_SPAWN_EGG = ITEMS.register("eel_spawn_egg",
            () -> new FishSpawnEggItem(ModEntities.EEL, FishSpecies.EEL));
    public static final RegistryHolder<Item> SALMON_NIGIRI = ITEMS.register("salmon_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SALMON_NIGIRI = ITEMS.register("salmon_nigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> PUFFERFISH_NIGIRI = ITEMS.register("pufferfish_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_PUFFERFISH_NIGIRI = ITEMS.register("pufferfish_nigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SUSHI_GETA = ITEMS.register("sushi_geta",
            () -> new BlockItem(ModBlocks.SUSHI_GETA.get(), new Item.Properties()));

    public static final RegistryHolder<Item> TUNA_AKAMI_FILLET = ITEMS.register("tuna_akami_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TUNA_TORO_FILLET = ITEMS.register("tuna_toro_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TUNA_AKAMI_NIGIRI = ITEMS.register("tuna_akami_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_TUNA_AKAMI_NIGIRI = ITEMS.register("tuna_akami_nigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TUNA_TORO_NIGIRI = ITEMS.register("tuna_toro_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_TUNA_TORO_NIGIRI = ITEMS.register("tuna_toro_nigiri_broken",
            () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> ZUKE_FILLET = ITEMS.register("zuke_tuna_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SHIME_SABA_FILLET = ITEMS.register("shime_saba_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KATSUO_TATAKI_FILLET = ITEMS.register("katsuo_tataki_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> YELLOWTAIL_FILLET = ITEMS.register("yellowtail_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SEA_BREAM_FILLET = ITEMS.register("sea_bream_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MACKEREL_FILLET = ITEMS.register("mackerel_fillet",
            () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> ZUKE_NIGIRI = ITEMS.register("zuke_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_ZUKE_NIGIRI = ITEMS.register("zuke_nigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> HAMACHI_NIGIRI = ITEMS.register("hamachi_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_HAMACHI_NIGIRI = ITEMS.register("hamachi_nigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SEA_BREAM_NIGIRI = ITEMS.register("sea_bream_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SEA_BREAM_NIGIRI = ITEMS.register("sea_bream_nigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SHIME_SABA_NIGIRI = ITEMS.register("shime_saba_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SHIME_SABA_NIGIRI = ITEMS.register("shime_saba_nigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KATSUO_TATAKI_NIGIRI = ITEMS.register("katsuo_tataki_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_KATSUO_TATAKI_NIGIRI =
            ITEMS.register("katsuo_tataki_nigiri_broken", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SHRIMP_NIGIRI = ITEMS.register("shrimp_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SHRIMP_NIGIRI = ITEMS.register("shrimp_nigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SQUID_NIGIRI = ITEMS.register("squid_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SQUID_NIGIRI = ITEMS.register("squid_nigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> OCTOPUS_NIGIRI = ITEMS.register("octopus_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_OCTOPUS_NIGIRI = ITEMS.register("octopus_nigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SCALLOP_NIGIRI = ITEMS.register("scallop_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SCALLOP_NIGIRI = ITEMS.register("scallop_nigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SEARED_SALMON_NIGIRI = ITEMS.register("seared_salmon_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SEARED_SALMON_NIGIRI =
            ITEMS.register("seared_salmon_nigiri_broken", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SEARED_WAGYU_NIGIRI = ITEMS.register("seared_wagyu_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SEARED_WAGYU_NIGIRI =
            ITEMS.register("seared_wagyu_nigiri_broken", () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> SALT_ONIGIRI = ITEMS.register("salt_onigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SALT_ONIGIRI = ITEMS.register("salt_onigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SALMON_ONIGIRI = ITEMS.register("salmon_onigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SALMON_ONIGIRI = ITEMS.register("salmon_onigiri_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SANSHOKU_DANGO = ITEMS.register("sanshoku_dango",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SANSHOKU_DANGO = ITEMS.register("sanshoku_dango_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> DAIFUKU = ITEMS.register("daifuku",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_DAIFUKU = ITEMS.register("daifuku_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SASHIMI_PIECE = ITEMS.register("sashimi_piece",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SASHIMI_PIECE = ITEMS.register("sashimi_piece_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SASHIMI = ITEMS.register("sashimi",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_SASHIMI = ITEMS.register("sashimi_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> ISO_GOGGLES = ITEMS.register("iso_goggles", IsoGogglesItem::new);
    public static final RegistryHolder<Item> ISO_WETSUIT = ITEMS.register("iso_wetsuit", IsoWetsuitItem::new);
    public static final RegistryHolder<Item> ISO_TUB = ITEMS.register("iso_tub",
            () -> new BlockItem(ModBlocks.ISO_TUB.get(), new Item.Properties()));
    public static final RegistryHolder<Item> KAISENDON = ITEMS.register("kaisendon",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BROKEN_KAISENDON = ITEMS.register("kaisendon_broken",
            () -> new Item(new Item.Properties()));

    // P2-5c: 中間品
    public static final RegistryHolder<Item> EEL_FILLET = ITEMS.register("eel_fillet",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> ARA = ITEMS.register("ara", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> EEL_LIVER = ITEMS.register("eel_liver",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SQUID_GUTS = ITEMS.register("squid_guts",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KAMABOKO = ITEMS.register("kamaboko",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SURIMI = ITEMS.register("surimi", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KABAYAKI = ITEMS.register("kabayaki",
            () -> new Item(new Item.Properties()));

    // P2-5c: 料理
    public static final RegistryHolder<Item> UNADON = ITEMS.register("unadon", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHIRASHI = ITEMS.register("chirashi", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TESSA = ITEMS.register("tessa", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> ARA_JIRU = ITEMS.register("ara_jiru", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHAWANMUSHI = ITEMS.register("chawanmushi",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> ASARI_MISO = ITEMS.register("asari_miso",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> ITAWASA = ITEMS.register("itawasa", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KIMO_SUI = ITEMS.register("kimo_sui", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> IKA_SHIOZUKE = ITEMS.register("ika_shiozuke",
            () -> new Item(new Item.Properties()));

    // P2-5a
    public static final RegistryHolder<Item> PAN = ITEMS.register("pan",
            () -> new BlockItem(ModBlocks.PAN.get(), new Item.Properties()));
    public static final RegistryHolder<Item> MAKISU = ITEMS.register("makisu",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryHolder<Item> TAMAGOYAKI = ITEMS.register("tamagoyaki",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> GUNKAN_BASE = ITEMS.register("gunkan_base",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MAKI_BASE = ITEMS.register("maki_base",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TUNA_FLAKES = ITEMS.register("tuna_flakes",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TUNA_MAYO = ITEMS.register("tuna_mayo",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> INARI_AGE = ITEMS.register("inari_age",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> IKURA = ITEMS.register("ikura", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TARAKO = ITEMS.register("tarako", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TOFU = ITEMS.register("tofu", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> FRIED_TOFU = ITEMS.register("fried_tofu",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MAYO_BASE = ITEMS.register("mayo_base",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MAYONNAISE = ITEMS.register("mayonnaise",
            () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> TEKKA_MAKI = ITEMS.register("tekka_maki",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TEMAKI = ITEMS.register("temaki",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> INARI = ITEMS.register("inari", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> IKURA_GUNKAN = ITEMS.register("ikura_gunkan",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> UNI_GUNKAN = ITEMS.register("uni_gunkan",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TARAKO_GUNKAN = ITEMS.register("tarako_gunkan",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TUNAMAYO_GUNKAN = ITEMS.register("tunamayo_gunkan",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TAMAGO_NIGIRI = ITEMS.register("tamago_nigiri",
            () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> TEKKA_MAKI_BROKEN = ITEMS.register("tekka_maki_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TEMAKI_BROKEN = ITEMS.register("temaki_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> INARI_BROKEN = ITEMS.register("inari_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> IKURA_GUNKAN_BROKEN = ITEMS.register("ikura_gunkan_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> UNI_GUNKAN_BROKEN = ITEMS.register("uni_gunkan_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TARAKO_GUNKAN_BROKEN = ITEMS.register("tarako_gunkan_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TUNAMAYO_GUNKAN_BROKEN = ITEMS.register("tunamayo_gunkan_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TAMAGO_NIGIRI_BROKEN = ITEMS.register("tamago_nigiri_broken",
            () -> new Item(new Item.Properties()));

    // P2-5d
    public static final RegistryHolder<Item> NEGITORO = ITEMS.register("negitoro",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> NEGITORO_GUNKAN = ITEMS.register("negitoro_gunkan",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> NEGITORO_GUNKAN_BROKEN = ITEMS.register("negitoro_gunkan_broken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> EEL_NIGIRI = ITEMS.register("eel_nigiri",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> EEL_NIGIRI_BROKEN = ITEMS.register("eel_nigiri_broken",
            () -> new Item(new Item.Properties()));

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
