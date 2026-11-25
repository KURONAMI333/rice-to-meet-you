package com.kuronami.ricetomeetyou.world;

import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kuronami.ricetomeetyou.RiceToMeetYou;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** NeoForge の biome_modifier 30 件を、JSON の内容そのまま Fabric の BiomeModifications へ登録する。 */
public final class FabricBiomeModifiers {

    private static final List<String> JSONS = List.of(
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:amanori_shores\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_stony_shores\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:amanori\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_spawns\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:spawns_bonito\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_deep_ocean\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"spawners\":{\"type\":\"rice_to_meet_you:bonito\",\"weight\":6,\"minCount\":1,\"maxCount\":2}}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#minecraft:is_beach\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_beach\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:clam_dry\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#minecraft:is_beach\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_beach\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:clam_shallow\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_spawns\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:spawns_eel\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_river\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"spawners\":{\"type\":\"rice_to_meet_you:eel\",\"weight\":4,\"minCount\":1,\"maxCount\":2}}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":\"#rice_to_meet_you:cold_ocean_shores\",\"features\":\"rice_to_meet_you:kelp_cold_reduced\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":\"#rice_to_meet_you:normal_ocean_shores\",\"features\":\"rice_to_meet_you:kelp_normal_reduced\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_spawns\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:spawns_mackerel\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:and\",\"values\":[\"#c:is_ocean\",{\"type\":\"neoforge:not\",\"value\":\"#c:is_hot\"}]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"spawners\":{\"type\":\"rice_to_meet_you:mackerel\",\"weight\":5,\"minCount\":3,\"maxCount\":6}}",
            "{\"type\":\"neoforge:add_spawns\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:spawns_octopus\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:and\",\"values\":[\"#c:is_ocean\",\"#c:is_hot\"]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"spawners\":{\"type\":\"rice_to_meet_you:octopus\",\"weight\":1,\"minCount\":1,\"maxCount\":1}}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#minecraft:is_ocean\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_ocean\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:scallop\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_spawns\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:spawns_sea_bream\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:and\",\"values\":[\"#c:is_ocean\",{\"type\":\"neoforge:not\",\"value\":\"#c:is_cold\"}]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"spawners\":{\"type\":\"rice_to_meet_you:sea_bream\",\"weight\":3,\"minCount\":1,\"maxCount\":2}}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#minecraft:is_ocean\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_ocean\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:sea_urchin\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_spawns\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:spawns_shrimp\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:and\",\"values\":[\"#c:is_ocean\",{\"type\":\"neoforge:not\",\"value\":\"#c:is_cold\"}]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"spawners\":{\"type\":\"rice_to_meet_you:shrimp\",\"weight\":4,\"minCount\":1,\"maxCount\":3}}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:tengusa_shores\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:and\",\"values\":[\"#c:is_ocean\",{\"type\":\"neoforge:not\",\"value\":\"#c:is_cold\"}]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:tengusa\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_spawns\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:spawns_tuna\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_deep_ocean\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"spawners\":{\"type\":\"rice_to_meet_you:tuna\",\"weight\":2,\"minCount\":1,\"maxCount\":2}}",
            "{\"type\":\"neoforge:add_spawns\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:spawns_wagyu\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:or\",\"values\":[\"#c:is_plains\",\"#c:is_floral\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_forest\",\"#c:is_temperate\"]}]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"spawners\":{\"type\":\"rice_to_meet_you:wagyu\",\"weight\":1,\"minCount\":1,\"maxCount\":1}}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wakame_shores\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:and\",\"values\":[\"#c:is_ocean\",{\"type\":\"neoforge:not\",\"value\":\"#c:is_hot\"}]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wakame\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_adzuki\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:and\",\"values\":[\"#c:is_forest\",\"#c:is_temperate\"]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_adzuki\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_buckwheat\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:or\",\"values\":[\"#c:is_mountain\",\"#c:is_hill\"]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_buckwheat\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_cabbage\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:or\",\"values\":[\"#c:is_beach\",\"#c:is_stony_shores\"]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_cabbage\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_chili\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_savanna\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_chili\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_daikon\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_taiga\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_daikon\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_garlic\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_birch_forest\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_garlic\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_ginger\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_jungle\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_ginger\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_onion\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_plains\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_onion\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_rice\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:or\",\"values\":[\"#c:is_swamp\",\"#c:is_river\"]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_rice\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_scallion\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_plains\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_scallion\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_soybean\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_plains\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_soybean\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_strawberry\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_floral\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_strawberry\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":\"#rice_to_meet_you:wild_tea\",\"features\":\"rice_to_meet_you:wild_tea\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_features\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:wild_wasabi\",{\"type\":\"neoforge:and\",\"values\":[\"#c:is_river\",{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"features\":\"rice_to_meet_you:wild_wasabi\",\"step\":\"vegetal_decoration\"}",
            "{\"type\":\"neoforge:add_spawns\",\"biomes\":{\"type\":\"neoforge:or\",\"values\":[\"#rice_to_meet_you:spawns_yellowtail\",{\"type\":\"neoforge:and\",\"values\":[{\"type\":\"neoforge:and\",\"values\":[\"#c:is_ocean\",\"#c:is_temperate\"]},{\"type\":\"neoforge:not\",\"value\":\"#rice_to_meet_you:vanilla_overworld\"}]}]},\"spawners\":{\"type\":\"rice_to_meet_you:yellowtail\",\"weight\":3,\"minCount\":1,\"maxCount\":2}}",
            "{\"type\":\"neoforge:remove_features\",\"biomes\":\"#rice_to_meet_you:vanilla_kelp_cold_shores\",\"features\":\"minecraft:kelp_cold\"}",
            "{\"type\":\"neoforge:remove_features\",\"biomes\":\"#rice_to_meet_you:vanilla_kelp_warm_shores\",\"features\":\"minecraft:kelp_warm\"}"    );

