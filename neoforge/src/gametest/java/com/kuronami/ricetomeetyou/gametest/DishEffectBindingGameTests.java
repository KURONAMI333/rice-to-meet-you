package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.Set;

import com.kuronami.ricetomeetyou.dish.DishCatalog;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.FixedDish;
import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 料理を食べると定義表の効果が付き、不出来なら付かない。刺身・海鮮丼は具の効果を分けて付ける。 */
@GameTestHolder("rice_to_meet_you")
public class DishEffectBindingGameTests {

    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    /** 効果が未決定の料理だけ効果なしを許す。P4-B のたこ焼き3品、P4-D の上げるの族7品、P4-E の15品（カツ丼を含む）は P4-F で割り当てるまで保留。 */
    private static final Set<String> P2_7_PENDING = Set.of(
            "rice_to_meet_you:takoyaki", "rice_to_meet_you:negitako",
            "rice_to_meet_you:cheese_mentaiko_takoyaki",
            "rice_to_meet_you:squid_tempura", "rice_to_meet_you:pumpkin_tempura",
            "rice_to_meet_you:kakiage", "rice_to_meet_you:tonkatsu",
            "rice_to_meet_you:gyukatsu", "rice_to_meet_you:agedashi_tofu",
            "rice_to_meet_you:yuba_sashi",
            "rice_to_meet_you:tunamayo_onigiri", "rice_to_meet_you:mentaiko_onigiri",
            "rice_to_meet_you:kombu_onigiri", "rice_to_meet_you:okaka_onigiri",
            "rice_to_meet_you:shigure_onigiri", "rice_to_meet_you:yaki_onigiri",
            "rice_to_meet_you:futomaki", "rice_to_meet_you:hiyayakko",
            "rice_to_meet_you:gyudon", "rice_to_meet_you:oyakodon",
            "rice_to_meet_you:miso_soup", "rice_to_meet_you:tonjiru",
            "rice_to_meet_you:salmon_chazuke", "rice_to_meet_you:mentaiko_chazuke",
            "rice_to_meet_you:katsudon");

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyFixedDishGivesItsEffects(GameTestHelper helper) {
        check(helper, DishCatalog.FIXED.size() >= 16, "the 0.1.0 dishes are not all in the catalog");
        for (FixedDish dish : DishCatalog.FIXED) {
            ServerPlayer eater = helper.makeMockServerPlayerInLevel();
            DishEffects.apply(dish(dish.id(), Quality.REGULAR), eater);
            if (P2_7_PENDING.contains(dish.id())) {
                continue;
            }
            check(helper, !dish.effects().isEmpty(), dish.id() + " has no effects and is not pending P2-7");
            for (String effectId : dish.effects()) {
                MobEffectInstance instance = eater.getEffect(effect(helper, effectId));
                check(helper, instance != null, dish.id() + " did not give " + effectId);
                check(helper, instance.getDuration() >= EffectDurations.REGULAR_TICKS - 1,
                        dish.id() + " gave " + effectId + " for too short a time: " + instance.getDuration());
            }
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorDishesGiveNoEffect(GameTestHelper helper) {
        for (FixedDish dish : DishCatalog.FIXED) {
            ServerPlayer eater = helper.makeMockServerPlayerInLevel();
            DishEffects.apply(dish(dish.id(), Quality.POOR), eater);
            for (String effectId : dish.effects()) {
                check(helper, !eater.hasEffect(effect(helper, effectId)), "a poor " + dish.id() + " gave " + effectId);
            }
        }
        ServerPlayer eater = helper.makeMockServerPlayerInLevel();
        ItemStack overboiled = new ItemStack(ModItems.TONKOTSU_RAMEN.get());
        overboiled.set(ModDataComponents.QUALITY, new QualityData(Quality.POOR));
        DishEffects.apply(overboiled, eater);
        check(helper, eater.getActiveEffects().isEmpty(), "overboiled ramen gave an effect");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void betterDishesLastLonger(GameTestHelper helper) {
        ServerPlayer regular = helper.makeMockServerPlayerInLevel();
        ServerPlayer superb = helper.makeMockServerPlayerInLevel();
        DishEffects.apply(dish("rice_to_meet_you:tuna_akami_nigiri", Quality.REGULAR), regular);
        DishEffects.apply(dish("rice_to_meet_you:tuna_akami_nigiri", Quality.SUPERB), superb);
        Holder<MobEffect> migration = effect(helper, "rice_to_meet_you:migration");
        check(helper, superb.getEffect(migration).getDuration() > regular.getEffect(migration).getDuration(),
                "a superb dish did not last longer than a regular one");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sashimiGivesEachPieceEffectSplitByCount(GameTestHelper helper) {
        ItemStack sashimi = new ItemStack(ModItems.SASHIMI.get());
        sashimi.set(ModDataComponents.QUALITY, new QualityData(Quality.REGULAR));
        sashimi.set(ModDataComponents.INGREDIENTS, new IngredientListData(List.of(
                new Ingredient("rice_to_meet_you:tuna_akami"), new Ingredient("minecraft:salmon"))));
        ServerPlayer eater = helper.makeMockServerPlayerInLevel();
        DishEffects.apply(sashimi, eater);
        MobEffectInstance migration = eater.getEffect(effect(helper, "rice_to_meet_you:migration"));
        MobEffectInstance upstream = eater.getEffect(effect(helper, "rice_to_meet_you:upstream"));
        check(helper, migration != null && upstream != null, "sashimi did not give both piece effects");
        check(helper, migration.getDuration() <= EffectDurations.REGULAR_TICKS / 2,
                "two kinds of pieces did not shorten each effect");

        ItemStack tekka = new ItemStack(ModItems.KAISENDON.get());
        tekka.set(ModDataComponents.QUALITY, new QualityData(Quality.REGULAR));
        tekka.set(ModDataComponents.INGREDIENTS, new IngredientListData(List.of(
                new Ingredient("rice_to_meet_you:tuna_akami"), new Ingredient("rice_to_meet_you:tuna_akami"))));
        ServerPlayer tekkaEater = helper.makeMockServerPlayerInLevel();
        DishEffects.apply(tekka, tekkaEater);
        check(helper, tekkaEater.getEffect(effect(helper, "rice_to_meet_you:migration")).getDuration()
                >= EffectDurations.REGULAR_TICKS - 1, "tekka don did not give the full migration time");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void eatingFromAPlateGivesTheEffect(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.PLATE.get().defaultBlockState());
        ServerPlayer eater = helper.makeMockServerPlayerInLevel();
        BlockPos abs = helper.absolutePos(VESSEL);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5D, 0), Direction.UP, abs, false);
        ItemStack hand = dish("rice_to_meet_you:salt_onigiri", Quality.FINE);
        eater.setItemInHand(InteractionHand.MAIN_HAND, hand);
        check(helper, helper.getBlockState(VESSEL).useItemOn(hand, helper.getLevel(), eater,
                InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS, "the plate refused the onigiri");
        eater.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        check(helper, helper.getBlockState(VESSEL).useWithoutItem(helper.getLevel(), eater, hit)
                == InteractionResult.SUCCESS, "the plate did not serve the onigiri");
        MobEffectInstance cleansing = eater.getEffect(effect(helper, "rice_to_meet_you:cleansing"));
        check(helper, cleansing != null, "eating salt onigiri from a plate did not give cleansing");
        check(helper, cleansing.getDuration() >= EffectDurations.FINE_TICKS - 1, "a fine onigiri did not last as fine");
        helper.succeed();
    }

    private static ItemStack dish(String id, Quality quality) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.QUALITY, new QualityData(quality));
        return stack;
    }

    private static Holder<MobEffect> effect(GameTestHelper helper, String id) {
        var holder = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(id));
        if (holder.isEmpty()) {
            helper.fail("effect is not registered: " + id);
        }
        return holder.get();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
