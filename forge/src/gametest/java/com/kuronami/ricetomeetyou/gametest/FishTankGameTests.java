package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.fish.FishBucket;
import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.gather.FishTankRules;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.register.ModBlocks;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.Vec3;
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