    private FabricBiomeModifiers() {
    }

    public static void register() {
        for (String json : JSONS) {
            registerOne(JsonParser.parseString(json).getAsJsonObject());
        }
    }

    private static void registerOne(JsonObject modifier) {
        String type = modifier.get("type").getAsString();
        java.util.function.Predicate<BiomeSelectionContext> selector = selector(modifier.get("biomes"));
        if (type.equals("neoforge:add_features")) {
            GenerationStep.Decoration step = step(modifier.get("step").getAsString());
            for (String feature : strings(modifier.get("features"))) {
                BiomeModifications.addFeature(selector, step,
                        ResourceKey.create(Registries.PLACED_FEATURE, id(feature)));
            }
        } else if (type.equals("neoforge:remove_features")) {
            GenerationStep.Decoration step = modifier.has("step")
                    ? step(modifier.get("step").getAsString())
                    : GenerationStep.Decoration.VEGETAL_DECORATION;
            ResourceKey<PlacedFeature> feature = ResourceKey.create(Registries.PLACED_FEATURE,
                    id(modifier.get("features").getAsString()));
            //? if >=1.21.11 {
            /*BiomeModifications.create(Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "remove_" + feature.identifier().getPath()))
            *///?} else if >=1.21 {
            BiomeModifications.create(ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "remove_" + feature.location().getPath()))
            //?} else {
            /*BiomeModifications.create(com.kuronami.ricetomeetyou.compat.RL.of(RiceToMeetYou.MODID, "remove_" + feature.location().getPath()))
            *///?}
                    .add(ModificationPhase.REMOVALS, selector,
                            context -> context.getGenerationSettings().removeFeature(step, feature));
        } else if (type.equals("neoforge:add_spawns")) {
            JsonObject spawner = modifier.get("spawners").getAsJsonObject();
            //? if >=26.1 {
            /* EntityType<?> entity = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                    .getOptional(id(spawner.get("type").getAsString())).orElse(null);
            *///?} else {
            EntityType<?> entity = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                    .get(id(spawner.get("type").getAsString()));
            //?}

            MobCategory category = spawner.has("category")
                    ? MobCategory.valueOf(spawner.get("category").getAsString())
                    : entity.getCategory();
            BiomeModifications.addSpawn(selector, category,
                    entity, spawner.get("weight").getAsInt(),
                    spawner.get("minCount").getAsInt(), spawner.get("maxCount").getAsInt());
        }
    }

    private static GenerationStep.Decoration step(String name) {
        return GenerationStep.Decoration.valueOf(name.toUpperCase(java.util.Locale.ROOT));
    }

    private static List<String> strings(JsonElement value) {
        if (value.isJsonArray()) {
            JsonArray array = value.getAsJsonArray();
            return java.util.stream.StreamSupport.stream(array.spliterator(), false)
                    .map(JsonElement::getAsString).toList();
        }
        return List.of(value.getAsString());
    }

    //? if >=1.21.11 {
    /*private static Identifier id(String value) {
    *///?} else {
    private static ResourceLocation id(String value) {
    //?}
        //? if >=1.21.11 {
        /*return Identifier.parse(value.startsWith("#") ? value.substring(1) : value);
        *///?} else if >=1.21 {
        return ResourceLocation.parse(value.startsWith("#") ? value.substring(1) : value);
        //?} else {
        /*return com.kuronami.ricetomeetyou.compat.RL.of(value.startsWith("#") ? value.substring(1) : value);
        *///?}
    }

    private static java.util.function.Predicate<BiomeSelectionContext> selector(JsonElement value) {
        if (value.isJsonPrimitive()) {
            String tag = value.getAsString();
            if (!tag.startsWith("#")) {
                return ctx -> false;
            }
            TagKey<Biome> key = TagKey.create(Registries.BIOME, id(tag));
            return ctx -> ctx.hasTag(key);
        }
        JsonObject object = value.getAsJsonObject();
        String type = object.get("type").getAsString();
        if (type.equals("neoforge:or")) {
            java.util.function.Predicate<BiomeSelectionContext> result = ctx -> false;
            for (JsonElement child : object.getAsJsonArray("values")) {
                result = result.or(selector(child));
            }
            return result;
        }
        if (type.equals("neoforge:and")) {
            java.util.function.Predicate<BiomeSelectionContext> result = ctx -> true;
            for (JsonElement child : object.getAsJsonArray("values")) {
                result = result.and(selector(child));
            }
            return result;
        }
        if (type.equals("neoforge:not")) {
            return selector(object.get("value")).negate();
        }
        return ctx -> false;
    }
}
