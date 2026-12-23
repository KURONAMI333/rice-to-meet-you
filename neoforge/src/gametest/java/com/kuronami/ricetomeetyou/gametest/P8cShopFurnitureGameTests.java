package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.furniture.EndaiBlock;
import com.kuronami.ricetomeetyou.furniture.PartitionBlock;
import com.kuronami.ricetomeetyou.furniture.SeatEntity;
import com.kuronami.ricetomeetyou.furniture.TableFurnitureBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.TableSurface;
import com.kuronami.ricetomeetyou.serving.TableSurfaceBlock;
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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** 店の家具6種（ラーメン屋のカウンター・屋台・券売機・仕切り席・縁台・野点傘）の挙動。 */
@GameTestHolder("rice_to_meet_you")
public class P8cShopFurnitureGameTests {

    private static final BlockPos TABLE = new BlockPos(1, 1, 1);

    /** 天板として器を置ける3種。 */
    private static Block[] shopTables() {
        return new Block[]{
                ModBlocks.RAMEN_COUNTER.get(),
                ModBlocks.YATAI.get(),
                ModBlocks.ENDAI.get()
        };
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shopFurnitureHaveBlockItemsAndLoot(GameTestHelper helper) {
        assertBlockItem(helper, ModBlocks.RAMEN_COUNTER.get(), ModItems.RAMEN_COUNTER.get());
        assertBlockItem(helper, ModBlocks.YATAI.get(), ModItems.YATAI.get());
        assertBlockItem(helper, ModBlocks.TICKET_MACHINE.get(), ModItems.TICKET_MACHINE.get());
        assertBlockItem(helper, ModBlocks.PARTITION.get(), ModItems.PARTITION.get());
        assertBlockItem(helper, ModBlocks.ENDAI.get(), ModItems.ENDAI.get());
        assertBlockItem(helper, ModBlocks.NODATE_GASA.get(), ModItems.NODATE_GASA.get());

        for (Block block : new Block[]{ModBlocks.RAMEN_COUNTER.get(), ModBlocks.YATAI.get(),
                ModBlocks.TICKET_MACHINE.get(), ModBlocks.PARTITION.get(), ModBlocks.ENDAI.get(),
                ModBlocks.NODATE_GASA.get()}) {
            check(helper, block.getLootTable() != null, "a shop furniture has no loot table: " + block);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void theThreeShopTablesAreTableSurfaces(GameTestHelper helper) {
        for (Block block : shopTables()) {
            check(helper, block instanceof TableSurfaceBlock,
                    "a shop table does not implement TableSurfaceBlock: " + block);
            helper.setBlock(TABLE, block);
            check(helper, helper.getBlockState(TABLE).is(TableSurface.TABLE_SURFACES),
                    "a shop table is missing from #rice_to_meet_you:table_surfaces: " + block);
            helper.setBlock(TABLE, Blocks.AIR);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyShopTableServesAndFeeds(GameTestHelper helper) {
        for (Block block : shopTables()) {
            BlockPos vesselPos = TABLE.above();
            helper.setBlock(TABLE, block);
            helper.setBlock(vesselPos, ModBlocks.PLATE.get());
            BlockState state = helper.getBlockState(TABLE);
            BlockHitResult hit = hitAt(helper.absolutePos(TABLE));

            Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
            check(helper, state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND),
                            helper.getLevel(), serving, InteractionHand.MAIN_HAND, hit)
                            == ItemInteractionResult.SUCCESS,
                    "a shop table did not forward the dish to the vessel above: " + block);
            VesselBlockEntity vessel = helper.getBlockEntity(vesselPos);
            check(helper, vessel != null && vessel.contents().count() == 1,
                    "the vessel above a shop table has no dish: " + block);

            Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
            check(helper, state.useWithoutItem(helper.getLevel(), eater, hit) == InteractionResult.SUCCESS,
                    "a shop table did not forward eating to the vessel above: " + block);
            check(helper, helper.getBlockState(vesselPos).is(ModBlocks.PLATE.get()),
                    "the vessel above a shop table was removed after eating: " + block);
            check(helper, !hasItem(eater, ModBlocks.PLATE.get().asItem()),
                    "the vessel was duplicated into the hand above a shop table: " + block);
            check(helper, !eater.isPassenger(), "eating at a shop table seated the player: " + block);

            helper.setBlock(TABLE, Blocks.AIR);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void shopFacingBlocksFaceThePlayerOnPlacement(GameTestHelper helper) {
        for (Block block : new Block[]{ModBlocks.RAMEN_COUNTER.get(), ModBlocks.YATAI.get(),
                ModBlocks.TICKET_MACHINE.get(), ModBlocks.PARTITION.get(), ModBlocks.ENDAI.get()}) {
            BlockPos absolute = helper.absolutePos(TABLE);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            ItemStack stack = new ItemStack(block);
            player.setYRot(0.0F);
            BlockState lookingSouth = place(helper, player, stack, absolute);
            check(helper, facing(lookingSouth) == Direction.NORTH,
                    "looking south placed the shop furniture away from the player: " + block);
            BlockState turned = lookingSouth.rotate(Rotation.CLOCKWISE_90);
            check(helper, facing(turned) == Direction.EAST,
                    "a quarter turn did not move the shop furniture facing: " + block);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyShopTableConnectsOnBothSides(GameTestHelper helper) {
        BlockPos middle = TABLE;
        BlockPos east = middle.east();
        BlockPos west = middle.west();
        for (Block block : shopTables()) {
            BlockState facingNorth = block.defaultBlockState()
                    .setValue(TableFurnitureBlock.FACING, Direction.NORTH);
            helper.getLevel().setBlockAndUpdate(helper.absolutePos(middle), facingNorth);
            helper.getLevel().setBlockAndUpdate(helper.absolutePos(east), facingNorth);
            helper.getLevel().setBlockAndUpdate(helper.absolutePos(west), facingNorth);

            BlockState state = helper.getBlockState(middle);
            check(helper, state.getValue(TableFurnitureBlock.LEFT),
                    "an east neighbour did not set the left connection: " + block);
            check(helper, state.getValue(TableFurnitureBlock.RIGHT),
                    "a west neighbour did not set the right connection: " + block);

            helper.getLevel().destroyBlock(helper.absolutePos(middle), false);
            helper.getLevel().destroyBlock(helper.absolutePos(east), false);
            helper.getLevel().destroyBlock(helper.absolutePos(west), false);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingEveryShopTableDropsTheVesselAbove(GameTestHelper helper) {
        for (Block block : shopTables()) {
            BlockPos vesselPos = TABLE.above();
            helper.setBlock(TABLE, block);
            helper.setBlock(vesselPos, ModBlocks.PLATE.get());
            BlockState vesselState = helper.getBlockState(vesselPos);
            Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
            check(helper, vesselState.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND),
                            helper.getLevel(), serving, InteractionHand.MAIN_HAND,
                            hitAt(helper.absolutePos(vesselPos)))
                            == ItemInteractionResult.SUCCESS,
                    "the vessel above a shop table refused a dish: " + block);

            helper.getLevel().destroyBlock(helper.absolutePos(TABLE), true);
            check(helper, helper.getBlockState(vesselPos).isAir(),
                    "the vessel above a broken shop table was left unsupported: " + block);
        }

        int vessels = 0;
        int dishes = 0;
        for (var drop : helper.getEntities(EntityType.ITEM)) {
            if (drop.getItem().getItem() == ModBlocks.PLATE.get().asItem()) {
                vessels += drop.getItem().getCount();
            }
            if (drop.getItem().getItem() == ModItems.SALMON_NIGIRI.get()) {
                dishes += drop.getItem().getCount();
            }
        }
        check(helper, vessels == 3, "the vessels above the broken shop tables were duplicated or lost: " + vessels);
        check(helper, dishes == 3, "the dishes above the broken shop tables were duplicated or lost: " + dishes);
        for (Block block : shopTables()) {
            helper.assertItemEntityPresent(block.asItem(), TABLE, 3.0);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void endaiServesBeforeSeatingAndLetsGoWhenBroken(GameTestHelper helper) {
        BlockPos vesselPos = TABLE.above();
        helper.setBlock(TABLE, ModBlocks.ENDAI.get());
        helper.setBlock(vesselPos, ModBlocks.PLATE.get());
        BlockState state = helper.getBlockState(TABLE);
        BlockHitResult hit = hitAt(helper.absolutePos(TABLE));

        Player serving = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
        state.useItemOn(serving.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(), serving,
                InteractionHand.MAIN_HAND, hit);
        Player eater = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), eater, hit) == InteractionResult.SUCCESS,
                "the endai did not serve the vessel before seating");
        check(helper, helper.getBlockState(vesselPos).is(ModBlocks.PLATE.get()),
                "the endai removed the vessel after serving");
        check(helper, !hasItem(eater, ModBlocks.PLATE.get().asItem()),
                "the endai duplicated the vessel into the hand");
        check(helper, !eater.isPassenger(), "the endai seated a player who was served a dish");

        Player sitter = mockPlayer(helper, ItemStack.EMPTY, false);
        sitter.moveTo(helper.absolutePos(TABLE).getX() + 0.5D, helper.absolutePos(TABLE).getY(),
                helper.absolutePos(TABLE).getZ() + 0.5D, 0.0F, 0.0F);
        check(helper, state.useWithoutItem(helper.getLevel(), sitter, hit) == InteractionResult.SUCCESS,
                "the empty endai did not seat a bare hand");
        check(helper, sitter.isPassenger(), "the player is not riding the endai");
        check(helper, sitter.getVehicle() instanceof SeatEntity, "the endai seat is not a SeatEntity");
        SeatEntity seat = (SeatEntity) sitter.getVehicle();
        check(helper, seat.blockPosition().equals(helper.absolutePos(TABLE)),
                "the seat is not on the endai: " + seat.blockPosition());
        check(helper, near(seat.getY(), helper.absolutePos(TABLE).getY() + EndaiBlock.SEAT_HEIGHT),
                "the seat is not at the endai seat height: " + seat.getY());

        helper.getLevel().destroyBlock(helper.absolutePos(TABLE), true);
        check(helper, seat.isRemoved(), "breaking the endai left the seat in the world");
        check(helper, !sitter.isPassenger(), "breaking the endai left the player riding");
        helper.assertItemEntityPresent(ModBlocks.ENDAI.get().asItem(), TABLE, 3.0);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void ticketMachineIgnoresEveryClick(GameTestHelper helper) {
        helper.setBlock(TABLE, ModBlocks.TICKET_MACHINE.get());
        BlockState state = helper.getBlockState(TABLE);
        BlockHitResult hit = hitAt(helper.absolutePos(TABLE));

        Player bare = mockPlayer(helper, ItemStack.EMPTY, false);
        check(helper, state.useWithoutItem(helper.getLevel(), bare, hit) == InteractionResult.PASS,
                "the ticket machine answered a bare hand");
        Player holding = mockPlayer(helper, new ItemStack(ModItems.SALMON_NIGIRI.get()), false);
        check(helper, state.useItemOn(holding.getItemInHand(InteractionHand.MAIN_HAND), helper.getLevel(),
                        holding, InteractionHand.MAIN_HAND, hit)
                        == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION,
                "the ticket machine swallowed the held item");
        check(helper, holding.getMainHandItem().getCount() == 1,
                "the ticket machine used up the held item");

        AABB bounds = state.getCollisionShape(helper.getLevel(), helper.absolutePos(TABLE)).bounds();
        check(helper, near(bounds.maxX - bounds.minX, 14.0D / 16.0D) && near(bounds.maxY - bounds.minY, 28.0D / 16.0D)
                        && near(bounds.maxZ - bounds.minZ, 13.0D / 16.0D),
                "the ticket machine is not a full cube: " + bounds);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void partitionIsASolidTwoPixelBoard(GameTestHelper helper) {
        Block block = ModBlocks.PARTITION.get();
        helper.setBlock(TABLE, block.defaultBlockState().setValue(PartitionBlock.FACING, Direction.NORTH));
        AABB northSouth = helper.getBlockState(TABLE)
                .getCollisionShape(helper.getLevel(), helper.absolutePos(TABLE)).bounds();
        check(helper, !northSouth.hasNaN(), "the partition collision is not a box");
        check(helper, near(northSouth.maxX - northSouth.minX, 1.0D), "the partition does not span its cell: " + northSouth);
        check(helper, near(northSouth.maxY - northSouth.minY, 1.0D), "the partition is not one block tall: " + northSouth);
        check(helper, near(northSouth.maxZ - northSouth.minZ, 2.0D / 16.0D),
                "the partition is not 2/16 thick: " + northSouth);
        check(helper, !helper.getBlockState(TABLE).isCollisionShapeFullBlock(helper.getLevel(),
                helper.absolutePos(TABLE)), "the partition was left as a full cube");

        helper.setBlock(TABLE, block.defaultBlockState().setValue(PartitionBlock.FACING, Direction.EAST));
        AABB eastWest = helper.getBlockState(TABLE)
                .getCollisionShape(helper.getLevel(), helper.absolutePos(TABLE)).bounds();
        check(helper, near(eastWest.maxX - eastWest.minX, 2.0D / 16.0D),
                "the turned partition is not 2/16 thick: " + eastWest);
        check(helper, near(eastWest.maxZ - eastWest.minZ, 1.0D), "the turned partition does not span its cell: " + eastWest);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nodateGasaKeepsOnlyItsPoleAndDropsItself(GameTestHelper helper) {
        Block block = ModBlocks.NODATE_GASA.get();
        helper.setBlock(TABLE, block);
        BlockState state = helper.getBlockState(TABLE);
        AABB bounds = state.getCollisionShape(helper.getLevel(), helper.absolutePos(TABLE)).bounds();
        check(helper, near(bounds.maxX - bounds.minX, 6.0D / 16.0D),
                "the nodate parasol base stand width does not match 6/16: " + bounds);
        check(helper, near(bounds.maxZ - bounds.minZ, 6.0D / 16.0D),
                "the nodate parasol base stand depth does not match 6/16: " + bounds);
        check(helper, near(bounds.maxY, 1.0D), "the nodate parasol collision is taller than one block: " + bounds);
        check(helper, state.getLightEmission() == 0, "the nodate parasol emits light");

        helper.getLevel().destroyBlock(helper.absolutePos(TABLE), true);
        helper.assertItemEntityPresent(block.asItem(), TABLE, 2.0);
        helper.succeed();
    }

    /** 向きの値を、ブロックごとの property を気にせず読む（どれも HORIZONTAL_FACING を使う）。 */
    private static Direction facing(BlockState state) {
        return state.getValue(BlockStateProperties.HORIZONTAL_FACING);
    }

    private static BlockState place(GameTestHelper helper, Player player, ItemStack stack, BlockPos absolute) {
        BlockState state = Block.byItem(stack.getItem()).getStateForPlacement(new BlockPlaceContext(player,
                InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false)));
        check(helper, state != null, "the shop furniture has no state for placement");
        return state;
    }

    private static BlockHitResult hitAt(BlockPos pos) {
        return new BlockHitResult(new Vec3(pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.625D),
                Direction.UP, pos, false);
    }

    private static Player mockPlayer(GameTestHelper helper, ItemStack held, boolean sneaking) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        if (sneaking) {
            player.setPose(net.minecraft.world.entity.Pose.CROUCHING);
        }
        return player;
    }

    private static boolean hasItem(Player player, Item item) {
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

    private static void assertBlockItem(GameTestHelper helper, Block block, Item item) {
        check(helper, item instanceof BlockItem, "shop furniture item is not a BlockItem");
        check(helper, ((BlockItem) item).getBlock() == block, "shop furniture item points to the wrong block");
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
