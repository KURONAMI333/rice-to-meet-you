package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.compat.Effects;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.event.P5EffectBehaviors;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** P5-6: 0.5 の甘味と茶で足した効果24の効き目。 */
@GameTestHolder("rice_to_meet_you")
public class P5EffectGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nigorikoshiBlocksKnockback(GameTestHelper helper) {
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        double base = plain.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.nigorikoshi(), 200));
        check(helper, eater.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) - base
                >= EffectRules.NIGORIKOSHI_KNOCKBACK_RESISTANCE - 1.0E-6,
                "nigorikoshi did not grant full knockback resistance");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void yakimochiStrengthensTamedPets(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        BlockPos playerAbs = helper.absolutePos(new BlockPos(1, 1, 1));
        eater.setPos(playerAbs.getX() + 0.5D, playerAbs.getY(), playerAbs.getZ() + 0.5D);
        Wolf wolf = helper.spawnWithNoFreeWill(EntityType.WOLF, new BlockPos(2, 1, 1));
        wolf.setTame(true);
        wolf.setOwnerUUID(eater.getUUID());
        eater.tickCount = 0;
        P5EffectBehaviors.guardPets(helper.getLevel(), eater);
        check(helper, !wolf.hasEffect(MobEffects.DAMAGE_BOOST), "a pet got strong without yakimochi");
        eater.addEffect(Effects.instance(ModMobEffects.yakimochi(), 200));
        P5EffectBehaviors.guardPets(helper.getLevel(), eater);
        check(helper, wolf.hasEffect(MobEffects.DAMAGE_BOOST), "yakimochi did not strengthen the tamed wolf");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void otoshidamaBringsVillagerGifts(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.otoshidama(), 200));
        P5EffectBehaviors.mirrorMapped(eater, eater.getEffect(Effects.effect(ModMobEffects.otoshidama())));
        check(helper, eater.hasEffect(MobEffects.HERO_OF_THE_VILLAGE),
                "otoshidama did not give the hero of the village effect");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tanabotaDropsExperienceOrbs(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        BlockPos abs = helper.absolutePos(new BlockPos(1, 1, 1));
        eater.setPos(abs.getX() + 0.5D, abs.getY(), abs.getZ() + 0.5D);
        eater.tickCount = 0;
        int before = orbsNear(helper, eater.position());
        P5EffectBehaviors.dropExperience(helper.getLevel(), eater);
        check(helper, orbsNear(helper, eater.position()) == before, "an orb fell without tanabota");
        eater.addEffect(Effects.instance(ModMobEffects.tanabota(), 200));
        P5EffectBehaviors.dropExperience(helper.getLevel(), eater);
        check(helper, orbsNear(helper, eater.position()) > before, "tanabota did not drop an orb");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mayokenStopsNaturalSpawns(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        Vec3 at = eater.position();
        check(helper, !P5EffectBehaviors.blocksNaturalSpawn(eater, at, MobSpawnType.NATURAL),
                "a plain player blocked spawns");
        eater.addEffect(Effects.instance(ModMobEffects.mayoken(), 200));
        check(helper, P5EffectBehaviors.blocksNaturalSpawn(eater, at, MobSpawnType.NATURAL),
                "mayoken did not block a natural spawn");
        check(helper, P5EffectBehaviors.blocksNaturalSpawn(eater, at, MobSpawnType.CHUNK_GENERATION),
                "mayoken did not block a chunk generation spawn");
        check(helper, !P5EffectBehaviors.blocksNaturalSpawn(eater, at, MobSpawnType.SPAWNER),
                "mayoken blocked a spawner");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mitarashiHealsInWater(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.setHealth(10.0F);
        eater.addEffect(Effects.instance(ModMobEffects.mitarashi(), 200));
        eater.tickCount = 0;
        P5EffectBehaviors.healInWater(eater, false);
        check(helper, eater.getHealth() == 10.0F, "mitarashi healed outside water");
        P5EffectBehaviors.healInWater(eater, true);
        check(helper, eater.getHealth() > 10.0F, "mitarashi did not heal in water");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kinakoPacifiesPiglins(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        Piglin piglin = helper.spawnWithNoFreeWill(EntityType.PIGLIN, new BlockPos(2, 1, 1));
        check(helper, !P5EffectBehaviors.blocksPiglinTarget(piglin, eater), "a plain player pacified a piglin");
        eater.addEffect(Effects.instance(ModMobEffects.kinako(), 200));
        check(helper, P5EffectBehaviors.blocksPiglinTarget(piglin, eater), "kinako did not pacify the piglin");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void amatouPacifiesBees(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        Bee bee = helper.spawnWithNoFreeWill(EntityType.BEE, new BlockPos(2, 1, 1));
        check(helper, !P5EffectBehaviors.blocksBeeAnger(bee, eater), "a plain player pacified a bee");
        eater.addEffect(Effects.instance(ModMobEffects.amatou(), 200));
        check(helper, P5EffectBehaviors.blocksBeeAnger(bee, eater), "amatou did not pacify the bee");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nekoNoKobutsuDrawsCats(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        BlockPos eaterAbs = helper.absolutePos(new BlockPos(1, 1, 1));
        eater.setPos(eaterAbs.getX() + 0.5D, eaterAbs.getY(), eaterAbs.getZ() + 0.5D);
        eater.tickCount = 0;
        for (int x = 0; x <= 2; x++) {
            for (int z = 0; z <= 2; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE.defaultBlockState());
            }
        }
        Cat cat = helper.spawnWithNoFreeWill(EntityType.CAT, new BlockPos(2, 1, 2));
        check(helper, cat.getNavigation().getPath() == null, "the cat walked over without neko no kobutsu");
        eater.addEffect(Effects.instance(ModMobEffects.nekoNoKobutsu(), 200));
        helper.runAfterDelay(2, () -> {
            eater.tickCount = 0;
            P5EffectBehaviors.attractCats(helper.getLevel(), eater);
            check(helper, cat.getNavigation().getPath() != null, "neko no kobutsu did not draw the cat near");
            helper.succeed();
        });
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void haruNoKaoriGrowsCrops(GameTestHelper helper) {
        check(helper, P5EffectBehaviors.fasterCropAge(2, 7) == 3, "haru no kaori did not add a growth stage");
        check(helper, P5EffectBehaviors.fasterCropAge(7, 7) == 7, "haru no kaori grew a mature crop");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void doraMakesMobsGlow(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        BlockPos abs = helper.absolutePos(new BlockPos(1, 1, 1));
        eater.setPos(abs.getX() + 0.5D, abs.getY(), abs.getZ() + 0.5D);
        eater.tickCount = 0;
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 1, 1));
        P5EffectBehaviors.glowNearbyMobs(helper.getLevel(), eater);
        check(helper, !zombie.hasEffect(MobEffects.GLOWING), "a mob glowed without dora");
        eater.addEffect(Effects.instance(ModMobEffects.dora(), 200));
        P5EffectBehaviors.glowNearbyMobs(helper.getLevel(), eater);
        check(helper, zombie.hasEffect(MobEffects.GLOWING), "dora did not make the mob glow");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kiinPutsOutFireAndEasesLava(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.setRemainingFireTicks(100);
        P5EffectBehaviors.extinguishFire(eater);
        check(helper, eater.isOnFire(), "fire went out without kiin");
        eater.addEffect(Effects.instance(ModMobEffects.kiin(), 200));
        P5EffectBehaviors.mirrorMapped(eater, eater.getEffect(Effects.effect(ModMobEffects.kiin())));
        P5EffectBehaviors.extinguishFire(eater);
        check(helper, !eater.isOnFire(), "kiin did not put the fire out");
        check(helper, eater.hasEffect(MobEffects.FIRE_RESISTANCE), "kiin did not grant fire resistance");
        check(helper, P5EffectBehaviors.lavaDamage(10.0F) == 10.0F * EffectRules.KIIN_LAVA_MULTIPLIER,
                "kiin did not reduce the lava damage");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
        public static void purupuuBouncesAndCancelsFallDamage(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.purupuu(), 200));
        LivingFallEvent cancelled = new LivingFallEvent(eater, 10.0F, 1.0F);
        MinecraftForge.EVENT_BUS.post(cancelled);
        check(helper, Math.abs(cancelled.getDamageMultiplier()) < 1.0E-6F,
                "purupuu did not cancel fall damage");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        LivingFallEvent control = new LivingFallEvent(plain, 10.0F, 1.0F);
        MinecraftForge.EVENT_BUS.post(control);
        check(helper, Math.abs(control.getDamageMultiplier() - 1.0F) < 1.0E-6F,
                "control fall damage changed");
        helper.succeed();
    }

    /** ぷるぷるの豚は落ちて着地すると跳ね上がり、効果の無い豚は跳ねない（実際の落下と着地を通す）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3", timeoutTicks = 100)
    public static void purupuuMobBouncesOnLanding(GameTestHelper helper) {
        net.minecraft.world.entity.animal.Pig bouncy = helper.spawn(EntityType.PIG, new Vec3(0.5D, 7.0D, 0.5D));
        net.minecraft.world.entity.animal.Pig plain = helper.spawn(EntityType.PIG, new Vec3(2.5D, 7.0D, 2.5D));
        // 歩き回りの跳躍で比較が揺れないよう、行動目標を外して落下と着地の物理だけを残す。
        bouncy.goalSelector.getAvailableGoals().clear();
        plain.goalSelector.getAvailableGoals().clear();
        bouncy.addEffect(Effects.instance(ModMobEffects.purupuu(), 400));
        double[] peak = {0.0D, 0.0D, 0.0D};
        helper.onEachTick(() -> {
            peak[2] = Math.min(peak[2], bouncy.getDeltaMovement().y);
            peak[0] = Math.max(peak[0], bouncy.getDeltaMovement().y);
            peak[1] = Math.max(peak[1], plain.getDeltaMovement().y);
        });
        helper.runAfterDelay(60, () -> {
            // 跳ね返しは着地の速さ×PURUPUU_BOUNCE、観測はその tick の重力と空気抵抗を引いた後。
            check(helper, peak[2] < -EffectRules.PURUPUU_MIN_FALL_SPEED
                    && peak[0] >= (-peak[2] * EffectRules.PURUPUU_BOUNCE - 0.08D) * 0.98D - 1.0E-3D, "a purupuu pig did not bounce on landing (peak " + peak[0] + ", fastest fall " + peak[2] + ")");
            check(helper, peak[1] < 0.2D, "a plain pig bounced on landing (peak " + peak[1] + ")");
            helper.succeed();
        });
    }

    /** 写し元（キーン）だけが消されたら写し先の火炎耐性も消え、薬など長い火炎耐性は残る。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void mirroredVanillaEffectLeavesWithItsSource(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.kiin(), 200));
        check(helper, eater.hasEffect(MobEffects.FIRE_RESISTANCE), "kiin did not grant fire resistance");
        eater.removeEffect(Effects.effect(ModMobEffects.kiin()));

        ServerPlayer drinker = ForgeTestSupport.mockServerPlayerInLevel(helper);
        drinker.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 4000));
        drinker.addEffect(Effects.instance(ModMobEffects.kiin(), 200));
        drinker.removeEffect(Effects.effect(ModMobEffects.kiin()));

        helper.runAfterDelay(2, () -> {
            check(helper, !eater.hasEffect(MobEffects.FIRE_RESISTANCE), "fire resistance outlived kiin");
            check(helper, drinker.hasEffect(MobEffects.FIRE_RESISTANCE), "removing kiin took a potion's fire resistance");
            helper.succeed();
        });
    }

    /** removeAllEffects（ミルク・死亡・effect clear）で写し先除去が ConcurrentModificationException を起こさない。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void removeAllEffectsDoesNotThrowWithMirroredEffects(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.sakura(), 200));
        eater.addEffect(Effects.instance(ModMobEffects.otoshidama(), 200));
        eater.addEffect(Effects.instance(ModMobEffects.kiin(), 200));
        eater.addEffect(Effects.instance(ModMobEffects.nomuTenteki(), 200));
        eater.removeAllEffects();
        helper.runAfterDelay(1, () -> {
            check(helper, eater.getActiveEffects().isEmpty(), "active effects remained after removeAllEffects");
            helper.succeed();
        });
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void jinjuushokuBlocksStarvation(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        var starve = helper.getLevel().damageSources().starve();
        check(helper, !P5EffectBehaviors.blocksStarvation(eater, starve), "a plain player blocked starvation");
        eater.addEffect(Effects.instance(ModMobEffects.jinjuushoku(), 200));
        check(helper, P5EffectBehaviors.blocksStarvation(eater, starve), "jinjuushoku did not block starvation");
        check(helper, !P5EffectBehaviors.blocksStarvation(eater, helper.getLevel().damageSources().lava()),
                "jinjuushoku blocked lava damage");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void hitoyasumiHealsWhileRiding(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        BlockPos abs = helper.absolutePos(new BlockPos(1, 1, 1));
        Boat boat = new Boat(helper.getLevel(), abs.getX() + 0.5D, abs.getY(), abs.getZ() + 0.5D);
        helper.getLevel().addFreshEntity(boat);
        eater.setPos(boat.position());
        eater.startRiding(boat);
        eater.setHealth(10.0F);
        eater.tickCount = 0;
        P5EffectBehaviors.healWhileRiding(eater);
        check(helper, eater.getHealth() == 10.0F, "hitoyasumi healed without the effect");
        eater.addEffect(Effects.instance(ModMobEffects.hitoyasumi(), 200));
        P5EffectBehaviors.healWhileRiding(eater);
        check(helper, eater.getHealth() > 10.0F, "hitoyasumi did not heal while riding");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sakuraSlowsFalling(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.sakura(), 200));
        P5EffectBehaviors.mirrorMapped(eater, eater.getEffect(Effects.effect(ModMobEffects.sakura())));
        check(helper, eater.hasEffect(MobEffects.SLOW_FALLING), "sakura did not give slow falling");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void asagaoSpeedsClimbing(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        helper.setBlock(new BlockPos(1, 2, 1), Blocks.LADDER.defaultBlockState());
        BlockPos abs = helper.absolutePos(new BlockPos(1, 2, 1));
        eater.setPos(abs.getX() + 0.5D, abs.getY(), abs.getZ() + 0.5D);
        eater.setJumping(true);
        double plain = eater.handleRelativeFrictionAndCalculateMovement(Vec3.ZERO, 0.6F).y;
        eater.setPos(abs.getX() + 0.5D, abs.getY(), abs.getZ() + 0.5D);
        eater.setDeltaMovement(Vec3.ZERO);
        eater.addEffect(Effects.instance(ModMobEffects.asagao(), 200));
        double faster = eater.handleRelativeFrictionAndCalculateMovement(Vec3.ZERO, 0.6F).y;
        check(helper, plain > 0.0D, "the player did not climb the ladder at all: " + plain);
        check(helper, faster > plain * 1.5D, "asagao did not speed up climbing: " + plain + " -> " + faster);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void momijigariDoublesAnimalDrops(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        Cow cow = helper.spawnWithNoFreeWill(EntityType.COW, new BlockPos(2, 1, 1));
        BlockPos abs = helper.absolutePos(new BlockPos(2, 1, 1));
        ItemEntity drop = new ItemEntity(helper.getLevel(), abs.getX() + 0.5D, abs.getY() + 0.5D,
                abs.getZ() + 0.5D, new ItemStack(Items.LEATHER));
        List<ItemEntity> drops = new ArrayList<>();
        drops.add(drop);
        P5EffectBehaviors.duplicateAnimalDrops(helper.getLevel(), eater, cow, drops);
        check(helper, drops.size() == 1, "drops doubled without momijigari");
        eater.addEffect(Effects.instance(ModMobEffects.momijigari(), 200));
        P5EffectBehaviors.duplicateAnimalDrops(helper.getLevel(), eater, cow, drops);
        check(helper, drops.size() == 2, "momijigari did not double the animal drops");
        Zombie monster = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 2));
        List<ItemEntity> monsterDrops = new ArrayList<>();
        monsterDrops.add(drop);
        P5EffectBehaviors.duplicateAnimalDrops(helper.getLevel(), eater, monster, monsterDrops);
        check(helper, monsterDrops.size() == 1, "momijigari doubled a monster's drops");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tsubakiFloatsOnPowderSnow(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, !net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(eater),
                "a bare player already walks on powder snow");
        eater.addEffect(Effects.instance(ModMobEffects.tsubaki(), 200));
        check(helper, net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(eater),
                "tsubaki let the player sink into powder snow");
        eater.removeEffect(Effects.effect(ModMobEffects.tsubaki()));
        check(helper, !net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(eater),
                "tsubaki kept working after the effect ended");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nomuTentekiRegenerates(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(Effects.instance(ModMobEffects.nomuTenteki(), 200));
        P5EffectBehaviors.mirrorMapped(eater, eater.getEffect(Effects.effect(ModMobEffects.nomuTenteki())));
        check(helper, eater.hasEffect(MobEffects.REGENERATION), "nomu tenteki did not give regeneration");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void hottoSuruHalvesBadEffects(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.addEffect(new MobEffectInstance(MobEffects.POISON, 400));
        eater.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400));
        P5EffectBehaviors.halveBadEffects(eater);
        check(helper, eater.getEffect(MobEffects.POISON).getDuration() == 200,
                "hotto suru did not halve the bad effect");
        check(helper, eater.getEffect(MobEffects.REGENERATION).getDuration() == 400,
                "hotto suru shortened a good effect");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void haramochiSlowsHunger(GameTestHelper helper) {
        check(helper, P5EffectBehaviors.foodExhaustion(4.0F) == 4.0F * EffectRules.HARAMOCHI_EXHAUSTION_MULTIPLIER,
                "haramochi did not slow the exhaustion");
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.getFoodData().setExhaustion(4.0F);
        eater.tickCount = 0;
        P5EffectBehaviors.slowFood(eater);
        check(helper, eater.getFoodData().getExhaustionLevel() == 4.0F, "hunger drained without haramochi");
        eater.addEffect(Effects.instance(ModMobEffects.haramochi(), 200));
        P5EffectBehaviors.slowFood(eater);
        check(helper, eater.getFoodData().getExhaustionLevel() < 4.0F, "haramochi did not slow the hunger");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void meGaSaeruStopsPhantoms(GameTestHelper helper) {
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, P5EffectBehaviors.allowsPhantoms(eater), "a plain player stopped phantoms");
        eater.addEffect(Effects.instance(ModMobEffects.meGaSaeru(), 200));
        check(helper, !P5EffectBehaviors.allowsPhantoms(eater), "me ga saeru did not stop phantoms");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
        public static void isobeMinesAsFastUnderwater(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        BlockPos abs = helper.absolutePos(pos);
        helper.setBlock(pos, Blocks.WATER.defaultBlockState());
        helper.setBlock(pos.above(), Blocks.WATER.defaultBlockState());
        ServerPlayer eater = ForgeTestSupport.mockServerPlayerInLevel(helper);
        eater.moveTo(abs.getX() + 0.5D, abs.getY(), abs.getZ() + 0.5D);
        eater.baseTick();
        check(helper, eater.isEyeInFluid(FluidTags.WATER), "the miner is not underwater");
        eater.addEffect(Effects.instance(ModMobEffects.isobe(), 200));
        PlayerEvent.BreakSpeed bare = new PlayerEvent.BreakSpeed(eater,
                Blocks.STONE.defaultBlockState(), 0.2F, abs);
        MinecraftForge.EVENT_BUS.post(bare);
        check(helper, Math.abs(bare.getNewSpeed() - 1.0F) < 1.0E-6F,
                "isobe must make underwater mining exactly as fast as on land");
        ItemStack helmet = new ItemStack(Items.LEATHER_HELMET);
        helmet.enchant(Enchantments.AQUA_AFFINITY, 1);
        eater.setItemSlot(EquipmentSlot.HEAD, helmet);
        PlayerEvent.BreakSpeed enchanted = new PlayerEvent.BreakSpeed(eater,
                Blocks.STONE.defaultBlockState(), 1.0F, abs);
        MinecraftForge.EVENT_BUS.post(enchanted);
        // 1.21.1: (0.2 + 0.8 ADD) × (1 + 4 add_multiplied_total) = 5.0。エンチャントだけの 1.0 から ×5
        check(helper, Math.abs(enchanted.getNewSpeed() - 5.0F) < 1.0E-6F,
                "aqua affinity and isobe together must match the 1.21.1 value (5.0)");
        helper.succeed();
    }

    private static int orbsNear(GameTestHelper helper, Vec3 at) {
        return helper.getLevel().getEntitiesOfClass(ExperienceOrb.class,
                new net.minecraft.world.phys.AABB(at.x - 8.0D, at.y - 8.0D, at.z - 8.0D,
                        at.x + 8.0D, at.y + 8.0D, at.z + 8.0D)).size();
    }

    private static Holder<MobEffect> effect(GameTestHelper helper, String id) {
        var holder = BuiltInRegistries.MOB_EFFECT.getHolder(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.MOB_EFFECT, new ResourceLocation(id)));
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
