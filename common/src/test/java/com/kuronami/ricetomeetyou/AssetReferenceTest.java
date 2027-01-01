package com.kuronami.ricetomeetyou;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class AssetReferenceTest {

    private static final String MODID = "rice_to_meet_you";
    private static final Pattern REGISTER = Pattern.compile("ITEMS\\.register\\(\"([a-z0-9_]+)\"");
    private static final Pattern BLOCK_ITEM = Pattern.compile(
            "ITEMS\\.register\\(\"([a-z0-9_]+)\",\\s*\\(\\)\\s*->\\s*new\\s+(?:BlockItem|ItemNameBlockItem)");
    private static final Pattern CROP_DATA = Pattern.compile(
            "new CropData\\(\"([a-z0-9_]+)\",\\s*\"([a-z0-9_]+)\",\\s*\"([a-z0-9_]+)\"");

    @Test
    void everyRegisteredItemHasAnItemModelAndBlockItemsReachAModel() throws IOException {
        Path root = commonRoot();
        Path assets = root.resolve("src/main/resources/assets/" + MODID);
        Set<String> ids = registeredItemIds(root);

        List<String> missingItemModels = new ArrayList<>();
        List<String> brokenBlockStates = new ArrayList<>();
        for (String id : ids) {
            if (!Files.isRegularFile(assets.resolve("models/item/" + id + ".json"))) {
                missingItemModels.add(id);
            }
            Path blockState = assets.resolve("blockstates/" + id + ".json");
            if (Files.isRegularFile(blockState)) {
                List<String> refs = new ArrayList<>();
                collectModelRefs(parse(blockState), refs);
                for (String ref : refs) {
                    String path = ref.startsWith(MODID + ":") ? ref.substring(MODID.length() + 1)
                            : ref.startsWith("minecraft:") ? null : ref;
                    if (path == null) {
                        continue;
                    }
                    if (!Files.isRegularFile(assets.resolve("models/" + path + ".json"))) {
                        brokenBlockStates.add(id + " -> " + ref);
                    }
                }
            }
        }

        assertTrue(missingItemModels.isEmpty(),
                () -> "registered items without models/item/<id>.json: " + missingItemModels);
        assertTrue(brokenBlockStates.isEmpty(),
                () -> "block states pointing to missing models: " + brokenBlockStates);
    }

    @Test
    void everyRegisteredObjectHasAnEnglishName() throws IOException {
        Path root = commonRoot();
        JsonObject lang = parse(root.resolve("src/main/resources/assets/" + MODID + "/lang/en_us.json"));
        List<String> missing = new ArrayList<>();

        for (String id : registeredItemIds(root)) {
            // BlockItem は item.<id> を持たず、block.<id> を名前として使う
            if (!hasText(lang, "item." + MODID + "." + id) && !hasText(lang, "block." + MODID + "." + id)) {
                missing.add("item " + id);
            }
        }
        for (String id : registeredBlockIds(root)) {
            if (!hasText(lang, "block." + MODID + "." + id)) {
                missing.add("block " + id);
            }
        }
        for (String id : registeredIds(root, "ModMobEffects.java", "MOB_EFFECTS")) {
            if (!hasText(lang, "effect." + MODID + "." + id)
                    || !hasText(lang, "effect." + MODID + "." + id + ".description")) {
                missing.add("effect " + id + " (name and 1-line description)");
            }
        }
        for (String id : registeredIds(root, "ModEntities.java", "ENTITY_TYPES")) {
            if (!hasText(lang, "entity." + MODID + "." + id)) {
                missing.add("entity " + id);
            }
        }
        assertTrue(missing.isEmpty(), () -> "registered objects without en_us names: " + missing);
    }

    @Test
    void japaneseLangHasExactlyTheSameKeysAsEnglish() throws IOException {
        // 片方にしかないキーは、日本語で遊んだ時に画面が英語（またはキー文字列）へ落ちる。
        // 0.1 の品名・効果名298キーが ja_jp に無かった（2026-11-20）
        Path lang = commonRoot().resolve("src/main/resources/assets/" + MODID + "/lang");
        Set<String> en = parse(lang.resolve("en_us.json")).keySet();
        Set<String> ja = parse(lang.resolve("ja_jp.json")).keySet();

        List<String> missingInJa = new ArrayList<>(en);
        missingInJa.removeAll(ja);
        List<String> extraInJa = new ArrayList<>(ja);
        extraInJa.removeAll(en);

        assertTrue(missingInJa.isEmpty(), () -> "keys in en_us.json but not in ja_jp.json: " + missingInJa);
        assertTrue(extraInJa.isEmpty(), () -> "keys in ja_jp.json but not in en_us.json: " + extraInJa);
    }

    @Test
    void everyRegisteredEffectHasAnInventoryIcon() throws IOException {
        // 無いとインベントリ横の効果の列にテクスチャ欠けの紫と黒が出る（2026-11-20 ツアー v2 のスクショで発見）
        Path root = commonRoot();
        Path icons = root.resolve("src/main/resources/assets/" + MODID + "/textures/mob_effect");
        List<String> missing = new ArrayList<>();
        for (String id : registeredIds(root, "ModMobEffects.java", "MOB_EFFECTS")) {
            if (!Files.isRegularFile(icons.resolve(id + ".png"))) {
                missing.add(id);
            }
        }
        assertTrue(missing.isEmpty(), () -> "effects without textures/mob_effect/<id>.png: " + missing);
    }

    @Test
    void biomeModifiersLiveWhereNeoForgeReadsThem() throws IOException {
        // NeoForge 1.21.1 の登録名は neoforge:biome_modifier なので data/<ns>/neoforge/biome_modifier/ だけが読まれる。
        // worldgen/biome_modifier/ に置くと黙って無視される（2026-11-20、魚・野生作物・アマノリが生成されていなかった）
        Path data = commonRoot().resolve("src/main/resources/data/" + MODID);
        Path wrong = data.resolve("worldgen/biome_modifier");
        List<String> misplaced = new ArrayList<>();
        if (Files.isDirectory(wrong)) {
            try (Stream<Path> files = Files.list(wrong)) {
                files.forEach(p -> misplaced.add(p.getFileName().toString()));
            }
        }
        assertTrue(misplaced.isEmpty(), () -> "biome modifiers under worldgen/biome_modifier are ignored: " + misplaced);
    }

    @Test
    void creativeTabsAreThreeDedicatedModTabsWithTranslations() throws IOException {
        Path root = commonRoot();
        String tab = new String(Files.readAllBytes(root.resolve(
                "src/main/java/com/kuronami/ricetomeetyou/register/ModCreativeTab.java")), StandardCharsets.UTF_8);
        assertTrue(tab.contains("registerTab(\"a_kitchen\", \"itemGroup." + MODID + ".kitchen\""),
                () -> "missing main creative tab registration");
        assertTrue(tab.contains("registerTab(\"b_dishes\", \"itemGroup." + MODID + ".dishes\""),
                () -> "missing dishes creative tab registration");
        assertTrue(tab.contains("registerTab(\"c_ingredients\", \"itemGroup." + MODID + ".ingredients\""),
                () -> "missing ingredients creative tab registration");
        assertTrue(tab.contains("orderedItemsForTab(") && tab.contains("CreativeTabOrder.orderedItemsForTab("),
                () -> "tabs must route every item through CreativeTabOrder.orderedItemsForTab");

        for (String langFile : List.of("en_us.json", "ja_jp.json")) {
            JsonObject lang = parse(root.resolve("src/main/resources/assets/" + MODID + "/lang/" + langFile));
            for (String key : List.of(
                    "itemGroup." + MODID,
                    "itemGroup." + MODID + ".kitchen",
                    "itemGroup." + MODID + ".dishes",
                    "itemGroup." + MODID + ".ingredients")) {
                assertTrue(hasText(lang, key), () -> "missing creative tab lang key " + key + " in " + langFile);
            }
        }
    }

    @Test
    void vanillaCreativeTabAdditionsAreZeroAcrossAllLoaders() throws IOException {
        Path repoRoot = commonRoot().getParent();
        List<Path> checkedFiles = List.of(
                repoRoot.resolve("neoforge/src/main/java/com/kuronami/ricetomeetyou/event/CreativeTabFiller.java"),
                repoRoot.resolve("forge/src/main/java/com/kuronami/ricetomeetyou/event/CreativeTabFiller.java"),
                repoRoot.resolve("fabric/src/main/java/com/kuronami/ricetomeetyou/event/CreativeTabFiller.java"),
                repoRoot.resolve("fabric/src/main/java/com/kuronami/ricetomeetyou/platform/fabric/FabricEventBridge.java"));
        for (Path file : checkedFiles) {
            String src = Files.readString(file, StandardCharsets.UTF_8);
            assertTrue(!Pattern.compile("CreativeModeTabs\\.[A-Z_]+").matcher(src).find(),
                    () -> file.getFileName() + " must not inject into any vanilla CreativeModeTabs");
        }
    }

    /** Block atlas = textures/block, textures/item, plus directory sources in assets/minecraft/atlases/blocks.json. */
    /**
     * 作物（block/crop）と水草（block/cross）のモデルは透明部分を抜く描き方を指定する。
     * 指定が無いと NeoForge は不透明として描き、絵の透明部分が黒い四角になる（0.5 のいちごで実画面に出た）。
     */
    @Test
    void cropAndCrossModelsDeclareACutoutRenderType() throws IOException {
        Path models = commonRoot().resolve("src/main/resources/assets/" + MODID + "/models/block");
        List<String> missing = new ArrayList<>();
        try (Stream<Path> files = Files.list(models)) {
            for (Path f : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".json")).sorted()::iterator) {
                JsonObject model = parse(f);
                String parent = model.has("parent") ? model.get("parent").getAsString() : "";
                boolean plant = parent.endsWith("block/crop") || parent.endsWith("block/cross");
                if (plant && !model.has("render_type")) {
                    missing.add(f.getFileName().toString());
                }
            }
        }
        assertTrue(missing.isEmpty(), "render_type の無い作物・水草のモデル: " + missing);
    }

    private static boolean inBlockAtlas(Path root, String texturePath) throws IOException {
        if (texturePath.startsWith("block/") || texturePath.startsWith("item/")) {
            return true;
        }
        Path atlas = root.resolve("src/main/resources/assets/minecraft/atlases/blocks.json");
        if (!Files.isRegularFile(atlas)) {
            return false;
        }
        for (JsonElement source : parse(atlas).getAsJsonObject().getAsJsonArray("sources")) {
            JsonObject object = source.getAsJsonObject();
            if ("directory".equals(object.get("type").getAsString().replace("minecraft:", ""))
                    && texturePath.startsWith(object.get("prefix").getAsString())
                    && object.get("prefix").getAsString().equals(object.get("source").getAsString() + "/")) {
                return true;
            }
        }
        return false;
    }

    @Test
    void everyModTextureAndParentReferenceResolves() throws IOException {
        Path root = commonRoot();
        Path assets = root.resolve("src/main/resources/assets/" + MODID);
        Path models = assets.resolve("models");
        List<String> missing = new ArrayList<>();

        // バニラの item の器・器具の立体は PlacedModels が item の名前空間で引くので assets/minecraft/models/placed に置く
        Path vanillaPlaced = root.resolve("src/main/resources/assets/minecraft/models/placed");
        List<Path> modelFiles = new ArrayList<>();
        for (Path dir : Files.isDirectory(vanillaPlaced) ? List.of(models, vanillaPlaced) : List.of(models)) {
            try (Stream<Path> files = Files.walk(dir)) {
                files.filter(p -> p.toString().endsWith(".json")).forEach(modelFiles::add);
            }
        }
        {
            for (Path file : modelFiles) {
                JsonObject model = parse(file).getAsJsonObject();
                JsonElement textures = model.get("textures");
                if (textures != null && textures.isJsonObject()) {
                    for (Map.Entry<String, JsonElement> entry : textures.getAsJsonObject().entrySet()) {
                        for (String ref : stringValues(entry.getValue())) {
                            if (!ref.startsWith(MODID + ":")) {
                                continue;
                            }
                            String path = ref.substring(MODID.length() + 1);
                            if (!Files.isRegularFile(assets.resolve("textures/" + path + ".png"))) {
                                missing.add(rel(root, file) + " texture " + ref);
                            } else if (!inBlockAtlas(root, path)) {
                                // モデルの絵はブロックのアトラスに載っていないと紫黒になる（textures/placed を足し忘れた実例）
                                missing.add(rel(root, file) + " texture outside the block atlas " + ref);
                            }
                        }
                    }
                }
                // 親を持たないモデルの面は、同じモデルの textures にある名前だけを指す（無い名前はゲーム内で紫黒）
                if (model.get("parent") == null && model.get("elements") != null) {
                    JsonObject defined = textures != null && textures.isJsonObject()
                            ? textures.getAsJsonObject() : new JsonObject();
                    for (JsonElement element : model.getAsJsonArray("elements")) {
                        JsonElement faces = element.getAsJsonObject().get("faces");
                        if (faces == null) {
                            continue;
                        }
                        for (Map.Entry<String, JsonElement> face : faces.getAsJsonObject().entrySet()) {
                            String ref = face.getValue().getAsJsonObject().get("texture").getAsString();
                            if (ref.startsWith("#") && !defined.has(ref.substring(1))) {
                                missing.add(rel(root, file) + " face texture " + ref);
                            }
                        }
                    }
                }
                JsonElement parent = model.get("parent");
                if (parent != null && parent.isJsonPrimitive() && parent.getAsJsonPrimitive().isString()) {
                    String ref = parent.getAsString();
                    if (ref.startsWith(MODID + ":")) {
                        String path = ref.substring(MODID.length() + 1);
                        if (!Files.isRegularFile(assets.resolve("models/" + path + ".json"))) {
                            missing.add(rel(root, file) + " parent " + ref);
                        }
                    }
                }
            }
        }

        assertTrue(missing.isEmpty(), () -> "unresolved mod asset references: " + missing);
    }

    @Test
    void vanillaSoundFilesReferencedBySoundsJsonExistInTheAssetsIndex() throws IOException {
        Path root = commonRoot();
        Path assets = root.resolve("src/main/resources/assets/" + MODID);
        Path index = vanillaAssetsIndex();
        if (index == null) {
            System.out.println("SKIP vanilla sound file check: no 1.21.1 assets index found under "
                    + Paths.get(System.getProperty("user.home")).resolve(".gradle/caches"));
            return;
        }

        Set<String> objects = parse(index).getAsJsonObject("objects").keySet();
        JsonObject sounds = parse(assets.resolve("sounds.json")).getAsJsonObject();
        List<String> missing = new ArrayList<>();
        for (Map.Entry<String, JsonElement> event : sounds.entrySet()) {
            JsonElement value = event.getValue();
            if (!value.isJsonObject()) {
                continue;
            }
            JsonElement entries = value.getAsJsonObject().get("sounds");
            if (entries == null || !entries.isJsonArray()) {
                continue;
            }
            for (JsonElement entry : entries.getAsJsonArray()) {
                if (!entry.isJsonObject()) {
                    continue;
                }
                JsonObject sound = entry.getAsJsonObject();
                JsonElement type = sound.get("type");
                JsonElement name = sound.get("name");
                if (type == null || !type.isJsonPrimitive() || !"file".equals(type.getAsString())) {
                    continue;
                }
                if (name == null || !name.isJsonPrimitive()) {
                    continue;
                }
                String ref = name.getAsString();
                if (!ref.startsWith("minecraft:")) {
                    continue;
                }
                String key = "minecraft/sounds/" + ref.substring("minecraft:".length()) + ".ogg";
                if (!objects.contains(key)) {
                    missing.add(event.getKey() + " -> " + ref + " (" + key + ")");
                }
            }
        }

        assertTrue(missing.isEmpty(), () -> "sounds.json references missing vanilla sound files: " + missing);
    }

    private static boolean hasText(JsonObject lang, String key) {
        JsonElement value = lang.get(key);
        return value != null && value.isJsonPrimitive() && !value.getAsString().isBlank();
    }

    private static Set<String> registeredIds(Path root, String file, String provider) throws IOException {
        String source = new String(Files.readAllBytes(root.resolve(
                "src/main/java/com/kuronami/ricetomeetyou/register/" + file)), StandardCharsets.UTF_8);
        Set<String> ids = new LinkedHashSet<>();
        Matcher matcher = Pattern.compile(provider + "\\.register\\(\"([a-z0-9_]+)\"").matcher(source);
        while (matcher.find()) {
            ids.add(matcher.group(1));
        }
        return ids;
    }

    private static Set<String> registeredBlockIds(Path root) throws IOException {
        Set<String> ids = registeredIds(root, "ModBlocks.java", "BLOCKS");
        String crops = new String(Files.readAllBytes(
                root.resolve("src/main/java/com/kuronami/ricetomeetyou/world/ModCrops.java")),
                StandardCharsets.UTF_8);
        Matcher crop = CROP_DATA.matcher(crops);
        while (crop.find()) {
            ids.add(crop.group(1) + "_crop");
        }
        return ids;
    }

    private static Set<String> registeredItemIds(Path root) throws IOException {
        Set<String> ids = new LinkedHashSet<>();
        String items = new String(Files.readAllBytes(
                root.resolve("src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java")),
                StandardCharsets.UTF_8);
        Matcher register = REGISTER.matcher(items);
        while (register.find()) {
            ids.add(register.group(1));
        }
        Matcher blockItem = BLOCK_ITEM.matcher(items);
        while (blockItem.find()) {
            ids.add(blockItem.group(1));
        }
        String crops = new String(Files.readAllBytes(
                root.resolve("src/main/java/com/kuronami/ricetomeetyou/world/ModCrops.java")),
                StandardCharsets.UTF_8);
        Matcher crop = CROP_DATA.matcher(crops);
        while (crop.find()) {
            ids.add(crop.group(2));
            ids.add(crop.group(3));
        }
        return ids;
    }

    private static Path vanillaAssetsIndex() {
        Path home = Paths.get(System.getProperty("user.home"));
        List<Path> candidates = List.of(
                home.resolve(".gradle/caches/neoformruntime/assets/indexes/17.json"),
                home.resolve(".gradle/caches/forge_gradle/assets/indexes/17.json"),
                home.resolve(".gradle/caches/fabric-loom/assets/indexes/1.21.1-17.json"));
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static void collectModelRefs(JsonElement element, List<String> out) {
        if (element.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                if ("model".equals(entry.getKey()) && entry.getValue().isJsonPrimitive()
                        && entry.getValue().getAsJsonPrimitive().isString()) {
                    out.add(entry.getValue().getAsString());
                } else {
                    collectModelRefs(entry.getValue(), out);
                }
            }
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                collectModelRefs(child, out);
            }
        }
    }

    private static List<String> stringValues(JsonElement element) {
        List<String> out = new ArrayList<>();
        if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            out.add(element.getAsString());
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                out.addAll(stringValues(child));
            }
        }
        return out;
    }

    private static JsonObject parse(Path path) throws IOException {
        try (java.io.Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static String rel(Path root, Path path) {
        return root.relativize(path).toString();
    }

    private static Path commonRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path base = dir.resolve(prefix);
                if (Files.isRegularFile(base.resolve(
                        "src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"))
                        && Files.isDirectory(base.resolve("src/main/resources/assets/" + MODID))) {
                    return base;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found from " + Paths.get("").toAbsolutePath());
    }
}
