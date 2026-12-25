package com.kuronami.ricetomeetyou.dish;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.work.HandWorkType;

class DishCatalogTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        //? if >=1.21.11 {
        /*var registries = net.minecraft.data.registries.VanillaRegistries.createWorldLookup();
        net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries)
                .forEach(net.minecraft.core.component.DataComponentInitializers.PendingComponents::apply);
        *///?}
    }

    private static final Map<String, String> EFFECTS_FILE = Map.ofEntries(
            Map.entry("rice_to_meet_you:salmon_nigiri", "遡上"),
            Map.entry("rice_to_meet_you:tuna_akami_nigiri", "回遊"),
            Map.entry("rice_to_meet_you:tuna_toro_nigiri", "脂がのる"),
            Map.entry("rice_to_meet_you:sashimi", "載せた具の効果"),
            Map.entry("rice_to_meet_you:kaisendon", "載せた具の効果"),
            Map.entry("rice_to_meet_you:salt_onigiri", "清め塩"),
            Map.entry("rice_to_meet_you:salmon_onigiri", "遡上"),
            Map.entry("rice_to_meet_you:sanshoku_dango", "花見"),
            Map.entry("rice_to_meet_you:daifuku", "大福"),
            Map.entry("rice_to_meet_you:sake", "ほろ酔い"),
            Map.entry("rice_to_meet_you:matcha", "茶室"),
            Map.entry("rice_to_meet_you:tonkotsu_ramen", "骨太"),
            Map.entry("rice_to_meet_you:miso_ramen", "雪国"),
            Map.entry("rice_to_meet_you:shrimp_tempura", "海老で鯛を釣る"),
            Map.entry("rice_to_meet_you:tempura_don", "海老で鯛を釣る・墨吐き・冬至"),
            Map.entry("rice_to_meet_you:yakitori_momo", "鶏"),
            Map.entry("rice_to_meet_you:yakitori_momo_tare", "鶏"),
            Map.entry("rice_to_meet_you:salt_grilled_salmon", "遡上"));

    /** EFFECTS_2026-11-19 の効果名 → 効果 ID。 */
    private static final Map<String, String> EFFECT_NAMES = Map.ofEntries(
            Map.entry("遡上", EffectIds.UPSTREAM), Map.entry("回遊", EffectIds.MIGRATION),
            Map.entry("脂がのる", EffectIds.MARBLED), Map.entry("骨太", EffectIds.STOUT),
            Map.entry("海老で鯛を釣る", EffectIds.BOUNTIFUL), Map.entry("鶏", EffectIds.AVIAN),
            Map.entry("大福", EffectIds.DAIFUKU), Map.entry("ほろ酔い", EffectIds.TIPSY),
            Map.entry("墨吐き", EffectIds.INK), Map.entry("清め塩", EffectIds.CLEANSING),
            Map.entry("花見", EffectIds.HANAMI), Map.entry("雪国", EffectIds.SNOWLAND),
            Map.entry("冬至", EffectIds.SOLSTICE), Map.entry("茶室", EffectIds.TEAHOUSE));

    @Test
    void knownEffectsValidate() {
        FixedDish dish = new FixedDish("grill", "plate", HandWorkType.TURN, List.of("salmon"), List.of("speed"));
        assertTrue(DishCatalog.validate(List.of(dish), Set.of("speed")).isEmpty());
    }

    @Test
    void unknownEffectIsReported() {
        FixedDish dish = new FixedDish("grill", "plate", HandWorkType.TURN, List.of("salmon"), List.of("missing"));
        List<String> problems = DishCatalog.validate(List.of(dish), Set.of("speed"));
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).contains("missing"));
    }

    @Test
    void missingWorkTypeIsReported() {
        FixedDish dish = new FixedDish("grill", "plate", null, List.of(), List.of());
        List<String> problems = DishCatalog.validate(List.of(dish), Set.of());
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).contains("work type"));
    }

    @Test
    void catalogIsValid() {
        assertEquals(16, DishCatalog.FIXED.size());
        assertTrue(DishCatalog.FIXED.contains(DishCatalog.SALMON_NIGIRI));
        assertTrue(DishCatalog.FIXED.contains(DishCatalog.MATCHA));
        assertTrue(DishCatalog.FIXED.contains(DishCatalog.SAKE));
        assertEquals("rice_to_meet_you:upstream", DishCatalog.SALMON_NIGIRI.effects().get(0));
        Set<String> registered = Set.of("rice_to_meet_you:upstream", "rice_to_meet_you:migration",
                "rice_to_meet_you:marbled", "rice_to_meet_you:stout", "rice_to_meet_you:bountiful",
                "rice_to_meet_you:avian", "rice_to_meet_you:daifuku", "rice_to_meet_you:tipsy",
                "rice_to_meet_you:ink", "rice_to_meet_you:cleansing", "rice_to_meet_you:hanami",
                "rice_to_meet_you:snowland", "rice_to_meet_you:solstice", "rice_to_meet_you:teahouse");
        for (FixedDish dish : DishCatalog.FIXED) {
            assertFalse(dish.effects().isEmpty(), dish.id() + " has no effect");
        }
        assertTrue(DishCatalog.validate(DishCatalog.FIXED, registered).isEmpty(),
                DishCatalog.validate(DishCatalog.FIXED, registered).toString());
        assertEquals(List.of("rice_to_meet_you:bountiful", "rice_to_meet_you:ink", "rice_to_meet_you:solstice"),
                DishCatalog.TEMPURA_DON.effects());
        assertEquals(3, DishCatalog.VARIABLE.size());
        assertTrue(DishCatalog.VARIABLE.contains(DishCatalog.CHIRASHI));
        assertTrue(DishCatalog.VARIABLE.contains(DishCatalog.SASHIMI));
        assertTrue(DishCatalog.VARIABLE.contains(DishCatalog.KAISENDON));
        assertTrue(DishCatalog.validate(List.of(), Set.of()).isEmpty());
    }

    @Test
    void handWorkTypesMatchTheDeviceKinds() {
        assertEquals(com.kuronami.ricetomeetyou.work.HandWorkType.LIFT,
                DishCatalog.TONKOTSU_RAMEN.workType());
        assertEquals(com.kuronami.ricetomeetyou.work.HandWorkType.LIFT,
                DishCatalog.MISO_RAMEN.workType());
        assertEquals(com.kuronami.ricetomeetyou.work.HandWorkType.LIFT,
                DishCatalog.SHRIMP_TEMPURA.workType());
        assertEquals(com.kuronami.ricetomeetyou.work.HandWorkType.TURN,
                DishCatalog.YAKITORI_MOMO.workType());
        assertEquals(com.kuronami.ricetomeetyou.work.HandWorkType.TURN,
                DishCatalog.SALT_GRILLED_SALMON.workType());
    }

    @Test
    void everyFixedDishHasTheEffectsFromTheEffectsFile() {
        for (FixedDish dish : DishCatalog.FIXED) {
            String names = EFFECTS_FILE.get(dish.id());
            assertTrue(names != null, dish.id() + " が EFFECTS_2026-11-19 の表に無い");
            List<String> expected = new java.util.ArrayList<>();
            for (String name : names.split("・")) {
                expected.add(EFFECT_NAMES.get(name));
            }
            assertEquals(expected, dish.effects(), dish.id());
        }
    }

    @Test
    void effectsFileDishesAreAllInTheCatalog() {
        Set<String> ids = new HashSet<>();
        for (FixedDish dish : DishCatalog.FIXED) {
            ids.add(dish.id());
        }
        for (VariableDish dish : DishCatalog.VARIABLE) {
            ids.add(dish.id());
        }
        for (String id : EFFECTS_FILE.keySet()) {
            assertTrue(ids.contains(id), "EFFECTS_2026-11-19 の料理が定義表に無い: " + id);
        }
    }

    @Test
    void tekkaDonNaming() {
        assertEquals("rice_to_meet_you:dish.kaisendon.tekka",
                KaisendonNaming.nameKey(List.of("rice_to_meet_you:tuna_akami", "rice_to_meet_you:tuna_toro")));
        assertEquals("rice_to_meet_you:dish.kaisendon.tekka",
                KaisendonNaming.nameKey(List.of("rice_to_meet_you:raw_tuna")));
        assertEquals("rice_to_meet_you:dish.kaisendon.salmon",
                KaisendonNaming.nameKey(List.of("minecraft:salmon")));
        assertEquals("rice_to_meet_you:dish.kaisendon.ikura",
                KaisendonNaming.nameKey(List.of("rice_to_meet_you:ikura")));
        assertEquals("rice_to_meet_you:dish.kaisendon.salmon_ikura",
                KaisendonNaming.nameKey(List.of("minecraft:salmon", "rice_to_meet_you:ikura")));
        assertEquals("rice_to_meet_you:dish.kaisendon.many",
                KaisendonNaming.nameKey(List.of("a", "b", "c")));
        assertEquals("rice_to_meet_you:dish.kaisendon.many",
                KaisendonNaming.nameKey(List.of("a")));
        assertEquals("dish.rice_to_meet_you.kaisendon.tekka",
                KaisendonNaming.translationKey("rice_to_meet_you:dish.kaisendon.tekka"));
    }
}
