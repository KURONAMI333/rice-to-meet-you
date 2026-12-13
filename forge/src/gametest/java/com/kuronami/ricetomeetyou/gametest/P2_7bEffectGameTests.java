package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.compat.Effects;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.effect.EffectRules;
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
import net.minecraftforge.common.MinecraftForge;

import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.eventbus.api.Event;

/** P2-7b: 握り8品とネギトロ軍艦に決まった効果が付き、それぞれ「効く」ことを対照つきで見る。 */
@GameTestHolder("rice_to_meet_you")
public class P2_7bEffectGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void zukeKeepsOnlyDishEffectsAfterDeath(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "zuke_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.zuke())), "zuke nigiri did not give zuke");
        DishEffects.apply(dish(helper, "tuna_akami_nigiri", Quality.REGULAR), eater);
        eater.addEffect(new MobEffectInstance(MobEffects.POISON, 300));
        ServerPlayer revived = dieAndRespawn(helper, eater);
        check(helper, revived.hasEffect(Effects.effect(ModMobEffects.zuke())), "zuke was lost after death");
        check(helper, revived.hasEffect(Effects.effect(ModMobEffects.migration())), "another dish effect was lost after death");
        check(helper, !revived.hasEffect(MobEffects.POISON), "a vanilla effect survived death");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        DishEffects.apply(dish(helper, "tuna_akami_nigiri", Quality.REGULAR), plain);
        check(helper, plain.hasEffect(Effects.effect(ModMobEffects.migration())), "the control had no dish effect");
        ServerPlayer plainRevived = dieAndRespawn(helper, plain);
        check(helper, !plainRevived.hasEffect(Effects.effect(ModMobEffects.migration())),
                "dish effects were restored without zuke");
        helper.succeed();
    }

    /**
     * バニラのリスポーンと同じ順: 死ぬ → 古い体が remove(KILLED)（1.21.1 はここで効果が消える）→ 新しい体が restoreFrom（Clone）。
     * 1.20.1 の remove(KILLED) は効果を消さないため、消えるところだけ手で再現する。
     */
    private static ServerPlayer dieAndRespawn(GameTestHelper helper, ServerPlayer player) {
        player.getAbilities().invulnerable = false;
        player.hurt(player.damageSources().fellOutOfWorld(), 1000.0F);
        check(helper, player.isDeadOrDying(), "the player did not die");
        player.remove(net.minecraft.world.entity.Entity.RemovalReason.KILLED);
        player.removeAllEffects();
        ServerPlayer revived = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(),
                player.getGameProfile());
        revived.connection = player.connection;
        revived.restoreFrom(player, false);
        return revived;
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shusseDoublesPickedUpExperience(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "hamachi_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.shusse())), "hamachi nigiri did not give shusse");
        check(helper, pickUp(helper, eater, 5) == 10, "shusse did not double the picked up experience");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, pickUp(helper, plain, 5) == 5, "the control did not get the plain experience");
        helper.succeed();
    }

    /** バニラの拾う処理（修繕・残り数を含む）を通して、増えた経験値の量を返す。 */
    private static int pickUp(GameTestHelper helper, ServerPlayer player, int value) {
        player.takeXpDelay = 0;
        int before = player.totalExperience;
        ExperienceOrb orb = new ExperienceOrb(helper.getLevel(), player.getX(), player.getY(), player.getZ(), value);
        helper.getLevel().addFreshEntity(orb);
        orb.playerTouch(player);
        check(helper, orb.isRemoved(), "the orb was not used up by the pickup");
        return player.totalExperience - before;
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sujimeBlocksHungerAndPoison(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "shime_saba_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.sujime())), "shime saba nigiri did not give sujime");
        MobEffectEvent.Applicable poison = new MobEffectEvent.Applicable(eater,
                new MobEffectInstance(MobEffects.POISON, 100));
        MinecraftForge.EVENT_BUS.post(poison);
        check(helper, poison.getResult() == Event.Result.DENY,
                "sujime did not stop poison");
        MobEffectEvent.Applicable hunger = new MobEffectEvent.Applicable(eater,
                new MobEffectInstance(MobEffects.HUNGER, 100));
        MinecraftForge.EVENT_BUS.post(hunger);
        check(helper, hunger.getResult() == Event.Result.DENY,
                "sujime did not stop hunger");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        MobEffectEvent.Applicable allowed = new MobEffectEvent.Applicable(plain,
                new MobEffectInstance(MobEffects.POISON, 100));
        MinecraftForge.EVENT_BUS.post(allowed);
        check(helper, allowed.getResult() != Event.Result.DENY,
                "poison was blocked without sujime");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void hatsumonoSurvivesOneLethalBlow(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "katsuo_tataki_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.hatsumono())), "katsuo tataki did not give hatsumono");
        eater.getAbilities().invulnerable = false;
        // 出現直後の無敵時間を貫くダメージで、実際に体力を減らす経路を通す
        eater.setHealth(5.0F);
        eater.hurt(eater.damageSources().fellOutOfWorld(), 2.0F);
        check(helper, eater.getHealth() == 3.0F, "the first blow did not land: " + eater.getHealth());
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.hatsumono())), "a blow that does not kill used up hatsumono");
        eater.invulnerableTime = 0;
        eater.hurt(eater.damageSources().fellOutOfWorld(), 50.0F);
        check(helper, eater.getHealth() == 1.0F && !eater.isDeadOrDying(),
                "a lethal blow did not leave one health: " + eater.getHealth());
        check(helper, !eater.hasEffect(Effects.effect(ModMobEffects.hatsumono())), "hatsumono was not consumed");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        plain.getAbilities().invulnerable = false;
        plain.setHealth(5.0F);
        plain.hurt(plain.damageSources().fellOutOfWorld(), 50.0F);
        check(helper, plain.isDeadOrDying(), "the control survived a lethal blow without hatsumono");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shrimpNigiriGivesBountiful(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "shrimp_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.bountiful())), "shrimp nigiri did not give bountiful");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void squidNigiriGivesInk(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "squid_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.ink())), "squid nigiri did not give ink");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void aburiBoostsDamageOnlyWhileBurning(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "seared_salmon_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.aburi())), "seared salmon did not give aburi");
        eater.setRemainingFireTicks(100);
        float boosted = 4.0F * EffectRules.ABURI_DAMAGE_MULTIPLIER;
        check(helper, Math.abs(P2_7bBehaviors.amplifiedAttack(eater, 4.0F) - boosted) < 1.0E-6D,
                "burning did not boost attack damage");
        Monster target = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        LivingHurtEvent hot = new LivingHurtEvent(target, eater.damageSources().playerAttack(eater), 4.0F);
        MinecraftForge.EVENT_BUS.post(hot);
        check(helper, Math.abs(hot.getAmount() - boosted) < 1.0E-6D,
                "incoming damage was not amplified while burning: " + hot.getAmount());
        eater.clearFire();
        check(helper, P2_7bBehaviors.amplifiedAttack(eater, 4.0F) == 4.0F,
                "attack was boosted after the fire went out");
        LivingHurtEvent cold = new LivingHurtEvent(target, eater.damageSources().playerAttack(eater), 4.0F);
        MinecraftForge.EVENT_BUS.post(cold);
        check(helper, cold.getAmount() == 4.0F, "incoming damage was amplified after the fire went out");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        plain.setRemainingFireTicks(100);
        check(helper, P2_7bBehaviors.amplifiedAttack(plain, 4.0F) == 4.0F,
                "attack was boosted without aburi");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shimofuriRaisesMaxHealth(GameTestHelper helper) {
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        double base = plain.getAttributeValue(Attributes.MAX_HEALTH);
        ServerPlayer eater = eater(helper, "seared_wagyu_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.shimofuri())), "seared wagyu did not give shimofuri");
        check(helper, Math.abs(eater.getAttributeValue(Attributes.MAX_HEALTH)
                - (base + EffectRules.SHIMOFURI_MAX_HEALTH)) < 1.0E-6D,
                "shimofuri did not raise maximum health by six");
        check(helper, Math.abs(plain.getAttributeValue(Attributes.MAX_HEALTH) - base) < 1.0E-6D,
                "the control maximum health changed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void yakumiBlocksOneHarmfulEffect(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "negitoro_gunkan", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.yakumi())), "negitoro gunkan did not give yakumi");
        MobEffectEvent.Applicable blocked = new MobEffectEvent.Applicable(eater,
                new MobEffectInstance(MobEffects.POISON, 100));
        MinecraftForge.EVENT_BUS.post(blocked);
        check(helper, blocked.getResult() == Event.Result.DENY,
                "yakumi did not stop the first harmful effect");
        check(helper, !eater.hasEffect(Effects.effect(ModMobEffects.yakumi())), "yakumi was not consumed after one block");
        MobEffectEvent.Applicable second = new MobEffectEvent.Applicable(eater,
                new MobEffectInstance(MobEffects.POISON, 100));
        MinecraftForge.EVENT_BUS.post(second);
        check(helper, second.getResult() != Event.Result.DENY,
                "yakumi blocked more than one harmful effect");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        MobEffectEvent.Applicable allowed = new MobEffectEvent.Applicable(plain,
                new MobEffectInstance(MobEffects.POISON, 100));
        MinecraftForge.EVENT_BUS.post(allowed);
        check(helper, allowed.getResult() != Event.Result.DENY,
                "a harmful effect was blocked without yakumi");
        helper.succeed();
    }

    private static ServerPlayer eater(GameTestHelper helper, String path, Quality quality) {
        ServerPlayer player = ForgeTestSupport.mockServerPlayerInLevel(helper);
        DishEffects.apply(dish(helper, path, quality), player);
        return player;
    }

    private static ItemStack dish(GameTestHelper helper, String path, Quality quality) {
        Item item = BuiltInRegistries.ITEM.get(new ResourceLocation("rice_to_meet_you:" + path));
        ItemStack stack = new ItemStack(item);
        ModDataComponents.set(stack, ModDataComponents.QUALITY, new QualityData(quality));
        return stack;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
