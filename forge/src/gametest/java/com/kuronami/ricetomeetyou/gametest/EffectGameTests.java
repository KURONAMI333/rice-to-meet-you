package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.compat.Effects;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.dish.DishTooltip;
import com.kuronami.ricetomeetyou.dish.EffectApplication;
import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.effect.Shitatsuzumi;
import com.kuronami.ricetomeetyou.effect.ShitatsuzumiCooldown;
import com.kuronami.ricetomeetyou.effect.UpstreamBehavior;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class EffectGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void superbDishHealsAndAddsAbsorption(GameTestHelper helper) {
        ShitatsuzumiCooldown.clear();
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.setHealth(5.0F);

        ItemStack dish = DummyDishes.dish(Quality.SUPERB, "salmon");
        dish.finishUsingItem(eater.level(), eater);

        check(helper, eater.getHealth() == 5.0F + Shitatsuzumi.HEAL_AMOUNT,
                "superb dish did not heal by the fixed amount");
        check(helper, eater.hasEffect(MobEffects.ABSORPTION), "superb dish did not add absorption");
        check(helper, eater.hasEffect(MobEffects.LUCK), "dish effect was lost when shitatsuzumi fired");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cooldownSuppressesSecondShitatsuzumiButKeepsDishEffect(GameTestHelper helper) {
        ShitatsuzumiCooldown.clear();
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);

        DummyDishes.dish(Quality.SUPERB, "salmon").finishUsingItem(eater.level(), eater);
        check(helper, eater.hasEffect(MobEffects.ABSORPTION), "first superb dish did not trigger shitatsuzumi");
        eater.removeEffect(MobEffects.ABSORPTION);

        DummyDishes.dish(Quality.SUPERB, "salmon").finishUsingItem(eater.level(), eater);
        check(helper, !eater.hasEffect(MobEffects.ABSORPTION), "shitatsuzumi fired again during the cooldown");
        check(helper, eater.hasEffect(MobEffects.LUCK), "dish effect was lost during the cooldown");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fineAndRegularDishesDoNotTriggerShitatsuzumi(GameTestHelper helper) {
        ShitatsuzumiCooldown.clear();
        ServerPlayer fine = ForgeTestSupport.mockServerPlayerInLevel(helper);
        DummyDishes.dish(Quality.FINE, "salmon").finishUsingItem(fine.level(), fine);
        check(helper, !fine.hasEffect(MobEffects.ABSORPTION), "fine dish triggered shitatsuzumi");
        check(helper, fine.hasEffect(MobEffects.LUCK), "fine dish lost its own effect");

        ServerPlayer regular = ForgeTestSupport.mockServerPlayerInLevel(helper);
        DummyDishes.dish(Quality.REGULAR, "salmon").finishUsingItem(regular.level(), regular);
        check(helper, !regular.hasEffect(MobEffects.ABSORPTION), "regular dish triggered shitatsuzumi");
        check(helper, regular.hasEffect(MobEffects.LUCK), "regular dish lost its own effect");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorDishRestoresHungerOnly(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.getFoodData().setFoodLevel(2);
        int before = eater.getFoodData().getFoodLevel();

        DummyDishes.dish(Quality.POOR, "salmon").finishUsingItem(eater.level(), eater);

        check(helper, eater.getFoodData().getFoodLevel() > before, "poor dish did not restore hunger");
        check(helper, !eater.hasEffect(MobEffects.LUCK), "poor dish applied a dish effect");
        check(helper, !eater.hasEffect(MobEffects.ABSORPTION), "poor dish triggered shitatsuzumi");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void upstreamIgnoresCurrentAndClimbsWaterfalls(GameTestHelper helper) {
        Mob warded = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 1, 1));
        warded.addEffect(Effects.instance(ModMobEffects.upstream(), 200));
        check(helper, UpstreamBehavior.ignoresWaterCurrent(warded), "upstream did not ignore the water current");
        check(helper, UpstreamBehavior.waterPushSpeed(warded) == 0.0D, "upstream still received a current push");
        check(helper, UpstreamBehavior.climbsFallingWater(warded), "upstream could not climb falling water");

        Mob plain = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 1, 1));
        check(helper, !UpstreamBehavior.ignoresWaterCurrent(plain), "entity without upstream ignored the current");
        check(helper, UpstreamBehavior.waterPushSpeed(plain) == UpstreamBehavior.WATER_PUSH_SPEED,
                "entity without upstream lost its normal current push");
        check(helper, !UpstreamBehavior.climbsFallingWater(plain), "entity without upstream climbed falling water");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3", timeoutTicks = 80)
    public static void upstreamStopsRealWaterCurrent(GameTestHelper helper) {
        // 水の到達タイミングで揺れないよう、豚のいるセルにも水を置き最初から水流の中に置く。
        // 区画の端ではなく中央で、速度0・行動目標なしから始める（豚の跳ね返りテストと同じ隔離）。
        helper.setBlock(new BlockPos(0, 1, 1), net.minecraft.world.level.block.Blocks.WATER);
        helper.setBlock(new BlockPos(1, 1, 1), net.minecraft.world.level.block.Blocks.WATER);
        Mob warded = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 1, 1));
        warded.goalSelector.getAvailableGoals().clear();
        // Forge 1.20.1 ではスポーン後に豚が歩き出すことがあり（移動の初速がサンプルに混ざる）、揺れる。
        // AIを止めて、水流以外の動きを出さない。
        warded.setNoAi(true);
        warded.setDeltaMovement(Vec3.ZERO);
        warded.addEffect(Effects.instance(ModMobEffects.upstream(), 200));
        double startX = warded.getX();
        helper.runAfterDelay(15, () -> {
            check(helper, warded.isInWater(), "upstream entity was not in the water");
            double push = warded.getDeltaMovement().x;
            check(helper, Math.abs(push) < 0.005D, "upstream entity was pushed by the current: " + push);
            check(helper, Math.abs(warded.getX() - startX) < 0.1D,
                    "upstream entity drifted with the current: " + (warded.getX() - startX));
            helper.succeed();
        });
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3", timeoutTicks = 80)
    public static void waterCurrentPushesWithoutUpstream(GameTestHelper helper) {
        helper.setBlock(new BlockPos(0, 1, 1), net.minecraft.world.level.block.Blocks.WATER);
        helper.setBlock(new BlockPos(1, 1, 1), net.minecraft.world.level.block.Blocks.WATER);
        Mob plain = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 1, 1));
        plain.goalSelector.getAvailableGoals().clear();
        plain.setNoAi(true);
        plain.setDeltaMovement(Vec3.ZERO);
        helper.runAfterDelay(15, () -> {
            double push = plain.getDeltaMovement().x;
            check(helper, push > 0.005D, "control entity was not pushed by the current: " + push);
            helper.succeed();
        });
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poisonBinderBlocksPoisonAndWeakness(GameTestHelper helper) {
        Mob warded = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 1, 1));
        warded.addEffect(Effects.instance(ModMobEffects.poisonBinder(), 200));
        warded.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
        warded.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100));
        check(helper, !warded.hasEffect(MobEffects.POISON), "poison was applied through poison binder");
        check(helper, !warded.hasEffect(MobEffects.WEAKNESS), "weakness was applied through poison binder");

        Mob plain = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 1, 1));
        plain.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
        plain.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100));
        check(helper, plain.hasEffect(MobEffects.POISON), "control entity did not receive poison");
        check(helper, plain.hasEffect(MobEffects.WEAKNESS), "control entity did not receive weakness");

        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        DishEffects.apply(new ItemStack(ModItems.PUFFERFISH_NIGIRI.get()), eater);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.poisonBinder())),
                "eating the slice pufferfish nigiri did not apply poison binder");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tooltipShowsDurationAndOmitsItForShitatsuzumi(GameTestHelper helper) {
        List<Component> lines = DishTooltip.lines(
                List.of(new EffectApplication("minecraft:luck", EffectDurations.REGULAR_TICKS)), true);
        check(helper, lines.size() == 4, "each effect needs a name line and a description line");
        check(helper, lines.get(0).getString().contains(EffectDurations.format(EffectDurations.REGULAR_TICKS)),
                "tooltip did not show the effect time");
        check(helper, !lines.get(2).getString().contains("("), "shitatsuzumi must not show a time");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shitatsuzumiIsAnInstantEffect(GameTestHelper helper) {
        check(helper, Shitatsuzumi.HEAL_AMOUNT == 8.0F, "shitatsuzumi heal amount changed");
        check(helper, Shitatsuzumi.ABSORPTION_TICKS == 400, "shitatsuzumi absorption duration changed");
        check(helper, Shitatsuzumi.ABSORPTION_AMPLIFIER == 1, "shitatsuzumi absorption amplifier changed");
        check(helper, ShitatsuzumiCooldown.COOLDOWN_TICKS == 900, "shitatsuzumi cooldown changed");
        check(helper, EffectDurations.FINE_TICKS > EffectDurations.REGULAR_TICKS
                && EffectDurations.SUPERB_TICKS > EffectDurations.FINE_TICKS, "quality must extend duration");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
