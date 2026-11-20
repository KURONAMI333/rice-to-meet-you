package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;
import com.kuronami.ricetomeetyou.work.WorkResult;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** P2-5a: フライパンの玉子焼き、巻きすのゲート、巻物・軍艦・玉子の握り、捌く時のいくら・たらこ。 */
@GameTestHolder("rice_to_meet_you")
public class W5aSushiGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tamagoyakiIsMadeInTheFryingPan(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.PAN.get().defaultBlockState());
        helper.setBlock(VESSEL.below(), Blocks.CAMPFIRE.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
        DeviceBlockEntity device = helper.getBlockEntity(VESSEL);
        BlockPos abs = helper.absolutePos(VESSEL);
        IItemHandler port = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, port != null, "the pan has no item port");
        port.insertItem(DeviceBlockEntity.INPUT_A, new ItemStack(Items.EGG), false);
        port.insertItem(DeviceBlockEntity.INPUT_B, new ItemStack(ModItems.DASHI.get()), false);
        Player cook = player(helper, VESSEL);
        check(helper, helper.getBlockState(VESSEL).useWithoutItem(helper.getLevel(), cook, hit(abs))
                == InteractionResult.SUCCESS, "the pan did not start the turning work");
        WorkRecordManager.complete(cook.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT), device);
        for (int i = 0; i < 60; i++) {
            device.serverTick();
        }
        ItemStack tamago = device.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, tamago.getItem() == ModItems.TAMAGOYAKI.get(), "the pan did not make tamagoyaki");
        check(helper, ModDataComponents.getQuality(tamago) == Quality.SUPERB,
                "tamagoyaki did not get the work quality");
        cleanup();
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void rollingNeedsTheMakisu(GameTestHelper helper) {
        face(helper, TABLE);
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, 0.625D, new ItemStack(ModItems.NORI.get()));
        place(helper, state, abs, 0.875D, new ItemStack(ModItems.TUNA_AKAMI_FILLET.get()));
        Player bare = player(helper, TABLE);
        int before = WorkRecordManager.recordCount();
        check(helper, state.useWithoutItem(helper.getLevel(), bare, hit(abs, 0.875D))
                == InteractionResult.PASS, "a roll started without the makisu");
        check(helper, WorkRecordManager.recordCount() == before, "work was recorded without the makisu");
        ItemStack makisu = new ItemStack(ModItems.MAKISU.get());
        Player installer = sneaking(helper, TABLE);
        check(helper, state.useItemOn(makisu, helper.getLevel(), installer, InteractionHand.MAIN_HAND,
                hit(abs, 0.125D)) == ItemInteractionResult.SUCCESS, "the makisu was not placed");
        check(helper, state.useWithoutItem(helper.getLevel(), bare, hit(abs, 0.875D))
                == InteractionResult.SUCCESS, "a roll did not start with the makisu");
        check(helper, WorkRecordManager.recordCount() == before + 1, "no roll work was recorded");
        complete(helper, TABLE, bare);
        check(helper, !drop(helper, ModItems.TEKKA_MAKI.get()).isEmpty(),
                "rolling with the makisu did not make tekka maki");
        cleanup();
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tekkaMakiIsServedAndEaten(GameTestHelper helper) {
        serve(helper, "tekka maki", new ItemStack(ModItems.NORI.get()),
                new ItemStack(ModItems.TUNA_AKAMI_FILLET.get()), true, ModItems.TEKKA_MAKI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void futomakiIsServedAndEaten(GameTestHelper helper) {
        serve(helper, "futomaki", new ItemStack(ModItems.TAMAGOYAKI.get()),
                new ItemStack(ModItems.NORI.get()), true, ModItems.FUTOMAKI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void temakiIsServedAndEaten(GameTestHelper helper) {
        serve(helper, "temaki", new ItemStack(ModItems.NORI.get()),
                new ItemStack(ModItems.SALMON_FILLET.get()), true, ModItems.TEMAKI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void inariIsServedAndEaten(GameTestHelper helper) {
        serve(helper, "inari", new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.FRIED_TOFU.get()), false, ModItems.INARI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikuraGunkanIsServedAndEaten(GameTestHelper helper) {
        serve(helper, "ikura gunkan", new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.IKURA.get()), false, ModItems.IKURA_GUNKAN.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void uniGunkanIsServedAndEaten(GameTestHelper helper) {
        serve(helper, "uni gunkan", new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.SEA_URCHIN.get()), false, ModItems.UNI_GUNKAN.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tarakoGunkanIsServedAndEaten(GameTestHelper helper) {
        serve(helper, "tarako gunkan", new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.TARAKO.get()), false, ModItems.TARAKO_GUNKAN.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void negitoroGunkanIsServedAndEaten(GameTestHelper helper) {
        serve(helper, "negitoro gunkan", new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.TUNA_TORO_FILLET.get()), false, ModItems.NEGITORO_GUNKAN.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tunamayoGunkanIsServedAndEaten(GameTestHelper helper) {
        serve(helper, "tunamayo gunkan", new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.MAYONNAISE.get()), false, ModItems.TUNAMAYO_GUNKAN.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tamagoNigiriIsServedAndEaten(GameTestHelper helper) {
        serve(helper, "tamago nigiri", new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.TAMAGOYAKI.get()), false, ModItems.TAMAGO_NIGIRI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void cuttingSalmonGivesIkuraAndCodGivesTarako(GameTestHelper helper) {
        check(helper, !cutFish(helper, Items.SALMON, ModItems.IKURA.get()).isEmpty(),
                "cutting salmon gave no ikura");
        check(helper, !cutFish(helper, Items.COD, ModItems.TARAKO.get()).isEmpty(),
                "cutting cod gave no tarako");
        cleanup();
        helper.succeed();
    }

    private static ItemStack cutFish(GameTestHelper helper, Item fish, Item byproduct) {
        for (int x = 0; x <= 2; x++) {
            helper.setBlock(new BlockPos(x, 1, 1), ModBlocks.PREP_TABLE.get().defaultBlockState()
                    .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        ItemStack knife = new ItemStack(ModItems.KNIFE.get());
        state.useItemOn(knife, helper.getLevel(), sneaking(helper, TABLE), InteractionHand.MAIN_HAND,
                hit(abs, 0.125D));
        state.useItemOn(new ItemStack(fish), helper.getLevel(), sneaking(helper, TABLE),
                InteractionHand.MAIN_HAND, hit(abs, 0.625D));
        Player bare = player(helper, TABLE);
        check(helper, state.useWithoutItem(helper.getLevel(), bare, hit(abs, 0.625D))
                == InteractionResult.SUCCESS, "cutting did not start");
        WorkRecordManager.complete(bare.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), helper.getBlockEntity(TABLE));
        return drop(helper, byproduct);
    }

    private static void serve(GameTestHelper helper, String name, ItemStack first, ItemStack second,
                              boolean withMakisu, Item expected) {
        face(helper, TABLE);
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, 0.625D, first);
        place(helper, state, abs, 0.875D, second);
        if (withMakisu) {
            state.useItemOn(new ItemStack(ModItems.MAKISU.get()), helper.getLevel(), sneaking(helper, TABLE),
                    InteractionHand.MAIN_HAND, hit(abs, 0.125D));
        }
        Player cook = player(helper, TABLE);
        check(helper, state.useWithoutItem(helper.getLevel(), cook, hit(abs, 0.875D))
                == InteractionResult.SUCCESS, name + " did not start");
        complete(helper, TABLE, cook);
        ItemStack dish = drop(helper, expected);
        check(helper, !dish.isEmpty(), name + " was not made");
        check(helper, ModDataComponents.getQuality(dish) == Quality.SUPERB, name + " lost its quality");

        helper.getLevel().destroyBlock(helper.absolutePos(VESSEL), false);
        helper.setBlock(VESSEL, ModBlocks.SUSHI_GETA.get().defaultBlockState());
        BlockPos vesselAbs = helper.absolutePos(VESSEL);
        BlockHitResult vesselHit = new BlockHitResult(new Vec3(vesselAbs.getX() + 0.5D,
                vesselAbs.getY() + 1.0D, vesselAbs.getZ() + 0.5D), Direction.UP, vesselAbs, false);
        check(helper, helper.getBlockState(VESSEL).useItemOn(dish, helper.getLevel(),
                player(helper, VESSEL), InteractionHand.MAIN_HAND, vesselHit) == ItemInteractionResult.SUCCESS,
                name + " was not placed on the sushi geta");
        VesselBlockEntity vessel = helper.getBlockEntity(VESSEL);
        check(helper, vessel.contents().count() == 1
                && vessel.contents().placedItems().get(0).getItem() == expected,
                name + " was not served on the sushi geta");
        check(helper, com.kuronami.ricetomeetyou.serving.VesselBlock.eatFrom(
                helper.getLevel(), vesselAbs, vessel, player(helper, VESSEL)), name + " was not eaten");
        check(helper, helper.getBlockState(VESSEL).is(Blocks.AIR), name + " did not return the sushi geta");
        cleanup();
    }

    private static void place(GameTestHelper helper, BlockState state, BlockPos abs, double z, ItemStack stack) {
        check(helper, state.useItemOn(stack, helper.getLevel(), player(helper, TABLE), InteractionHand.MAIN_HAND,
                hit(abs, z)) == ItemInteractionResult.SUCCESS, "material was not placed: " + stack);
    }

    private static void complete(GameTestHelper helper, BlockPos local, Player cook) {
        BlockPos abs = helper.absolutePos(local);
        var outcome = WorkRecordManager.complete(cook.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), helper.getBlockEntity(local));
        check(helper, outcome.result() == WorkResult.COMPLETED, "the work was discarded");
        check(helper, outcome.quality() == Quality.SUPERB, "the work quality is wrong");
    }

    private static ItemStack drop(GameTestHelper helper, Item expected) {
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == expected) {
                return entity.getItem();
            }
        }
        return ItemStack.EMPTY;
    }

    private static void face(GameTestHelper helper, BlockPos local) {
        helper.setBlock(local, ModBlocks.PREP_TABLE.get().defaultBlockState()
                .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
    }

    private static Player player(GameTestHelper helper, BlockPos local) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(local)));
        return player;
    }

    private static Player sneaking(GameTestHelper helper, BlockPos local) {
        Player player = player(helper, local);
        player.setPose(Pose.CROUCHING);
        return player;
    }

    private static BlockHitResult hit(BlockPos abs, double z) {
        return new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + z),
                Direction.UP, abs, false);
    }

    private static BlockHitResult hit(BlockPos abs) {
        return new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
    }

    private static void cleanup() {
        WaitTime.setSpeedMultiplierOverride(null);
        WorkRecordManager.cancel(UUID.fromString("00000000-0000-0000-0000-000000000001"), TABLE);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
