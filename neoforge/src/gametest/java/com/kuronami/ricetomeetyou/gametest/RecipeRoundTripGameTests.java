package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.device.DeviceRecipe;
import com.kuronami.ricetomeetyou.prep.GripRecipe;
import com.kuronami.ricetomeetyou.prep.PrepTableRecipe;
import com.kuronami.ricetomeetyou.register.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * サーバーが実際に読み込んだ rice_to_meet_you の全レシピを、同期に使う STREAM_CODEC と
 * データ読込に使う JSON コーデックの両方で往復させる。レシピ型ごとの件数も出すので、
 * 「1件も検査していない」ことに気づける。空タグ＋水0のレシピ（review2 #3）もここで落とす。
 */
@GameTestHolder("rice_to_meet_you")
public class RecipeRoundTripGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyLoadedRecipeRoundTripsThroughStreamAndJson(GameTestHelper helper) {
        RegistryAccess access = helper.getLevel().registryAccess();
        DynamicOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, access);
        List<RecipeHolder<?>> ours = new ArrayList<>();
        for (RecipeHolder<?> holder : helper.getLevel().getRecipeManager().getRecipes()) {
            if (holder.id().getNamespace().equals("rice_to_meet_you")) {
                ours.add(holder);
            }
        }
        expect(helper, !ours.isEmpty(), "no rice_to_meet_you recipes were loaded");

        Map<String, Integer> counts = new HashMap<>();
        for (RecipeHolder<?> holder : ours) {
            Recipe<?> recipe = holder.value();
            RecipeSerializer<?> serializer = recipe.getSerializer();
            String type = String.valueOf(BuiltInRegistries.RECIPE_SERIALIZER.getKey(serializer));
            counts.merge(type, 1, Integer::sum);
            try {
                streamRoundTrip(serializer, recipe, access, holder.id());
                jsonRoundTrip(serializer, recipe, ops, access, holder.id());
            } catch (RuntimeException e) {
                throw new IllegalStateException("round trip failed for " + holder.id() + ": " + e.getMessage(), e);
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
     * データファイルそのものを JSON コーデックで parse し、同期用 STREAM_CODEC で往復させる。
     * 読み込み済みレシピからの往復（上の検査）では見えない、JSON 側の書き損ないを落とす。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyRecipeDataJsonParsesAndSurvivesSync(GameTestHelper helper) {
        RegistryAccess access = helper.getLevel().registryAccess();
        DynamicOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, access);
        var resources = helper.getLevel().getServer().getResourceManager();
        var files = resources.listResources("recipe",
                loc -> loc.getNamespace().equals("rice_to_meet_you") && loc.getPath().endsWith(".json"));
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
            ResourceLocation type = ResourceLocation.parse(json.getAsJsonObject().get("type").getAsString());
            RecipeSerializer<?> serializer = BuiltInRegistries.RECIPE_SERIALIZER.get(type);
            expect(helper, serializer != null, "no serializer for " + type + " in " + file);

            Recipe<?> parsed;
            try {
                parsed = (Recipe<?>) ((MapCodec) serializer.codec()).codec().parse(ops, json).getOrThrow();
            } catch (RuntimeException e) {
                throw new IllegalStateException("cannot parse " + file + ": " + e.getMessage(), e);
            }
            try {
                streamRoundTrip(serializer, parsed, access, file);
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
     * レシピが JSON の往復と STREAM_CODEC の復号で例外にならないこと（review2 #3）。
     */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void recipeWithOnlyAnEmptyIngredientAndNoWaterStillDecodes(GameTestHelper helper) {
        RegistryAccess access = helper.getLevel().registryAccess();
        DynamicOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, access);
        RecipeSerializer<?> serializer = ModRecipes.KAMADO_SERIALIZER.get();

        JsonObject json = new JsonObject();
        json.add("ingredients", JsonParser.parseString("[[]]"));
        json.addProperty("water", 0);
        json.add("result", JsonParser.parseString("{\"id\":\"minecraft:bread\"}"));
        json.addProperty("duration", 100);

        @SuppressWarnings({"unchecked", "rawtypes"})
        Recipe<?> parsed = (Recipe<?>) ((MapCodec) serializer.codec()).codec().parse(ops, json).getOrThrow();
        expect(helper, parsed instanceof DeviceRecipe, "parsed recipe is not a device recipe");
        expect(helper, ((DeviceRecipe) parsed).ingredients().size() == 1,
                "the emptied ingredient was dropped while parsing");
        expect(helper, ((DeviceRecipe) parsed).water() == 0, "water was changed while parsing");

        DeviceRecipe decoded = (DeviceRecipe) streamRoundTrip(serializer, parsed, access,
                ResourceLocation.fromNamespaceAndPath("rice_to_meet_you", "test/emptied_tag_no_water"));
        expect(helper, decoded.ingredients().size() == 1,
                "the emptied ingredient was dropped while decoding the sync packet");
        expect(helper, decoded.water() == 0, "water changed through the sync packet");
        helper.succeed();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Recipe<?> streamRoundTrip(RecipeSerializer<?> serializer, Recipe<?> recipe,
                                             RegistryAccess access, ResourceLocation id) {
        StreamCodec<RegistryFriendlyByteBuf, Object> codec =
                (StreamCodec<RegistryFriendlyByteBuf, Object>) serializer.streamCodec();
        Recipe<?> decoded;
        RegistryFriendlyByteBuf first = new RegistryFriendlyByteBuf(Unpooled.buffer(), access);
        byte[] encoded;
        try {
            codec.encode(first, recipe);
            encoded = new byte[first.readableBytes()];
            first.getBytes(first.readerIndex(), encoded);
            Object value = codec.decode(first);
            if (first.readableBytes() != 0) {
                throw new IllegalStateException("leftover bytes after decode: " + first.readableBytes());
            }
            if (!(value instanceof Recipe<?>)) {
                throw new IllegalStateException("decoded value is not a recipe");
            }
            decoded = (Recipe<?>) value;
            compareKeyValues(recipe, decoded, access);
        } finally {
            first.release();
        }
        RegistryFriendlyByteBuf second = new RegistryFriendlyByteBuf(Unpooled.buffer(), access);
        try {
            codec.encode(second, recipe);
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
                                      DynamicOps<JsonElement> ops, RegistryAccess access, ResourceLocation id) {
        Codec<Object> codec = ((MapCodec) serializer.codec()).codec();
        JsonElement json = codec.encodeStart(ops, recipe).getOrThrow();
        Object decoded = codec.parse(ops, json).getOrThrow();
        JsonElement again = codec.encodeStart(ops, decoded).getOrThrow();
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
        return a.getCount() == b.getCount() && ItemStack.isSameItemSameComponents(a, b);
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
                if (!used[i] && ItemStack.isSameItemSameComponents(stack, right[i])) {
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
