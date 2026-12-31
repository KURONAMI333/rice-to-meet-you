package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.furniture.EndaiBlock;
import com.kuronami.ricetomeetyou.furniture.ZabutonBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlock;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * 低い天板の上に置いた器を、台の上面まで下げる {@link VesselBlock#SINK}。
 * 下げる量は真下の台の上面の高さだけで決め、台の種類は見ない。
 */
@GameTestHolder("rice_to_meet_you")
@PrefixGameTestTemplate(false)
public class VesselLoweredGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);
    private static final BlockPos VESSEL = TABLE.above();
    private static final double HALF = 0.5D;

    @GameTest(template = "empty3x3x3")
    public static void plateOnZatakuSinksToTheTabletop(GameTestHelper helper) {
        checkSinksOnto(helper, ModBlocks.ZATAKU.get(), 8);
    }

    @GameTest(template = "empty3x3x3")
    public static void plateOnTatamiSinksToTheMat(GameTestHelper helper) {
        checkSinksOnto(helper, ModBlocks.TATAMI.get(), 14);
    }

    @GameTest(template = "empty3x3x3")
    public static void plateOnZabutonSinksToTheCushion(GameTestHelper helper) {
        checkSinksOnto(helper, ModBlocks.ZABUTON.get(), 13);
    }

    @GameTest(template = "empty3x3x3")
    public static void plateOnEndaiAndStackedZabutonSinksFlush(GameTestHelper helper) {
        checkSinksOntoState(helper, ModBlocks.ENDAI.get().defaultBlockState(), 7);
        checkSinksOntoState(helper, ModBlocks.ENDAI.get().defaultBlockState().setValue(EndaiBlock.CLOTH, false), 8);
        checkSinksOntoState(helper, ModBlocks.ZABUTON.get().defaultBlockState().setValue(ZabutonBlock.LAYERS, 4), 4);
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void plateOnCarpetSinksToTheCarpet(GameTestHelper helper) {
        checkSinksOnto(helper, Blocks.WHITE_CARPET, 15);
    }

    @GameTest(template = "empty3x3x3")
    public static void plateOnAFullTabletopStaysAtTheBlockBottom(GameTestHelper helper) {
        checkSinksOnto(helper, ModBlocks.PREP_TABLE.get(), 0);
    }

    @GameTest(template = "empty3x3x3")
    public static void plateOnTheGroundStaysAtTheBlockBottom(GameTestHelper helper) {
        checkSinksOnto(helper, Blocks.STONE, 0);
    }

    /** 台を置き、その上に置いた皿の sink と、当たりの下端が台の上面に載ることを確かめる。 */
    private static void checkSinksOnto(GameTestHelper helper, Block below, int expectedSink) {
        checkSinksOntoState(helper, below.defaultBlockState(), expectedSink);
        helper.succeed();
    }

    private static void checkSinksOntoState(GameTestHelper helper, BlockState below, int expectedSink) {
        // カーペットなどは下に支えが無いと消えるので、台の下に床を1つ置く。
        helper.setBlock(TABLE.below(), Blocks.STONE);
        helper.setBlock(TABLE, below);
        double tableTop = topOf(helper, TABLE);
        BlockState placed = place(helper, helper.absolutePos(TABLE), ModBlocks.PLATE.get());
        check(helper, placed.getValue(VesselBlock.SINK) == expectedSink,
                "a plate placed on " + below + " sank " + placed.getValue(VesselBlock.SINK)
                        + " instead of " + expectedSink + " (tabletop " + tableTop + ")");
        helper.setBlock(VESSEL, placed);

        AABB bounds = shapeOf(helper, VESSEL);
        double vesselBottom = helper.absolutePos(VESSEL).getY() + bounds.minY;
        double tableTopWorld = helper.absolutePos(TABLE).getY() + tableTop;
        check(helper, near(vesselBottom, tableTopWorld),
                "the plate does not stand on the tabletop: bottom " + vesselBottom
                        + " against tabletop " + tableTopWorld);
        check(helper, near(bounds.minY, tableTop - 1.0D),
                "the plate's hitbox does not move by the tabletop height: " + bounds);
        helper.setBlock(VESSEL, Blocks.AIR);
    }

    @GameTest(template = "empty3x3x3")
    public static void theSinkFollowsTheBlockBelow(GameTestHelper helper) {
        helper.setBlock(VESSEL, ModBlocks.PLATE.get());
        check(helper, sink(helper) == 0, "a plate above air started sunk");

        // 座卓でなくても、上面が半マス以下の台なら同じように下がる。
        helper.setBlock(TABLE, Blocks.SMOOTH_STONE_SLAB);
        check(helper, sink(helper) == 8, "putting a half-height top under the plate did not sink it");
        check(helper, near(shapeOf(helper, VESSEL).minY, -HALF),
                "the plate did not move down onto the new low top: " + shapeOf(helper, VESSEL));

        helper.setBlock(TABLE, Blocks.STONE);
        check(helper, sink(helper) == 0, "replacing the low top with a full block left the plate sunk");
        check(helper, near(shapeOf(helper, VESSEL).minY, 0.0D),
                "the plate did not rise back above a full block: " + shapeOf(helper, VESSEL));
        helper.succeed();
    }

    /** 設置の手順を通らずに置いた器（コマンド・構造物）も、真下の台に合わせる。 */
    @GameTest(template = "empty3x3x3")
    public static void aDirectlyPlacedPlateTakesTheSinkOfTheTableBelow(GameTestHelper helper) {
        helper.setBlock(TABLE, ModBlocks.ZATAKU.get());
        helper.getLevel().setBlockAndUpdate(helper.absolutePos(VESSEL), ModBlocks.PLATE.get().defaultBlockState());

        BlockState state = helper.getBlockState(VESSEL);
        check(helper, state.is(ModBlocks.PLATE.get()), "the plate was not placed directly");
        check(helper, state.getValue(VesselBlock.SINK) == 8,
                "a plate placed without the placement steps kept sink " + state.getValue(VesselBlock.SINK));
        check(helper, helper.getBlockEntity(VESSEL) instanceof VesselBlockEntity,
                "fixing the sink lost the plate's contents holder");

        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALT_ONIGIRI.get()));
        check(helper, serveOnVessel(helper, serving, 0.5D) == ItemInteractionResult.SUCCESS,
                "a directly placed plate refused a dish");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void breakingTheZatakuDropsTheSunkPlateAndItsDishes(GameTestHelper helper) {
        helper.setBlock(TABLE, ModBlocks.ZATAKU.get());
        helper.setBlock(VESSEL, place(helper, helper.absolutePos(TABLE), ModBlocks.PLATE.get()));
        check(helper, sink(helper) == 8, "the plate on the zataku was not sunk");
        for (int i = 0; i < 2; i++) {
            Player player = mockPlayer(helper, new ItemStack(ModItems.SALT_ONIGIRI.get()));
            check(helper, serveOnVessel(helper, player, (i + 0.5D) / 3.0D) == ItemInteractionResult.SUCCESS,
                    "the sunk plate refused dish " + i);
        }

        helper.getLevel().destroyBlock(helper.absolutePos(TABLE), true);
        check(helper, helper.getBlockState(VESSEL).isAir(), "the sunk plate stayed above the broken zataku");
        int plates = 0;
        int dishes = 0;
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == ModItems.PLATE.get()) {
                plates += drop.getItem().getCount();
            }
            if (drop.getItem().getItem() == ModItems.SALT_ONIGIRI.get()) {
                dishes += drop.getItem().getCount();
            }
        }
        check(helper, plates == 1, "the sunk plate was duplicated or lost: " + plates);
        check(helper, dishes == 2, "the dishes on the sunk plate were duplicated or lost: " + dishes);
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void aDishOnASunkPlateIsServedAndEaten(GameTestHelper helper) {
        helper.setBlock(TABLE, ModBlocks.ZATAKU.get());
        helper.setBlock(VESSEL, place(helper, helper.absolutePos(TABLE), ModBlocks.PLATE.get()));
        check(helper, sink(helper) == 8, "the plate on the zataku was not sunk");

        // 天板の上面の高さで右クリックする。器のマスの底より下を指しても、升目は x・z だけで決まる。
        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALT_ONIGIRI.get()));
        BlockHitResult hit = new BlockHitResult(
                new Vec3(helper.absolutePos(VESSEL).getX() + 0.5D, helper.absolutePos(TABLE).getY() + HALF,
                        helper.absolutePos(VESSEL).getZ() + 0.5D),
                Direction.UP, helper.absolutePos(VESSEL), false);
        BlockState state = helper.getBlockState(VESSEL);
        check(helper, state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                        serving, InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.SUCCESS,
                "a dish could not be put on the sunk plate");
        VesselBlockEntity plate = helper.getBlockEntity(VESSEL);
        check(helper, plate != null && plate.contents().count() == 1,
                "the served dish did not stay on the sunk plate");

        Player eater = mockPlayer(helper, ItemStack.EMPTY);
        check(helper, state.useWithoutItem(helper.getLevel(), eater, hit) == InteractionResult.SUCCESS,
                "the sunk plate did not let the dish be eaten");
        check(helper, helper.getBlockState(VESSEL).is(ModBlocks.PLATE.get()), "the eaten-out plate left the world");
        check(helper, !hasItem(eater, ModItems.PLATE.get()), "the eaten-out plate was duplicated into the hand");
        helper.succeed();
    }

    @GameTest(template = "empty3x3x3")
    public static void vesselsCannotBePlacedOnCookingDevicesOrOtherVessels(GameTestHelper helper) {
        Block[] forbiddenSupports = {
                ModBlocks.GRILL.get(),
                ModBlocks.TAIYAKI_MOLD.get(),
                ModBlocks.FRYER.get(),
                ModBlocks.PAN.get(),
                ModBlocks.POT.get(),
                ModBlocks.KAMA.get(),
                ModBlocks.CHAWAN.get(),
                ModBlocks.PLATE.get()
        };
        Block[] vessels = {
                ModBlocks.CHAWAN.get(),
                ModBlocks.PLATE.get(),
                ModBlocks.DONABE.get()
        };
        helper.setBlock(TABLE.below(), Blocks.STONE);
        BlockPos clickedAbs = helper.absolutePos(TABLE);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (Block support : forbiddenSupports) {
            helper.setBlock(TABLE, support);
            helper.setBlock(VESSEL, Blocks.AIR);
            for (Block vessel : vessels) {
                BlockState placed = vessel.getStateForPlacement(new BlockPlaceContext(
                        player, InteractionHand.MAIN_HAND, new ItemStack(vessel),
                        new BlockHitResult(Vec3.atCenterOf(clickedAbs), Direction.UP, clickedAbs, false)));
                check(helper, placed == null,
                        vessel + " must not be placeable on top of " + support + ", got " + placed);
            }
        }
        helper.succeed();
    }

    private static BlockState place(GameTestHelper helper, BlockPos clickedAbsolute, Block vessel) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockState state = vessel.getStateForPlacement(new BlockPlaceContext(player,
                InteractionHand.MAIN_HAND, new ItemStack(vessel),
                new BlockHitResult(Vec3.atCenterOf(clickedAbsolute), Direction.UP, clickedAbsolute, false)));
        check(helper, state != null, "the vessel has no state for placement");
        return state;
    }

    private static ItemInteractionResult serveOnVessel(GameTestHelper helper, Player player, double xFraction) {
        BlockPos absolute = helper.absolutePos(VESSEL);
        BlockHitResult hit = new BlockHitResult(
                new Vec3(absolute.getX() + xFraction, absolute.getY() + 0.5D, absolute.getZ() + 0.5D),
                Direction.UP, absolute, false);
        return helper.getBlockState(VESSEL).useItemOn(player.getItemInHand(InteractionHand.MAIN_HAND),
                helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
    }

    private static int sink(GameTestHelper helper) {
        return helper.getBlockState(VESSEL).getValue(VesselBlock.SINK);
    }

    private static AABB shapeOf(GameTestHelper helper, BlockPos local) {
        return helper.getBlockState(local).getShape(helper.getLevel(), helper.absolutePos(local)).bounds();
    }

    private static double topOf(GameTestHelper helper, BlockPos local) {
        return helper.getBlockState(local).getCollisionShape(helper.getLevel(), helper.absolutePos(local))
                .bounds().maxY;
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    private static boolean hasItem(Player player, net.minecraft.world.item.Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1.0E-6D;
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
