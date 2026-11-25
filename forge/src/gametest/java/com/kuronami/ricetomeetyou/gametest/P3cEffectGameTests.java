package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.event.P3cEffectBehaviors;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraft.tags.FluidTags;

/** 0.3 の新しい効果13の効き目。 */
@GameTestHolder("rice_to_meet_you")
public class P3cEffectGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void yonakiSobaWorksOnlyAtNight(GameTestHelper helper) {
        ServerPlayer eater = fed(helper, "yonaki_soba");
        helper.getLevel().setDayTime(18000L);
        P3cEffectBehaviors.tickYonakiSoba(eater);
        check(helper, eater.hasEffect(MobEffects.NIGHT_VISION), "yonaki soba gave no night vision at night");
        check(helper, eater.hasEffect(MobEffects.MOVEMENT_SPEED), "yonaki soba gave no speed at night");
        eater.removeEffect(MobEffects.NIGHT_VISION);
        eater.removeEffect(MobEffects.MOVEMENT_SPEED);
        helper.getLevel().setDayTime(6000L);
        P3cEffectBehaviors.tickYonakiSoba(eater);
        check(helper, !eater.hasEffect(MobEffects.NIGHT_VISION), "yonaki soba worked during the day");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void omoriRaisesMiningSpeed(GameTestHelper helper) {
        ServerPlayer eater = fed(helper, "omori");
        check(helper, eater.hasEffect(MobEffects.DIG_SPEED), "omori did not raise mining speed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ajishuchuHidesWhileCrouching(GameTestHelper helper) {
        ServerPlayer eater = fed(helper, "ajishuchu");
        Monster monster = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        eater.setPos(monster.position().add(2.0D, 0.0D, 0.0D));
        eater.setPose(net.minecraft.world.entity.Pose.CROUCHING);
        check(helper, P3cEffectBehaviors.ajishuchuHides(eater, monster), "crouching did not hide the player");
        eater.setPose(net.minecraft.world.entity.Pose.STANDING);
        check(helper, !P3cEffectBehaviors.ajishuchuHides(eater, monster), "the player was hidden while standing");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mashimashiRaisesTheHungerLimit(GameTestHelper helper) {
        ServerPlayer eater = fed(helper, "mashimashi");
        check(helper, P3cEffectBehaviors.mashimashiFoodCap(eater) > 20, "mashimashi food cap is not above 20");
        // 溜まる: 満腹（20）でも食べられ、食べた分が 20 を超えて積もる。上限で止まる。
        eater.getFoodData().setFoodLevel(20);
        check(helper, eater.canEat(false), "a full mashimashi player could not eat");
        eater.getFoodData().eat(6, 0.5F);
        check(helper, eater.getFoodData().getFoodLevel() == 26, "mashimashi did not stack food above 20: "
                + eater.getFoodData().getFoodLevel());
        eater.getFoodData().eat(20, 0.5F);
        check(helper, eater.getFoodData().getFoodLevel() == EffectRules.MASHIMASHI_FOOD_CAP,
                "mashimashi food went past its cap");
        // 減らないのではない: 効果中も消耗すれば減る。
        eater.getFoodData().setSaturation(0.0F);
        eater.getFoodData().setExhaustion(4.1F);
        eater.getFoodData().tick(eater);
        check(helper, eater.getFoodData().getFoodLevel() == EffectRules.MASHIMASHI_FOOD_CAP - 1,
                "mashimashi froze the food level instead of letting it drop");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, P3cEffectBehaviors.mashimashiFoodCap(plain) == 20, "a plain player has an unusual cap");
        plain.getFoodData().setFoodLevel(18);
        plain.getFoodData().eat(6, 0.5F);
        check(helper, plain.getFoodData().getFoodLevel() == 20, "a plain player stacked food above 20");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tachiguiHalvesEatingTime(GameTestHelper helper) {
        ServerPlayer eater = fed(helper, "tachigui");
        check(helper, P3cEffectBehaviors.tachiguiUseDuration(eater, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD), 32) == 16,
                "tachigui did not halve the eating time");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, P3cEffectBehaviors.tachiguiUseDuration(plain, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD), 32) == 32,
                "a plain player ate at a different speed");
        check(helper, P3cEffectBehaviors.tachiguiUseDuration(eater,
                        new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOW), 72000) == 72000,
                "tachigui changed the use time of a non-food item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bakasuHidesFromDistantEnemies(GameTestHelper helper) {
        ServerPlayer eater = fed(helper, "bakasu");
        Monster monster = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        eater.setPos(monster.position().add(EffectRules.BAKASU_HIDE_DISTANCE + 2.0D, 0.0D, 0.0D));
        check(helper, P3cEffectBehaviors.bakasuHides(eater, monster), "a distant enemy still saw the player");
        eater.setPos(monster.position().add(2.0D, 0.0D, 0.0D));
        check(helper, !P3cEffectBehaviors.bakasuHides(eater, monster), "a nearby enemy was fooled");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tsukimiGivesNightVisionAtNight(GameTestHelper helper) {
        ServerPlayer eater = fed(helper, "tsukimi");
        helper.getLevel().setDayTime(18000L);
        P3cEffectBehaviors.tickTsukimi(eater);
        check(helper, eater.hasEffect(MobEffects.NIGHT_VISION), "tsukimi gave no night vision");
        check(helper, P3cEffectBehaviors.tsukimiAmplifier(helper.getLevel()) >= 0,
                "a moon phase has no strength");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wakameExtendsBreathUnderwater(GameTestHelper helper) {
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        ServerPlayer eater = fed(helper, "wakame");
        int zeroed = 0;
        int plainZeroed = 0;
        for (int i = 0; i < 200; i++) {
            net.minecraftforge.event.entity.living.LivingBreatheEvent event =
                    new net.minecraftforge.event.entity.living.LivingBreatheEvent(eater, false, 1, 0);
            com.kuronami.ricetomeetyou.event.EffectEvents.onLivingBreathe(event);
            if (event.getConsumeAirAmount() == 0) {
                zeroed++;
            }
            net.minecraftforge.event.entity.living.LivingBreatheEvent control =
                    new net.minecraftforge.event.entity.living.LivingBreatheEvent(plain, false, 1, 0);
            com.kuronami.ricetomeetyou.event.EffectEvents.onLivingBreathe(control);
            if (control.getConsumeAirAmount() == 0) {
                plainZeroed++;
            }
        }
        check(helper, zeroed > 0, "wakame did not save air");
        check(helper, plainZeroed == 0, "a plain player saved air");
        check(helper, EffectRules.WAKAME_OXYGEN_BONUS > 0.0D,
                "wakame breath bonus is not configured");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikiMakesYouSprintFast(GameTestHelper helper) {
        ServerPlayer eater = fed(helper, "iki");
        check(helper, eater.hasEffect(MobEffects.MOVEMENT_SPEED), "iki gave no speed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void yuagariRegeneratesHealth(GameTestHelper helper) {
        ServerPlayer eater = fed(helper, "yuagari");
        check(helper, eater.hasEffect(MobEffects.REGENERATION), "yuagari gave no regeneration");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bukkakePutsOutFire(GameTestHelper helper) {
        ServerPlayer eater = fed(helper, "bukkake");
        check(helper, eater.hasEffect(MobEffects.FIRE_RESISTANCE), "bukkake gave no fire resistance");
        eater.setRemainingFireTicks(100);
        check(helper, eater.isOnFire(), "the test fire did not light");
        check(helper, P3cEffectBehaviors.bukkakeExtinguish(eater), "bukkake did not react to fire");
        check(helper, !eater.isOnFire(), "bukkake did not put the fire out");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        plain.setRemainingFireTicks(100);
        check(helper, !P3cEffectBehaviors.bukkakeExtinguish(plain), "fire went out without bukkake");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ushiNoChikaraKnocksEnemiesBack(GameTestHelper helper) {
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        double base = plain.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
        ServerPlayer eater = fed(helper, "ushi_no_chikara");
        check(helper, eater.getAttributeValue(Attributes.ATTACK_KNOCKBACK) > base,
                "ushi no chikara did not raise knockback");
        check(helper, Math.abs(eater.getAttributeValue(Attributes.ATTACK_KNOCKBACK) - base
                - EffectRules.USHI_KNOCKBACK) < 1.0E-6, "ushi no chikara gave the wrong knockback");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void chikuwaKeepsBreathNearTheSurface(GameTestHelper helper) {
        ServerPlayer eater = fed(helper, "chikuwa");
        BlockPos water = new BlockPos(1, 1, 1);
        helper.setBlock(water, Blocks.WATER.defaultBlockState());
        BlockPos absolute = helper.absolutePos(water);
        eater.setPos(absolute.getX() + 0.5D, absolute.getY() + 0.5D, absolute.getZ() + 0.5D);
        check(helper, eater.level().getFluidState(eater.blockPosition()).is(net.minecraft.tags.FluidTags.WATER),
                "the test player is not in water");
        check(helper, P3cEffectBehaviors.chikuwaBreathes(eater), "chikuwa did not work near the surface");
        eater.setAirSupply(10);
        P3cEffectBehaviors.tickChikuwa(eater);
        check(helper, eater.getAirSupply() == eater.getMaxAirSupply(), "chikuwa did not refill the air");
        eater.setPos(absolute.getX() + 0.5D, absolute.getY() - 20.0D, absolute.getZ() + 0.5D);
        check(helper, !P3cEffectBehaviors.chikuwaBreathes(eater), "chikuwa worked deep underwater");
        helper.succeed();
    }

    private static ServerPlayer fed(GameTestHelper helper, String effectId) {
        ServerPlayer player = ForgeTestSupport.mockServerPlayerInLevel(helper);
        var holder = BuiltInRegistries.MOB_EFFECT.getHolder(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.MOB_EFFECT, new ResourceLocation("rice_to_meet_you:" + effectId)));
        check(helper, holder.isPresent(), "effect is not registered: " + effectId);
        player.addEffect(new MobEffectInstance(holder.get().value(), 200));
        return player;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
