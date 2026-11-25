package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * サーバーが実際に読み込んだ rice_to_meet_you の全レシピを、同期に使うバイト列と
 * データ読込に使う JSON コーデックの両方で往復させる。レシピ型ごとの件数も出すので、
 * 「1件も検査していない」ことに気づける。空タグ＋水0のレシピ（review2 #3）もここで落とす。
 */
@GameTestHolder("rice_to_meet_you")
public class RecipeRoundTripGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyLoadedRecipeRoundTripsThroughStreamAndJson(GameTestHelper helper) {
        RegistryAccess access = helper.getLevel().registryAccess();
        List<Recipe<?>> ours = new ArrayList<>();
        for (Recipe<?> recipe : helper.getLevel().getRecipeManager().getRecipes()) {
            if (recipe.getId().getNamespace().equals("rice_to_meet_you")) {
                ours.add(recipe);
            }
        }
        expect(helper, !ours.isEmpty(), "no rice_to_meet_you recipes were loaded");

        Map<String, Integer> counts = new HashMap<>();
        for (Recipe<?> recipe : ours) {
            RecipeSerializer<?> serializer = recipe.getSerializer();
            String type = String.valueOf(BuiltInRegistries.RECIPE_SERIALIZER.getKey(serializer));
            counts.merge(type, 1, Integer::sum);
            try {
                streamRoundTrip(serializer, recipe, recipe.getId(), access);
                jsonRoundTrip(serializer, recipe, recipe.getId(), access);
            } catch (RuntimeException e) {
                throw new IllegalStateException("round trip failed for " + recipe.getId() + ": " + e.getMessage(), e);
            }
        }
        for (String key : counts.keySet().stream().sorted(Comparator.naturalOrder()).toList()) {
            RiceToMeetYou.LOGGER.info("[RecipeRoundTrip] {} : {} recipes", key, counts.get(key));
        }
        for (ResourceLocation id : BuiltInRegistries.RECIPE_SERIALIZER.keySet()) {
            if (id.getNamespace().equals("rice_to_meet_you")) {
                int count = counts.getOrDefault(id.toString(), 0);
                expect(helper, count > 0, "no loaded recipe of type " + id + " was round tripped");
            }
        }
        RiceToMeetYou.LOGGER.info("[RecipeRoundTrip] total {} recipes over {} types", ours.size(), counts.size());
        helper.succeed();
    }

    /**
     * 1.20.1 の Recipe#getId() はレシピ同期と JEI のキーになる。同じ型の別レシピが同じ id に
     * 潰れていないことと、その id が JSON ファイル名（レジストリへ読み込まれる id）と一致することを検査する。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void recipeIdsAreDistinctAndMatchTheirJsonFileNames(GameTestHelper helper) {
        Map<String, Set<String>> loadedByKind = new HashMap<>();
        Map<String, String> loadedTypeById = new HashMap<>();
        for (Recipe<?> recipe : helper.getLevel().getRecipeManager().getRecipes()) {
            ResourceLocation id = recipe.getId();
            if (!id.getNamespace().equals("rice_to_meet_you")) {
                continue;
            }
            String kind = kindOf(recipe);
            if (kind == null) {
                continue;
            }
            loadedByKind.computeIfAbsent(kind, k -> new HashSet<>()).add(id.toString());
            loadedTypeById.put(id.toString(),
                    String.valueOf(BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipe.getSerializer())));
        }
        for (String kind : List.of("grip", "prep_table", "device")) {
            Set<String> ids = loadedByKind.getOrDefault(kind, Set.of());
            expect(helper, ids.size() >= 2,
                    kind + " recipes collapsed to " + ids.size() + " id(s): " + ids);
        }

        var resources = helper.getLevel().getServer().getResourceManager();
        var predicate = (java.util.function.Predicate<ResourceLocation>) loc ->
                loc.getNamespace().equals("rice_to_meet_you") && loc.getPath().endsWith(".json");
        Map<ResourceLocation, net.minecraft.server.packs.resources.Resource> files = new HashMap<>();
        files.putAll(resources.listResources("recipes", predicate));
        files.putAll(resources.listResources("recipe", predicate));
        Map<String, String> fileTypeById = new HashMap<>();
        for (var entry : files.entrySet()) {
            JsonElement parsed;
            try (var in = entry.getValue().open()) {
                parsed = JsonParser.parseReader(new java.io.InputStreamReader(in,
                        java.nio.charset.StandardCharsets.UTF_8));
            } catch (java.io.IOException e) {
                throw new IllegalStateException("cannot read " + entry.getKey() + ": " + e.getMessage(), e);
            }
            String path = entry.getKey().getPath();
            String folder = path.startsWith("recipes/") ? "recipes/" : "recipe/";
            String relative = path.substring(folder.length(), path.length() - ".json".length());
            fileTypeById.put("rice_to_meet_you:" + relative,
                    parsed.getAsJsonObject().get("type").getAsString());
        }
        for (Map.Entry<String, String> loaded : loadedTypeById.entrySet()) {
            String fileType = fileTypeById.get(loaded.getKey());
            expect(helper, fileType != null && fileType.equals(loaded.getValue()),
                    "recipe " + loaded.getKey() + " has type " + loaded.getValue()
                            + " but its JSON file gives " + fileType);
        }
        for (String kind : List.of("grip", "prep_table", "device")) {
            RiceToMeetYou.LOGGER.info("[RecipeIds] {} : {} distinct ids", kind,
                    loadedByKind.getOrDefault(kind, Set.of()).size());
        }
        helper.succeed();
    }

    private static String kindOf(Recipe<?> recipe) {
        if (recipe instanceof GripRecipe) {
            return "grip";
        }
        if (recipe instanceof PrepTableRecipe) {
            return "prep_table";
        }
        if (recipe instanceof DeviceRecipe) {
            return "device";
        }
        return null;
    }

    /**
     * データファイルそのものを JSON から parse し、同期用のバイト列で往復させる。
     * 読み込み済みレシピからの往復（上の検査）では見えない、JSON 側の書き損ないを落とす。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyRecipeDataJsonParsesAndSurvivesSync(GameTestHelper helper) {
        RegistryAccess access = helper.getLevel().registryAccess();
        var resources = helper.getLevel().getServer().getResourceManager();
        var predicate = (java.util.function.Predicate<ResourceLocation>) loc ->
                loc.getNamespace().equals("rice_to_meet_you") && loc.getPath().endsWith(".json");
        var files = new java.util.HashMap<ResourceLocation, net.minecraft.server.packs.resources.Resource>();
        files.putAll(resources.listResources("recipes", predicate));
        files.putAll(resources.listResources("recipe", predicate));
        expect(helper, !files.isEmpty(), "no rice_to_meet_you recipe data JSON files were found");

        int checked = 0;
        for (var entry : files.entrySet()) {
            ResourceLocation file = entry.getKey();
            JsonElement json;
            try (var in = entry.getValue().open()) {
                json = JsonParser.parseReader(new java.io.InputStreamReader(in,
                        java.nio.charset.StandardCharsets.UTF_8));
            } catch (java.io.IOException e) {
                throw new IllegalStateException("cannot read " + file + ": " + e.getMessage(), e);
            }
            Recipe<?> parsed;
            try {
                parsed = RecipeManager.fromJson(file, json.getAsJsonObject());
            } catch (RuntimeException e) {
                throw new IllegalStateException("cannot parse " + file + ": " + e.getMessage(), e);
            }
            expect(helper, parsed != null, "no recipe parsed from " + file);
            try {
                streamRoundTrip(parsed.getSerializer(), parsed, file, access);
            } catch (RuntimeException e) {
                throw new IllegalStateException("sync round trip failed for " + file + ": " + e.getMessage(), e);
            }
            checked++;
        }
        expect(helper, checked > 0, "no recipe data JSON was checked");
        RiceToMeetYou.LOGGER.info("[RecipeRoundTrip] parsed and synced {} raw recipe JSON files", checked);
        helper.succeed();
    }

    /**
     * タグが空に解決された材料は、クライアントには空の材料（[]）として届く。その材料だけ・水0の
     * レシピが JSON の往復と同期バイト列の復号で例外にならないこと（review2 #3）。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void recipeWithOnlyAnEmptyIngredientAndNoWaterStillDecodes(GameTestHelper helper) {
        RegistryAccess access = helper.getLevel().registryAccess();
        RecipeSerializer<DeviceRecipe> serializer = ModRecipes.KAMADO_SERIALIZER.get();

        JsonObject json = new JsonObject();
        json.add("ingredients", JsonParser.parseString("[[]]"));
        json.addProperty("water", 0);
        json.add("result", JsonParser.parseString("{\"id\":\"minecraft:bread\",\"Count\":1}"));
        json.addProperty("duration", 100);

        ResourceLocation id = new ResourceLocation("rice_to_meet_you", "test/emptied_tag_no_water");
        DeviceRecipe parsed = serializer.fromJson(id, json);
        expect(helper, parsed.ingredients().size() == 1,
                "the emptied ingredient was dropped while parsing");
        expect(helper, parsed.water() == 0, "water was changed while parsing");

        DeviceRecipe decoded = (DeviceRecipe) streamRoundTrip(serializer, parsed, id, access);
        expect(helper, decoded.ingredients().size() == 1,
                "the emptied ingredient was dropped while decoding the sync packet");
        expect(helper, decoded.water() == 0, "water changed through the sync packet");
        helper.succeed();
    }

    @SuppressWarnings("unchecked")
    private static Recipe<?> streamRoundTrip(RecipeSerializer<?> serializer, Recipe<?> recipe,
                                             ResourceLocation id, RegistryAccess access) {
        RecipeSerializer<Recipe<?>> raw = (RecipeSerializer<Recipe<?>>) (RecipeSerializer<?>) serializer;
        FriendlyByteBuf first = new FriendlyByteBuf(Unpooled.buffer());
        byte[] encoded;
        Recipe<?> decoded;
        try {
            raw.toNetwork(first, recipe);
            encoded = new byte[first.readableBytes()];
            first.getBytes(first.readerIndex(), encoded);
            decoded = raw.fromNetwork(id, first);
            if (decoded == null) {
                throw new IllegalStateException("decoder returned null");
            }
            if (first.readableBytes() != 0) {
                throw new IllegalStateException("leftover bytes after decode: " + first.readableBytes());
            }
            compareKeyValues(recipe, decoded, access);
        } finally {
            first.release();
        }
        FriendlyByteBuf second = new FriendlyByteBuf(Unpooled.buffer());
        try {
            raw.toNetwork(second, recipe);
            byte[] again = new byte[second.readableBytes()];
            second.getBytes(second.readerIndex(), again);
            if (!Arrays.equals(encoded, again)) {
                throw new IllegalStateException("re-encoding changed the bytes");
            }
        } finally {
            second.release();
        }
        return decoded;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void jsonRoundTrip(RecipeSerializer<?> serializer, Recipe<?> recipe,
                                      ResourceLocation id, RegistryAccess access) {
        MapCodec<?> mapCodec = null;
        if (serializer instanceof DeviceRecipe.Serializer device) {
            mapCodec = device.codec();
        } else if (serializer instanceof PrepTableRecipe.Serializer prep) {
            mapCodec = prep.codec();
        } else if (serializer instanceof GripRecipe.Serializer grip) {
            mapCodec = grip.codec();
        }
        if (mapCodec == null) {
            return;
        }
        Codec<Object> codec = (Codec) mapCodec.codec();
        JsonElement json = codec.encodeStart(JsonOps.INSTANCE, recipe).getOrThrow(false, s -> {
        });
        Object decoded = codec.parse(JsonOps.INSTANCE, json).getOrThrow(false, s -> {
        });
        JsonElement again = codec.encodeStart(JsonOps.INSTANCE, decoded).getOrThrow(false, s -> {
        });
        if (!json.equals(again)) {
            throw new IllegalStateException("JSON changed through the round trip: " + json + " -> " + again);
        }
        compareKeyValues(recipe, (Recipe<?>) decoded, access);
    }

    private static void compareKeyValues(Recipe<?> original, Recipe<?> back, RegistryAccess access) {
        if (original instanceof DeviceRecipe a && back instanceof DeviceRecipe b) {
            expectValues(a.ingredients().size() == b.ingredients().size(), "device ingredient count");
            for (int i = 0; i < a.ingredients().size(); i++) {
                expectValues(sameValues(a.ingredients().get(i), b.ingredients().get(i)),
                        "device ingredient " + i);
            }
            expectValues(a.water() == b.water(), "device water");
            expectValues(a.fluid().equals(b.fluid()), "device fluid");
            expectValues(sameStack(a.result(), b.result()), "device result");
            expectValues(sameStack(a.poorResult(), b.poorResult()), "device poor_result");
            expectValues(sameStack(a.byproduct(), b.byproduct()), "device byproduct");
            expectValues(a.durationTicks() == b.durationTicks(), "device duration");
            expectValues(a.requiresHandWork() == b.requiresHandWork(), "device requires_hand_work");
            expectValues(a.resultCarriesQuality() == b.resultCarriesQuality(), "device result_carries_quality");
        } else if (original instanceof PrepTableRecipe a && back instanceof PrepTableRecipe b) {
            expectValues(sameValues(a.input(), b.input()), "prep_table input");
            expectValues(java.util.Objects.equals(a.tool(), b.tool()), "prep_table tool");
            expectValues(sameValues(a.second(), b.second()), "prep_table second");
            expectValues(a.strokes() == b.strokes(), "prep_table strokes");
            expectValues(sameStack(a.result(), b.result()), "prep_table result");
        } else if (original instanceof GripRecipe a && back instanceof GripRecipe b) {
            expectValues(sameValues(a.input(), b.input()), "grip input");
            expectValues(sameValues(a.second(), b.second()), "grip second");
            expectValues(a.materialCount() == b.materialCount(), "grip material_count");
            expectValues(sameStack(a.result(), b.result()), "grip result");
            expectValues(a.partQuality() == b.partQuality(), "grip part_quality");
        } else {
            // バニラの shaping 系など、このMOD固有の型でないレシピも namespace は rice_to_meet_you。
            // 上のバイト列／JSON の一致に加えて、型と結果アイテムが保たれることを見る。
            expectValues(original.getClass() == back.getClass(), "recipe class");
            expectValues(original.getType() == back.getType(), "recipe type");
            expectValues(sameStack(original.getResultItem(access), back.getResultItem(access)), "recipe result");
        }
    }

    private static boolean sameStack(ItemStack a, ItemStack b) {
        return a.getCount() == b.getCount() && ItemStack.isSameItemSameTags(a, b);
    }

    private static boolean sameValues(Ingredient a, Ingredient b) {
        ItemStack[] left = a.getItems();
        ItemStack[] right = b.getItems();
        if (left.length != right.length) {
            return false;
        }
        boolean[] used = new boolean[right.length];
        for (ItemStack stack : left) {
            int found = -1;
            for (int i = 0; i < right.length; i++) {
                if (!used[i] && ItemStack.isSameItemSameTags(stack, right[i])) {
                    found = i;
                    break;
                }
            }
            if (found < 0) {
                return false;
            }
            used[found] = true;
        }
        return true;
    }

    private static void expectValues(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("recipe value changed: " + message);
        }
    }

    private static void expect(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
