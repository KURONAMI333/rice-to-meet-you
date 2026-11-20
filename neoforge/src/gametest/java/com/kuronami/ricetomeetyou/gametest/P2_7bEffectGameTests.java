package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.event.P2_7bBehaviors;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** P2-7b: 握り8品とネギトロ軍艦に決まった効果が付き、それぞれ「効く」ことを対照つきで見る。 */
@GameTestHolder("rice_to_meet_you")
public class P2_7bEffectGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void zukeKeepsOnlyDishEffectsAfterDeath(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "zuke_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.zuke()), "zuke nigiri did not give zuke");
        eater.addEffect(new MobEffectInstance(MobEffects.POISON, 300));
        ServerPlayer revived = helper.makeMockServerPlayerInLevel();
        P2_7bBehaviors.restoreDishEffects(eater, revived);
        check(helper, revived.hasEffect(ModMobEffects.zuke()), "zuke was lost after death");
        check(helper, !revived.hasEffect(MobEffects.POISON), "a vanilla effect survived death");

        ServerPlayer plain = helper.makeMockServerPlayerInLevel();
        DishEffects.apply(dish(helper, "tuna_akami_nigiri", Quality.REGULAR), plain);
        check(helper, plain.hasEffect(ModMobEffects.migration()), "the control had no dish effect");
        ServerPlayer plainRevived = helper.makeMockServerPlayerInLevel();
        P2_7bBehaviors.restoreDishEffects(plain, plainRevived);
        check(helper, !plainRevived.hasEffect(ModMobEffects.migration()),
                "dish effects were restored without zuke");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shusseDoublesPickedUpExperience(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "hamachi_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.shusse()), "hamachi nigiri did not give shusse");
        int before = eater.totalExperience;
        ExperienceOrb orb = new ExperienceOrb(helper.getLevel(), 1.0D, 1.0D, 1.0D, 5);
        NeoForge.EVENT_BUS.post(new PlayerXpEvent.PickupXp(eater, orb));
        check(helper, eater.totalExperience - before == 10,
                "shusse did not double the picked up experience: " + (eater.totalExperience - before));

        ServerPlayer plain = helper.makeMockServerPlayerInLevel();
        int controlBefore = plain.totalExperience;
        ExperienceOrb control = new ExperienceOrb(helper.getLevel(), 1.0D, 1.0D, 1.0D, 5);
        PlayerXpEvent.PickupXp controlEvent = new PlayerXpEvent.PickupXp(plain, control);
        NeoForge.EVENT_BUS.post(controlEvent);
        check(helper, !controlEvent.isCanceled(), "the pickup was canceled without shusse");
        check(helper, plain.totalExperience - controlBefore == 0, "experience changed without shusse");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sujimeBlocksHungerAndPoison(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "shime_saba_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.sujime()), "shime saba nigiri did not give sujime");
        MobEffectEvent.Applicable poison = new MobEffectEvent.Applicable(eater,
                new MobEffectInstance(MobEffects.POISON, 100), null);
        NeoForge.EVENT_BUS.post(poison);
        check(helper, poison.getResult() == MobEffectEvent.Applicable.Result.DO_NOT_APPLY,
                "sujime did not stop poison");
        MobEffectEvent.Applicable hunger = new MobEffectEvent.Applicable(eater,
                new MobEffectInstance(MobEffects.HUNGER, 100), null);
        NeoForge.EVENT_BUS.post(hunger);
        check(helper, hunger.getResult() == MobEffectEvent.Applicable.Result.DO_NOT_APPLY,
                "sujime did not stop hunger");

        ServerPlayer plain = helper.makeMockServerPlayerInLevel();
        MobEffectEvent.Applicable allowed = new MobEffectEvent.Applicable(plain,
                new MobEffectInstance(MobEffects.POISON, 100), null);
        NeoForge.EVENT_BUS.post(allowed);
        check(helper, allowed.getResult() != MobEffectEvent.Applicable.Result.DO_NOT_APPLY,
                "poison was blocked without sujime");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void hatsumonoSurvivesOneLethalBlow(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "katsuo_tataki_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.hatsumono()), "katsuo tataki did not give hatsumono");
        eater.setHealth(5.0F);
        LivingIncomingDamageEvent lethal = new LivingIncomingDamageEvent(eater,
                new DamageContainer(eater.damageSources().generic(), 50.0F));
        NeoForge.EVENT_BUS.post(lethal);
        check(helper, Math.abs(lethal.getAmount() - 4.0F) < 1.0E-6D,
                "the lethal blow was not clamped: " + lethal.getAmount());
        eater.setHealth(5.0F - lethal.getAmount());
        check(helper, eater.getHealth() == 1.0F, "a lethal blow did not leave one health: " + eater.getHealth());
        check(helper, !eater.hasEffect(ModMobEffects.hatsumono()), "hatsumono was not consumed");

        ServerPlayer plain = helper.makeMockServerPlayerInLevel();
        check(helper, P2_7bBehaviors.clampLethalDamage(plain, 50.0F) == 50.0F,
                "damage was clamped without hatsumono");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shrimpNigiriGivesBountiful(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "shrimp_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.bountiful()), "shrimp nigiri did not give bountiful");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void squidNigiriGivesInk(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "squid_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.ink()), "squid nigiri did not give ink");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void aburiBoostsDamageOnlyWhileBurning(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "seared_salmon_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.aburi()), "seared salmon did not give aburi");
        eater.setRemainingFireTicks(100);
        check(helper, Math.abs(P2_7bBehaviors.amplifiedAttack(eater, 4.0F) - 6.0F) < 1.0E-6D,
                "burning did not boost attack damage");
        Monster target = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        LivingIncomingDamageEvent hot = new LivingIncomingDamageEvent(target,
                new DamageContainer(eater.damageSources().playerAttack(eater), 4.0F));
        NeoForge.EVENT_BUS.post(hot);
        check(helper, Math.abs(hot.getAmount() - 6.0F) < 1.0E-6D,
                "incoming damage was not amplified while burning: " + hot.getAmount());
        eater.clearFire();
        check(helper, P2_7bBehaviors.amplifiedAttack(eater, 4.0F) == 4.0F,
                "attack was boosted after the fire went out");
        LivingIncomingDamageEvent cold = new LivingIncomingDamageEvent(target,
                new DamageContainer(eater.damageSources().playerAttack(eater), 4.0F));
        NeoForge.EVENT_BUS.post(cold);
        check(helper, cold.getAmount() == 4.0F, "incoming damage was amplified after the fire went out");
        ServerPlayer plain = helper.makeMockServerPlayerInLevel();
        plain.setRemainingFireTicks(100);
        check(helper, P2_7bBehaviors.amplifiedAttack(plain, 4.0F) == 4.0F,
                "attack was boosted without aburi");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shimofuriRaisesMaxHealth(GameTestHelper helper) {
        ServerPlayer plain = helper.makeMockServerPlayerInLevel();
        double base = plain.getAttributeValue(Attributes.MAX_HEALTH);
        ServerPlayer eater = eater(helper, "seared_wagyu_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.shimofuri()), "seared wagyu did not give shimofuri");
        check(helper, Math.abs(eater.getAttributeValue(Attributes.MAX_HEALTH) - (base + 8.0D)) < 1.0E-6D,
                "shimofuri did not raise maximum health by eight");
        check(helper, Math.abs(plain.getAttributeValue(Attributes.MAX_HEALTH) - base) < 1.0E-6D,
                "the control maximum health changed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void yakumiBlocksOneHarmfulEffect(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "negitoro_gunkan", Quality.REGULAR);
        check(helper, eater.hasEffect(ModMobEffects.yakumi()), "negitoro gunkan did not give yakumi");
        MobEffectEvent.Applicable blocked = new MobEffectEvent.Applicable(eater,
                new MobEffectInstance(MobEffects.POISON, 100), null);
        NeoForge.EVENT_BUS.post(blocked);
        check(helper, blocked.getResult() == MobEffectEvent.Applicable.Result.DO_NOT_APPLY,
                "yakumi did not stop the first harmful effect");
        check(helper, !eater.hasEffect(ModMobEffects.yakumi()), "yakumi was not consumed after one block");
        MobEffectEvent.Applicable second = new MobEffectEvent.Applicable(eater,
                new MobEffectInstance(MobEffects.POISON, 100), null);
        NeoForge.EVENT_BUS.post(second);
        check(helper, second.getResult() != MobEffectEvent.Applicable.Result.DO_NOT_APPLY,
                "yakumi blocked more than one harmful effect");

        ServerPlayer plain = helper.makeMockServerPlayerInLevel();
        MobEffectEvent.Applicable allowed = new MobEffectEvent.Applicable(plain,
                new MobEffectInstance(MobEffects.POISON, 100), null);
        NeoForge.EVENT_BUS.post(allowed);
        check(helper, allowed.getResult() != MobEffectEvent.Applicable.Result.DO_NOT_APPLY,
                "a harmful effect was blocked without yakumi");
        helper.succeed();
    }

    private static ServerPlayer eater(GameTestHelper helper, String path, Quality quality) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        DishEffects.apply(dish(helper, path, quality), player);
        return player;
    }

    private static ItemStack dish(GameTestHelper helper, String path, Quality quality) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse("rice_to_meet_you:" + path));
        ItemStack stack = new ItemStack(item);
        stack.set(ModDataComponents.QUALITY, new QualityData(quality));
        return stack;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
