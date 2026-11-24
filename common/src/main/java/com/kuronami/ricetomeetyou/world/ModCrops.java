package com.kuronami.ricetomeetyou.world;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;

import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public final class ModCrops {

    public static final List<CropData> ALL = List.of(
            new CropData("rice", "rice_seeds", "rice", 3, 0.12f, true),
            new CropData("soybean", "soybean_seeds", "edamame", 3, 0.0f, false),
            new CropData("scallion", "scallion_seeds", "scallion", 3, 0.0f, false),
            new CropData("wasabi", "wasabi_seeds", "wasabi", 3, 0.0f, false),
            new CropData("adzuki", "adzuki_seeds", "adzuki", 3, 0.0f, false),
            new CropData("tea", "tea_seeds", "tea_leaves", 3, 0.0f, false),
            new CropData("daikon", "daikon_seeds", "daikon", 3, 0.0f, false),
            new CropData("ginger", "ginger_seeds", "ginger", 3, 0.0f, false),
            new CropData("cabbage", "cabbage_seeds", "cabbage", 3, 0.0f, false),
            new CropData("glutinous_rice", "glutinous_rice_seeds", "glutinous_rice", 3, 0.0f, false),
            new CropData("chili", "chili_seeds", "chili", 3, 0.0f, false),
            new CropData("buckwheat", "buckwheat_seeds", "buckwheat", 3, 0.0f, false),
            new CropData("garlic", "garlic_seeds", "garlic", 3, 0.0f, false),
            new CropData("onion", "onion_seeds", "onion", 3, 0.0f, false),
            new CropData("strawberry", "strawberry_seeds", "strawberry", 3, 0.0f, false));

    public static final Map<String, RegistryHolder<Block>> BLOCKS = new HashMap<>();
    public static final Map<String, RegistryHolder<Item>> SEEDS = new HashMap<>();
    public static final Map<String, RegistryHolder<Item>> PRODUCE = new HashMap<>();

    public static final TagKey<Item> RICE_TAG = tag("rice");
    public static final TagKey<Item> CROPS_TAG = tag("crops");
    public static final TagKey<Item> SEEDS_TAG = tag("seeds");
    public static final TagKey<Item> COMMON_CROPS_TAG = commonTag("crops");
    public static final TagKey<Item> COMMON_SEEDS_TAG = commonTag("seeds");

    private ModCrops() {
    }

    private static TagKey<Item> tag(String path) {
        return TagKey.create(Registries.ITEM,
                //? if >=1.21.11 {
                /*Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, path));
                *///?} else {
                com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, path));
                //?}
    }

    private static TagKey<Item> commonTag(String path) {
        //? if >=1.21.11 {
        /*return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
        *///?} else {
        return TagKey.create(Registries.ITEM, com.kuronami.ricetomeetyou.compat.RL.of("c", path));
        //?}
    }

    public static CropData byId(String id) {
        for (CropData crop : ALL) {
            if (crop.id().equals(id)) {
                return crop;
            }
        }
        throw new IllegalArgumentException("Unknown crop: " + id);
    }

    public static Supplier<ItemLike> seedSupplier(String id) {
        return () -> SEEDS.get(id).get();
    }

    public static ItemLike seed(String id) {
        return SEEDS.get(id).get();
    }

    public static ItemLike produce(String id) {
        return PRODUCE.get(id).get();
    }
}
