package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.RandomSource;

import com.kuronami.ricetomeetyou.compat.Effects;
import com.kuronami.ricetomeetyou.dish.DishEffects;
import com.kuronami.ricetomeetyou.effect.EffectDurations;
import com.kuronami.ricetomeetyou.effect.SakizukeState;
import com.kuronami.ricetomeetyou.event.EffectBehaviors;
import com.kuronami.ricetomeetyou.event.P2_7Behaviors;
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.eventbus.api.Event;

/** P2-7a: 0.2 の16品の効果が付き、それぞれ「効く」ことを見る。 */
@GameTestHolder("rice_to_meet_you")
public class P2_7EffectGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tekkaMakiDoublesAndDestroysDrops(GameTestHelper helper) {
        ServerPlayer gambler = eater(helper, "tekka_maki", Quality.REGULAR);
        check(helper, gambler.hasEffect(Effects.effect(ModMobEffects.tekkaba())), "tekka maki did not give tekkaba");
        List<ItemEntity> removed = drops(helper, 3);
        P2_7Behaviors.applyTekkaba(gambler, removed, new ScriptedRandom(0.1F, 0.1F, 0.1F));
        check(helper, removed.isEmpty(), "tekkaba never removes drops: " + removed.size());

        List<ItemEntity> doubled = drops(helper, 3);
        P2_7Behaviors.applyTekkaba(gambler, doubled, new ScriptedRandom(0.3F, 0.3F, 0.3F));
        check(helper, doubled.size() == 6 && count(doubled) == 12,
                "tekkaba never doubles drops: " + doubled.size() + " stacks, " + count(doubled) + " items");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        List<ItemEntity> untouched = drops(helper, 3);
        P2_7Behaviors.applyTekkaba(plain, untouched, new ScriptedRandom(0.1F, 0.1F, 0.1F));
        check(helper, count(untouched) == 6, "drops changed without tekkaba");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void temakiPartyHealsNearbyFriends(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "temaki", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.temakiParty())), "temaki did not give the party effect");
        ServerPlayer near = ForgeTestSupport.mockServerPlayerInLevel(helper);
        near.setPos(eater.position());
        ServerPlayer far = ForgeTestSupport.mockServerPlayerInLevel(helper);
        far.setPos(eater.getX() + 100.0D, eater.getY(), eater.getZ());
        check(helper, P2_7Behaviors.temakiPartyHeals(eater, near), "a nearby friend was out of range");
        check(helper, near.hasEffect(MobEffects.REGENERATION), "the party effect did not regenerate a friend");
        check(helper, !P2_7Behaviors.temakiPartyHeals(eater, far), "a far away player was healed");
        check(helper, !far.hasEffect(MobEffects.REGENERATION), "a far away player got regeneration");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, !P2_7Behaviors.temakiPartyHeals(plain, near), "the effect worked without being applied");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void inariTamesFoxes(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "inari", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.inari())), "inari did not give the fox effect");
        Fox fox = helper.spawnWithNoFreeWill(EntityType.FOX, new BlockPos(1, 1, 1));
        check(helper, !fox.hasEffect(Effects.effect(ModMobEffects.inari())), "the fox was charmed before the effect");
        check(helper, P2_7Behaviors.inariCharms(eater, fox), "inari did not charm the fox");
        check(helper, fox.hasEffect(Effects.effect(ModMobEffects.inari())), "the fox did not become friendly");
        check(helper, fox.getTarget() == null, "the fox still had a target");
        Fox wild = helper.spawnWithNoFreeWill(EntityType.FOX, new BlockPos(2, 1, 1));
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, !P2_7Behaviors.inariCharms(plain, wild), "the fox was tamed without inari");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void kodakaraSpawnsAnExtraBaby(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "ikura_gunkan", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.kodakara())), "ikura did not give kodakara");
        var child = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 1, 1));
        var twin = P2_7Behaviors.kodakaraTwin(eater.serverLevel(), eater, child);
        check(helper, twin != null, "kodakara did not spawn a twin");
        check(helper, twin.getType() == child.getType(), "the twin was a different animal");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, P2_7Behaviors.kodakaraTwin(eater.serverLevel(), plain, child) == null,
                "a twin was spawned without kodakara");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void togeHurtsTheAttacker(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "uni_gunkan", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.toge())), "uni did not give thorns");
        Monster attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        float before = attacker.getHealth();
        check(helper, P2_7Behaviors.togeReflects(eater, attacker, 4.0F, eater.damageSources().generic()),
                "thorns did not trigger");
        check(helper, attacker.getHealth() < before, "the attacker took no thorns damage");
        LivingEntity untouched = helper.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(2, 1, 1));
        float pigHealth = untouched.getHealth();
        check(helper, !P2_7Behaviors.togeReflects(eater, attacker, 4.0F, eater.damageSources().thorns(eater)),
                "thorns reflected its own reflection");
        check(helper, untouched.getHealth() == pigHealth, "a bystander was damaged");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tarafukuFillsHunger(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "tarako_gunkan", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.tarafuku())), "tarako did not give tarafuku");
        eater.getFoodData().setFoodLevel(1);
        eater.getFoodData().setSaturation(0.0F);
        check(helper, P2_7Behaviors.tarafukuFills(eater), "tarafuku did not trigger");
        check(helper, eater.getFoodData().getFoodLevel() == 20, "tarafuku did not fill hunger");
        check(helper, eater.getFoodData().getSaturationLevel() >= 20.0F, "tarafuku did not fill hidden hunger");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, !P2_7Behaviors.tarafukuFills(plain), "hunger was filled without tarafuku");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void emergencyRationRestoresFoodWhenHurt(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "tunamayo_gunkan", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.emergencyRation())), "tunamayo did not give the ration");
        eater.setHealth(4.0F);
        eater.getFoodData().setFoodLevel(5);
        eater.tickCount = 0;
        check(helper, P2_7Behaviors.rationRestores(eater), "the ration did not restore food when hurt");
        check(helper, eater.getFoodData().getFoodLevel() == 6, "the ration did not add one food level");
        eater.setHealth(20.0F);
        check(helper, !P2_7Behaviors.rationRestores(eater), "the ration worked at full health");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, !P2_7Behaviors.rationRestores(plain), "food was restored without the ration");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
        public static void fluffyHalvesFallDamage(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "tamago_nigiri", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.fluffy())), "tamago did not give fluffy");
        LivingFallEvent halved = new LivingFallEvent(eater, 10.0F, 1.0F);
        MinecraftForge.EVENT_BUS.post(halved);
        check(helper, Math.abs(halved.getDamageMultiplier() - 0.5F) < 1.0E-6F,
                "fluffy did not halve fall damage");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        LivingFallEvent control = new LivingFallEvent(plain, 10.0F, 1.0F);
        MinecraftForge.EVENT_BUS.post(control);
        check(helper, Math.abs(control.getDamageMultiplier() - 1.0F) < 1.0E-6F,
                "control fall damage changed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void doyoNoUshiStopsExhaustion(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "unadon", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.doyoNoUshi())), "unadon did not give doyo no ushi");
        eater.getAbilities().invulnerable = false;
        eater.getFoodData().setExhaustion(0.0F);
        eater.setSprinting(true);
        eater.causeFoodExhaustion(1.0F);
        check(helper, eater.getFoodData().getExhaustionLevel() == 0.0F, "sprinting still cost exhaustion");
        eater.setSprinting(false);
        eater.causeFoodExhaustion(1.0F);
        check(helper, eater.getFoodData().getExhaustionLevel() == 1.0F,
                "exhaustion outside sprinting was also stopped");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        plain.getAbilities().invulnerable = false;
        plain.getFoodData().setExhaustion(0.0F);
        plain.setSprinting(true);
        plain.causeFoodExhaustion(1.0F);
        check(helper, plain.getFoodData().getExhaustionLevel() == 1.0F, "control sprint cost no exhaustion");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shimatsuLeavesOneDurability(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "ara_jiru", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.shimatsu())), "ara jiru did not give shimatsu");
        ItemStack kept = new ItemStack(Items.IRON_PICKAXE);
        kept.setDamageValue(kept.getMaxDamage() - 1);
        check(helper, P2_7Behaviors.shimatsuDamage(kept, eater, 10) == 0,
                "shimatsu did not stop the last durability");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        ItemStack normal = new ItemStack(Items.IRON_PICKAXE);
        normal.setDamageValue(normal.getMaxDamage() - 1);
        check(helper, P2_7Behaviors.shimatsuDamage(normal, plain, 10) == 10,
                "the control tool was stopped without shimatsu");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sakizukeUpgradesTheNextDishOnly(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "chawanmushi", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.sakizuke())), "chawanmushi did not give sakizuke");
        check(helper, SakizukeState.pending(eater.getUUID()), "sakizuke did not remember the next dish");
        ItemStack first = dish(helper, "tuna_akami_nigiri", Quality.REGULAR);
        DishEffects.apply(first, eater);
        var upgraded = eater.getEffect(Effects.effect(ModMobEffects.migration()));
        check(helper, upgraded != null && upgraded.getDuration() >= EffectDurations.FINE_TICKS - 1,
                "the next dish was not served one grade better");
        ItemStack second = dish(helper, "tuna_akami_nigiri", Quality.REGULAR);
        DishEffects.apply(second, eater);
        check(helper, !SakizukeState.pending(eater.getUUID()), "sakizuke was not consumed after one dish");
        SakizukeState.clear(eater.getUUID());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void soberUpBlocksNausea(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "asari_miso", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.soberUp())), "asari miso did not give sober up");
        MobEffectInstance nausea = new MobEffectInstance(MobEffects.CONFUSION, 100);
        MobEffectEvent.Applicable blocked = new MobEffectEvent.Applicable(eater, nausea);
        MinecraftForge.EVENT_BUS.post(blocked);
        check(helper, blocked.getResult() == Event.Result.DENY,
                "sober up did not block nausea");

        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        MobEffectEvent.Applicable allowed = new MobEffectEvent.Applicable(plain, nausea);
        MinecraftForge.EVENT_BUS.post(allowed);
        check(helper, allowed.getResult() != Event.Result.DENY,
                "nausea was blocked without sober up");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void wasabiClearsAndBlocksDarkness(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "itawasa", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.wasabi())), "itawasa did not give wasabi");
        eater.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100));
        eater.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100));
        P2_7Behaviors.clearGuardedEffects(eater);
        check(helper, !eater.hasEffect(MobEffects.DARKNESS), "wasabi did not clear darkness");
        check(helper, !eater.hasEffect(MobEffects.BLINDNESS), "wasabi did not clear blindness");
        MobEffectEvent.Applicable blocked = new MobEffectEvent.Applicable(eater,
                new MobEffectInstance(MobEffects.DARKNESS, 100));
        MinecraftForge.EVENT_BUS.post(blocked);
        check(helper, blocked.getResult() == Event.Result.DENY,
                "wasabi did not prevent darkness");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        MobEffectEvent.Applicable allowed = new MobEffectEvent.Applicable(plain,
                new MobEffectInstance(MobEffects.DARKNESS, 100));
        MinecraftForge.EVENT_BUS.post(allowed);
        check(helper, allowed.getResult() != Event.Result.DENY,
                "darkness was blocked without wasabi");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
        public static void steadyLiverWardsExplosions(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "kimo_sui", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.steadyLiver())), "kimo sui did not give steady liver");
        check(helper, eater.hasEffect(MobEffects.DAMAGE_RESISTANCE), "steady liver did not reduce explosion damage");
        ServerPlayer plain = ForgeTestSupport.mockServerPlayerInLevel(helper);
        check(helper, !plain.hasEffect(MobEffects.DAMAGE_RESISTANCE), "a plain player resisted damage");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tessaGivesPoisonBinder(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "tessa", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.poisonBinder())), "tessa did not give poison binder");
        MobEffectEvent.Applicable blocked = new MobEffectEvent.Applicable(eater,
                new MobEffectInstance(MobEffects.POISON, 100));
        MinecraftForge.EVENT_BUS.post(blocked);
        check(helper, blocked.getResult() == Event.Result.DENY,
                "tessa did not stop poison");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikaShiozukeBlindsEnemies(GameTestHelper helper) {
        ServerPlayer eater = eater(helper, "ika_shiozuke", Quality.REGULAR);
        check(helper, eater.hasEffect(Effects.effect(ModMobEffects.ink())), "ika shiozuke did not give ink");
        Monster attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        EffectBehaviors.blindAttackers(eater, attacker);
        check(helper, attacker.hasEffect(MobEffects.BLINDNESS), "the ink did not blind the attacker");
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

    private static List<ItemEntity> drops(GameTestHelper helper, int n) {
        List<ItemEntity> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            list.add(new ItemEntity(helper.getLevel(), 1.0D, 1.0D, 1.0D, new ItemStack(Items.DIAMOND, 2)));
        }
        return list;
    }

    private static int count(List<ItemEntity> drops) {
        int total = 0;
        for (ItemEntity drop : drops) {
            total += drop.getItem().getCount();
        }
        return total;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }

    private static final class ScriptedRandom implements RandomSource {
        private final java.util.Iterator<Float> rolls;

        private ScriptedRandom(float... values) {
            List<Float> list = new ArrayList<>();
            for (float value : values) {
                list.add(value);
            }
            this.rolls = list.iterator();
        }

        @Override
        public RandomSource fork() {
            return this;
        }

        @Override
        public net.minecraft.world.level.levelgen.PositionalRandomFactory forkPositional() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setSeed(long seed) {
        }

        @Override
        public int nextInt() {
            return 0;
        }

        @Override
        public int nextInt(int bound) {
            return 0;
        }

        @Override
        public long nextLong() {
            return 0L;
        }

        @Override
        public boolean nextBoolean() {
            return false;
        }

        @Override
        public float nextFloat() {
            return this.rolls.next();
        }

        @Override
        public double nextDouble() {
            return 0.0D;
        }

        @Override
        public double nextGaussian() {
            return 0.0D;
        }
    }
}
