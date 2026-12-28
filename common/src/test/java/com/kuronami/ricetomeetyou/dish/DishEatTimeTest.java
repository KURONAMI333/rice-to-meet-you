package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

/**
 * 料理を食べ終わるまでの時間が 1.21.1 と 26.3 で同じであることを確かめる。
 *
 * <p>1.21.1 の {@code FoodProperties} は既定 1.6 秒（32 tick）。和食MOD の料理はどれも fast food に
 * していないので、手に持って食べる料理・飲み物は全品 32 tick。26.3 の {@code Consumable} も
 * {@link DishFood#EAT_SECONDS} で 1.6 秒にする。1.20.1 は {@code isFastFood} が false なら 32 tick。
 *
 * <p>器から食べる経路（{@code VesselBlock#eatFrom}）はどちらの版でも即時で、使う時間を持たない。
 *
 * <p>品ごとの対応表は {@code build/reports/eat-times.md} に毎回書き出す。
 */
class DishEatTimeTest {

    private static final String MODID = "rice_to_meet_you";
    private static final int EXPECTED_TICKS = 32;
    private static final float EXPECTED_SECONDS = 1.6F;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    /** その版の食物成分が 32 tick で、共通の定数も同じ値であること。 */
    @Test
    void sharedEatTimeIs32TicksOnEveryVersion() {
        //? if >=26.1 {
        /*assertEquals(EXPECTED_TICKS, DishFood.consumable().consumeTicks(),
                "26.3 の Consumable は 32 tick（1.6 秒）でなければならない");
        *///?} else if >=1.21 {
        assertEquals(EXPECTED_TICKS, DishFood.PROPERTIES.eatDurationTicks(),
                "1.21.1 の料理の食物成分は 32 tick（1.6 秒）でなければならない");
        //?} else {
        /*assertFalse(DishFood.PROPERTIES.isFastFood(),
                "1.20.1 の料理は fast food ではない（getUseDuration が 32 を返す）");
        assertEquals(6, DishFood.PROPERTIES.getNutrition(), "1.20.1 の栄養値");
        *///?}
        assertEquals(EXPECTED_TICKS, DishFood.EAT_TICKS, "EAT_TICKS");
        assertEquals(EXPECTED_SECONDS, DishFood.EAT_SECONDS, 1.0E-6F, "EAT_SECONDS");
    }

    //? if >=26.1 {
    /*// 26.3 の Consumable が 1.21.1 と同じ 1.6 秒・EAT・食べくずありであること。
    @Test
    void consumableMatches121Defaults() {
        net.minecraft.world.item.component.Consumable consumable = DishFood.consumable();
        assertEquals(EXPECTED_SECONDS, consumable.consumeSeconds(), 1.0E-6F, "consume_seconds");
        assertEquals(EXPECTED_TICKS, consumable.consumeTicks(), "consume_seconds を tick に直した値");
        assertEquals(net.minecraft.world.item.ItemUseAnimation.EAT, consumable.animation(), "animation");
        Object sound = consumable.sound();
        Object expectedSound = sound instanceof java.util.Optional<?>
                ? java.util.Optional.of(net.minecraft.sounds.SoundEvents.GENERIC_EAT)
                : net.minecraft.sounds.SoundEvents.GENERIC_EAT;
        assertEquals(expectedSound, sound, "sound");
        assertTrue(consumable.hasConsumeParticles(), "has_consume_particles");
        assertTrue(consumable.onConsumeEffects().isEmpty(),
                "1.21.1 の FoodProperties は食べた時の効果を持たない（効果は DishEffects が付ける）");
    }
    *///?}

