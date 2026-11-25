package com.kuronami.ricetomeetyou.gametest;

import java.util.List;
import java.util.UUID;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.device.WaitTime;
import com.kuronami.ricetomeetyou.prep.PrepTableBlock;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlock;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;
import com.kuronami.ricetomeetyou.skillcheck.CheckOutcome;
import com.kuronami.ricetomeetyou.work.WorkRecordManager;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class FakePlayerAutoWorkGameTests {

    private static final BlockPos DEVICE = new BlockPos(1, 2, 1);
    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos CHAWAN = new BlockPos(1, 2, 1);
    private static final ResourceLocation LAVA = new ResourceLocation("minecraft", "lava");

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fakePlayerGrindsAndPoundsAtRegular(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(DEVICE);
        int records = WorkRecordManager.recordCount();
        int shared = WorkRecordManager.sharedRecordCount();

        DeviceBlockEntity mill = device(helper, ModBlocks.STONE_MILL.get(),
                new ItemStack(GametestItems.STONE_MILL_INPUT.get()), ItemStack.EMPTY);
        Player millWorker = fakePlayer(helper, abs, ItemStack.EMPTY);
        check(helper, ForgeTestSupport.noItemUse(state(helper), helper.getLevel(), millWorker, hit(abs)) == InteractionResult.SUCCESS,
                "a fake player did not start the stone mill");
        check(helper, WorkRecordManager.recordCount() == records, "the stone mill made a needle record");
        tick(mill, 5);
        ItemStack flour = mill.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, flour.getItem() == Items.HAY_BLOCK, "the stone mill produced no flour");
        check(helper, ModDataComponents.getQuality(flour) == Quality.REGULAR,
                "the stone mill did not produce regular flour");

        helper.setBlock(DEVICE, Blocks.AIR.defaultBlockState());
        DeviceBlockEntity mortar = device(helper, ModBlocks.MORTAR.get(),
                new ItemStack(Items.WHEAT), ItemStack.EMPTY);
        Player pounder = fakePlayer(helper, abs, ItemStack.EMPTY);
        check(helper, ForgeTestSupport.noItemUse(state(helper), helper.getLevel(), pounder, hit(abs)) == InteractionResult.SUCCESS,
                "a fake player did not start the mortar");
        check(helper, WorkRecordManager.sharedRecordCount() == shared, "the mortar made a shared needle record");
        tick(mortar, 5);
        ItemStack mochi = mortar.stackInSlot(DeviceBlockEntity.OUTPUT);
        check(helper, mochi.getItem() == Items.HAY_BLOCK, "the mortar produced no result");
        check(helper, ModDataComponents.getQuality(mochi) == Quality.REGULAR,
                "the mortar did not produce a regular result");
        check(helper, WorkRecordManager.recordCount() == records
                && WorkRecordManager.sharedRecordCount() == shared, "a fake player left needle records");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fakePlayerTurnsAndFriesDevicesWithoutNeedle(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(DEVICE);
        int records = WorkRecordManager.recordCount();
        helper.setBlock(DEVICE.below(), Blocks.CAMPFIRE.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            DeviceBlockEntity grill = device(helper, ModBlocks.GRILL.get(),
                    new ItemStack(GametestItems.GRILL_INPUT.get()), ItemStack.EMPTY);
            boolean grillStarted = ForgeTestSupport.noItemUse(state(helper), helper.getLevel(), fakePlayer(helper, abs, ItemStack.EMPTY), hit(abs)) == InteractionResult.SUCCESS;
            check(helper, grillStarted, "a fake player did not start the grill: recipe=" + grill.currentRecipe()
                    + " kind=" + grill.deviceKind() + " fluid=" + grill.fluidId()
                    + " water=" + grill.fluidAmount() + " output=" + grill.stackInSlot(DeviceBlockEntity.OUTPUT));
            tick(grill, 5);
            check(helper, grill.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.BAKED_POTATO,
                    "the grill produced no baked potato");

            helper.setBlock(DEVICE, Blocks.AIR.defaultBlockState());
            DeviceBlockEntity pan = device(helper, ModBlocks.PAN.get(),
                    new ItemStack(GametestItems.RICE.get()), ItemStack.EMPTY);
            check(helper, ForgeTestSupport.noItemUse(state(helper), helper.getLevel(), fakePlayer(helper, abs, ItemStack.EMPTY), hit(abs)) == InteractionResult.SUCCESS,
                    "a fake player did not start the pan");
            tick(pan, 20);
            ItemStack roasted = pan.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, roasted.getItem() == ModItems.ROASTED_RICE.get(), "the pan produced no roasted rice");
            check(helper, ModDataComponents.getQuality(roasted) == Quality.REGULAR,
                    "the pan did not produce regular roasted rice");

            helper.setBlock(DEVICE, Blocks.AIR.defaultBlockState());
            DeviceBlockEntity fryer = device(helper, ModBlocks.FRYER.get(),
                    new ItemStack(GametestItems.FRYER_INPUT.get()), ItemStack.EMPTY);
            check(helper, fryer.fillFluid(LAVA, 1000, false) == 1000, "the fryer did not accept lava");
            check(helper, ForgeTestSupport.noItemUse(state(helper), helper.getLevel(), fakePlayer(helper, abs, ItemStack.EMPTY), hit(abs)) == InteractionResult.SUCCESS,
                    "a fake player did not start the fryer");
            tick(fryer, 5);
            check(helper, fryer.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.COOKED_CHICKEN,
                    "the fryer produced no cooked chicken");
            check(helper, WorkRecordManager.recordCount() == records, "a fake player left needle records");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fakePlayerStrainerOnPotRunsAutoWork(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(DEVICE);
        helper.setBlock(DEVICE.below(), Blocks.CAMPFIRE.defaultBlockState());
        DeviceBlockEntity pot = device(helper, ModBlocks.POT.get(),
                new ItemStack(GametestItems.POT_INPUT.get()), ItemStack.EMPTY);
        check(helper, pot.fillWater(1000, false) == 1000, "the pot did not fill with water");
        int records = WorkRecordManager.recordCount();
        ItemStack strainer = new ItemStack(ModItems.NOODLE_STRAINER.get());
        Player deployer = fakePlayer(helper, abs, strainer);
        check(helper, ForgeTestSupport.useItemOn(state(helper), strainer, helper.getLevel(), deployer, InteractionHand.MAIN_HAND, hit(abs)) == InteractionResult.SUCCESS,
                "a fake player holding a strainer did not start the pot");
        check(helper, deployer.getItemInHand(InteractionHand.MAIN_HAND).getItem() == ModItems.NOODLE_STRAINER.get(),
                "the strainer was consumed");
        check(helper, WorkRecordManager.recordCount() == records, "the pot made a needle record");
        tick(pot, 5);
        check(helper, pot.stackInSlot(DeviceBlockEntity.OUTPUT).getItem() == Items.COOKED_SALMON,
                "the pot produced no cooked salmon");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void normalPlayersStillStartNeedleRecordsOnDevices(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(DEVICE);
        int records = WorkRecordManager.recordCount();
        int shared = WorkRecordManager.sharedRecordCount();

        DeviceBlockEntity mill = device(helper, ModBlocks.STONE_MILL.get(),
                new ItemStack(GametestItems.STONE_MILL_INPUT.get()), ItemStack.EMPTY);
        Player cook = normalPlayer(helper, abs, ItemStack.EMPTY);
        check(helper, ForgeTestSupport.noItemUse(state(helper), helper.getLevel(), cook, hit(abs)) == InteractionResult.SUCCESS,
                "a normal player did not start the stone mill");
        check(helper, WorkRecordManager.recordCount() == records + 1, "the mill did not start a needle record");
        tick(mill, 5);
        check(helper, mill.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                "the mill finished without the needle result");
        WorkRecordManager.discard(cook.getUUID(), abs);

        helper.setBlock(DEVICE, Blocks.AIR.defaultBlockState());
        device(helper, ModBlocks.MORTAR.get(), new ItemStack(Items.WHEAT), ItemStack.EMPTY);
        Player pounder = normalPlayer(helper, abs, ItemStack.EMPTY);
        check(helper, ForgeTestSupport.noItemUse(state(helper), helper.getLevel(), pounder, hit(abs)) == InteractionResult.SUCCESS,
                "a normal player did not start the mortar");
        check(helper, WorkRecordManager.sharedRecordCount() == shared + 1,
                "the mortar did not start a shared needle record");
        WorkRecordManager.discard(pounder.getUUID(), abs);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fakePlayerCutsFishOnPrepTableWithoutNeedle(GameTestHelper helper) {
        faceTable(helper);
        BlockPos abs = helper.absolutePos(TABLE);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, TABLE);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        table.setMaterial(new ItemStack(Items.SALMON));
        int records = WorkRecordManager.recordCount();
        ItemStack knife = new ItemStack(ModItems.KNIFE.get());
        Player deployer = fakePlayer(helper, abs, knife);
        check(helper, ForgeTestSupport.useItemOn(helper.getBlockState(TABLE), knife, helper.getLevel(), deployer, InteractionHand.MAIN_HAND, tableHit(abs)) == InteractionResult.SUCCESS,
                "a fake player holding a knife did not start cutting");
        check(helper, WorkRecordManager.recordCount() == records, "cutting made a needle record");
        check(helper, table.material().isEmpty(), "the fish was not cut");
        check(helper, dropOf(helper, ModItems.SALMON_FILLET.get()) != null,
                "cutting did not drop a fillet");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fakePlayerGripsNigiriAtRegularQuality(GameTestHelper helper) {
        faceTable(helper);
        BlockPos abs = helper.absolutePos(TABLE);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, TABLE);
        table.setMaterial(new ItemStack(ModItems.SUSHI_RICE.get()));
        int records = WorkRecordManager.recordCount();
        ItemStack fillet = new ItemStack(ModItems.SALMON_FILLET.get());
        Player deployer = fakePlayer(helper, abs, fillet);
        check(helper, ForgeTestSupport.useItemOn(helper.getBlockState(TABLE), fillet, helper.getLevel(), deployer, InteractionHand.MAIN_HAND, secondHit(abs)) == InteractionResult.SUCCESS,
                "a fake player did not place the fillet on the second area");
        check(helper, ForgeTestSupport.noItemUse(helper.getBlockState(TABLE), helper.getLevel(), deployer, secondHit(abs)) == InteractionResult.SUCCESS,
                "a fake player did not start gripping");
        check(helper, WorkRecordManager.recordCount() == records, "gripping made a needle record");
        ItemStack nigiri = dropOf(helper, ModItems.SALMON_NIGIRI.get());
        check(helper, nigiri != null, "gripping dropped no nigiri");
        check(helper, ModDataComponents.getQuality(nigiri) == Quality.REGULAR,
                "the gripped nigiri was not regular");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fakePlayerAdvancesPrepStrokeWithoutNeedle(GameTestHelper helper) {
        faceTable(helper);
        BlockPos abs = helper.absolutePos(TABLE);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, TABLE);
        table.setTool(new ItemStack(ModItems.KNIFE.get()));
        table.setMaterial(new ItemStack(ModItems.SOBA_DOUGH.get()));
        int records = WorkRecordManager.recordCount();
        ItemStack knife = new ItemStack(ModItems.KNIFE.get());
        Player deployer = fakePlayer(helper, abs, knife);
        for (int stroke = 0; stroke < 3; stroke++) {
            check(helper, ForgeTestSupport.useItemOn(helper.getBlockState(TABLE), knife, helper.getLevel(), deployer, InteractionHand.MAIN_HAND, tableHit(abs)) == InteractionResult.SUCCESS,
                    "stroke " + stroke + " did not advance");
            check(helper, WorkRecordManager.recordCount() == records, "a stroke made a needle record");
        }
        check(helper, Integer.valueOf(3).equals(ModDataComponents.get(table.material(), ModDataComponents.PREP_STROKES)),
                "the dough did not take all three strokes");
        deployer.setPose(net.minecraft.world.entity.Pose.CROUCHING);
        deployer.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        check(helper, ForgeTestSupport.noItemUse(helper.getBlockState(TABLE), helper.getLevel(), deployer, tableHit(abs)) == InteractionResult.SUCCESS, "the prepared noodles could not be taken");
        check(helper, hasItem(deployer, ModItems.SOBA_NOODLES.get()),
                "taking the prepared dough did not give soba noodles");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fakePlayerWhisksMatchaAtRegularQuality(GameTestHelper helper) {
        VesselBlockEntity vessel = freshChawan(helper);
        BlockPos abs = helper.absolutePos(CHAWAN);
        Player server = normalPlayer(helper, abs, new ItemStack(ModItems.MATCHA_POWDER.get()));
        check(helper, VesselBlock.placeOn(helper.getLevel(), abs, vessel,
                server.getItemInHand(InteractionHand.MAIN_HAND), server, vesselHit(abs, 0.1F, 0.1F)),
                "the powder was not placed");
        Player pourer = normalPlayer(helper, abs, new ItemStack(ModItems.HOT_WATER.get()));
        check(helper, VesselBlock.placeOn(helper.getLevel(), abs, vessel,
                pourer.getItemInHand(InteractionHand.MAIN_HAND), pourer, vesselHit(abs, 0.5F, 0.1F)),
                "the hot water was not placed");
        int records = WorkRecordManager.recordCount();
        ItemStack whisk = new ItemStack(ModItems.CHASEN.get());
        Player deployer = fakePlayer(helper, abs, whisk);
        check(helper, ForgeTestSupport.useItemOn(helper.getBlockState(CHAWAN), whisk, helper.getLevel(), deployer, InteractionHand.MAIN_HAND, vesselHit(abs, 0.5F, 0.5F)) == InteractionResult.SUCCESS,
                "a fake player with a whisk did not mix the matcha");
        check(helper, WorkRecordManager.recordCount() == records, "mixing made a needle record");
        check(helper, deployer.getItemInHand(InteractionHand.MAIN_HAND).getItem() == ModItems.CHASEN.get(),
                "the whisk was consumed");
        check(helper, vessel.contents().count() == 1, "the chawan does not hold one dish");
        ItemStack matcha = vessel.contents().placedItems().get(0);
        check(helper, matcha.getItem() == ModItems.MATCHA.get(), "the whisk made the wrong dish");
        check(helper, ModDataComponents.getQuality(matcha) == Quality.REGULAR,
                "the whisked matcha was not regular");
        Player emptyHanded = fakePlayer(helper, abs, ItemStack.EMPTY);
        ForgeTestSupport.noItemUse(helper.getBlockState(CHAWAN), helper.getLevel(), emptyHanded, vesselHit(abs, 0.5F, 0.5F));
        check(helper, vessel.contents().count() == 1
                && vessel.contents().placedItems().get(0).getItem() == ModItems.MATCHA.get(),
                "an empty-handed fake player ate the matcha from the chawan");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void normalPlayersStillStartNeedlesOnPrepAndVessel(GameTestHelper helper) {
        faceTable(helper);
        BlockPos tableAbs = helper.absolutePos(TABLE);
        PrepTableBlockEntity table = ForgeTestSupport.blockEntity(helper, TABLE);
        table.setMaterial(new ItemStack(Items.SALMON));
        int records = WorkRecordManager.recordCount();
        ItemStack knife = new ItemStack(ModItems.KNIFE.get());
        Player cook = normalPlayer(helper, tableAbs, knife);
        check(helper, ForgeTestSupport.useItemOn(helper.getBlockState(TABLE), knife, helper.getLevel(), cook, InteractionHand.MAIN_HAND, tableHit(tableAbs)) == InteractionResult.SUCCESS,
                "a normal player did not start cutting");
        check(helper, WorkRecordManager.recordCount() == records + 1, "cutting did not start a needle record");
        WorkRecordManager.discard(cook.getUUID(), tableAbs);

        VesselBlockEntity vessel = freshChawan(helper);
        BlockPos vesselAbs = helper.absolutePos(CHAWAN);
        Player server = normalPlayer(helper, vesselAbs, new ItemStack(ModItems.MATCHA_POWDER.get()));
        VesselBlock.placeOn(helper.getLevel(), vesselAbs, vessel,
                server.getItemInHand(InteractionHand.MAIN_HAND), server, vesselHit(vesselAbs, 0.1F, 0.1F));
        Player pourer = normalPlayer(helper, vesselAbs, new ItemStack(ModItems.HOT_WATER.get()));
        VesselBlock.placeOn(helper.getLevel(), vesselAbs, vessel,
                pourer.getItemInHand(InteractionHand.MAIN_HAND), pourer, vesselHit(vesselAbs, 0.5F, 0.1F));
        ItemStack whisk = new ItemStack(ModItems.CHASEN.get());
        Player mixer = normalPlayer(helper, vesselAbs, whisk);
        check(helper, ForgeTestSupport.useItemOn(helper.getBlockState(CHAWAN), whisk, helper.getLevel(), mixer, InteractionHand.MAIN_HAND, vesselHit(vesselAbs, 0.5F, 0.5F)) == InteractionResult.SUCCESS,
                "a normal player did not start the whisk");
        check(helper, WorkRecordManager.recordCount() == records + 1, "the whisk did not start a needle record");
        WorkRecordManager.discard(mixer.getUUID(), vesselAbs);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void autoIgnoresIkejimeButManualWorkKeepsIt(GameTestHelper helper) {
        BlockPos abs = helper.absolutePos(DEVICE);
        helper.setBlock(DEVICE.below(), Blocks.CAMPFIRE.defaultBlockState());
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            DeviceBlockEntity autoGrill = device(helper, ModBlocks.GRILL.get(), ikejimeSalmon(),
                    new ItemStack(ModItems.SALT.get()));
            check(helper, ForgeTestSupport.noItemUse(state(helper), helper.getLevel(), fakePlayer(helper, abs, ItemStack.EMPTY), hit(abs)) == InteractionResult.SUCCESS,
                    "a fake player did not start the ikejime grill");
            tick(autoGrill, 20);
            ItemStack autoDish = autoGrill.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, autoDish.getItem() == ModItems.SALT_GRILLED_SALMON.get(),
                    "the auto grill made the wrong dish");
            check(helper, ModDataComponents.getQuality(autoDish) == Quality.REGULAR,
                    "ikejime raised the auto dish above regular");

            helper.setBlock(DEVICE, Blocks.AIR.defaultBlockState());
            DeviceBlockEntity manualGrill = device(helper, ModBlocks.GRILL.get(), ikejimeSalmon(),
                    new ItemStack(ModItems.SALT.get()));
            Player cook = normalPlayer(helper, abs, ItemStack.EMPTY);
            check(helper, ForgeTestSupport.noItemUse(state(helper), helper.getLevel(), cook, hit(abs)) == InteractionResult.SUCCESS,
                    "a normal player did not start the ikejime grill");
            var outcome = WorkRecordManager.complete(cook.getUUID(), Vec3.atCenterOf(abs), abs,
                    List.of(CheckOutcome.MISS), manualGrill);
            check(helper, outcome.result() == com.kuronami.ricetomeetyou.work.WorkResult.COMPLETED,
                    "the manual ikejime work did not complete");
            tick(manualGrill, 20);
            ItemStack manualDish = manualGrill.stackInSlot(DeviceBlockEntity.OUTPUT);
            check(helper, manualDish.getItem() == ModItems.SALT_GRILLED_SALMON.get(),
                    "the manual grill made the wrong dish");
            check(helper, ModDataComponents.getQuality(manualDish) == Quality.FINE,
                    "ikejime did not raise the hand-made dish");
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        helper.succeed();
    }

    private static ItemStack ikejimeSalmon() {
        ItemStack fish = new ItemStack(Items.SALMON);
        ModDataComponents.set(fish, ModDataComponents.IKEJIME, true);
        return fish;
    }

    private static DeviceBlockEntity device(GameTestHelper helper, Block block, ItemStack first, ItemStack second) {
        helper.setBlock(DEVICE, block.defaultBlockState());
        DeviceBlockEntity entity = ForgeTestSupport.blockEntity(helper, DEVICE);
        entity.setStackInSlot(DeviceBlockEntity.INPUT_A, first);
        entity.setStackInSlot(DeviceBlockEntity.INPUT_B, second);
        return entity;
    }

    private static BlockState state(GameTestHelper helper) {
        return helper.getBlockState(DEVICE);
    }

    private static Player fakePlayer(GameTestHelper helper, BlockPos abs, ItemStack held) {
        ServerLevel level = (ServerLevel) helper.getLevel();
        Player player = FakePlayerFactory.get(level,
                new GameProfile(UUID.randomUUID(), "[deployer]"));
        player.setPos(Vec3.atCenterOf(abs).add(0.0D, 0.0D, 3.0D));
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    private static Player normalPlayer(GameTestHelper helper, BlockPos abs, ItemStack held) {
        Player player = helper.makeMockSurvivalPlayer();
        player.setPos(Vec3.atCenterOf(abs).add(0.0D, 0.0D, 3.0D));
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    private static void faceTable(GameTestHelper helper) {
        for (int x = 0; x < 4; x++) {
            helper.setBlock(new BlockPos(x, TABLE.getY(), TABLE.getZ()),
                    ModBlocks.PREP_TABLE.get().defaultBlockState()
                            .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
    }

    private static VesselBlockEntity freshChawan(GameTestHelper helper) {
        helper.setBlock(CHAWAN, ModBlocks.CHAWAN.get().defaultBlockState());
        return ForgeTestSupport.blockEntity(helper, CHAWAN);
    }

    private static BlockHitResult hit(BlockPos abs) {
        return new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
    }

    private static BlockHitResult tableHit(BlockPos abs) {
        return new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + 0.625D),
                Direction.UP, abs, false);
    }

    private static BlockHitResult secondHit(BlockPos abs) {
        return new BlockHitResult(new Vec3(abs.getX() + 0.5D, abs.getY() + 1.0D, abs.getZ() + 0.875D),
                Direction.UP, abs, false);
    }

    private static BlockHitResult vesselHit(BlockPos abs, float u, float v) {
        return new BlockHitResult(new Vec3(abs.getX() + (double) u, abs.getY() + 1.0D, abs.getZ() + (double) v),
                Direction.UP, abs, false);
    }

    private static boolean hasItem(Player player, net.minecraft.world.item.Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack dropOf(GameTestHelper helper, net.minecraft.world.item.Item item) {
        for (var entity : ForgeTestSupport.items(helper)) {
            if (entity.getItem().getItem() == item) {
                return entity.getItem();
            }
        }
        return null;
    }

    private static void tick(DeviceBlockEntity device, int times) {
        for (int i = 0; i < times; i++) {
            device.serverTick();
        }
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
