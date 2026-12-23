package com.kuronami.ricetomeetyou.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.fish.FishBucket;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.HandWorkType;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class IkejimeGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void salmonBucketPlacesLiveFishAndReturnsEmptyBucket(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local);
        ItemStack bucket = new ItemStack(Items.SALMON_BUCKET);
        Player player = mockPlayer(helper, bucket, false);
        check(helper, ForgeTestSupport.useItemOn(state(helper, local), bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute(helper, local), 0.625D)) == InteractionResult.SUCCESS,
                "the salmon bucket was not accepted");
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        check(helper, table.material().getItem() == Items.SALMON, "the placed fish is wrong");
        check(helper, LiveFish.isLiveFish(table.material()), "the fish is not alive");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == Items.BUCKET,
                "no empty bucket was returned");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tunaBucketKeepsItsSizeOnTheTable(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local);
        ItemStack bucket = new ItemStack(ModItems.TUNA_BUCKET.get());
        FishSizeData size = new FishSizeData(1.9f, FishTier.LARGE);
        FishBucket.capture(bucket, size);
        Player player = mockPlayer(helper, bucket, false);
        check(helper, ForgeTestSupport.useItemOn(state(helper, local), bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute(helper, local), 0.625D)) == InteractionResult.SUCCESS,
                "the tuna bucket was not accepted");
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        check(helper, table.material().getItem() == ModItems.RAW_TUNA.get(), "the tuna is wrong");
        check(helper, size.equals(FishSizes.data(table.material())), "the size was not carried over");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bucketsOutsideTheTagCannotBePlaced(GameTestHelper helper) {
        for (ItemStack bucket : List.of(new ItemStack(Items.WATER_BUCKET),
                new ItemStack(Items.AXOLOTL_BUCKET))) {
            BlockPos local = new BlockPos(1, 1, 1);
            face(helper, local);
            Player player = mockPlayer(helper, bucket, false);
            check(helper, ForgeTestSupport.useItemOn(state(helper, local), bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute(helper, local), 0.625D))
                    == InteractionResult.PASS,
                    "an untagged bucket was placed");
            check(helper, ((PrepTableBlockEntity) ForgeTestSupport.blockEntity(helper, local)).material().isEmpty(),
                    "an untagged bucket left something on the table");
            check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == bucket.getItem(),
                    "an untagged bucket was consumed");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void goodIkejimeMakesAnIkejimeFishThatStaysOnTheTable(GameTestHelper helper) {
        ItemStack fish = cutLiveFish(helper, List.of(CheckOutcome.GOOD, CheckOutcome.GOOD));
        check(helper, fish.getItem() == Items.SALMON, "the ikejime fish is wrong");
        check(helper, LiveFish.hasIkejime(fish), "the fish was not marked");
        check(helper, !LiveFish.isLiveFish(fish), "the fish is still alive");
        check(helper, LiveFish.hasIkejime(((PrepTableBlockEntity) ForgeTestSupport.blockEntity(helper,
                new BlockPos(1, 1, 1))).material()), "the fish did not stay on the table");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void poorIkejimeMakesAPlainDeadFish(GameTestHelper helper) {
        ItemStack fish = cutLiveFish(helper, List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS));
        check(helper, fish.getItem() == Items.SALMON, "the fish is wrong");
        check(helper, !LiveFish.hasIkejime(fish), "a poor cut still marked the fish");
        check(helper, !LiveFish.isLiveFish(fish), "the fish is still alive");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimePassesToTheFilletAndRaisesRegularGrip(GameTestHelper helper) {
        ItemStack fish = cutLiveFish(helper, List.of(CheckOutcome.GOOD));
        BlockPos local = new BlockPos(1, 1, 1);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        table.setMaterial(fish);
        completeWork(helper, local, List.of(CheckOutcome.GOOD), PrepTableBlock.CUT_RECIPE);
        ItemStack fillet = dropOf(helper, ModItems.SALMON_FILLET.get());
        check(helper, !fillet.isEmpty(), "cutting produced no fillet");
        check(helper, LiveFish.hasIkejime(fillet), "the fillet lost the ikejime mark");
        clearDrops(helper);
        ItemStack nigiri = grip(helper, fillet, List.of(CheckOutcome.MISS));
        check(helper, nigiri.getItem() == ModItems.SALMON_NIGIRI.get(), "the nigiri is wrong");
        check(helper, ModDataComponents.getQuality(nigiri) == Quality.FINE,
                "an ikejime nigiri did not start at fine");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void plainFilletKeepsRegularGrip(GameTestHelper helper) {
        ItemStack fillet = new ItemStack(ModItems.SALMON_FILLET.get());
        ItemStack nigiri = grip(helper, fillet, List.of(CheckOutcome.MISS));
        check(helper, ModDataComponents.getQuality(nigiri) == Quality.REGULAR,
                "a plain nigiri was raised");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikejimeDoesNotChangeSuperbOrPoorGrip(GameTestHelper helper) {
        clearDrops(helper);
        ItemStack superbFillet = new ItemStack(ModItems.SALMON_FILLET.get());
        LiveFish.markFillet(superbFillet);
        ItemStack superb = grip(helper, superbFillet,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT, CheckOutcome.GREAT));
        check(helper, superb.getItem() == ModItems.SALMON_NIGIRI.get(), "superb became broken");
        check(helper, ModDataComponents.getQuality(superb) == Quality.SUPERB, "superb was changed");
        clearDrops(helper);

        ItemStack poorFillet = new ItemStack(ModItems.SALMON_FILLET.get());
        LiveFish.markFillet(poorFillet);
        ItemStack poor = grip(helper, poorFillet,
                List.of(CheckOutcome.MISS, CheckOutcome.MISS, CheckOutcome.MISS));
        check(helper, poor.getItem() == ModItems.SALMON_NIGIRI.get(), "poor was not left broken");
        check(helper, ModDataComponents.getQuality(poor) == Quality.POOR, "poor was raised");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void emptyBucketReturnsTheLiveFishWithItsSize(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local);
        ItemStack bucket = new ItemStack(ModItems.TUNA_BUCKET.get());
        FishSizeData size = new FishSizeData(1.7f, FishTier.MEDIUM);
        FishBucket.capture(bucket, size);
        Player player = mockPlayer(helper, bucket, false);
        ForgeTestSupport.useItemOn(state(helper, local), bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute(helper, local), 0.625D));
        player.setPose(Pose.CROUCHING);
        check(helper, ForgeTestSupport.useItemOn(state(helper, local), player.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute(helper, local), 0.625D)) == InteractionResult.SUCCESS,
                "the empty bucket did not take the fish back");
        ItemStack returned = player.getItemInHand(InteractionHand.MAIN_HAND);
        check(helper, returned.getItem() == ModItems.TUNA_BUCKET.get(), "the wrong bucket came back");
        check(helper, size.equals(FishSizes.data(returned)), "the size was lost on the way back");
        check(helper, ((PrepTableBlockEntity) ForgeTestSupport.blockEntity(helper, local)).material().isEmpty(),
                "the fish stayed on the table");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void bareHandsCannotTakeALiveFish(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local);
        ItemStack bucket = new ItemStack(Items.SALMON_BUCKET);
        Player player = mockPlayer(helper, bucket, false);
        ForgeTestSupport.useItemOn(state(helper, local), bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute(helper, local), 0.625D));
        Player bare = mockPlayer(helper, ItemStack.EMPTY, true);
        check(helper, ForgeTestSupport.noItemUse(state(helper, local), helper.getLevel(), bare, hitAt(absolute(helper, local), 0.625D)) == InteractionResult.PASS,
                "bare hands took a live fish");
        check(helper, LiveFish.isLiveFish(((PrepTableBlockEntity) ForgeTestSupport.blockEntity(helper, local)).material()),
                "the live fish disappeared");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingTheTableDropsTheFishWithoutBucket(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local);
        ItemStack bucket = new ItemStack(ModItems.TUNA_BUCKET.get());
        FishSizeData size = new FishSizeData(1.6f, FishTier.MEDIUM);
        FishBucket.capture(bucket, size);
        Player player = mockPlayer(helper, bucket, false);
        ForgeTestSupport.useItemOn(state(helper, local), bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute(helper, local), 0.625D));
        helper.getLevel().destroyBlock(absolute(helper, local), true);
        ItemStack dropped = ItemStack.EMPTY;
        int buckets = 0;
        for (var entity : ForgeTestSupport.items(helper)) {
            if (entity.getItem().getItem() == ModItems.RAW_TUNA.get()) {
                dropped = entity.getItem();
            }
            if (entity.getItem().getItem() == ModItems.TUNA_BUCKET.get()) {
                buckets++;
            }
        }
        check(helper, !dropped.isEmpty(), "the fish was lost when the table broke");
        check(helper, size.equals(FishSizes.data(dropped)), "the dropped fish lost the size");
        check(helper, !LiveFish.isLiveFish(dropped), "the dropped fish was still alive");
        check(helper, buckets == 0, "breaking the table dropped a tuna bucket");
        helper.succeed();
    }

    private static ItemStack cutLiveFish(GameTestHelper helper, List<CheckOutcome> outcomes) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local);
        ItemStack bucket = new ItemStack(Items.SALMON_BUCKET);
        Player player = mockPlayer(helper, bucket, false);
        ForgeTestSupport.useItemOn(state(helper, local), bucket, helper.getLevel(), player, InteractionHand.MAIN_HAND, hitAt(absolute(helper, local), 0.625D));
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        Player cook = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, ForgeTestSupport.noItemUse(state(helper, local), helper.getLevel(), cook, hitAt(absolute(helper, local), 0.625D)) == InteractionResult.SUCCESS,
                "the ikejime work did not start");
        completeWork(helper, local, outcomes, PrepTableBlock.CUT_RECIPE);
        return table.material().copy();
    }

    private static void completeWork(GameTestHelper helper, BlockPos local,
                                     List<CheckOutcome> outcomes, net.minecraft.resources.ResourceLocation recipe) {
        BlockPos absolute = absolute(helper, local);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        UUID worker = UUID.randomUUID();
        WorkRecordManager.start(worker, absolute, recipe, table.currentMaterials(), HandWorkType.CUT);
        var outcome = WorkRecordManager.complete(worker, Vec3.atCenterOf(absolute), absolute, outcomes, table);
        check(helper, outcome.result() == WorkResult.COMPLETED, "the work did not complete");
    }

    private static ItemStack grip(GameTestHelper helper, ItemStack fillet, List<CheckOutcome> outcomes) {
        BlockPos local = new BlockPos(1, 1, 1);
        face(helper, local);
        BlockPos absolute = absolute(helper, local);
        BlockState state = state(helper, local);
        Player rice = mockPlayer(helper, new ItemStack(ModItems.SUSHI_RICE.get()), false);
        ForgeTestSupport.useItemOn(state, rice.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), rice, InteractionHand.MAIN_HAND, hitAt(absolute, 0.625D));
        Player cook = mockPlayer(helper, fillet, false);
        ForgeTestSupport.useItemOn(state, cook.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), cook, InteractionHand.MAIN_HAND, hitAt(absolute, 0.875D));
        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, ForgeTestSupport.noItemUse(state, helper.getLevel(), bare, hitAt(absolute, 0.875D)) == InteractionResult.SUCCESS, "the grip work did not start");
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, local);
        UUID worker = bare.getUUID();
        WorkRecordManager.start(worker, absolute, PrepTableBlock.GRIP_RECIPE,
                table.currentMaterials(), HandWorkType.GRIP);
        var result = WorkRecordManager.complete(worker, Vec3.atCenterOf(absolute), absolute, outcomes, table);
        check(helper, result.result() == WorkResult.COMPLETED, "the grip did not complete");
        return dropOf(helper, ModItems.SALMON_NIGIRI.get(), ModItems.SALMON_NIGIRI.get());
    }

    private static ItemStack dropOf(GameTestHelper helper, net.minecraft.world.item.Item... items) {
        for (var entity : ForgeTestSupport.items(helper)) {
            for (net.minecraft.world.item.Item item : items) {
                if (entity.getItem().getItem() == item) {
                    return entity.getItem();
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static void clearDrops(GameTestHelper helper) {
        for (var entity : new ArrayList<>(ForgeTestSupport.items(helper))) {
            entity.discard();
        }
    }

    private static BlockPos absolute(GameTestHelper helper, BlockPos local) {
        return helper.absolutePos(local);
    }

    private static BlockState state(GameTestHelper helper, BlockPos local) {
        return helper.getBlockState(local);
    }

    private static void face(GameTestHelper helper, BlockPos local) {
        for (int dx = -1; dx <= 1; dx++) {
            helper.setBlock(local.offset(dx, 0, 0),
                    com.kuronami.ricetomeetyou.register.ModBlocks.PREP_TABLE.get()
                            .defaultBlockState().setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockSurvivalPlayer();
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(Pose.CROUCHING);
        }
        return player;
    }

    private static BlockHitResult hitAt(BlockPos pos, double z) {
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + z),
                Direction.UP, pos, false);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
