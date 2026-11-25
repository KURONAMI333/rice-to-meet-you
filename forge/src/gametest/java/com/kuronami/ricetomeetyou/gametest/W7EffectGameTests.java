package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.compat.Effects;
import com.kuronami.ricetomeetyou.effect.EffectRules;
import com.kuronami.ricetomeetyou.event.EffectBehaviors;
import com.kuronami.ricetomeetyou.register.ModMobEffects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.VanillaGameEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class W7EffectGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void marbledFillsHiddenHunger(GameTestHelper helper) {
        ServerPlayer fed = ForgeTestSupport.mockServerPlayerInLevel(helper);
        fed.getFoodData().setFoodLevel(1);
        fed.getFoodData().setSaturation(0.0F);
        fed.addEffect(Effects.instance(ModMobEffects.marbled(), 100));
        check(helper, fed.hasEffect(Effects.effect(ModMobEffects.marbled())), "marbled could not be applied");
        check(helper, fed.getFoodData().getFoodLevel() == 20, "marbled did not fill hunger");
        check(helper, fed.getFoodData().getSaturationLevel() >= 20.0F, "marbled did not fill hidden hunger");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        plain.getFoodData().setFoodLevel(1);
        plain.getFoodData().setSaturation(0.0F);
        check(helper, plain.getFoodData().getFoodLevel() == 1, "control hunger changed on its own");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void stoutRaisesDefense(GameTestHelper helper) {
        ServerPlayer warded = ForgeTestSupport.mockServerPlayerInLevel(helper);
        double base = warded.getAttributeValue(Attributes.ARMOR);
        warded.addEffect(Effects.instance(ModMobEffects.stout(), 100));
        check(helper, warded.hasEffect(Effects.effect(ModMobEffects.stout())), "stout could not be applied");
        check(helper, warded.getAttributeValue(Attributes.ARMOR) > base, "stout did not raise armor");
        check(helper, Math.abs(warded.getAttributeValue(Attributes.ARMOR) - base - EffectRules.STOUT_ARMOR) < 1.0E-6,
                "stout armor amount is wrong");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, Math.abs(plain.getAttributeValue(Attributes.ARMOR) - base) < 1.0E-6,
                "control armor changed on its own");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bountifulGrantsFishingLuck(GameTestHelper helper) {
        ServerPlayer lucky = ForgeTestSupport.mockServerPlayerInLevel(helper);
        lucky.addEffect(Effects.instance(ModMobEffects.bountiful(), 100));
        check(helper, lucky.hasEffect(Effects.effect(ModMobEffects.bountiful())), "bountiful could not be applied");
        check(helper, lucky.hasEffect(MobEffects.LUCK), "bountiful did not grant the luck effect");
        check(helper, lucky.getLuck() >= 2.0F, "bountiful did not raise the luck value");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, !plain.hasEffect(MobEffects.LUCK), "control received luck on its own");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void avianGrantsSlowFalling(GameTestHelper helper) {
        ServerPlayer light = ForgeTestSupport.mockServerPlayerInLevel(helper);
        light.addEffect(Effects.instance(ModMobEffects.avian(), 100));
        check(helper, light.hasEffect(Effects.effect(ModMobEffects.avian())), "avian could not be applied");
        check(helper, light.hasEffect(MobEffects.SLOW_FALLING), "avian did not grant slow falling");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, !plain.hasEffect(MobEffects.SLOW_FALLING), "control received slow falling on its own");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void daifukuWorksLikeFortuneWithoutDuplicatingBlocks(GameTestHelper helper) {
        ServerPlayer blessed = ForgeTestSupport.mockServerPlayerInLevel(helper);
        blessed.addEffect(Effects.instance(ModMobEffects.daifuku(), 100));
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);

        int blessedDiamonds = 0;
        int plainDiamonds = 0;
        for (int i = 0; i < 40; i++) {
            blessedDiamonds += count(drops(helper, Blocks.DIAMOND_ORE, pos, blessed, pickaxe), Items.DIAMOND);
            plainDiamonds += count(drops(helper, Blocks.DIAMOND_ORE, pos, plain, pickaxe), Items.DIAMOND);
        }
        check(helper, plainDiamonds == 40, "control diamond ore dropped " + plainDiamonds + " diamonds in 40 breaks");
        check(helper, blessedDiamonds > plainDiamonds,
                "daifuku did not increase ore drops: " + blessedDiamonds + " vs " + plainDiamonds);

        for (int i = 0; i < 20; i++) {
            List<ItemStack> block = drops(helper, Blocks.DIAMOND_BLOCK, pos, blessed, pickaxe);
            check(helper, count(block, Items.DIAMOND_BLOCK) == 1, "daifuku duplicated a diamond block");
        }

        ItemStack silk = new ItemStack(Items.IRON_PICKAXE);
        silk.enchant(Enchantments.SILK_TOUCH, 1);
        for (int i = 0; i < 20; i++) {
            List<ItemStack> ore = drops(helper, Blocks.DIAMOND_ORE, pos, blessed, silk);
            check(helper, count(ore, Items.DIAMOND_ORE) == 1 && count(ore, Items.DIAMOND) == 0,
                    "daifuku changed silk touch drops");
        }
        helper.succeed();
    }

    private static List<ItemStack> drops(GameTestHelper helper, Block block, BlockPos pos, ServerPlayer player,
                                         ItemStack tool) {
        return Block.getDrops(block.defaultBlockState(), helper.getLevel(), pos, null, player, tool);
    }

    private static int count(List<ItemStack> stacks, Item item) {
        int n = 0;
        for (ItemStack stack : stacks) {
            if (stack.is(item)) {
                n += stack.getCount();
            }
        }
        return n;
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tipsyRaisesAttack(GameTestHelper helper) {
        ServerPlayer drunk = ForgeTestSupport.mockServerPlayerInLevel(helper);
        double base = drunk.getAttributeValue(Attributes.ATTACK_DAMAGE);
        drunk.addEffect(Effects.instance(ModMobEffects.tipsy(), 100));
        check(helper, drunk.hasEffect(Effects.effect(ModMobEffects.tipsy())), "tipsy could not be applied");
        check(helper, drunk.getAttributeValue(Attributes.ATTACK_DAMAGE) > base, "tipsy did not raise attack damage");
        check(helper, Math.abs(drunk.getAttributeValue(Attributes.ATTACK_DAMAGE) - base
                - EffectRules.TIPSY_ATTACK_DAMAGE) < 1.0E-6, "tipsy attack amount is wrong");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void inkBlindsEnemiesButNotFriends(GameTestHelper helper) {
        ServerPlayer inked = ForgeTestSupport.mockServerPlayerInLevel(helper);
        inked.addEffect(Effects.instance(ModMobEffects.ink(), 100));
        check(helper, inked.hasEffect(Effects.effect(ModMobEffects.ink())), "ink could not be applied");

        Monster attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        attacker.setTarget(inked);
        Mob friend = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 1, 1));
        ServerPlayer other = ForgeTestSupport.mockServerPlayerInLevel(helper);

        EffectBehaviors.blindAttackers(inked, attacker);
        check(helper, attacker.hasEffect(MobEffects.BLINDNESS), "attacking enemy was not blinded");
        check(helper, !friend.hasEffect(MobEffects.BLINDNESS), "a passive animal was blinded");
        check(helper, !other.hasEffect(MobEffects.BLINDNESS), "another player was blinded");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void inkWithoutEffectDoesNotBlind(GameTestHelper helper) {
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        Monster attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        attacker.setTarget(plain);
        EffectBehaviors.blindAttackers(plain, attacker);
        check(helper, !attacker.hasEffect(MobEffects.BLINDNESS), "control enemy was blinded without ink");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cleansingHurtsOnlyTheUndead(GameTestHelper helper) {
        ServerPlayer pure = ForgeTestSupport.mockServerPlayerInLevel(helper);
        pure.addEffect(Effects.instance(ModMobEffects.cleansing(), 100));
        check(helper, pure.hasEffect(Effects.effect(ModMobEffects.cleansing())), "cleansing could not be applied");

        Mob undead = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        Mob living = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 1, 1));
        check(helper, undead.getMobType() == net.minecraft.world.entity.MobType.UNDEAD, "zombie is not undead");
        check(helper, living.getMobType() != net.minecraft.world.entity.MobType.UNDEAD, "pig is undead");
        check(helper, EffectBehaviors.cleansingMultiplier(pure, undead) == EffectRules.CLEANSING_MULTIPLIER,
                "cleansing did not multiply undead damage");
        check(helper, EffectBehaviors.cleansingMultiplier(pure, living) == 1.0D,
                "cleansing multiplied damage to a living mob");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, EffectBehaviors.cleansingMultiplier(plain, undead) == 1.0D,
                "control player damaged undead extra");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void hanamiRegeneratesOnlyNearFlowers(GameTestHelper helper) {
        ServerPlayer nearFlowers = ForgeTestSupport.mockServerPlayerInLevel(helper);
        nearFlowers.addEffect(Effects.instance(ModMobEffects.hanami(), 100));
        check(helper, nearFlowers.hasEffect(Effects.effect(ModMobEffects.hanami())), "hanami could not be applied");
        BlockPos flower = nearFlowers.blockPosition().offset(1, 0, 0);
        nearFlowers.serverLevel().setBlockAndUpdate(flower.below(), Blocks.GRASS_BLOCK.defaultBlockState());
        nearFlowers.serverLevel().setBlockAndUpdate(flower, Blocks.POPPY.defaultBlockState());
        check(helper, EffectBehaviors.scanForFlowers(nearFlowers.serverLevel(), nearFlowers),
                "flower was not detected near the player at " + nearFlowers.blockPosition());
        check(helper, nearFlowers.hasEffect(MobEffects.REGENERATION), "hanami did not regenerate near a flower");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void hanamiWithoutFlowersDoesNotRegenerate(GameTestHelper helper) {
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        plain.addEffect(Effects.instance(ModMobEffects.hanami(), 100));
        check(helper, !plain.hasEffect(MobEffects.REGENERATION),
                "hanami granted regeneration before any flower was found");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void snowlandUsesIcyGroundRules(GameTestHelper helper) {
        ServerPlayer winter = ForgeTestSupport.mockServerPlayerInLevel(helper);
        winter.addEffect(Effects.instance(ModMobEffects.snowland(), 100));
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        BlockState ice = Blocks.ICE.defaultBlockState();
        check(helper, EffectBehaviors.isIcy(ice), "ice was not detected as icy ground");
        check(helper, EffectBehaviors.isIcy(Blocks.SNOW_BLOCK.defaultBlockState()), "snow was not detected as icy ground");
        check(helper, !EffectBehaviors.isIcy(Blocks.STONE.defaultBlockState()), "stone was detected as icy ground");
        check(helper, EffectBehaviors.snowlandFriction(winter, ice, 0.98F) == EffectRules.SNOWLAND_GROUND_FRICTION,
                "snowland still slides on ice");
        check(helper, EffectBehaviors.snowlandFriction(plain, ice, 0.98F) == 0.98F, "control stopped sliding on ice");
        check(helper, EffectBehaviors.snowlandFriction(winter, Blocks.STONE.defaultBlockState(), 0.6F) == 0.6F,
                "snowland changed friction off the ice");
        check(helper, EffectRules.snowlandSpeed(0.1F) > 0.1F, "snowland did not speed up movement");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void solsticePreventsFreezing(GameTestHelper helper) {
        ServerPlayer warm = ForgeTestSupport.mockServerPlayerInLevel(helper);
        warm.addEffect(Effects.instance(ModMobEffects.solstice(), 100));
        check(helper, warm.hasEffect(Effects.effect(ModMobEffects.solstice())), "solstice could not be applied");
        check(helper, !warm.canFreeze(), "solstice did not stop freezing");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, plain.canFreeze(), "control player could not freeze");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void migrationSpeedGrowsAndResets(GameTestHelper helper) {
        ServerPlayer swimmer = ForgeTestSupport.mockServerPlayerInLevel(helper);
        swimmer.addEffect(Effects.instance(ModMobEffects.migration(), 100));
        check(helper, swimmer.hasEffect(Effects.effect(ModMobEffects.migration())), "migration could not be applied");

        double base = swimmer.getAttributeValue(ForgeMod.SWIM_SPEED.get());
        EffectBehaviors.applyMigrationStage(swimmer, 3);
        double boosted = swimmer.getAttributeValue(ForgeMod.SWIM_SPEED.get());
        check(helper, boosted > base, "migration stage did not raise water speed");
        check(helper, Math.abs(boosted - base - EffectRules.migrationSpeedBonus(3)) < 1.0E-6,
                "migration speed amount is wrong");

        EffectBehaviors.applyMigrationStage(swimmer, 0);
        check(helper, Math.abs(swimmer.getAttributeValue(ForgeMod.SWIM_SPEED.get()) - base) < 1.0E-6,
                "migration did not reset when the swim stopped");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void teahouseSilencesCrouchingVibrations(GameTestHelper helper) {
        ServerPlayer quiet = ForgeTestSupport.mockServerPlayerInLevel(helper);
        quiet.addEffect(Effects.instance(ModMobEffects.teahouse(), 100));
        check(helper, quiet.hasEffect(Effects.effect(ModMobEffects.teahouse())), "teahouse could not be applied");
        quiet.setPose(Pose.CROUCHING);

        VanillaGameEvent silent = new VanillaGameEvent(quiet.level(), GameEvent.STEP,
                quiet.position(), GameEvent.Context.of(quiet));
        MinecraftForge.EVENT_BUS.post(silent);
        check(helper, silent.isCanceled(), "teahouse did not suppress a crouching vibration");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        plain.setPose(Pose.CROUCHING);
        VanillaGameEvent heard = new VanillaGameEvent(plain.level(), GameEvent.STEP,
                plain.position(), GameEvent.Context.of(plain));
        MinecraftForge.EVENT_BUS.post(heard);
        check(helper, !heard.isCanceled(), "control player was silenced without teahouse");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allThirteenEffectsAreRegistered(GameTestHelper helper) {
        List<com.kuronami.ricetomeetyou.platform.registry.RegistryHolder<net.minecraft.world.effect.MobEffect>> ids =
                List.of(ModMobEffects.MIGRATION, ModMobEffects.MARBLED, ModMobEffects.STOUT,
                        ModMobEffects.BOUNTIFUL, ModMobEffects.AVIAN, ModMobEffects.DAIFUKU,
                        ModMobEffects.TIPSY, ModMobEffects.INK, ModMobEffects.CLEANSING,
                        ModMobEffects.HANAMI, ModMobEffects.SNOWLAND, ModMobEffects.SOLSTICE,
                        ModMobEffects.TEAHOUSE);
        check(helper, ids.size() == 13, "thirteen effects are expected");
        ServerPlayer player = ForgeTestSupport.mockServerPlayerInLevel(helper);
        for (var id : ids) {
            player.addEffect(Effects.instance(ModMobEffects.holder(id), 100));
            check(helper, player.hasEffect(Effects.effect(ModMobEffects.holder(id))), "effect was not registered: " + id.getId());
        }
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
