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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** P2-5a: 2段の台から作る寿司、 tool の分岐、副産物の率、器に戻るまで。 */
@GameTestHolder("rice_to_meet_you")
public class W5aSushiGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos VESSEL = new BlockPos(1, 2, 1);
    private static final BlockPos DEVICE = new BlockPos(2, 2, 2);
    private static final int[] INPUTS = {
            DeviceBlockEntity.INPUT_A, DeviceBlockEntity.INPUT_B, DeviceBlockEntity.INPUT_C };

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tamagoyakiIsMadeInTheFryingPan(GameTestHelper helper) {
        ItemStack tamago = deviceResult(helper, ModBlocks.PAN.get(), true, new ItemStack(Items.EGG),
                new ItemStack(ModItems.DASHI.get()));
        check(helper, tamago.getItem() == ModItems.TAMAGOYAKI.get() && tamago.getCount() == 1,
                "the pan did not make one tamagoyaki");
        check(helper, ModDataComponents.getQuality(tamago) == Quality.SUPERB,
                "tamagoyaki did not get the work quality");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void theSameMaterialsMakeEitherBaseDependingOnTheMakisu(GameTestHelper helper) {
        ItemStack gunkan = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.NORI.get()), false, ModItems.GUNKAN_BASE.get());
        check(helper, gunkan.getCount() == 1, "the rice and nori did not make one gunkan base");
        ItemStack maki = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.NORI.get()), true, ModItems.MAKI_BASE.get());
        check(helper, maki.getCount() == 1, "the rice and nori with the makisu did not make one maki base");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void theSecondRollNeedsTheMakisu(GameTestHelper helper) {
        ItemStack base = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.NORI.get()), true, ModItems.MAKI_BASE.get());
        check(helper, !base.isEmpty(), "the first grip gave an empty maki base");
        int before = WorkRecordManager.recordCount();
        check(helper, startWork(helper, base, new ItemStack(ModItems.TUNA_AKAMI_FILLET.get()), false) == null,
                "a roll started without the makisu");
        check(helper, WorkRecordManager.recordCount() == before, "work was recorded without the makisu");
        ItemStack roll = grip(helper, base, new ItemStack(ModItems.TUNA_AKAMI_FILLET.get()), true,
                ModItems.TEKKA_MAKI.get());
        check(helper, roll.getCount() == 1, "rolling the maki base did not make one tekka maki");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tekkaMakiIsServedAndEaten(GameTestHelper helper) {
        ItemStack base = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.NORI.get()), true, ModItems.MAKI_BASE.get());
        ItemStack dish = grip(helper, base, new ItemStack(ModItems.TUNA_AKAMI_FILLET.get()), true,
                ModItems.TEKKA_MAKI.get());
        serve(helper, "tekka maki", dish, ModItems.TEKKA_MAKI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void temakiIsServedAndEaten(GameTestHelper helper) {
        ItemStack base = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.NORI.get()), false, ModItems.GUNKAN_BASE.get());
        ItemStack dish = grip(helper, base, new ItemStack(ModItems.SALMON_FILLET.get()), false,
                ModItems.TEMAKI.get());
        serve(helper, "temaki", dish, ModItems.TEMAKI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void inariIsServedAndEaten(GameTestHelper helper) {
        ItemStack dish = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.INARI_AGE.get()), false, ModItems.INARI.get());
        serve(helper, "inari", dish, ModItems.INARI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ikuraGunkanIsServedAndEaten(GameTestHelper helper) {
        gunkan(helper, "ikura gunkan", new ItemStack(ModItems.IKURA.get()), ModItems.IKURA_GUNKAN.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void uniGunkanIsServedAndEaten(GameTestHelper helper) {
        gunkan(helper, "uni gunkan", new ItemStack(ModItems.SEA_URCHIN.get()), ModItems.UNI_GUNKAN.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tarakoGunkanIsServedAndEaten(GameTestHelper helper) {
        gunkan(helper, "tarako gunkan", new ItemStack(ModItems.TARAKO.get()), ModItems.TARAKO_GUNKAN.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tunamayoGunkanIsServedAndEaten(GameTestHelper helper) {
        gunkan(helper, "tunamayo gunkan", new ItemStack(ModItems.TUNA_MAYO.get()),
                ModItems.TUNAMAYO_GUNKAN.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tamagoNigiriIsServedAndEaten(GameTestHelper helper) {
        ItemStack dish = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.TAMAGOYAKI.get()), false, ModItems.TAMAGO_NIGIRI.get());
        serve(helper, "tamago nigiri", dish, ModItems.TAMAGO_NIGIRI.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void riceAndFilletStillMakeNigiriNotAGunkan(GameTestHelper helper) {
        Item[] expected = { ModItems.TUNA_AKAMI_NIGIRI.get(), ModItems.TUNA_TORO_NIGIRI.get(),
                ModItems.SALMON_NIGIRI.get() };
        Item[] fillets = { ModItems.TUNA_AKAMI_FILLET.get(), ModItems.TUNA_TORO_FILLET.get(),
                ModItems.SALMON_FILLET.get() };
        for (int i = 0; i < expected.length; i++) {
            ItemStack nigiri = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                    new ItemStack(fillets[i]), false, expected[i]);
            check(helper, nigiri.getCount() == 1 && ModDataComponents.getQuality(nigiri) == Quality.SUPERB,
                    "rice and " + fillets[i] + " did not make one good nigiri");
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void roeByproductsAppearSometimes(GameTestHelper helper) {
        int ikura = 0;
        for (int i = 0; i < 64; i++) {
            clearDrops(helper);
            if (cutFish(helper, Items.SALMON, ModItems.IKURA.get())) {
                ikura++;
            }
        }
        check(helper, ikura >= 1 && ikura < 64, "salmon did not give ikura sometimes: " + ikura + "/64");
        int tarako = 0;
        for (int i = 0; i < 64; i++) {
            clearDrops(helper);
            if (cutFish(helper, Items.COD, ModItems.TARAKO.get())) {
                tarako++;
            }
        }
        check(helper, tarako >= 1 && tarako < 64, "cod did not give tarako sometimes: " + tarako + "/64");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tunaTunaMayoAndSeasonedTofuCanBeMade(GameTestHelper helper) {
        ItemStack tuna = deviceResult(helper, ModBlocks.POT.get(), false,
                new ItemStack(ModItems.TUNA_AKAMI_FILLET.get()),
                new ItemStack(ModItems.SOYBEAN_OIL.get()));
        check(helper, tuna.getItem() == ModItems.TUNA_FLAKES.get() && tuna.getCount() == 1,
                "the pot did not make one tuna");
        ItemStack mayo = prepStroke(helper, new ItemStack(ModItems.TUNA_FLAKES.get()),
                new ItemStack(ModItems.MAYONNAISE.get()), ModItems.TUNA_MAYO.get());
        check(helper, mayo.getCount() == 1, "tuna and mayonnaise did not make one tuna mayo");
        ItemStack age = deviceResult(helper, ModBlocks.POT.get(), false,
                new ItemStack(ModItems.FRIED_TOFU.get()), new ItemStack(Items.SUGAR),
                new ItemStack(ModItems.SOY_SAUCE.get()));
        check(helper, age.getItem() == ModItems.INARI_AGE.get() && age.getCount() == 1,
                "the pot did not season one fried tofu");
        helper.succeed();
    }

    private static void gunkan(GameTestHelper helper, String name, ItemStack topping, Item expected) {
        ItemStack base = grip(helper, new ItemStack(ModItems.SUSHI_RICE.get()),
                new ItemStack(ModItems.NORI.get()), false, ModItems.GUNKAN_BASE.get());
        ItemStack dish = grip(helper, base, topping, false, expected);
        serve(helper, name, dish, expected);
    }

    private static ItemStack grip(GameTestHelper helper, ItemStack material, ItemStack second,
                                  boolean withMakisu, Item expected) {
        Player cook = startWork(helper, material, second, withMakisu);
        check(helper, cook != null, "grip work did not start for " + expected);
        BlockPos abs = helper.absolutePos(TABLE);
        var outcome = WorkRecordManager.complete(cook.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), helper.getBlockEntity(TABLE));
        check(helper, outcome.result() == WorkResult.COMPLETED, "the grip work was discarded");
        check(helper, outcome.quality() == Quality.SUPERB, "the grip quality was wrong");
        ItemStack result = takeDrop(helper, expected);
        check(helper, !result.isEmpty(), "the grip did not make " + expected);
        check(helper, ModDataComponents.getQuality(result) == Quality.SUPERB,
                expected + " lost its quality");
        return result;
    }

    private static Player startWork(GameTestHelper helper, ItemStack material, ItemStack second,
                                    boolean withMakisu) {
        face(helper, TABLE);
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, 0.625D, material);
        place(helper, state, abs, 0.875D, second);
        if (withMakisu) {
            Player installer = sneaking(helper, TABLE);
            check(helper, state.useItemOn(new ItemStack(ModItems.MAKISU.get()), helper.getLevel(), installer,
                    InteractionHand.MAIN_HAND, hit(abs, 0.125D)) == ItemInteractionResult.SUCCESS,
                    "the makisu was not placed");
        }
        Player cook = player(helper, TABLE);
        return state.useWithoutItem(helper.getLevel(), cook, hit(abs, 0.875D)) == InteractionResult.SUCCESS
                ? cook : null;
    }

    private static ItemStack prepStroke(GameTestHelper helper, ItemStack material, ItemStack second,
                                        Item expected) {
        face(helper, TABLE);
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        place(helper, state, abs, 0.625D, material);
        place(helper, state, abs, 0.875D, second);
        check(helper, state.useWithoutItem(helper.getLevel(), player(helper, TABLE), hit(abs, 0.875D))
                == InteractionResult.SUCCESS, "the prep stroke did not start");
        return takeDrop(helper, expected);
    }

    private static ItemStack deviceResult(GameTestHelper helper, Block deviceBlock, boolean handWork,
                                          ItemStack... inputs) {
        helper.setBlock(DEVICE, Blocks.AIR.defaultBlockState());
        helper.setBlock(DEVICE, deviceBlock.defaultBlockState());
        helper.setBlock(DEVICE.below(), Blocks.CAMPFIRE.defaultBlockState());
        DeviceBlockEntity device = helper.getBlockEntity(DEVICE);
        BlockPos abs = helper.absolutePos(DEVICE);
        IItemHandler port = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, abs, Direction.NORTH);
        check(helper, port != null, "the device has no item port");
        for (int i = 0; i < inputs.length; i++) {
            check(helper, port.insertItem(INPUTS[i], inputs[i], false).isEmpty(), "an ingredient was not accepted");
        }
        WaitTime.setSpeedMultiplierOverride(20.0D);
        try {
            if (handWork) {
                Player cook = player(helper, DEVICE);
                check(helper, helper.getBlockState(DEVICE).useWithoutItem(helper.getLevel(), cook, hit(abs))
                        == InteractionResult.SUCCESS, "the device did not start the turning work");
                WorkRecordManager.complete(cook.getUUID(), Vec3.atCenterOf(abs), abs,
                        List.of(CheckOutcome.GREAT), device);
            }
            for (int i = 0; i < 60; i++) {
                device.serverTick();
            }
        } finally {
            WaitTime.setSpeedMultiplierOverride(null);
        }
        return device.stackInSlot(DeviceBlockEntity.OUTPUT).copy();
    }

    private static void serve(GameTestHelper helper, String name, ItemStack dish, Item expected) {
        check(helper, dish.getItem() == expected && dish.getCount() == 1,
                name + " was not one " + expected);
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
        Player eater = player(helper, VESSEL);
        eater.getFoodData().setFoodLevel(4);
        check(helper, com.kuronami.ricetomeetyou.serving.VesselBlock.eatFrom(
                helper.getLevel(), vesselAbs, vessel, eater), name + " was not eaten");
        // 器から食べても満腹度は回復する（DESIGN_COMPILE: 不出来でも満腹度は回復。2026-11-23 W11 の2人試験で、回復しないのを見つけた）
        check(helper, eater.getFoodData().getFoodLevel() > 4,
                name + " eaten from the sushi geta did not restore hunger: " + eater.getFoodData().getFoodLevel());
        check(helper, helper.getBlockState(VESSEL).is(Blocks.AIR), name + " did not return the sushi geta");
        WorkRecordManager.discard(UUID.fromString("00000000-0000-0000-0000-000000000001"), TABLE);
    }

    private static boolean cutFish(GameTestHelper helper, Item fish, Item byproduct) {
        for (int x = 0; x <= 2; x++) {
            helper.setBlock(new BlockPos(x, 1, 1), ModBlocks.PREP_TABLE.get().defaultBlockState()
                    .setValue(PrepTableBlock.HORIZONTAL_FACING, Direction.SOUTH));
        }
        BlockPos abs = helper.absolutePos(TABLE);
        BlockState state = helper.getBlockState(TABLE);
        state.useItemOn(new ItemStack(ModItems.KNIFE.get()), helper.getLevel(), sneaking(helper, TABLE),
                InteractionHand.MAIN_HAND, hit(abs, 0.125D));
        state.useItemOn(new ItemStack(fish), helper.getLevel(), sneaking(helper, TABLE),
                InteractionHand.MAIN_HAND, hit(abs, 0.625D));
        Player bare = player(helper, TABLE);
        check(helper, state.useWithoutItem(helper.getLevel(), bare, hit(abs, 0.625D))
                == InteractionResult.SUCCESS, "cutting did not start");
        WorkRecordManager.complete(bare.getUUID(), Vec3.atCenterOf(abs), abs,
                List.of(CheckOutcome.GREAT, CheckOutcome.GREAT), helper.getBlockEntity(TABLE));
        return !drops(helper, byproduct).isEmpty();
    }

    private static void clearDrops(GameTestHelper helper) {
        for (var entity : new java.util.ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            entity.discard();
        }
    }

    private static ItemStack takeDrop(GameTestHelper helper, Item expected) {
        for (var entity : new java.util.ArrayList<>(helper.getEntities(EntityType.ITEM))) {
            if (entity.getItem().getItem() == expected) {
                ItemStack taken = entity.getItem().copy();
                clearDrops(helper);
                return taken;
            }
        }
        return ItemStack.EMPTY;
    }

    private static List<ItemStack> drops(GameTestHelper helper, Item expected) {
        List<ItemStack> found = new java.util.ArrayList<>();
        for (var entity : helper.getEntities(EntityType.ITEM)) {
            if (entity.getItem().getItem() == expected) {
                found.add(entity.getItem());
            }
        }
        return found;
    }

    private static void place(GameTestHelper helper, BlockState state, BlockPos abs, double z, ItemStack stack) {
        check(helper, state.useItemOn(stack.copy(), helper.getLevel(), player(helper, TABLE),
                InteractionHand.MAIN_HAND, hit(abs, z)) == ItemInteractionResult.SUCCESS,
                "material was not placed at " + z + ": " + stack);
    }

    private static void face(GameTestHelper helper, BlockPos local) {
        helper.setBlock(local, Blocks.AIR.defaultBlockState());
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

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
