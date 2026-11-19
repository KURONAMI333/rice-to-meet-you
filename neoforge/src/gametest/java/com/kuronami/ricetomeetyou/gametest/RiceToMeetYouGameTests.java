package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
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

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
