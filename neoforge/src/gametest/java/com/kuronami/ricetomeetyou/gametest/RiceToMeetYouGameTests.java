package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.config.DevFastForwardConfig;
import com.kuronami.ricetomeetyou.fish.FishBucket;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class RiceToMeetYouGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void skeletonIsRunning(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, Blocks.DIAMOND_BLOCK);
        helper.assertBlockPresent(Blocks.DIAMOND_BLOCK, pos);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void completeWorkProducesQualityItem(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        UUID worker = UUID.randomUUID();
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        WorkRecordManager.start(worker, pos, GametestWorkRecipes.GRIP,
                site.currentMaterials(), HandWorkType.GRIP);
        var outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(pos), pos,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT), site);
        check(helper, outcome.result() == WorkResult.COMPLETED, "work was not completed");
        check(helper, outcome.quality() == Quality.SUPERB, "quality is not superb");
        check(helper, site.produced() != null && !site.produced().isEmpty(), "no output produced");
        check(helper, site.produced().getItem() == Items.COOKED_SALMON, "wrong output item");
        check(helper, ModDataComponents.getQuality(site.produced()) == Quality.SUPERB,
                "output does not carry quality");
        check(helper, site.currentMaterials().isEmpty(), "materials were not consumed");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cancelKeepsMaterials(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        UUID worker = UUID.randomUUID();
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        WorkRecordManager.start(worker, pos, GametestWorkRecipes.GRIP,
                site.currentMaterials(), HandWorkType.GRIP);
        WorkRecordManager.cancel(worker, pos);
        var outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(pos), pos,
                List.of(CheckOutcome.GREAT), site);
        check(helper, outcome.result() == WorkResult.DISCARDED, "cancelled work was not discarded");
        check(helper, site.currentMaterials().size() == 1, "cancel consumed materials");
        check(helper, site.produced() == null, "cancel produced an item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void removedMaterialsProduceNothing(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        UUID worker = UUID.randomUUID();
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        WorkRecordManager.start(worker, pos, GametestWorkRecipes.GRIP,
                site.currentMaterials(), HandWorkType.GRIP);
        site.pullOneMaterial();
        var outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(pos), pos,
                List.of(CheckOutcome.GREAT), site);
        check(helper, outcome.result() == WorkResult.DISCARDED, "missing materials were not detected");
        check(helper, site.produced() == null, "missing materials still produced an item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void emptyResultsProduceNothing(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        UUID worker = UUID.randomUUID();
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        WorkRecordManager.start(worker, pos, GametestWorkRecipes.GRIP,
                site.currentMaterials(), HandWorkType.GRIP);
        var outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(pos), pos, List.of(), site);
        check(helper, outcome.result() == WorkResult.DISCARDED, "empty results were not discarded");
        check(helper, site.currentMaterials().size() == 1, "empty results consumed materials");
        check(helper, site.produced() == null, "empty results produced an item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void autoPathProducesRegular(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        DummyWorkSite site = GametestWorkRecipes.gripSite();
        var outcome = WorkRecordManager.auto(pos, GametestWorkRecipes.GRIP,
                site.currentMaterials(), HandWorkType.GRIP, site);
        check(helper, outcome.result() == WorkResult.COMPLETED, "auto path did not complete");
        check(helper, outcome.quality() == Quality.REGULAR, "auto path quality is not regular");
        check(helper, site.produced() != null
                && ModDataComponents.getQuality(site.produced()) == Quality.REGULAR,
                "auto path did not produce a regular item");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselPlaceEatAndReturn(GameTestHelper helper) {
        var contents = DummyVessel.contents();
        check(helper, contents.place(0.1f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.SALMON)),
                "first dish was not placed");
        check(helper, contents.place(0.4f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.COD)),
                "second dish was not placed");
        check(helper, contents.count() == 2, "vessel does not hold two dishes");
        check(helper, contents.eatNext().getItem() == net.minecraft.world.item.Items.SALMON,
                "first eaten dish is wrong");
        check(helper, !contents.isEmpty(), "vessel emptied after one dish");
        check(helper, contents.eatNext().getItem() == net.minecraft.world.item.Items.COD,
                "second eaten dish is wrong");
        check(helper, contents.isEmpty(), "vessel is not empty after all dishes");
        check(helper, contents.returnVessel(new ItemStack(net.minecraft.world.item.Items.PAPER))
                .getItem() == net.minecraft.world.item.Items.PAPER, "vessel was not returned when empty");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselCapacityRejects(GameTestHelper helper) {
        var contents = DummyVessel.contents();
        check(helper, contents.place(0.1f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.SALMON)),
                "first dish was not placed");
        check(helper, contents.place(0.4f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.COD)),
                "second dish was not placed");
        check(helper, !contents.place(0.7f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.COD)),
                "vessel accepted a dish beyond capacity");
        check(helper, contents.count() == 2, "capacity changed the placed count");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vesselShadowMatchesPlacedIngredients(GameTestHelper helper) {
        var contents = DummyVessel.contents();
        contents.place(0.1f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.COD));
        contents.place(0.4f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.SALMON));
        check(helper, DummyVessel.matchesShadow(contents), "placed ingredients do not match the shadow");
        var wrong = DummyVessel.contents();
        wrong.place(0.1f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.SALMON));
        wrong.place(0.4f, 0.1f, DummyVessel.dish(net.minecraft.world.item.Items.SALMON));
        check(helper, !DummyVessel.matchesShadow(wrong), "wrong ingredients matched the shadow");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void sashimiWithTwoIngredientsAppliesTwoEffects(GameTestHelper helper) {
        var eater = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        DummyDishes.eat(DummyDishes.sashimi("tuna", "salmon"), eater);
        check(helper, eater.hasEffect(MobEffects.MOVEMENT_SPEED), "speed effect is missing");
        check(helper, eater.hasEffect(MobEffects.LUCK), "luck effect is missing");
        check(helper, eater.getEffect(MobEffects.MOVEMENT_SPEED).getDuration() == 300,
                "two ingredients did not share the base duration");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unknownIngredientHasNoEffect(GameTestHelper helper) {
        var eater = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        DummyDishes.eat(DummyDishes.sashimi("tuna", "other_mod_fish"), eater);
        check(helper, eater.hasEffect(MobEffects.MOVEMENT_SPEED), "known ingredient effect is missing");
        check(helper, !eater.hasEffect(MobEffects.LUCK), "unknown ingredient produced an effect");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bucketKeepsFishSizeOnRelease(GameTestHelper helper) {
        ItemStack bucket = new ItemStack(Items.BUCKET);
        FishBucket.capture(bucket, new FishSizeData(1.9f, FishTier.LARGE));
        ItemStack fish = FishBucket.release(bucket, new ItemStack(Items.SALMON));
        check(helper, FishSizes.data(fish).size() == 1.9f, "bucket did not keep the individual size");
        check(helper, FishSizes.tier(fish) == FishTier.LARGE, "released fish lost its tier");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimeRoundsFishToTier(GameTestHelper helper) {
        ItemStack fish = new ItemStack(Items.SALMON);
        FishSizes.attach(fish, new FishSizeData(1.8f, FishTier.NONE));
        FishSizes.snap(fish, FishSizeRules.DEFAULT);
        check(helper, FishSizes.tier(fish) == FishTier.LARGE, "ikejime did not round the size to a tier");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void untieredFishIsMedium(GameTestHelper helper) {
        ItemStack fish = new ItemStack(Items.COD);
        check(helper, FishSizes.tier(fish) == FishTier.NONE, "untiered fish unexpectedly has a tier");
        check(helper, FishSizes.effectiveTier(fish) == FishTier.MEDIUM,
                "untiered fish was not treated as medium");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vanillaSalmonDropGetsTier(GameTestHelper helper) {
        var salmon = helper.spawn(EntityType.SALMON, new BlockPos(1, 1, 1));
        salmon.kill();
        boolean found = false;
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == Items.SALMON
                    && FishSizes.tier(drop.getItem()) != FishTier.NONE) {
                found = true;
            }
        }
        check(helper, found, "vanilla salmon drop has no fish tier");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void devFastForwardIsOffByDefault(GameTestHelper helper) {
        check(helper, !DevFastForwardConfig.enabled(), "dev fast-forward is on by default");
        check(helper, DevFastForwardConfig.cropMultiplier() == 1, "crop multiplier is not neutral by default");
        check(helper, DevFastForwardConfig.fermentMultiplier() == 1, "ferment multiplier is not neutral by default");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