    /** 全品の対応表を作り、1.21.1 の tick と 26.3 の秒が食い違わないことを示す。 */
    @Test
    void correspondenceTableHasNoMismatch() throws IOException {
        List<String> ids = new ArrayList<>(DishIds.ALL);
        ids.addAll(DishIds.EXTRA_EDIBLE);

        //? if >=26.1 {
        /*int ticks121 = DishFood.consumable().consumeTicks();
        float seconds263 = DishFood.consumable().consumeSeconds();
        *///?} else if >=1.21 {
        int ticks121 = DishFood.PROPERTIES.eatDurationTicks();
        float seconds263 = DishFood.EAT_SECONDS;
        //?} else {
        /*int ticks121 = DishFood.PROPERTIES.isFastFood() ? 16 : 32;
        float seconds263 = DishFood.EAT_SECONDS;
        *///?}

        List<String> mismatches = new ArrayList<>();
        StringBuilder table = new StringBuilder();
        table.append("| item id | 1.21.1 ticks | 26.3 seconds |\n");
        table.append("| --- | --- | --- |\n");
        for (String id : ids) {
            table.append("| ").append(MODID).append(':').append(id)
                    .append(" | ").append(ticks121)
                    .append(" | ").append(String.format(java.util.Locale.ROOT, "%.1f", seconds263))
                    .append(" |\n");
            if ((int) (seconds263 * 20.0F) != ticks121) {
                mismatches.add(MODID + ":" + id + " (" + ticks121 + " tick vs " + seconds263 + " s)");
            }
        }

        Path out = Paths.get("build", "reports", "eat-times.md");
        Files.createDirectories(out.getParent());
        Files.writeString(out, table.toString(), StandardCharsets.UTF_8);

        assertEquals(List.of(), mismatches, "1.21.1 の tick と 26.3 の秒が食い違う品");
        assertEquals(DishIds.ALL.size() + DishIds.EXTRA_EDIBLE.size(), ids.size(), "対応表の行数");
        assertTrue(Files.size(out) > 0, "対応表を書き出せていない: " + out.toAbsolutePath());
    }

    /** タグ dishes と DishIds.ALL が同じ品を持つこと（片方だけに足した漏れを落とす）。 */
    @Test
    void dishTagMatchesIdList() throws IOException {
        Path tag = commonRoot().resolve(
                "src/main/resources/data/" + MODID + "/tags/item/dishes.json");
        assertTrue(Files.isRegularFile(tag), "dishes タグが無い: " + tag);

        Set<String> tagIds = new LinkedHashSet<>();
        Matcher matcher = Pattern.compile("\"" + MODID + ":([a-z0-9_]+)\"").matcher(
                Files.readString(tag, StandardCharsets.UTF_8));
        while (matcher.find()) {
            tagIds.add(matcher.group(1));
        }

        Set<String> codeIds = new LinkedHashSet<>(DishIds.ALL);
        Set<String> onlyInTag = new LinkedHashSet<>(tagIds);
        onlyInTag.removeAll(codeIds);
        Set<String> onlyInCode = new LinkedHashSet<>(codeIds);
        onlyInCode.removeAll(tagIds);

        assertEquals(Set.of(), onlyInTag, "タグにだけある品");
        assertEquals(Set.of(), onlyInCode, "DishIds.ALL にだけある品");
        assertEquals(codeIds.size(), DishIds.ALL.size(), "DishIds.ALL に重複がある");
    }

