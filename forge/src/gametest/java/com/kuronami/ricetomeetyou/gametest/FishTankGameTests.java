package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.fish.FishBucket;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.gather.FishTankWaterLayout;
import com.kuronami.ricetomeetyou.gather.FishTankRules;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.register.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** 生け簀: つながり・水・容量・魚の大きさ・取り出し・増えない・破壊（DESIGN l.838-839, l.936, l.825）。 */
@GameTestHolder("rice_to_meet_you")
public class FishTankGameTests {

    /** 水と魚をクライアントへ送る更新パケットがある（無いと入り直すまで水も魚も見えなかった）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tankSendsWaterToClients(GameTestHelper helper) {
        BlockPos a = new BlockPos(1, 2, 1);
        helper.setBlock(a, ModBlocks.FISH_TANK.get().defaultBlockState());
        FishTankBlockEntity tank = (FishTankBlockEntity) ForgeTestSupport.blockEntity(helper, a);
        tank.setWater(true);
        check(helper, tank.getUpdatePacket() != null, "fish tank sends no update packet to clients");
        check(helper, tank.getUpdateTag().getBoolean("water"),
                "fish tank update does not carry its water");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void neighboringAndStackedTanksConnect(GameTestHelper helper) {
        BlockPos a = new BlockPos(1, 2, 1);
        helper.setBlock(a, ModBlocks.FISH_TANK.get().defaultBlockState());
        helper.setBlock(a.east(), ModBlocks.FISH_TANK.get().defaultBlockState());
        helper.setBlock(a.above(), ModBlocks.FISH_TANK.get().defaultBlockState());
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(a));
        check(helper, cluster.size() == 3, "neighboring and stacked tanks did not connect");
        FishTankRules.Shape shape = FishTankBlockEntity.shape(cluster);
        check(helper, shape.width() == 2 && shape.height() == 2 && shape.depth() == 1,
                "connected shape was not the expected cuboid");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void newTankIsEmptyUntilWaterIsAdded(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.FISH_TANK.get().defaultBlockState());
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(pos));
        check(helper, FishTankBlockEntity.fishCount(cluster) == 0, "new tank was not empty");
        check(helper, FishTankBlockEntity.waterBlocks(cluster) == 0, "new tank already had water");
        check(helper, FishTankRules.capacity(FishTankBlockEntity.waterBlocks(cluster)) == 0,
                "empty tank had fish capacity");

        Player player = helper.makeMockSurvivalPlayer();
        ItemStack water = new ItemStack(Items.WATER_BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, water);
        check(helper, use(helper, pos, water, player) == InteractionResult.SUCCESS,
                "water bucket was not accepted");
        check(helper, FishTankBlockEntity.waterBlocks(cluster) == 1, "water was not added");
        check(helper, FishTankRules.capacity(FishTankBlockEntity.waterBlocks(cluster)) == 4,
                "capacity did not follow water volume");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == Items.BUCKET,
                "empty bucket was not returned");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void waterVolumeLimitsFishCount(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.FISH_TANK.get().defaultBlockState());
        Player player = helper.makeMockSurvivalPlayer();
        addWater(helper, pos, player);
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(pos));
        for (int i = 0; i < FishTankRules.FISH_PER_WATER_BLOCK; i++) {
            ItemStack bucket = smallBucket();
            player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
            check(helper, useOnly(helper, pos, bucket, player) == InteractionResult.SUCCESS,
                    "small fish " + i + " was refused");
        }
        check(helper, FishTankBlockEntity.fishCount(cluster) == 4, "fish count did not reach capacity");
        ItemStack extra = smallBucket();
        player.setItemInHand(InteractionHand.MAIN_HAND, extra);
        check(helper, useOnly(helper, pos, extra, player) != InteractionResult.SUCCESS,
                "fish over capacity was accepted");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 4, "fish count exceeded capacity");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void largeFishNeedsARoomierTank(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.FISH_TANK.get().defaultBlockState());
        Player player = helper.makeMockSurvivalPlayer();
        addWater(helper, pos, player);
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(pos));

        FishSizeData big = new FishSizeData(2.0F, FishTier.LARGE);
        ItemStack bucket = bigBucket(big);
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        check(helper, use(helper, pos, bucket, player) != InteractionResult.SUCCESS,
                "large fish fit in a one-block tank");

        helper.setBlock(pos.east(), ModBlocks.FISH_TANK.get().defaultBlockState());
        helper.setBlock(pos.above(), ModBlocks.FISH_TANK.get().defaultBlockState());
        bucket = bigBucket(big);
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        check(helper, use(helper, pos, bucket, player) == InteractionResult.SUCCESS,
                "large fish did not fit after the tank was enlarged");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 1, "large fish was not stored");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void emptyHandTakesOneFishBack(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.FISH_TANK.get().defaultBlockState());
        Player player = helper.makeMockSurvivalPlayer();
        addWater(helper, pos, player);
        for (int i = 0; i < 2; i++) {
            ItemStack bucket = smallBucket();
            player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
            use(helper, pos, bucket, player);
        }
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(pos));
        check(helper, FishTankBlockEntity.fishCount(cluster) == 2, "fish were not stored");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        BlockState state = helper.getLevel().getBlockState(helper.absolutePos(pos));
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(pos)),
                net.minecraft.core.Direction.UP, helper.absolutePos(pos), false);
        check(helper, ForgeTestSupport.noItemUse(state, helper.getLevel(), player, hit) == InteractionResult.SUCCESS,
                "bare hand could not take a fish");
        ItemStack taken = player.getItemInHand(InteractionHand.MAIN_HAND);
        check(helper, LiveFish.isLiveFish(taken) && !LiveFish.isLiveFishBucket(taken),
                "bare hand did not get the live fish itself: " + taken);
        int buckets = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(Items.BUCKET) || LiveFish.isLiveFishBucket(stack)) {
                buckets += stack.getCount();
            }
        }
        check(helper, buckets <= 2, "taking a fish back made a bucket out of nothing: buckets=" + buckets);
        check(helper, FishTankBlockEntity.fishCount(cluster) == 1, "more than one fish was taken");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3", timeoutTicks = 200)
    public static void fishDoNotBreedOverTime(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.FISH_TANK.get().defaultBlockState());
        Player player = helper.makeMockSurvivalPlayer();
        addWater(helper, pos, player);
        ItemStack bucket = smallBucket();
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        use(helper, pos, bucket, player);
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(pos));
        helper.runAfterDelay(140, () -> {
            check(helper, FishTankBlockEntity.fishCount(cluster) == 1, "fish bred in the tank");
            helper.succeed();
        });
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingTankDoesNotDestroyFish(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.FISH_TANK.get().defaultBlockState());
        Player player = helper.makeMockSurvivalPlayer();
        addWater(helper, pos, player);
        ItemStack bucket = smallBucket();
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        use(helper, pos, bucket, player);

        helper.destroyBlock(pos);
        BlockPos abs = helper.absolutePos(pos);
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(abs).inflate(1.0D));
        check(helper, drops.stream().anyMatch(entity -> LiveFish.isLiveFish(entity.getItem())),
                "breaking the tank destroyed the fish");
        check(helper, drops.stream().noneMatch(entity -> LiveFish.isLiveFishBucket(entity.getItem())),
                "breaking the tank made a bucket out of nothing");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingOneCellMovesFishToTheRest(GameTestHelper helper) {
        BlockPos a = new BlockPos(1, 2, 1);
        BlockPos b = a.east();
        helper.setBlock(a, ModBlocks.FISH_TANK.get().defaultBlockState());
        helper.setBlock(b, ModBlocks.FISH_TANK.get().defaultBlockState());
        Player player = helper.makeMockSurvivalPlayer();
        addWater(helper, a, player);
        addWater(helper, b, player);
        ItemStack bucket = smallBucket();
        player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
        use(helper, a, bucket, player);

        helper.destroyBlock(b);
        List<FishTankBlockEntity> remaining = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(a));
        check(helper, FishTankBlockEntity.fishCount(remaining) == 1,
                "fish did not move into the remaining tank");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingTheMiddleSplitsFishByEachPiecesRoom(GameTestHelper helper) {
        BlockPos a = new BlockPos(0, 2, 1);
        BlockPos b = new BlockPos(1, 2, 1);
        BlockPos c = new BlockPos(2, 2, 1);
        Player player = helper.makeMockSurvivalPlayer();
        for (BlockPos pos : List.of(a, b, c)) {
            helper.setBlock(pos, ModBlocks.FISH_TANK.get().defaultBlockState());
        }
        for (BlockPos pos : List.of(a, b, c)) {
            addWater(helper, pos, player);
        }
        int released = FishTankRules.capacity(2) - 1; // 割れた片方には入りきらず、2つ合わせれば入る数
        for (int i = 0; i < released; i++) {
            ItemStack bucket = smallBucket();
            player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
            check(helper, use(helper, a, bucket, player) == InteractionResult.SUCCESS,
                    "fish " + i + " was not released");
        }

        helper.destroyBlock(b);
        int left = FishTankBlockEntity.fishCount(FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(a)));
        int right = FishTankBlockEntity.fishCount(FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(c)));
        int room = FishTankRules.capacity(1);
        check(helper, left <= room && right <= room,
                "a split piece holds more fish than its water allows: left=" + left + " right=" + right);
        int dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(b)).inflate(2.0D)).size();
        check(helper, left + right + dropped == released,
                "fish were lost or duplicated: left=" + left + " right=" + right + " dropped=" + dropped);
        helper.succeed();
    }

    private static void addWater(GameTestHelper helper, BlockPos pos, Player player) {
        ItemStack water = new ItemStack(Items.WATER_BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, water);
        check(helper, use(helper, pos, water, player) == InteractionResult.SUCCESS,
                "water bucket was not accepted");
    }


    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void waterBucketSpreadsAcrossConnectedCells(GameTestHelper helper) {
        BlockPos a = new BlockPos(0, 2, 0);
        List<BlockPos> cells = List.of(a, a.east(), a.south(), a.east().south());
        Player player = helper.makeMockSurvivalPlayer();
        for (BlockPos pos : cells) {
            helper.setBlock(pos, ModBlocks.FISH_TANK.get().defaultBlockState());
            addWater(helper, pos, player);
        }
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(a));
        check(helper, FishTankBlockEntity.totalWaterMb(cluster) == 4000, "four buckets did not stay in the cluster");
        check(helper, FishTankWaterLayout.swimmableWaterCells(cluster.stream()
                        .map(FishTankBlockEntity::getBlockPos).toList(), 4000).size() == 4,
                "every connected cell should be swimmable");
        FishTankWaterLayout.WaterVolume volume = FishTankWaterLayout.compute(
                cluster.stream().map(FishTankBlockEntity::getBlockPos).toList(), 2000.0F);
        check(helper, Math.abs(volume.surfaceWorldY()
                        - (helper.absolutePos(a).getY() + 0.5075D)) < 1.0E-3D,
                "half-filled tank surface was not even: " + volume.surfaceWorldY());
        for (FishTankWaterLayout.CellWater cell : volume.cells()) {
            check(helper, Math.abs(cell.yMax() - 0.5075F) < 1.0E-3F,
                    "cell water height differed across cells: " + cell.yMax());
        }
        ItemStack fifth = new ItemStack(Items.WATER_BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, fifth);
        check(helper, use(helper, a, fifth, player) != InteractionResult.SUCCESS, "full tank accepted a fifth bucket");
        check(helper, FishTankBlockEntity.totalWaterMb(cluster) == 4000, "full tank exceeded its capacity");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void verticalStackFillsBottomTierFirst(GameTestHelper helper) {
        BlockPos lower = new BlockPos(1, 2, 1);
        BlockPos upper = lower.above();
        helper.setBlock(lower, ModBlocks.FISH_TANK.get().defaultBlockState());
        helper.setBlock(upper, ModBlocks.FISH_TANK.get().defaultBlockState());
        Player player = helper.makeMockSurvivalPlayer();
        addWater(helper, lower, player);
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(lower));
        List<BlockPos> cells = cluster.stream().map(FishTankBlockEntity::getBlockPos).toList();
        FishTankWaterLayout.WaterVolume oneBucket = FishTankWaterLayout.compute(cells, 1000.0F);
        check(helper, oneBucket.byPos().get(helper.absolutePos(lower)).yMax() >= 0.999F,
                "bottom tier was not filled first");
        check(helper, !oneBucket.byPos().get(helper.absolutePos(upper)).hasWater(),
                "top tier had water with a single bucket");
        addWater(helper, lower, player);
        FishTankWaterLayout.WaterVolume twoBuckets = FishTankWaterLayout.compute(cells, 2000.0F);
        check(helper, Math.abs(twoBuckets.byPos().get(helper.absolutePos(upper)).yMax() - 0.89F) < 1.0E-3F,
                "top tier did not fill after the second bucket");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void emptyBucketScoopsWaterButKeepsFishSafe(GameTestHelper helper) {
        BlockPos a = new BlockPos(0, 2, 1);
        BlockPos b = a.east();
        helper.setBlock(a, ModBlocks.FISH_TANK.get().defaultBlockState());
        helper.setBlock(b, ModBlocks.FISH_TANK.get().defaultBlockState());
        Player player = helper.makeMockSurvivalPlayer();
        addWater(helper, a, player);
        addWater(helper, b, player);
        ItemStack fish = smallBucket();
        player.setItemInHand(InteractionHand.MAIN_HAND, fish);
        check(helper, use(helper, a, fish, player) == InteractionResult.SUCCESS, "fish was not released");
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(a));
        check(helper, FishTankBlockEntity.totalWaterMb(cluster) == 2000, "setup water was wrong");

        ItemStack empty = new ItemStack(Items.BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, empty);
        check(helper, use(helper, a, empty, player) == InteractionResult.SUCCESS, "empty bucket did not scoop water");
        check(helper, FishTankBlockEntity.totalWaterMb(cluster) == 1000, "scoop did not remove one bucket");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem() == Items.WATER_BUCKET,
                "scoop did not return a water bucket");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 1, "scoop removes fish");

        ItemStack second = new ItemStack(Items.BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, second);
        check(helper, use(helper, a, second, player) != InteractionResult.SUCCESS,
                "second scoop was allowed to drop below the fish water reserve");
        check(helper, FishTankBlockEntity.totalWaterMb(cluster) == 1000, "reserve water was drained");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 1, "fish was lost after refused scoop");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fluidCapabilityMovesWaterThroughCluster(GameTestHelper helper) {
        BlockPos a = new BlockPos(0, 2, 1);
        BlockPos b = a.east();
        helper.setBlock(a, ModBlocks.FISH_TANK.get().defaultBlockState());
        helper.setBlock(b, ModBlocks.FISH_TANK.get().defaultBlockState());
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(a));
                    IFluidHandler fluids = ForgeTestSupport.fluids(
                    helper.getLevel(), helper.absolutePos(a), Direction.NORTH);
        check(helper, fluids != null, "fish tank has no fluid capability");
        check(helper, fluids.fill(new FluidStack(Fluids.LAVA, 500), IFluidHandler.FluidAction.EXECUTE) == 0,
                "fish tank accepted lava");
        int filled = fluids.fill(new FluidStack(Fluids.WATER, 1500), IFluidHandler.FluidAction.EXECUTE);
        check(helper, filled == 1500, "fluid capability did not add water: " + filled);
        check(helper, FishTankBlockEntity.totalWaterMb(cluster) == 1500, "capability fill did not reach the cluster");
        check(helper, fluids.getTankCapacity(0) == 2000, "cluster capacity should be two blocks");
        int drained = fluids.drain(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE).getAmount();
        check(helper, drained == 1000, "fluid capability did not drain water: " + drained);
        check(helper, FishTankBlockEntity.totalWaterMb(cluster) == 500, "capability drain left the wrong amount");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void stackedEmptyBucketsScoopOnlyOne(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.FISH_TANK.get().defaultBlockState());
        Player player = helper.makeMockSurvivalPlayer();
        addWater(helper, pos, player);
        ItemStack stack = new ItemStack(Items.BUCKET, 16);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        check(helper, useOnly(helper, pos, stack, player) == InteractionResult.SUCCESS,
                "stacked empty buckets did not scoop water");
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        check(helper, held.is(Items.BUCKET) && held.getCount() == 15,
                "expected 15 remaining empty buckets, got " + held);
        int waterBuckets = 0;
        for (ItemStack slot : player.getInventory().items) {
            if (slot.is(Items.WATER_BUCKET)) {
                waterBuckets += slot.getCount();
            }
        }
        check(helper, waterBuckets == 1, "expected 1 filled water bucket in inventory, got " + waterBuckets);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void refusedBucketClickDoesNotTakeFish(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.FISH_TANK.get().defaultBlockState());
        Player player = helper.makeMockSurvivalPlayer();
        addWater(helper, pos, player);
        ItemStack fish = smallBucket();
        player.setItemInHand(InteractionHand.MAIN_HAND, fish);
        check(helper, useOnly(helper, pos, fish, player) == InteractionResult.SUCCESS, "fish was not released");
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(pos));

        ItemStack empty = new ItemStack(Items.BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, empty);
        check(helper, useOnly(helper, pos, empty, player) == InteractionResult.CONSUME,
                "refused empty bucket must return CONSUME instead of falling through to useWithoutItem");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 1, "fish was taken on refused empty bucket");

        ItemStack fullWater = new ItemStack(Items.WATER_BUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, fullWater);
        check(helper, useOnly(helper, pos, fullWater, player) == InteractionResult.CONSUME,
                "refused water bucket on full tank must return CONSUME");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 1, "fish was taken on full tank water bucket");
        helper.succeed();
    }

    private static InteractionResult use(GameTestHelper helper, BlockPos pos, ItemStack stack, Player player) {
        BlockPos abs = helper.absolutePos(pos);
        BlockState state = helper.getLevel().getBlockState(abs);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs),
                net.minecraft.core.Direction.UP, abs, false);
        return ForgeTestSupport.useItemOn(state, stack, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
    }

    private static InteractionResult useOnly(GameTestHelper helper, BlockPos pos, ItemStack stack, Player player) {
        BlockPos abs = helper.absolutePos(pos);
        BlockState state = helper.getLevel().getBlockState(abs);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(abs),
                net.minecraft.core.Direction.UP, abs, false);
        return ForgeTestSupport.useItemOnOnly(state, abs, stack, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
    }

    private static ItemStack smallBucket() {
        ItemStack bucket = FishSpecies.SHRIMP.bucketStack();
        FishBucket.capture(bucket, new FishSizeData(0.4F, FishTier.SMALL));
        return bucket;
    }

    private static ItemStack bigBucket(FishSizeData data) {
        ItemStack bucket = FishSpecies.TUNA.bucketStack();
        FishBucket.capture(bucket, data);
        return bucket;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
