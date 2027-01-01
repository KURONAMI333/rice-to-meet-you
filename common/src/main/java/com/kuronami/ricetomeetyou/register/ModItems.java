package com.kuronami.ricetomeetyou.register;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.compat.BlockItemProperties;
import com.kuronami.ricetomeetyou.dish.DishItem;
import com.kuronami.ricetomeetyou.dish.IngredientFoods;
import com.kuronami.ricetomeetyou.entity.WagyuSpawnEggItem;
import com.kuronami.ricetomeetyou.fish.FishBucketItem;
import com.kuronami.ricetomeetyou.fish.FishSpawnEggItem;
import com.kuronami.ricetomeetyou.gather.HarpoonItem;
import com.kuronami.ricetomeetyou.gather.IsoChiselItem;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.gather.IsoGogglesItem;
import com.kuronami.ricetomeetyou.gather.IsoWetsuitItem;
import com.kuronami.ricetomeetyou.guide.WashokuGuideItem;
import com.kuronami.ricetomeetyou.platform.Services;
import com.kuronami.ricetomeetyou.platform.registry.RegistrationProvider;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.world.CropData;
import com.kuronami.ricetomeetyou.world.ModCrops;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
//? if >=1.21.11 {
/*// 26.3: BlockItem + useBlockDescriptionPrefix keeps the block-based translation key.
*///?} else {
import net.minecraft.world.item.ItemNameBlockItem;
//?}

public final class ModItems {

    public static final RegistrationProvider<Item> ITEMS =
            RegistrationProvider.get(Registries.ITEM, RiceToMeetYou.MODID);

