package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.compat.Effects;
import com.kuronami.ricetomeetyou.dish.EffectApplication;
import com.kuronami.ricetomeetyou.effect.DishEffects;
import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.effect.EffectIds;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.event.P4fEffectBehaviors;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** 0.4 の新しい効果24の効き目。 */
@GameTestHolder("rice_to_meet_you")
public class P4fEffectGameTests {

    private static final java.util.UUID DOKYOU_MODIFIER = java.util.UUID.nameUUIDFromBytes(
            "rice_to_meet_you:dokyou_attack".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private static final java.util.UUID TOUFU_BLOCK_MODIFIER = java.util.UUID.nameUUIDFromBytes(
            "rice_to_meet_you:toufu_block_range".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private static final java.util.UUID TOUFU_ENTITY_MODIFIER = java.util.UUID.nameUUIDFromBytes(
            "rice_to_meet_you:toufu_entity_range".getBytes(java.nio.charset.StandardCharsets.UTF_8));

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kuidaoreAllowsEatingWhenFull(GameTestHelper helper) {
        Player eater = helper.makeMockSurvivalPlayer();
        eater.getFoodData().setFoodLevel(20);
        check(helper, !eater.canEat(false), "a full plain player could eat");
        eater.addEffect(Effects.instance(ModMobEffects.kuidaore(), 200));
        check(helper, eater.canEat(false), "kuidaore did not allow eating when full");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void karakuchiSetsTheAttackedOnFire(GameTestHelper helper) {
        ServerPlayer attacker = ForgeTestSupport.mockServerPlayerInLevel(helper);
        Zombie victim = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 1));
        P4fEffectBehaviors.setAttackerOnFire(attacker, victim);
        check(helper, !victim.isOnFire(), "fire started without karakuchi");
        attacker.addEffect(Effects.instance(ModMobEffects.karakuchi(), 200));
        P4fEffectBehaviors.setAttackerOnFire(attacker, victim);
        check(helper, victim.isOnFire(), "karakuchi did not set the attacked on fire");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tsukunePullsExperienceOrbs(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        BlockPos eaterAbs = helper.absolutePos(new BlockPos(0, 1, 0));
        eater.setPos(eaterAbs.getX() + 0.5D, eaterAbs.getY(), eaterAbs.getZ() + 0.5D);
        eater.tickCount = 0;
        BlockPos abs = helper.absolutePos(new BlockPos(2, 1, 1));
        ExperienceOrb orb = new ExperienceOrb(helper.getLevel(),
                abs.getX() + 0.5D, abs.getY() + 0.5D, abs.getZ() + 0.5D, 1);
        helper.getLevel().addFreshEntity(orb);
        Vec3 before = orb.getDeltaMovement();
        P4fEffectBehaviors.pullExperience(helper.getLevel(), eater);
        check(helper, orb.getDeltaMovement().equals(before),
                "an orb moved without tsukune");
        eater.addEffect(Effects.instance(ModMobEffects.tsukune(), 200));
        P4fEffectBehaviors.pullExperience(helper.getLevel(), eater);
        check(helper, !orb.getDeltaMovement().equals(before),
                "tsukune did not pull the experience orb");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void torikawaAndKoromoRaiseArmor(GameTestHelper helper) {
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        double base = plain.getAttributeValue(Attributes.ARMOR);
        ServerPlayer torikawa = ForgeTestSupport.mockServerPlayerInLevel(helper);
        torikawa.addEffect(Effects.instance(ModMobEffects.torikawa(), 200));
        check(helper, Math.abs(torikawa.getAttributeValue(Attributes.ARMOR) - base
                - EffectRules.TORIKAWA_ARMOR) < 1.0E-6, "torikawa gave the wrong armor");
        ServerPlayer koromo = ForgeTestSupport.mockServerPlayerInLevel(helper);
        koromo.addEffect(Effects.instance(ModMobEffects.koromo(), 200));
        check(helper, Math.abs(koromo.getAttributeValue(Attributes.ARMOR) - base
                - EffectRules.KOROMO_ARMOR) < 1.0E-6, "koromo gave the wrong armor");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void rebaRemovesWeaknessAndBlocksIt(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400));
        eater.addEffect(Effects.instance(ModMobEffects.reba(), 200));
        P4fEffectBehaviors.clearWeakness(eater);
        check(helper, !eater.hasEffect(MobEffects.WEAKNESS), "reba did not remove the weakness");
        check(helper, P4fEffectBehaviors.blocksWeakness(eater, MobEffects.WEAKNESS),
                "reba did not block a new weakness");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, !P4fEffectBehaviors.blocksWeakness(plain, MobEffects.WEAKNESS),
                "weakness was blocked without reba");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void haneruJumpsHigher(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.haneru(), 200));
        P4fEffectBehaviors.mirrorMapped(eater, eater.getEffect(Effects.effect(ModMobEffects.haneru())));
        MobEffectInstance jump = eater.getEffect(MobEffects.JUMP);
        check(helper, jump != null, "haneru gave no jump boost");
        check(helper, jump.getAmplifier() == 1, "haneru gave the wrong jump strength: " + jump.getAmplifier());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sunagimoDigsSoftGroundFaster(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.sunagimo(), 200));
        check(helper, P4fEffectBehaviors.miningSpeed(eater, Blocks.SAND.defaultBlockState(), 1.0F)
                == EffectRules.SUNAGIMO_SPEED_MULTIPLIER, "sunagimo did not speed up sand");
        check(helper, P4fEffectBehaviors.miningSpeed(eater, Blocks.GRAVEL.defaultBlockState(), 1.0F)
                == EffectRules.SUNAGIMO_SPEED_MULTIPLIER, "sunagimo did not speed up gravel");
        check(helper, P4fEffectBehaviors.miningSpeed(eater, Blocks.STONE.defaultBlockState(), 1.0F) == 1.0F,
                "sunagimo sped up stone");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, P4fEffectBehaviors.miningSpeed(plain, Blocks.SAND.defaultBlockState(), 1.0F) == 1.0F,
                "sand was fast without sunagimo");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void dokyouRaisesAttackWhenHurt(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.dokyou(), 200));
        eater.setHealth(eater.getMaxHealth() * 0.75F);
        P4fEffectBehaviors.tickAttributes(eater);
        var light = eater.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(DOKYOU_MODIFIER);
        check(helper, light != null, "dokyou did not raise the attack when hurt");
        eater.setHealth(eater.getMaxHealth() * 0.2F);
        P4fEffectBehaviors.tickAttributes(eater);
        var heavy = eater.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(DOKYOU_MODIFIER);
        check(helper, heavy != null && heavy.getAmount() > light.getAmount(),
                "dokyou did not grow as health fell");
        eater.setHealth(eater.getMaxHealth());
        P4fEffectBehaviors.tickAttributes(eater);
        check(helper, eater.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(DOKYOU_MODIFIER) == null,
                "dokyou kept the attack bonus at full health");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sabaYomuDodgesHits(GameTestHelper helper) {
        check(helper, P4fEffectBehaviors.dodges(0.0D), "the dodge roll never dodged");
        check(helper, !P4fEffectBehaviors.dodges(1.0D), "the dodge roll always dodged");
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.sabaYomu(), 200));
        check(helper, P4fEffectBehaviors.dodgesHit(eater, 0.0D), "saba yomu did not dodge the hit");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, !P4fEffectBehaviors.dodgesHit(plain, 0.0D), "a plain player dodged the hit");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shitagakawaruAndEhouAndGudakusanMirrorTheirEffects(GameTestHelper helper) {
        ServerPlayer merchant = ForgeTestSupport.mockServerPlayerInLevel(helper);
        merchant.addEffect(Effects.instance(ModMobEffects.shitagakawaru(), 200));
        P4fEffectBehaviors.mirrorMapped(merchant, merchant.getEffect(Effects.effect(ModMobEffects.shitagakawaru())));
        check(helper, merchant.hasEffect(MobEffects.HERO_OF_THE_VILLAGE), "shitagakawaru gave no hero of the village");

        ServerPlayer lucky = ForgeTestSupport.mockServerPlayerInLevel(helper);
        lucky.addEffect(Effects.instance(ModMobEffects.ehou(), 200));
        P4fEffectBehaviors.mirrorMapped(lucky, lucky.getEffect(Effects.effect(ModMobEffects.ehou())));
        check(helper, lucky.hasEffect(MobEffects.LUCK), "ehou gave no luck");

        ServerPlayer full = ForgeTestSupport.mockServerPlayerInLevel(helper);
        full.getFoodData().setFoodLevel(2);
        full.getFoodData().setSaturation(0.0F);
        DishEffects.onEaten(full, Quality.REGULAR, List.of(new EffectApplication(EffectIds.GUDAKUSAN, 200)));
        check(helper, full.getFoodData().getFoodLevel() == 20 && full.getFoodData().getSaturationLevel() > 10.0F,
                "gudakusan did not fill the hunger and saturation");
        check(helper, !full.hasEffect(MobEffects.SATURATION), "gudakusan left a lasting saturation effect");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void teppanHalvesOneBigHit(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.teppan(), 200));
        float softened = P4fEffectBehaviors.softenHit(eater, 10.0F);
        check(helper, Math.abs(softened - 10.0F * EffectRules.TEPPAN_DAMAGE_MULTIPLIER) < 1.0E-4F,
                "teppan did not halve the hit: " + softened);
        check(helper, !eater.hasEffect(Effects.effect(ModMobEffects.teppan())), "teppan was not used up");
        check(helper, P4fEffectBehaviors.softenHit(eater, 10.0F) == 10.0F,
                "teppan softened a second hit");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, P4fEffectBehaviors.softenHit(plain, 10.0F) == 10.0F,
                "a plain player softened the hit");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kakiatsumeruPullsItems(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        BlockPos eaterAbs = helper.absolutePos(new BlockPos(0, 1, 0));
        eater.setPos(eaterAbs.getX() + 0.5D, eaterAbs.getY(), eaterAbs.getZ() + 0.5D);
        eater.tickCount = 0;
        BlockPos abs = helper.absolutePos(new BlockPos(2, 1, 1));
        ItemEntity item = new ItemEntity(helper.getLevel(),
                abs.getX() + 0.5D, abs.getY() + 0.5D, abs.getZ() + 0.5D, new ItemStack(Items.STONE));
        helper.getLevel().addFreshEntity(item);
        Vec3 before = item.getDeltaMovement();
        P4fEffectBehaviors.pullItems(helper.getLevel(), eater);
        check(helper, item.getDeltaMovement().equals(before), "an item moved without kakiatsumeru");
        eater.addEffect(Effects.instance(ModMobEffects.kakiatsumeru(), 200));
        P4fEffectBehaviors.pullItems(helper.getLevel(), eater);
        check(helper, !item.getDeltaMovement().equals(before), "kakiatsumeru did not pull the item");
        ServerPlayer other = ForgeTestSupport.mockServerPlayerInLevel(helper);
        ItemEntity dropped = new ItemEntity(helper.getLevel(),
                abs.getX() + 0.5D, abs.getY() + 0.5D, abs.getZ() + 0.5D, new ItemStack(Items.STONE));
        dropped.setThrower(other.getUUID());
        helper.getLevel().addFreshEntity(dropped);
        Vec3 droppedBefore = dropped.getDeltaMovement();
        P4fEffectBehaviors.pullItems(helper.getLevel(), eater);
        check(helper, dropped.getDeltaMovement().equals(droppedBefore),
                "kakiatsumeru pulled an item another player dropped");
        ItemEntity deathDrop = new ItemEntity(helper.getLevel(),
                abs.getX() + 0.5D, abs.getY() + 0.5D, abs.getZ() + 0.5D, new ItemStack(Items.STONE));
        P4fEffectBehaviors.markDeathDrop(deathDrop, other);
        helper.getLevel().addFreshEntity(deathDrop);
        Vec3 deathBefore = deathDrop.getDeltaMovement();
        P4fEffectBehaviors.pullItems(helper.getLevel(), eater);
        check(helper, deathDrop.getDeltaMovement().equals(deathBefore),
                "kakiatsumeru pulled another player's death drop");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void gendanExtendsStrengthAfterAKill(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.gendan(), 200));
        eater.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 1));
        P4fEffectBehaviors.extendStrength(eater);
        MobEffectInstance boost = eater.getEffect(MobEffects.DAMAGE_BOOST);
        check(helper, boost.getDuration() == 100 + EffectRules.GENDAN_EXTEND_TICKS,
                "gendan extended the strength for the wrong time: " + boost.getDuration());
        check(helper, boost.getAmplifier() == 1, "gendan changed the strength level");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        plain.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 1));
        P4fEffectBehaviors.extendStrength(plain);
        check(helper, plain.getEffect(MobEffects.DAMAGE_BOOST).getDuration() == 100,
                "strength was extended without gendan");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void makuFreezesWaterUnderfoot(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.maku(), 200));
        BlockPos water = new BlockPos(1, 1, 1);
        BlockPos slab = new BlockPos(0, 1, 1);
        helper.setBlock(water, Blocks.WATER.defaultBlockState());
        helper.setBlock(slab, Blocks.OAK_SLAB.defaultBlockState()
                .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, true));
        BlockPos abs = helper.absolutePos(water.above());
        eater.setPos(abs.getX() + 0.5D, abs.getY(), abs.getZ() + 0.5D);
        eater.setOnGround(false);
        P4fEffectBehaviors.freezeSurface(helper.getLevel(), eater);
        helper.assertBlockPresent(Blocks.WATER, water);
        eater.setOnGround(true);
        P4fEffectBehaviors.freezeSurface(helper.getLevel(), eater);
        helper.assertBlockPresent(Blocks.FROSTED_ICE, water);
        helper.assertBlockPresent(Blocks.OAK_SLAB, slab);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void umamiExtendsTheEffectTime(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        DishEffects.onEaten(eater, Quality.REGULAR,
                List.of(new EffectApplication(EffectIds.UPSTREAM, EffectDurations.REGULAR_TICKS)));
        check(helper, eater.getEffect(Effects.effect(effectOf(helper, EffectIds.UPSTREAM))).getDuration()
                == EffectDurations.REGULAR_TICKS, "the effect time changed without umami");
        ServerPlayer umami = ForgeTestSupport.mockServerPlayerInLevel(helper);
        umami.addEffect(Effects.instance(ModMobEffects.umami(), 200));
        DishEffects.onEaten(umami, Quality.REGULAR,
                List.of(new EffectApplication(EffectIds.UPSTREAM, EffectDurations.REGULAR_TICKS)));
        int extended = umami.getEffect(Effects.effect(effectOf(helper, EffectIds.UPSTREAM))).getDuration();
        check(helper, extended == Math.round(EffectDurations.REGULAR_TICKS * EffectRules.UMAMI_DURATION_MULTIPLIER),
                "umami did not extend the effect time: " + extended);
        check(helper, !umami.hasEffect(Effects.effect(ModMobEffects.umami())), "umami was not used up");
        ServerPlayer kombu = ForgeTestSupport.mockServerPlayerInLevel(helper);
        kombu.addEffect(Effects.instance(ModMobEffects.umami(), 200));
        DishEffects.onEaten(kombu, Quality.REGULAR,
                List.of(new EffectApplication(EffectIds.UMAMI, EffectDurations.REGULAR_TICKS)));
        check(helper, kombu.hasEffect(Effects.effect(ModMobEffects.umami())),
                "eating a kombu onigiri under umami removed the new umami");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void katsuoBushiRaisesAttack(GameTestHelper helper) {
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        double base = plain.getAttributeValue(Attributes.ATTACK_DAMAGE);
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.katsuoBushi(), 200));
        check(helper, Math.abs(eater.getAttributeValue(Attributes.ATTACK_DAMAGE) - base
                - EffectRules.KATSUO_BUSHI_ATTACK_DAMAGE) < 1.0E-6, "katsuo bushi gave the wrong attack bonus");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void koubashiiDrawsAnimalsNear(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        BlockPos eaterAbs = helper.absolutePos(new BlockPos(0, 1, 0));
        eater.setPos(eaterAbs.getX() + 0.5D, eaterAbs.getY(), eaterAbs.getZ() + 0.5D);
        eater.tickCount = 0;
        for (int x = 0; x <= 2; x++) {
            for (int z = 0; z <= 2; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE.defaultBlockState());
            }
        }
        Cow cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(2, 1, 2));
        check(helper, cow.getNavigation().getPath() == null, "the animal walked over without koubashii");
        eater.addEffect(Effects.instance(ModMobEffects.koubashii(), 200));
        helper.runAfterDelay(2, () -> {
            eater.tickCount = 0;
            P4fEffectBehaviors.attractAnimals(helper.getLevel(), eater);
            check(helper, cow.getNavigation().getPath() != null,
                    "koubashii did not draw the animal near: cow=" + cow.blockPosition()
                            + " eater=" + eater.blockPosition()
                            + " effect=" + eater.hasEffect(Effects.effect(ModMobEffects.koubashii()))
                            + " onGround=" + cow.onGround()
                            + " path=" + (cow.getNavigation().getPath() == null ? "null" : "set"));
            helper.succeed();
        });
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void toufuKenchikuExtendsTheReach(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.toufuKenchiku(), 200));
        P4fEffectBehaviors.tickAttributes(eater);
        check(helper, eater.getAttribute(net.minecraftforge.common.ForgeMod.BLOCK_REACH.get()).getModifier(TOUFU_BLOCK_MODIFIER) != null,
                "toufu kenchiku did not extend the block reach");
        check(helper, eater.getAttribute(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get()).getModifier(TOUFU_ENTITY_MODIFIER) != null,
                "toufu kenchiku did not extend the entity reach");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void oyakoRegeneratesTheEaterAndTameAnimals(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        BlockPos eaterAbs = helper.absolutePos(new BlockPos(1, 1, 1));
        eater.setPos(eaterAbs.getX() + 0.5D, eaterAbs.getY(), eaterAbs.getZ() + 0.5D);
        Wolf wolf = helper.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(2, 1, 1));
        wolf.setTame(true);
        DishEffects.onEaten(eater, Quality.REGULAR,
                List.of(new EffectApplication(EffectIds.OYAKO, EffectDurations.REGULAR_TICKS)));
        MobEffectInstance regen = eater.getEffect(MobEffects.REGENERATION);
        check(helper, regen != null, "oyako gave the eater no regeneration");
        check(helper, regen.getDuration() >= EffectRules.OYAKO_REGENERATION_TICKS,
                "oyako regenerated the eater for too short a time");
        check(helper, wolf.hasEffect(MobEffects.REGENERATION), "oyako did not regenerate the tamed wolf");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ishairazuClearsBadEffectsAndHeals(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
        eater.setHealth(10.0F);
        DishEffects.onEaten(eater, Quality.REGULAR,
                List.of(new EffectApplication(EffectIds.ISHAIRAZU, EffectDurations.REGULAR_TICKS)));
        check(helper, !eater.hasEffect(MobEffects.POISON), "ishairazu did not clear the poison");
        check(helper, Math.abs(eater.getHealth() - (10.0F + EffectRules.ISHAIRAZU_HEAL)) < 1.0E-4F,
                "ishairazu healed the wrong amount: " + eater.getHealth());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bubuzukePushesMonstersAway(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.tickCount = 0;
        eater.setPos(helper.absolutePos(new BlockPos(1, 1, 1)).getX() + 0.5D,
                helper.absolutePos(new BlockPos(1, 1, 1)).getY() + 0.5D,
                helper.absolutePos(new BlockPos(1, 1, 1)).getZ() + 0.5D);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 1));
        P4fEffectBehaviors.pushMonsters(helper.getLevel(), eater);
        check(helper, zombie.getDeltaMovement().horizontalDistanceSqr() == 0.0D,
                "the monster was pushed without bubuzuke");
        eater.addEffect(Effects.instance(ModMobEffects.bubuzuke(), 200));
        P4fEffectBehaviors.pushMonsters(helper.getLevel(), eater);
        check(helper, zombie.getDeltaMovement().horizontalDistanceSqr() > 0.0D,
                "bubuzuke did not push the monster away");
        helper.succeed();
    }

    private static Holder<MobEffect> effectOf(GameTestHelper helper, String effectId) {
        var holder = BuiltInRegistries.MOB_EFFECT.getHolder(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.MOB_EFFECT, new ResourceLocation(effectId)));
        if (holder.isEmpty()) {
            helper.fail("effect is not registered: " + effectId);
        }
        return holder.get();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