    /** 一覧の品がすべて登録され、食べる時間を品ごとに上書きしていないこと。 */
    @Test
    void everyIdIsRegisteredAndNoItemOverridesTheEatTime() throws IOException {
        String items = Files.readString(
                commonRoot().resolve("src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"),
                StandardCharsets.UTF_8);
        Matcher registered = Pattern.compile("ITEMS\\.register\\(\"([a-z0-9_]+)\"").matcher(items);
        Set<String> registeredIds = new LinkedHashSet<>();
        while (registered.find()) {
            registeredIds.add(registered.group(1));
        }

        List<String> notRegistered = new ArrayList<>();
        for (String id : DishIds.ALL) {
            if (!registeredIds.contains(id)) {
                notRegistered.add(id);
            }
        }
        assertEquals(List.of(), notRegistered, "ModItems に登録されていない品");

        // DishIds.ALL の全品が ModItems で DishItem として登録され、P3cDishes の 26 品も含まれること。
        Set<String> dishItemIds = new LinkedHashSet<>();
        Matcher dishItemMatcher = Pattern.compile(
                "ITEMS\\.register\\(\"([a-z0-9_]+)\",\\s*\\(\\)\\s*->\\s*new\\s+DishItem\\(").matcher(items);
        while (dishItemMatcher.find()) {
            dishItemIds.add(dishItemMatcher.group(1));
        }
        List<String> nonDishItems = new ArrayList<>();
        for (String id : DishIds.ALL) {
            if (!dishItemIds.contains(id)) {
                nonDishItems.add(id);
            }
        }
        assertEquals(List.of(), nonDishItems, "ModItems で DishItem になっていない料理");
        Set<String> allDishSet = new LinkedHashSet<>(DishIds.ALL);
        List<String> missingP3c = P3cDishes.ALL.stream()
                .map(FixedDish::id)
                .map(id -> id.startsWith(MODID + ":") ? id.substring(MODID.length() + 1) : id)
                .filter(id -> !allDishSet.contains(id))
                .toList();
        assertEquals(List.of(), missingP3c, "P3cDishes のうち DishIds.ALL から漏れている品");

        String crops = Files.readString(
                commonRoot().resolve("src/main/java/com/kuronami/ricetomeetyou/world/ModCrops.java"),
                StandardCharsets.UTF_8);
        Set<String> cropProduceIds = new LinkedHashSet<>();
        Matcher cropMatcher = Pattern.compile("new CropData\\(\"[^\"]+\",\\s*\"[^\"]+\",\\s*\"([a-z0-9_]+)\"").matcher(crops);
        while (cropMatcher.find()) {
            cropProduceIds.add(cropMatcher.group(1));
        }
        for (String id : DishIds.EXTRA_EDIBLE) {
            assertTrue(registeredIds.contains(id) || cropProduceIds.contains(id),
                    () -> id + " が ModItems にも ModCrops にも登録されていない");
        }
        assertTrue(items.contains("crop.produceId()"),
                "ModCrops の作物から item が登録されていない");

        // 食べる時間を品ごとに変える上書きが入っていないこと。入れるならこの確認と対応表を直す。
        List<String> allowed = List.of("HarpoonItem.java", "TachiguiEatSpeedMixin.java");
        List<String> offenders = new ArrayList<>();
        for (String module : List.of("common", "neoforge", "forge", "fabric")) {
            Path src = repoRoot().resolve(module).resolve("src/main/java");
            if (!Files.isDirectory(src)) {
                continue;
            }
            try (Stream<Path> files = Files.walk(src)) {
                for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                    String text = Files.readString(file, StandardCharsets.UTF_8);
                    if (!allowed.contains(file.getFileName().toString())
                            && (text.contains("eatSeconds(") || text.contains("getUseDuration"))) {
                        offenders.add(repoRoot().relativize(file).toString());
                    }
                }
            }
        }
        assertEquals(List.of(), offenders, "食べる時間を品ごとに変える上書きがある");
    }

    private static Path repoRoot() throws IOException {
        return commonRoot().getParent();
    }

    private static Path commonRoot() throws IOException {
        Path dir = Paths.get("").toAbsolutePath();
        for (int i = 0; i < 12 && dir != null; i++) {
            for (String prefix : List.of("", "common")) {
                Path base = dir.resolve(prefix);
                if (Files.isRegularFile(base.resolve(
                        "src/main/java/com/kuronami/ricetomeetyou/register/ModItems.java"))) {
                    return base;
                }
            }
            dir = dir.getParent();
        }
        throw new IOException("common project root not found from " + Paths.get("").toAbsolutePath());
    }
}