    public static final RegistryHolder<Item> AMANORI =
            ITEMS.register("amanori", () -> new BlockItem(ModBlocks.AMANORI.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> SEA_URCHIN =
            ITEMS.register("sea_urchin", () -> new BlockItem(ModBlocks.SEA_URCHIN.get(), IngredientFoods.apply("sea_urchin", BlockItemProperties.of())));
    public static final RegistryHolder<Item> SCALLOP =
            ITEMS.register("scallop", () -> new BlockItem(ModBlocks.SCALLOP.get(), IngredientFoods.apply("scallop", BlockItemProperties.of())));
    public static final RegistryHolder<Item> CLAM =
            ITEMS.register("clam", () -> new BlockItem(ModBlocks.CLAM.get(), IngredientFoods.apply("clam", BlockItemProperties.of())));
    public static final RegistryHolder<Item> ISO_CHISEL =
            ITEMS.register("iso_chisel", () -> new IsoChiselItem(new Item.Properties()));
    public static final RegistryHolder<Item> HARPOON =
            ITEMS.register("harpoon", () -> new HarpoonItem(new Item.Properties().durability(250)));
    public static final RegistryHolder<Item> OCTOPUS_POT = ITEMS.register("octopus_pot",
            () -> new BlockItem(ModBlocks.OCTOPUS_POT.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> FISHING_NET = ITEMS.register("fishing_net",
            () -> new BlockItem(ModBlocks.FISHING_NET.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> KAMADO = ITEMS.register("kamado",
            () -> new BlockItem(ModBlocks.KAMADO.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> KAMA = ITEMS.register("kama",
            () -> new BlockItem(ModBlocks.KAMA.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> SHIKOMI_DARU = ITEMS.register("shikomi_daru",
            () -> new BlockItem(ModBlocks.SHIKOMI_DARU.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> SUSHI_OKE = ITEMS.register("sushi_oke",
            () -> new BlockItem(ModBlocks.SUSHI_OKE.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> POT = ITEMS.register("pot",
            () -> new BlockItem(ModBlocks.POT.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> FRYER = ITEMS.register("fryer",
            () -> new BlockItem(ModBlocks.FRYER.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> GRILL = ITEMS.register("grill",
            () -> new BlockItem(ModBlocks.GRILL.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> STONE_MILL = ITEMS.register("stone_mill",
            () -> new BlockItem(ModBlocks.STONE_MILL.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> DRYING_BASKET = ITEMS.register("drying_basket",
            () -> new BlockItem(ModBlocks.DRYING_BASKET.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> STEAMER = ITEMS.register("steamer",
            () -> new BlockItem(ModBlocks.STEAMER.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> MORTAR = ITEMS.register("mortar",
            () -> new BlockItem(ModBlocks.MORTAR.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> PLATE = ITEMS.register("plate",
            () -> new BlockItem(ModBlocks.PLATE.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> DONBURI = ITEMS.register("donburi",
            () -> new BlockItem(ModBlocks.DONBURI.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> CHAWAN = ITEMS.register("chawan",
            () -> new BlockItem(ModBlocks.CHAWAN.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> ISSHOBIN = ITEMS.register("isshobin",
            () -> new BlockItem(ModBlocks.ISSHOBIN.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> COOKED_RICE = ITEMS.register("cooked_rice",
            () -> new Item(IngredientFoods.apply("cooked_rice", new Item.Properties())));
    public static final RegistryHolder<Item> SAKE = ITEMS.register("sake",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> VINEGAR = ITEMS.register("vinegar",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SUSHI_RICE = ITEMS.register("sushi_rice",
            () -> new Item(IngredientFoods.apply("sushi_rice", new Item.Properties())));
    public static final RegistryHolder<Item> SALT = ITEMS.register("salt", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> NIGARI = ITEMS.register("nigari", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> DRIED_SOYBEAN = ITEMS.register("dried_soybean",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BEAN_SPROUTS = ITEMS.register("bean_sprouts",
            () -> new Item(IngredientFoods.apply("bean_sprouts", new Item.Properties())));
    public static final RegistryHolder<Item> NORI = ITEMS.register("nori", () -> new Item(IngredientFoods.apply("nori", new Item.Properties())));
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
    public static final RegistryHolder<Item> CHASHU = ITEMS.register("chashu", () -> new Item(IngredientFoods.apply("chashu", new Item.Properties())));
    public static final RegistryHolder<Item> RED_GINGER = ITEMS.register("red_ginger",
            () -> new Item(IngredientFoods.apply("red_ginger", new Item.Properties())));
    public static final RegistryHolder<Item> ADZUKI_PASTE = ITEMS.register("adzuki_paste",
            () -> new Item(IngredientFoods.apply("adzuki_paste", new Item.Properties())));
    public static final RegistryHolder<Item> STEAMED_GLUTINOUS_RICE = ITEMS.register("steamed_glutinous_rice",
            () -> new Item(IngredientFoods.apply("steamed_glutinous_rice", new Item.Properties())));
    public static final RegistryHolder<Item> MOCHI = ITEMS.register("mochi", () -> new Item(IngredientFoods.apply("mochi", new Item.Properties())));
    public static final RegistryHolder<Item> KOSHI_AN = ITEMS.register("koshi_an", () -> new Item(IngredientFoods.apply("koshi_an", new Item.Properties())));
    public static final RegistryHolder<Item> WHITE_ADZUKI = ITEMS.register("white_adzuki",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> WHITE_AN = ITEMS.register("white_an", () -> new Item(IngredientFoods.apply("white_an", new Item.Properties())));
    public static final RegistryHolder<Item> KINAKO = ITEMS.register("kinako", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> STEAMED_TEA = ITEMS.register("steamed_tea",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> DRIED_TEA_LEAVES = ITEMS.register("dried_tea_leaves",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> GRILLED_SALMON = ITEMS.register("grilled_salmon",
            () -> new Item(IngredientFoods.apply("grilled_salmon", new Item.Properties())));
    public static final RegistryHolder<Item> SEARED_SALMON_FILLET = ITEMS.register("seared_salmon_fillet",
            () -> new Item(IngredientFoods.apply("seared_salmon_fillet", new Item.Properties())));
    public static final RegistryHolder<Item> MARBLED_BEEF = ITEMS.register("marbled_beef",
            () -> new Item(IngredientFoods.apply("marbled_beef", new Item.Properties())));
    public static final RegistryHolder<Item> SEARED_MARBLED_BEEF = ITEMS.register("seared_marbled_beef",
            () -> new Item(IngredientFoods.apply("seared_marbled_beef", new Item.Properties())));
    public static final RegistryHolder<Item> WAGYU_SPAWN_EGG = ITEMS.register("wagyu_spawn_egg",
            () -> new WagyuSpawnEggItem(ModEntities.WAGYU::get));
    public static final RegistryHolder<Item> KATSUOBUSHI = ITEMS.register("katsuobushi",
            () -> new Item(IngredientFoods.apply("katsuobushi", new Item.Properties())));
    public static final RegistryHolder<Item> CHUKA_MEN_THICK = ITEMS.register("chuka_men_thick",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHUKA_MEN_MEDIUM = ITEMS.register("chuka_men_medium",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHUKA_MEN_THIN = ITEMS.register("chuka_men_thin",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_DANGO = ITEMS.register("raw_dango",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> DANGO = ITEMS.register("dango",
            () -> new Item(IngredientFoods.apply("dango", new Item.Properties())));
    public static final RegistryHolder<Item> TEMPURA_BATTER = ITEMS.register("tempura_batter",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TOOL_RACK =
            ITEMS.register("tool_rack", () -> new BlockItem(ModBlocks.TOOL_RACK.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> BASKET =
            ITEMS.register("basket", () -> new BlockItem(ModBlocks.BASKET.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> RICE_BIN =
            ITEMS.register("rice_bin", () -> new BlockItem(ModBlocks.RICE_BIN.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> JAR =
            ITEMS.register("jar", () -> new BlockItem(ModBlocks.JAR.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> FISH_BOX =
            ITEMS.register("fish_box", () -> new BlockItem(ModBlocks.FISH_BOX.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> HANGING =
            ITEMS.register("hanging", () -> new BlockItem(ModBlocks.HANGING.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> DISH_CABINET =
            ITEMS.register("dish_cabinet", () -> new BlockItem(ModBlocks.DISH_CABINET.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> TATAMI =
            ITEMS.register("tatami", () -> new BlockItem(ModBlocks.TATAMI.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> TATAMI_BLOCK =
            ITEMS.register("tatami_block", () -> new BlockItem(ModBlocks.TATAMI_BLOCK.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> NOREN_SUSHI =
            ITEMS.register("noren_sushi", () -> new BlockItem(ModBlocks.NOREN_SUSHI.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> NOREN_RAMEN =
            ITEMS.register("noren_ramen", () -> new BlockItem(ModBlocks.NOREN_RAMEN.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> NOREN_SWEETS =
            ITEMS.register("noren_sweets", () -> new BlockItem(ModBlocks.NOREN_SWEETS.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> NOREN_PLAIN =
            ITEMS.register("noren_plain", () -> new BlockItem(ModBlocks.NOREN_PLAIN.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> RED_LANTERN =
            ITEMS.register("red_lantern", () -> new BlockItem(ModBlocks.RED_LANTERN.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> SUSHI_COUNTER = ITEMS.register("sushi_counter",
            () -> new BlockItem(ModBlocks.SUSHI_COUNTER.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> RAMEN_COUNTER = ITEMS.register("ramen_counter",
            () -> new BlockItem(ModBlocks.RAMEN_COUNTER.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> YATAI =
            ITEMS.register("yatai", () -> new BlockItem(ModBlocks.YATAI.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> TICKET_MACHINE = ITEMS.register("ticket_machine",
            () -> new BlockItem(ModBlocks.TICKET_MACHINE.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> PARTITION =
            ITEMS.register("partition", () -> new BlockItem(ModBlocks.PARTITION.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> ENDAI =
            ITEMS.register("endai", () -> new BlockItem(ModBlocks.ENDAI.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> NODATE_GASA = ITEMS.register("nodate_gasa",
            () -> new BlockItem(ModBlocks.NODATE_GASA.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> ZATAKU =
            ITEMS.register("zataku", () -> new BlockItem(ModBlocks.ZATAKU.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> SINK =
            ITEMS.register("sink", () -> new BlockItem(ModBlocks.SINK.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> ZABUTON =
            ITEMS.register("zabuton", () -> new BlockItem(ModBlocks.ZABUTON.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> FISH_TANK =
            ITEMS.register("fish_tank", () -> new BlockItem(ModBlocks.FISH_TANK.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> PREP_TABLE_ITEM = ITEMS.register("prep_table",
            () -> new BlockItem(ModBlocks.PREP_TABLE.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> KNIFE = ITEMS.register("knife",
            () -> Services.PLATFORM.createHandWorkItem(new Item.Properties().stacksTo(1)));
    public static final RegistryHolder<Item> NOODLE_STRAINER = ITEMS.register("noodle_strainer",
            () -> Services.PLATFORM.createHandWorkItem(new Item.Properties().stacksTo(1)));
    public static final RegistryHolder<Item> CHASEN = ITEMS.register("chasen",
            () -> Services.PLATFORM.createHandWorkItem(new Item.Properties().stacksTo(1)));
    public static final RegistryHolder<Item> MATCHA = ITEMS.register("matcha",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SALMON_FILLET = ITEMS.register("salmon_fillet",
            () -> new Item(IngredientFoods.apply("salmon_fillet", new Item.Properties())));
    public static final RegistryHolder<Item> PUFFERFISH_FILLET = ITEMS.register("pufferfish_fillet",
            () -> new Item(IngredientFoods.apply("pufferfish_fillet", new Item.Properties())));
    public static final RegistryHolder<Item> RAW_TUNA = ITEMS.register("raw_tuna",
            () -> new Item(IngredientFoods.apply("raw_tuna", new Item.Properties())));
    public static final RegistryHolder<Item> RAW_SHRIMP = ITEMS.register("raw_shrimp",
            () -> new Item(IngredientFoods.apply("raw_shrimp", new Item.Properties())));
    public static final RegistryHolder<Item> RAW_BONITO = ITEMS.register("raw_bonito",
            () -> new Item(IngredientFoods.apply("raw_bonito", new Item.Properties())));
    public static final RegistryHolder<Item> RAW_SQUID = ITEMS.register("raw_squid",
            () -> new Item(IngredientFoods.apply("raw_squid", new Item.Properties())));
    public static final RegistryHolder<Item> RAW_SEA_BREAM = ITEMS.register("raw_sea_bream",
            () -> new Item(IngredientFoods.apply("raw_sea_bream", new Item.Properties())));
    public static final RegistryHolder<Item> RAW_MACKEREL = ITEMS.register("raw_mackerel",
            () -> new Item(IngredientFoods.apply("raw_mackerel", new Item.Properties())));
    public static final RegistryHolder<Item> RAW_YELLOWTAIL = ITEMS.register("raw_yellowtail",
            () -> new Item(IngredientFoods.apply("raw_yellowtail", new Item.Properties())));
    public static final RegistryHolder<Item> RAW_OCTOPUS = ITEMS.register("raw_octopus",
            () -> new Item(IngredientFoods.apply("raw_octopus", new Item.Properties())));
    public static final RegistryHolder<Item> RAW_EEL = ITEMS.register("raw_eel",
            () -> new Item(IngredientFoods.apply("raw_eel", new Item.Properties())));

    public static final RegistryHolder<Item> BOILED_NOODLES_THIN = ITEMS.register("boiled_noodles_thin",
            () -> new Item(IngredientFoods.apply("boiled_noodles_thin", new Item.Properties())));
    public static final RegistryHolder<Item> BOILED_NOODLES_MEDIUM = ITEMS.register("boiled_noodles_medium",
            () -> new Item(IngredientFoods.apply("boiled_noodles_medium", new Item.Properties())));
    public static final RegistryHolder<Item> BOILED_NOODLES_THICK = ITEMS.register("boiled_noodles_thick",
            () -> new Item(IngredientFoods.apply("boiled_noodles_thick", new Item.Properties())));
    public static final RegistryHolder<Item> RAMEN_BROTH = ITEMS.register("ramen_broth",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TONKOTSU_RAMEN = ITEMS.register("tonkotsu_ramen",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> MISO_RAMEN = ITEMS.register("miso_ramen",
            () -> new DishItem(new Item.Properties()));

    // P3-A: 0.3 の原材料と中間品
    public static final RegistryHolder<Item> BUCKWHEAT_FLOUR = ITEMS.register("buckwheat_flour",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> WAKAME =
            ITEMS.register("wakame", () -> new BlockItem(ModBlocks.WAKAME.get(), IngredientFoods.apply("wakame", BlockItemProperties.of())));
    public static final RegistryHolder<Item> TENGUSA =
            ITEMS.register("tengusa", () -> new BlockItem(ModBlocks.TENGUSA.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> TAKENOKO = ITEMS.register("takenoko",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHICKEN_CARCASS = ITEMS.register("chicken_carcass",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHICKEN_BROTH = ITEMS.register("chicken_broth",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BACK_FAT = ITEMS.register("back_fat",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BOILED_TAKENOKO = ITEMS.register("boiled_takenoko",
            () -> new Item(IngredientFoods.apply("boiled_takenoko", new Item.Properties())));
    public static final RegistryHolder<Item> MENMA = ITEMS.register("menma", () -> new Item(IngredientFoods.apply("menma", new Item.Properties())));
    public static final RegistryHolder<Item> BOILED_EGG = ITEMS.register("boiled_egg",
            () -> new Item(IngredientFoods.apply("boiled_egg", new Item.Properties())));
    public static final RegistryHolder<Item> AJITAMA = ITEMS.register("ajitama", () -> new Item(IngredientFoods.apply("ajitama", new Item.Properties())));
    public static final RegistryHolder<Item> NARUTO = ITEMS.register("naruto", () -> new Item(IngredientFoods.apply("naruto", new Item.Properties())));
    public static final RegistryHolder<Item> ICHIRAN_SAUCE = ITEMS.register("ichiran_sauce",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SIMMERED_BEEF = ITEMS.register("simmered_beef",
            () -> new Item(IngredientFoods.apply("simmered_beef", new Item.Properties())));
    public static final RegistryHolder<Item> CHIKUWA = ITEMS.register("chikuwa", () -> new Item(IngredientFoods.apply("chikuwa", new Item.Properties())));
    public static final RegistryHolder<Item> BATTERED_CHIKUWA = ITEMS.register("battered_chikuwa",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHIKUWA_TEMPURA = ITEMS.register("chikuwa_tempura",
            () -> new Item(IngredientFoods.apply("chikuwa_tempura", new Item.Properties())));
    public static final RegistryHolder<Item> SOBA_DOUGH = ITEMS.register("soba_dough",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SOBA_NOODLES = ITEMS.register("soba_noodles",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BOILED_SOBA = ITEMS.register("boiled_soba",
            () -> new Item(IngredientFoods.apply("boiled_soba", new Item.Properties())));
    public static final RegistryHolder<Item> UDON_DOUGH =
            ITEMS.register("udon_dough", () -> new BlockItem(ModBlocks.UDON_DOUGH.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> KNEADED_UDON_DOUGH = ITEMS.register("kneaded_udon_dough",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> UDON_NOODLES = ITEMS.register("udon_noodles",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BOILED_UDON = ITEMS.register("boiled_udon",
            () -> new Item(IngredientFoods.apply("boiled_udon", new Item.Properties())));

    public static final RegistryHolder<Item> BATTERED_SHRIMP = ITEMS.register("battered_shrimp",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BATTERED_SQUID = ITEMS.register("battered_squid",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BATTERED_PUMPKIN = ITEMS.register("battered_pumpkin",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SHRIMP_TEMPURA = ITEMS.register("shrimp_tempura",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SQUID_TEMPURA = ITEMS.register("squid_tempura",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> PUMPKIN_TEMPURA = ITEMS.register("pumpkin_tempura",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TEMPURA_CRUMBS = ITEMS.register("tempura_crumbs",
            () -> new Item(IngredientFoods.apply("tempura_crumbs", new Item.Properties())));
    public static final RegistryHolder<Item> TEMPURA_DON = ITEMS.register("tempura_don",
            () -> new DishItem(new Item.Properties()));

    public static final RegistryHolder<Item> YAKITORI_SKEWER_RAW = ITEMS.register("yakitori_skewer_raw",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_MOMO = ITEMS.register("yakitori_momo",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_MOMO_TARE = ITEMS.register("yakitori_momo_tare",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SALT_GRILLED_SALMON = ITEMS.register("salt_grilled_salmon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> GRATED_DAIKON = ITEMS.register("grated_daikon",
            () -> new Item(IngredientFoods.apply("grated_daikon", new Item.Properties())));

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
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> PUFFERFISH_NIGIRI = ITEMS.register("pufferfish_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SUSHI_GETA = ITEMS.register("sushi_geta",
            () -> new BlockItem(ModBlocks.SUSHI_GETA.get(), BlockItemProperties.of()));

    public static final RegistryHolder<Item> TUNA_AKAMI_FILLET = ITEMS.register("tuna_akami_fillet",
            () -> new Item(IngredientFoods.apply("tuna_akami_fillet", new Item.Properties())));
    public static final RegistryHolder<Item> TUNA_TORO_FILLET = ITEMS.register("tuna_toro_fillet",
            () -> new Item(IngredientFoods.apply("tuna_toro_fillet", new Item.Properties())));
    public static final RegistryHolder<Item> TUNA_AKAMI_NIGIRI = ITEMS.register("tuna_akami_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TUNA_TORO_NIGIRI = ITEMS.register("tuna_toro_nigiri",
            () -> new DishItem(new Item.Properties()));

    public static final RegistryHolder<Item> ZUKE_FILLET = ITEMS.register("zuke_tuna_fillet",
            () -> new Item(IngredientFoods.apply("zuke_tuna_fillet", new Item.Properties())));
    public static final RegistryHolder<Item> SHIME_SABA_FILLET = ITEMS.register("shime_saba_fillet",
            () -> new Item(IngredientFoods.apply("shime_saba_fillet", new Item.Properties())));
    public static final RegistryHolder<Item> KATSUO_TATAKI_FILLET = ITEMS.register("katsuo_tataki_fillet",
            () -> new Item(IngredientFoods.apply("katsuo_tataki_fillet", new Item.Properties())));
    public static final RegistryHolder<Item> YELLOWTAIL_FILLET = ITEMS.register("yellowtail_fillet",
            () -> new Item(IngredientFoods.apply("yellowtail_fillet", new Item.Properties())));
    public static final RegistryHolder<Item> SEA_BREAM_FILLET = ITEMS.register("sea_bream_fillet",
            () -> new Item(IngredientFoods.apply("sea_bream_fillet", new Item.Properties())));
    public static final RegistryHolder<Item> MACKEREL_FILLET = ITEMS.register("mackerel_fillet",
            () -> new Item(IngredientFoods.apply("mackerel_fillet", new Item.Properties())));

    public static final RegistryHolder<Item> ZUKE_NIGIRI = ITEMS.register("zuke_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> HAMACHI_NIGIRI = ITEMS.register("hamachi_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SEA_BREAM_NIGIRI = ITEMS.register("sea_bream_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SHIME_SABA_NIGIRI = ITEMS.register("shime_saba_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KATSUO_TATAKI_NIGIRI = ITEMS.register("katsuo_tataki_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SHRIMP_NIGIRI = ITEMS.register("shrimp_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SQUID_NIGIRI = ITEMS.register("squid_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> OCTOPUS_NIGIRI = ITEMS.register("octopus_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SCALLOP_NIGIRI = ITEMS.register("scallop_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SEARED_SALMON_NIGIRI = ITEMS.register("seared_salmon_nigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SEARED_WAGYU_NIGIRI = ITEMS.register("seared_wagyu_nigiri",
            () -> new DishItem(new Item.Properties()));

    public static final RegistryHolder<Item> SALT_ONIGIRI = ITEMS.register("salt_onigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SALMON_ONIGIRI = ITEMS.register("salmon_onigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SANSHOKU_DANGO = ITEMS.register("sanshoku_dango",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> DAIFUKU = ITEMS.register("daifuku",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKI_MOCHI = ITEMS.register("yaki_mochi",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ISOBE_YAKI = ITEMS.register("isobe_yaki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ZOUNI = ITEMS.register("zouni", () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> MITARASHI_DANGO = ITEMS.register("mitarashi_dango",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KINAKO_DANGO = ITEMS.register("kinako_dango",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> AN_DANGO = ITEMS.register("an_dango", () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> MATCHA_DANGO = ITEMS.register("matcha_dango",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TSUKIMI_DANGO = ITEMS.register("tsukimi_dango",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> OHAGI = ITEMS.register("ohagi", () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ZENZAI = ITEMS.register("zenzai", () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SANPOU = ITEMS.register("sanpou",
            () -> new BlockItem(ModBlocks.SANPOU.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> DONABE = ITEMS.register("donabe",
            () -> new BlockItem(ModBlocks.DONABE.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> SASHIMI_PIECE = ITEMS.register("sashimi_piece",
            () -> new Item(IngredientFoods.apply("sashimi_piece", new Item.Properties())));
    public static final RegistryHolder<Item> SASHIMI = ITEMS.register("sashimi",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ISO_GOGGLES = ITEMS.register("iso_goggles", IsoGogglesItem::new);
    public static final RegistryHolder<Item> ISO_WETSUIT = ITEMS.register("iso_wetsuit", IsoWetsuitItem::new);
    public static final RegistryHolder<Item> ISO_TUB = ITEMS.register("iso_tub",
            () -> new BlockItem(ModBlocks.ISO_TUB.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> KAISENDON = ITEMS.register("kaisendon",
            () -> new DishItem(new Item.Properties()));

    // P2-5c: 中間品
    public static final RegistryHolder<Item> EEL_FILLET = ITEMS.register("eel_fillet",
            () -> new Item(IngredientFoods.apply("eel_fillet", new Item.Properties())));
    public static final RegistryHolder<Item> ARA = ITEMS.register("ara", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> EEL_LIVER = ITEMS.register("eel_liver",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SQUID_GUTS = ITEMS.register("squid_guts",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KAMABOKO = ITEMS.register("kamaboko",
            () -> new Item(IngredientFoods.apply("kamaboko", new Item.Properties())));
    public static final RegistryHolder<Item> SURIMI = ITEMS.register("surimi", () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KABAYAKI = ITEMS.register("kabayaki",
            () -> new Item(IngredientFoods.apply("kabayaki", new Item.Properties())));

    // P2-5c: 料理
    public static final RegistryHolder<Item> UNADON = ITEMS.register("unadon", () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> CHIRASHI = ITEMS.register("chirashi", () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TESSA = ITEMS.register("tessa", () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ARA_JIRU = ITEMS.register("ara_jiru", () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> CHAWANMUSHI = ITEMS.register("chawanmushi",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ASARI_MISO = ITEMS.register("asari_miso",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ITAWASA = ITEMS.register("itawasa", () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KIMO_SUI = ITEMS.register("kimo_sui", () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> IKA_SHIOZUKE = ITEMS.register("ika_shiozuke",
            () -> new DishItem(new Item.Properties()));

    // P2-5a
    public static final RegistryHolder<Item> PAN = ITEMS.register("pan",
            () -> new BlockItem(ModBlocks.PAN.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> TAKOYAKI_PLATE = ITEMS.register("takoyaki_plate",
            () -> new BlockItem(ModBlocks.TAKOYAKI_PLATE.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> MAKISU = ITEMS.register("makisu",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryHolder<Item> TAMAGOYAKI = ITEMS.register("tamagoyaki",
            () -> new Item(IngredientFoods.apply("tamagoyaki", new Item.Properties())));
    public static final RegistryHolder<Item> GUNKAN_BASE = ITEMS.register("gunkan_base",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MAKI_BASE = ITEMS.register("maki_base",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TUNA_FLAKES = ITEMS.register("tuna_flakes",
            () -> new Item(IngredientFoods.apply("tuna_flakes", new Item.Properties())));
    public static final RegistryHolder<Item> TUNA_MAYO = ITEMS.register("tuna_mayo",
            () -> new Item(IngredientFoods.apply("tuna_mayo", new Item.Properties())));
    public static final RegistryHolder<Item> INARI_AGE = ITEMS.register("inari_age",
            () -> new Item(IngredientFoods.apply("inari_age", new Item.Properties())));
    public static final RegistryHolder<Item> IKURA = ITEMS.register("ikura", () -> new Item(IngredientFoods.apply("ikura", new Item.Properties())));
    public static final RegistryHolder<Item> TARAKO = ITEMS.register("tarako", () -> new Item(IngredientFoods.apply("tarako", new Item.Properties())));
    public static final RegistryHolder<Item> TOFU = ITEMS.register("tofu", () -> new Item(IngredientFoods.apply("tofu", new Item.Properties())));
    public static final RegistryHolder<Item> FRIED_TOFU = ITEMS.register("fried_tofu",
            () -> new Item(IngredientFoods.apply("fried_tofu", new Item.Properties())));
    public static final RegistryHolder<Item> MAYO_BASE = ITEMS.register("mayo_base",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MAYONNAISE = ITEMS.register("mayonnaise",
            () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> TEKKA_MAKI = ITEMS.register("tekka_maki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TEMAKI = ITEMS.register("temaki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> INARI = ITEMS.register("inari", () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> IKURA_GUNKAN = ITEMS.register("ikura_gunkan",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> UNI_GUNKAN = ITEMS.register("uni_gunkan",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TARAKO_GUNKAN = ITEMS.register("tarako_gunkan",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TUNAMAYO_GUNKAN = ITEMS.register("tunamayo_gunkan",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TAMAGO_NIGIRI = ITEMS.register("tamago_nigiri",
            () -> new DishItem(new Item.Properties()));


    // P2-5d
    public static final RegistryHolder<Item> NEGITORO = ITEMS.register("negitoro",
            () -> new Item(IngredientFoods.apply("negitoro", new Item.Properties())));
    public static final RegistryHolder<Item> NEGITORO_GUNKAN = ITEMS.register("negitoro_gunkan",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> EEL_NIGIRI = ITEMS.register("eel_nigiri",
            () -> new DishItem(new Item.Properties()));

    // P3-C: 0.3 の料理26品
    public static final RegistryHolder<Item> SHOYU_RAMEN = ITEMS.register("shoyu_ramen",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SHIO_RAMEN = ITEMS.register("shio_ramen",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TSUKEMEN = ITEMS.register("tsukemen",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ICHIRAN_RAMEN = ITEMS.register("ichiran_ramen",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> JIRO_RAMEN = ITEMS.register("jiro_ramen",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KAKE_SOBA = ITEMS.register("kake_soba",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KITSUNE_SOBA = ITEMS.register("kitsune_soba",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TANUKI_SOBA = ITEMS.register("tanuki_soba",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TEMPURA_SOBA = ITEMS.register("tempura_soba",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TSUKIMI_SOBA = ITEMS.register("tsukimi_soba",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> WAKAME_SOBA = ITEMS.register("wakame_soba",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ZARU_SOBA = ITEMS.register("zaru_soba",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TEN_ZARU = ITEMS.register("ten_zaru",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KAKE_UDON = ITEMS.register("kake_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KITSUNE_UDON = ITEMS.register("kitsune_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TANUKI_UDON = ITEMS.register("tanuki_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TEMPURA_UDON = ITEMS.register("tempura_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TSUKIMI_UDON = ITEMS.register("tsukimi_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> WAKAME_UDON = ITEMS.register("wakame_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KAMAAGE_UDON = ITEMS.register("kamaage_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KAMATAMA_UDON = ITEMS.register("kamatama_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> BUKKAKE_UDON = ITEMS.register("bukkake_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> NIKU_UDON = ITEMS.register("niku_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> NIKU_SOBA = ITEMS.register("niku_soba",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> CHIKUWA_TEN_UDON = ITEMS.register("chikuwa_ten_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> CHIKUWA_TEN_SOBA = ITEMS.register("chikuwa_ten_soba",
            () -> new DishItem(new Item.Properties()));

    // P4-A: 0.4 の原材料と中間品
    public static final RegistryHolder<Item> SAUCE_BASE = ITEMS.register("sauce_base",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> OKONOMI_SAUCE = ITEMS.register("okonomi_sauce",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> MENTAIKO = ITEMS.register("mentaiko",
            () -> new Item(IngredientFoods.apply("mentaiko", new Item.Properties())));
    public static final RegistryHolder<Item> CHEESE = ITEMS.register("cheese",
            () -> new Item(IngredientFoods.apply("cheese", new Item.Properties())));
    public static final RegistryHolder<Item> PANKO = ITEMS.register("panko",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BEEF_TONGUE = ITEMS.register("beef_tongue",
            () -> new Item(IngredientFoods.apply("beef_tongue", new Item.Properties())));
    public static final RegistryHolder<Item> CHICKEN_SKIN = ITEMS.register("chicken_skin",
            () -> new Item(IngredientFoods.apply("chicken_skin", new Item.Properties())));
    public static final RegistryHolder<Item> CHICKEN_LIVER = ITEMS.register("chicken_liver",
            () -> new Item(IngredientFoods.apply("chicken_liver", new Item.Properties())));
    public static final RegistryHolder<Item> CHICKEN_BONJIRI = ITEMS.register("chicken_bonjiri",
            () -> new Item(IngredientFoods.apply("chicken_bonjiri", new Item.Properties())));
    public static final RegistryHolder<Item> CHICKEN_GIZZARD = ITEMS.register("chicken_gizzard",
            () -> new Item(IngredientFoods.apply("chicken_gizzard", new Item.Properties())));
    public static final RegistryHolder<Item> CHICKEN_HEART = ITEMS.register("chicken_heart",
            () -> new Item(IngredientFoods.apply("chicken_heart", new Item.Properties())));
    public static final RegistryHolder<Item> KOMBU_TSUKUDANI = ITEMS.register("kombu_tsukudani",
            () -> new Item(IngredientFoods.apply("kombu_tsukudani", new Item.Properties())));
    public static final RegistryHolder<Item> SOY_MILK = ITEMS.register("soy_milk",
            () -> new Item(IngredientFoods.apply("soy_milk", new Item.Properties())));
    public static final RegistryHolder<Item> YUBA = ITEMS.register("yuba",
            () -> new Item(IngredientFoods.apply("yuba", new Item.Properties())));

    // P4-B: たこ焼きの中間品と3品
    public static final RegistryHolder<Item> TAKOYAKI_BATTER = ITEMS.register("takoyaki_batter",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> CHOPPED_OCTOPUS = ITEMS.register("chopped_octopus",
            () -> new Item(IngredientFoods.apply("chopped_octopus", new Item.Properties())));
    public static final RegistryHolder<Item> GRILLED_TAKOYAKI = ITEMS.register("grilled_takoyaki",
            () -> new Item(IngredientFoods.apply("grilled_takoyaki", new Item.Properties())));
    public static final RegistryHolder<Item> TAKOYAKI = ITEMS.register("takoyaki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> NEGITAKO = ITEMS.register("negitako",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> CHEESE_MENTAIKO_TAKOYAKI = ITEMS.register("cheese_mentaiko_takoyaki",
            () -> new DishItem(new Item.Properties()));
    // P4-C: 0.4 の「返す」の族（焼き鳥・焼き魚・卵焼き・牛タン焼き・お好み焼き）
    public static final RegistryHolder<Item> NEGIMA_SKEWER_RAW = ITEMS.register("negima_skewer_raw",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TSUKUNE_MIX = ITEMS.register("tsukune_mix",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TSUKUNE_SKEWER_RAW = ITEMS.register("tsukune_skewer_raw",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KAWA_SKEWER_RAW = ITEMS.register("kawa_skewer_raw",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> REBA_SKEWER_RAW = ITEMS.register("reba_skewer_raw",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BONJIRI_SKEWER_RAW = ITEMS.register("bonjiri_skewer_raw",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SUNAGIMO_SKEWER_RAW = ITEMS.register("sunagimo_skewer_raw",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> HATSU_SKEWER_RAW = ITEMS.register("hatsu_skewer_raw",
            () -> new Item(new Item.Properties()));

    public static final RegistryHolder<Item> YAKITORI_NEGIMA = ITEMS.register("yakitori_negima",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_NEGIMA_TARE = ITEMS.register("yakitori_negima_tare",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_TSUKUNE = ITEMS.register("yakitori_tsukune",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_TSUKUNE_TARE = ITEMS.register("yakitori_tsukune_tare",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_KAWA = ITEMS.register("yakitori_kawa",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_KAWA_TARE = ITEMS.register("yakitori_kawa_tare",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_REBA = ITEMS.register("yakitori_reba",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_REBA_TARE = ITEMS.register("yakitori_reba_tare",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_BONJIRI = ITEMS.register("yakitori_bonjiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_BONJIRI_TARE = ITEMS.register("yakitori_bonjiri_tare",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_SUNAGIMO = ITEMS.register("yakitori_sunagimo",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_SUNAGIMO_TARE = ITEMS.register("yakitori_sunagimo_tare",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_HATSU = ITEMS.register("yakitori_hatsu",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKITORI_HATSU_TARE = ITEMS.register("yakitori_hatsu_tare",
            () -> new DishItem(new Item.Properties()));

    public static final RegistryHolder<Item> SALT_GRILLED_MACKEREL = ITEMS.register("salt_grilled_mackerel",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> GRILLED_MACKEREL = ITEMS.register("grilled_mackerel",
            () -> new Item(IngredientFoods.apply("grilled_mackerel", new Item.Properties())));
    public static final RegistryHolder<Item> SAIKYO_SALMON = ITEMS.register("saikyo_salmon",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SAIKYO_GRILLED_SALMON = ITEMS.register("saikyo_grilled_salmon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> GRILLED_SAIKYO_SALMON = ITEMS.register("grilled_saikyo_salmon",
            () -> new Item(IngredientFoods.apply("grilled_saikyo_salmon", new Item.Properties())));
    public static final RegistryHolder<Item> DASHIMAKI_TAMAGO = ITEMS.register("dashimaki_tamago",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> GRILLED_BEEF_TONGUE = ITEMS.register("grilled_beef_tongue",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> OKONOMIYAKI_BATTER = ITEMS.register("okonomiyaki_batter",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> GRILLED_OKONOMIYAKI = ITEMS.register("grilled_okonomiyaki",
            () -> new Item(IngredientFoods.apply("grilled_okonomiyaki", new Item.Properties())));
    public static final RegistryHolder<Item> OKONOMIYAKI = ITEMS.register("okonomiyaki",
            () -> new DishItem(new Item.Properties()));
    // P4-D: 0.4 の「上げる」の族（中間品と料理）
    public static final RegistryHolder<Item> KAKIAGE_VEGETABLES = ITEMS.register("kakiage_vegetables",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BATTERED_KAKIAGE = ITEMS.register("battered_kakiage",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KAKIAGE = ITEMS.register("kakiage",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SHREDDED_CABBAGE = ITEMS.register("shredded_cabbage",
            () -> new Item(IngredientFoods.apply("shredded_cabbage", new Item.Properties())));
    public static final RegistryHolder<Item> BREADED_PORK = ITEMS.register("breaded_pork",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TONKATSU = ITEMS.register("tonkatsu",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> FRIED_TONKATSU = ITEMS.register("fried_tonkatsu",
            () -> new Item(IngredientFoods.apply("fried_tonkatsu", new Item.Properties())));
    public static final RegistryHolder<Item> BREADED_BEEF = ITEMS.register("breaded_beef",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> GYUKATSU = ITEMS.register("gyukatsu",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> FRIED_GYUKATSU = ITEMS.register("fried_gyukatsu",
            () -> new Item(IngredientFoods.apply("fried_gyukatsu", new Item.Properties())));
    public static final RegistryHolder<Item> DUSTED_TOFU = ITEMS.register("dusted_tofu",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> AGEDASHI_TOFU = ITEMS.register("agedashi_tofu",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> FRIED_AGEDASHI_TOFU = ITEMS.register("fried_agedashi_tofu",
            () -> new Item(IngredientFoods.apply("fried_agedashi_tofu", new Item.Properties())));
    public static final RegistryHolder<Item> YUBA_SASHI = ITEMS.register("yuba_sashi",
            () -> new DishItem(new Item.Properties()));

    // P4-E: 握る・切る・混ぜるの族
    public static final RegistryHolder<Item> TUNAMAYO_ONIGIRI = ITEMS.register("tunamayo_onigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> MENTAIKO_ONIGIRI = ITEMS.register("mentaiko_onigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KOMBU_ONIGIRI = ITEMS.register("kombu_onigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> OKAKA_ONIGIRI = ITEMS.register("okaka_onigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> BEEF_SHIGURENI = ITEMS.register("beef_shigureni",
            () -> new Item(IngredientFoods.apply("beef_shigureni", new Item.Properties())));
    public static final RegistryHolder<Item> SHIGURE_ONIGIRI = ITEMS.register("shigure_onigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKI_ONIGIRI = ITEMS.register("yaki_onigiri",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> FUTOMAKI_BASE_1 = ITEMS.register("futomaki_base_1",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> FUTOMAKI_BASE_2 = ITEMS.register("futomaki_base_2",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> FUTOMAKI_BASE_3 = ITEMS.register("futomaki_base_3",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> FUTOMAKI = ITEMS.register("futomaki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> HIAYAYAKKO = ITEMS.register("hiyayakko",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> GYUDON = ITEMS.register("gyudon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> CHICKEN_AND_ONION = ITEMS.register("chicken_and_onion",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> OYAKO_TOJI = ITEMS.register("oyako_toji",
            () -> new Item(IngredientFoods.apply("oyako_toji", new Item.Properties())));
    public static final RegistryHolder<Item> OYAKODON = ITEMS.register("oyakodon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KATSU_TOJI = ITEMS.register("katsu_toji",
            () -> new Item(IngredientFoods.apply("katsu_toji", new Item.Properties())));
    public static final RegistryHolder<Item> KATSUDON = ITEMS.register("katsudon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> MISO_SOUP = ITEMS.register("miso_soup",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TONJIRU_VEGETABLES = ITEMS.register("tonjiru_vegetables",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TONJIRU = ITEMS.register("tonjiru",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SALMON_CHAZUKE = ITEMS.register("salmon_chazuke",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> MENTAIKO_CHAZUKE = ITEMS.register("mentaiko_chazuke",
            () -> new DishItem(new Item.Properties()));

    // P5-C: 茶（揉む・炒る）と甘酒
    public static final RegistryHolder<Item> ROLLED_TEA_LEAVES = ITEMS.register("rolled_tea_leaves",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SENCHA_LEAVES = ITEMS.register("sencha_leaves",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> HOJICHA_LEAVES = ITEMS.register("hojicha_leaves",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> ROASTED_RICE = ITEMS.register("roasted_rice",
            () -> new Item(IngredientFoods.apply("roasted_rice", new Item.Properties())));
    public static final RegistryHolder<Item> ROASTED_SOYBEAN = ITEMS.register("roasted_soybean",
            () -> new Item(IngredientFoods.apply("roasted_soybean", new Item.Properties())));
    public static final RegistryHolder<Item> SAKE_LEES = ITEMS.register("sake_lees",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> GREEN_TEA = ITEMS.register("green_tea",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> HOJICHA = ITEMS.register("hojicha",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> GENMAICHA = ITEMS.register("genmaicha",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> AMAZAKE = ITEMS.register("amazake",
            () -> new DishItem(new Item.Properties()));

    // P5-3: 練り切り（木型）・たい焼き・どら焼き・求肥・いちご大福・桜餅
    public static final RegistryHolder<Item> NERIKIRI_MOLD_SAKURA = ITEMS.register("nerikiri_mold_sakura",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> NERIKIRI_MOLD_ASAGAO = ITEMS.register("nerikiri_mold_asagao",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> NERIKIRI_MOLD_MOMIJI = ITEMS.register("nerikiri_mold_momiji",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> NERIKIRI_MOLD_TSUBAKI = ITEMS.register("nerikiri_mold_tsubaki",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> TAIYAKI_MOLD = ITEMS.register("taiyaki_mold",
            () -> new BlockItem(ModBlocks.TAIYAKI_MOLD.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> SWEET_BATTER = ITEMS.register("sweet_batter",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> GYUHI = ITEMS.register("gyuhi",
            () -> new Item(IngredientFoods.apply("gyuhi", new Item.Properties())));
    public static final RegistryHolder<Item> RAW_TAIYAKI = ITEMS.register("raw_taiyaki",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> DORAYAKI_SHELL = ITEMS.register("dorayaki_shell",
            () -> new Item(IngredientFoods.apply("dorayaki_shell", new Item.Properties())));
    public static final RegistryHolder<Item> ICHIGO_AN = ITEMS.register("ichigo_an",
            () -> new Item(IngredientFoods.apply("ichigo_an", new Item.Properties())));
    public static final RegistryHolder<Item> SAKURA_MOCHI_BASE = ITEMS.register("sakura_mochi_base",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> NERIKIRI_SAKURA = ITEMS.register("nerikiri_sakura",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> NERIKIRI_ASAGAO = ITEMS.register("nerikiri_asagao",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> NERIKIRI_MOMIJI = ITEMS.register("nerikiri_momiji",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> NERIKIRI_TSUBAKI = ITEMS.register("nerikiri_tsubaki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TAIYAKI = ITEMS.register("taiyaki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> DORAYAKI = ITEMS.register("dorayaki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ICHIGO_DAIFUKU = ITEMS.register("ichigo_daifuku",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SAKURA_MOCHI = ITEMS.register("sakura_mochi",
            () -> new DishItem(new Item.Properties()));
    // P5-E: 寒天・黒蜜・片栗粉、かき氷削り器と削った氷、甘味6品とその途中の品
    public static final RegistryHolder<Item> KANTEN = ITEMS.register("kanten",
            () -> new Item(IngredientFoods.apply("kanten", new Item.Properties())));
    public static final RegistryHolder<Item> KUROMITSU = ITEMS.register("kuromitsu",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KATAKURIKO = ITEMS.register("katakuriko",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KAKIGORI_SHAVER = ITEMS.register("kakigori_shaver",
            () -> new BlockItem(ModBlocks.KAKIGORI_SHAVER.get(), BlockItemProperties.of()));
    public static final RegistryHolder<Item> SHAVED_ICE = ITEMS.register("shaved_ice",
            () -> new Item(IngredientFoods.apply("shaved_ice", new Item.Properties())));
    public static final RegistryHolder<Item> KANTEN_CUT = ITEMS.register("kanten_cut",
            () -> new Item(IngredientFoods.apply("kanten_cut", new Item.Properties())));
    public static final RegistryHolder<Item> YOUKAN_BASE = ITEMS.register("youkan_base",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> WARABI_MOCHI_BASE = ITEMS.register("warabi_mochi_base",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> KAKIGORI_MATCHA = ITEMS.register("kakigori_matcha",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KAKIGORI_AZUKI = ITEMS.register("kakigori_azuki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KAKIGORI_ICHIGO = ITEMS.register("kakigori_ichigo",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YOUKAN = ITEMS.register("youkan",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ANMITSU = ITEMS.register("anmitsu",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> WARABI_MOCHI = ITEMS.register("warabi_mochi",
            () -> new DishItem(new Item.Properties()));

    // 定番和食の追加メニュー（12品）
    public static final RegistryHolder<Item> SALTED_EDAMAME = ITEMS.register("salted_edamame",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TAKENOKO_GOHAN = ITEMS.register("takenoko_gohan",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> BURI_DAIKON = ITEMS.register("buri_daikon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> TAI_MESHI = ITEMS.register("tai_meshi",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ASARI_SAKE_MUSHI = ITEMS.register("asari_sake_mushi",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> GRILLED_SCALLOP = ITEMS.register("grilled_scallop",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> UNI_DON = ITEMS.register("uni_don",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KASU_JIRU = ITEMS.register("kasu_jiru",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KINAKO_MOCHI = ITEMS.register("kinako_mochi",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> HOJICHA_LATTE = ITEMS.register("hojicha_latte",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> NEGI_GYUTAN_DON = ITEMS.register("negi_gyutan_don",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> CHEESE_YAKI_ONIGIRI = ITEMS.register("cheese_yaki_onigiri",
            () -> new DishItem(new Item.Properties()));

    // 0.2.0 和食 18 品
    public static final RegistryHolder<Item> SUKIYAKI = ITEMS.register("sukiyaki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SHABU_SHABU = ITEMS.register("shabu_shabu",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> WAGYU_GARLIC_STEAK = ITEMS.register("wagyu_garlic_steak",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> WAGYU_STEAK_DON = ITEMS.register("wagyu_steak_don",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KARAAGE = ITEMS.register("karaage",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SHOGAYAKI = ITEMS.register("shogayaki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> GYOZA = ITEMS.register("gyoza",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YAKISOBA = ITEMS.register("yakisoba",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> NIKUJAGA = ITEMS.register("nikujaga",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ODEN = ITEMS.register("oden",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> EBI_FRY = ITEMS.register("ebi_fry",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> KOROKKE = ITEMS.register("korokke",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> HARAKOMESHI = ITEMS.register("harakomeshi",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> HITSUMABUSHI = ITEMS.register("hitsumabushi",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> WASABI_DON = ITEMS.register("wasabi_don",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> MATCHA_STRAWBERRY_PARFAIT = ITEMS.register("matcha_strawberry_parfait",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> YUBA_ANKAKE_DON = ITEMS.register("yuba_ankake_don",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> MENTAI_MOCHI_CHEESE = ITEMS.register("mentai_mochi_cheese",
            () -> new DishItem(new Item.Properties()));

    // 0.2.0 下ごしらえ中間品
    public static final RegistryHolder<Item> SUKIYAKI_PREP = ITEMS.register("sukiyaki_prep",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SHABU_PREP = ITEMS.register("shabu_prep",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SEASONED_CHICKEN = ITEMS.register("seasoned_chicken",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_GYOZA = ITEMS.register("raw_gyoza",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> NIKUJAGA_PREP = ITEMS.register("nikujaga_prep",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> ODEN_PREP = ITEMS.register("oden_prep",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> BREADED_SHRIMP = ITEMS.register("breaded_shrimp",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> RAW_KOROKKE = ITEMS.register("raw_korokke",
            () -> new Item(new Item.Properties()));
    public static final RegistryHolder<Item> SALMON_RICE = ITEMS.register("salmon_rice",
            () -> new Item(IngredientFoods.apply("salmon_rice", new Item.Properties())));
    public static final RegistryHolder<Item> MATCHA_KANTEN = ITEMS.register("matcha_kanten",
            () -> new Item(IngredientFoods.apply("matcha_kanten", new Item.Properties())));
    public static final RegistryHolder<Item> YUBA_ANKAKE = ITEMS.register("yuba_ankake",
            () -> new Item(IngredientFoods.apply("yuba_ankake", new Item.Properties())));

    // Wave 6: バニラ幻想和食 12 品 + 互換隠し和食 11 品
    public static final RegistryHolder<Item> BLAZE_SPICY_RAMEN = ITEMS.register("blaze_spicy_ramen",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> MAGMA_BRAISED_PORK = ITEMS.register("magma_braised_pork",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> CHORUS_DAIFUKU = ITEMS.register("chorus_daifuku",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ENDER_MATCHA_WARABIMOCHI = ITEMS.register("ender_matcha_warabimochi",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> GHAST_TEAR_KOHAKUTO = ITEMS.register("ghast_tear_kohakuto",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> AMETHYST_MIZU_SHINGEN = ITEMS.register("amethyst_mizu_shingen",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> GLOW_SQUID_OKIZUKE = ITEMS.register("glow_squid_okizuke",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> PHANTOM_WING_TEMPURA = ITEMS.register("phantom_wing_tempura",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SLIME_ZUNDA_MOCHI = ITEMS.register("slime_zunda_mochi",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> GOLDEN_APPLE_ANMITSU = ITEMS.register("golden_apple_anmitsu",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SCULK_BLACK_SESAME_TANTANMEN = ITEMS.register("sculk_black_sesame_tantanmen",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> NETHER_WART_YAKUZEN_NABE = ITEMS.register("nether_wart_yakuzen_nabe",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> DRAGON_STONE_GRILL = ITEMS.register("dragon_stone_grill",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> BOTAN_NABE = ITEMS.register("botan_nabe",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> CRAB_HAMAYAKI = ITEMS.register("crab_hamayaki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> CHEESE_KATSUDON = ITEMS.register("cheese_katsudon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> WAFU_OMURICE = ITEMS.register("wafu_omurice",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> BUTTER_CORN_MISO_RAMEN = ITEMS.register("butter_corn_miso_ramen",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> WAGYU_WINE_DOTENI = ITEMS.register("wagyu_wine_doteni",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> CHOCO_MATCHA_TAIYAKI = ITEMS.register("choco_matcha_taiyaki",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> FRUIT_DAIFUKU_PLATTER = ITEMS.register("fruit_daifuku_platter",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SALAD_UDON = ITEMS.register("salad_udon",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ARCANE_STARLIGHT_YOKAN = ITEMS.register("arcane_starlight_yokan",
            () -> new DishItem(new Item.Properties()));

    // Wave 7 (KURA-032): バニラ忌避食材の毒抜き・臭み抜き珍味 4 品
    public static final RegistryHolder<Item> ZOMBIE_MISO_DOTENI = ITEMS.register("zombie_miso_doteni",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> ZOMBIE_CHARCOAL_SKEWER = ITEMS.register("zombie_charcoal_skewer",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> DETOX_POTATO_TEMPURA = ITEMS.register("detox_potato_tempura",
            () -> new DishItem(new Item.Properties()));
    public static final RegistryHolder<Item> SPIDER_EYE_KANRONI = ITEMS.register("spider_eye_kanroni",
            () -> new DishItem(new Item.Properties()));

    // 和食の料理帳（Kuronami's Guide 連携のガイドブック。未導入時は案内だけ出す）
    public static final RegistryHolder<Item> WASHOKU_GUIDE = ITEMS.register("washoku_guide",
            () -> new WashokuGuideItem(new Item.Properties().stacksTo(1)));

    //? if >=1.21 {
    public static final net.minecraft.resources.ResourceKey<net.minecraft.world.item.JukeboxSong> JUKEBOX_SONG_RICE_TO_MEET_YOU =
            net.minecraft.resources.ResourceKey.create(
                    Registries.JUKEBOX_SONG,
                    //? if >=1.21.11 {
                    /*net.minecraft.resources.Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "rice_to_meet_you"));
                    *///?} else {
                    com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "rice_to_meet_you"));
                    //?}
    //?}

    // Wave 8 (KURA-033): 公式トレーラー採用曲レコード（1 曲のみ）
    public static final RegistryHolder<Item> MUSIC_DISC_RICE_TO_MEET_YOU = ITEMS.register("music_disc_rice_to_meet_you",
            //? if >=1.21 {
            () -> new Item(new Item.Properties().stacksTo(1)
                    .rarity(net.minecraft.world.item.Rarity.RARE)
                    .jukeboxPlayable(JUKEBOX_SONG_RICE_TO_MEET_YOU)));
            //?} else {
            /*() -> Services.PLATFORM.createMusicDiscItem(
                    12,
                    ModSounds.MUSIC_DISC_RICE_TO_MEET_YOU::get,
                    new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE),
                    60));
            *///?}

    private ModItems() {
    }

    public static void init() {
        for (CropData crop : ModCrops.ALL) {
            RegistryHolder<Item> seed =
                    //? if >=1.21.11 {
                    /*ITEMS.register(crop.seedId(), () -> new BlockItem(
                            ModCrops.BLOCKS.get(crop.id()).get(),
                            new Item.Properties().useBlockDescriptionPrefix()));
                    *///?} else {
                    ITEMS.register(crop.seedId(), () -> new ItemNameBlockItem(
                            ModCrops.BLOCKS.get(crop.id()).get(), BlockItemProperties.of()));
                    //?}
            RegistryHolder<Item> produce = ITEMS.register(crop.produceId(),
                    () -> new Item(IngredientFoods.apply(crop.produceId(), new Item.Properties())));
            ModCrops.SEEDS.put(crop.id(), seed);
            ModCrops.PRODUCE.put(crop.id(), produce);
        }
    }
}
