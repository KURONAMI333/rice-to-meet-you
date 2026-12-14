package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.furniture.NorenBlock;
import com.kuronami.ricetomeetyou.furniture.RedLanternBlock;
import com.kuronami.ricetomeetyou.furniture.TatamiBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlockEntity;
import com.kuronami.ricetomeetyou.storage.StorageKind;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 食器棚・畳・暖簾・赤提灯の、当たり・向き・支持・光の扱い。 */
@GameTestHolder("rice_to_meet_you")
public class FurnitureGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void dishCabinetStoresEveryVesselKind(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        check(helper, ModItems.DISH_CABINET.get() instanceof net.minecraft.world.item.BlockItem,
                "dish cabinet has no block item");
        check(helper, Block.byItem(ModItems.DISH_CABINET.get()) == ModBlocks.DISH_CABINET.get(),
                "dish cabinet block item places a different block");

        helper.setBlock(pos, ModBlocks.DISH_CABINET.get());
        check(helper, helper.getBlockEntity(pos) instanceof FoodContainerBlockEntity,
                "dish cabinet has no block entity");
        FoodContainerBlockEntity cabinet = helper.getBlockEntity(pos);
        check(helper, cabinet.kind() == StorageKind.DISH_CABINET, "dish cabinet has the wrong storage kind");

        Item[] vessels = {ModItems.CHAWAN.get(), ModItems.DONBURI.get(), ModItems.PLATE.get(),
                ModItems.SUSHI_GETA.get(), Items.BOWL};
        for (Item vessel : vessels) {
            helper.setBlock(pos, ModBlocks.DISH_CABINET.get());
            FoodContainerBlockEntity each = helper.getBlockEntity(pos);
            check(helper, each.insert(new ItemStack(vessel, 2)).isEmpty(),
                    "dish cabinet rejected " + vessel);
            check(helper, each.storedCount() == 2, "dish cabinet stored the wrong amount of " + vessel);
            check(helper, each.extract(2).getItem() == vessel, "dish cabinet lost " + vessel);
        }

        helper.setBlock(pos, ModBlocks.DISH_CABINET.get());
        FoodContainerBlockEntity filled = helper.getBlockEntity(pos);
        check(helper, filled.insert(new ItemStack(ModItems.CHAWAN.get())).isEmpty(),
                "dish cabinet rejected a chawan while empty");
        check(helper, filled.insert(new ItemStack(ModItems.PLATE.get())).getCount() == 1,
                "dish cabinet mixed two vessel kinds");
        check(helper, filled.insert(new ItemStack(Items.CARROT)).getCount() == 1,
                "dish cabinet accepted food that is not a vessel");
        check(helper, filled.insert(new ItemStack(Items.COBBLESTONE)).getCount() == 1,
                "dish cabinet accepted stone");

        helper.setBlock(pos, ModBlocks.DISH_CABINET.get());
        IItemHandler capability = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(pos), Direction.NORTH);
        check(helper, capability != null, "dish cabinet has no item capability");
        check(helper, capability.extractItem(0, StorageKind.DISH_CABINET.capacity(), false).getCount() == 1,
                "dish cabinet did not hand out the chawan it held");
        check(helper, capability.insertItem(0, new ItemStack(Items.BOWL, 3), false).isEmpty(),
                "capability could not insert a bowl");
        check(helper, capability.extractItem(0, 1, false).getItem() == Items.BOWL,
                "capability could not extract a bowl");
        capability.extractItem(0, StorageKind.DISH_CABINET.capacity(), false);

        FoodContainerBlockEntity filler = helper.getBlockEntity(pos);
        filler.insert(new ItemStack(ModItems.CHAWAN.get(), StorageKind.DISH_CABINET.capacity()));
        check(helper, filler.storedCount() == StorageKind.DISH_CABINET.capacity(),
                "dish cabinet did not fill to capacity");
        check(helper, filler.visualStage() == StorageKind.DISH_CABINET.stageCount(),
                "dish cabinet did not reach the final visual stage");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tatamiIsThinAndTurnsWithRotation(GameTestHelper helper) {
        Block tatami = ModBlocks.TATAMI.get();
        BlockState state = tatami.defaultBlockState();
        check(helper, state.getValue(TatamiBlock.AXIS) == Direction.Axis.X,
                "tatami does not default to the x axis");

        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, state);
        AABB bounds = helper.getBlockState(pos).getShape(helper.getLevel(), helper.absolutePos(pos)).bounds();
        check(helper, near(bounds.maxY, 2.0D / 16.0D), "tatami is not 2/16 high: " + bounds);
        check(helper, near(bounds.maxX, 1.0D) && near(bounds.maxZ, 1.0D), "tatami is not a full floor tile");

        BlockState turned = state.rotate(Rotation.CLOCKWISE_90);
        check(helper, turned.getValue(TatamiBlock.AXIS) == Direction.Axis.Z,
                "a quarter turn did not move the tatami border to the z axis");
        check(helper, turned.rotate(Rotation.CLOCKWISE_90).getValue(TatamiBlock.AXIS) == Direction.Axis.X,
                "a half turn did not turn the tatami border back to the x axis");
        check(helper, state.rotate(Rotation.NONE) == state, "no rotation changed the tatami axis");
        check(helper, state.mirror(Mirror.LEFT_RIGHT).getValue(TatamiBlock.AXIS) == Direction.Axis.X,
                "a mirror changed the tatami border axis");

        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        helper.assertItemEntityPresent(ModItems.TATAMI.get(), pos, 2.0);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void norenIsPassableAndFacesThePlayer(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, Blocks.STONE);
        Block noren = ModBlocks.NOREN_SUSHI.get();
        helper.setBlock(pos.below(), noren);
        BlockState state = helper.getBlockState(pos.below());
        check(helper, state.getValue(NorenBlock.FACING) == Direction.NORTH,
                "noren does not default to facing north");
        check(helper, state.getCollisionShape(helper.getLevel(), helper.absolutePos(pos.below())).isEmpty(),
                "noren still blocks movement");
        AABB bounds = state.getShape(helper.getLevel(), helper.absolutePos(pos.below())).bounds();
        check(helper, near(bounds.maxY, 1.0D) && near(bounds.minY, 1.0D / 16.0D),
                "noren hitbox does not follow its model (y=1..16)");

        BlockState turned = state.rotate(Rotation.CLOCKWISE_90);
        check(helper, turned.getValue(NorenBlock.FACING) == Direction.EAST,
                "a quarter turn did not turn the noren to the east");
        check(helper, state.mirror(Mirror.LEFT_RIGHT).getValue(NorenBlock.FACING) == Direction.SOUTH,
                "a mirror did not flip the noren facing");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void norenPatternsAreSeparateBlocks(GameTestHelper helper) {
        Block[] patterns = {ModBlocks.NOREN_SUSHI.get(), ModBlocks.NOREN_RAMEN.get(),
                ModBlocks.NOREN_SWEETS.get(), ModBlocks.NOREN_PLAIN.get()};
        for (int i = 0; i < patterns.length; i++) {
            for (int j = i + 1; j < patterns.length; j++) {
                check(helper, patterns[i] != patterns[j], "two noren patterns share one block");
            }
        }
        check(helper, ModBlocks.NOREN_PLAIN.get().defaultBlockState().getBlock() == ModBlocks.NOREN_PLAIN.get(),
                "the plain noren block state points elsewhere");
        check(helper, ModBlocks.NOREN_SUSHI.get().defaultBlockState().getValue(NorenBlock.FACING)
                        == ModBlocks.NOREN_RAMEN.get().defaultBlockState().getValue(NorenBlock.FACING),
                "two noren patterns do not start in the same direction");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void norenFallsWhenItsCeilingGoesAway(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos.above(), Blocks.STONE);
        helper.setBlock(pos, ModBlocks.NOREN_RAMEN.get());
        check(helper, helper.getBlockState(pos).getBlock() == ModBlocks.NOREN_RAMEN.get(),
                "noren did not stay under a ceiling");

        helper.setBlock(pos.above(), Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, pos);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void redLanternLightsThirteenInBothShapes(GameTestHelper helper) {
        Block lantern = ModBlocks.RED_LANTERN.get();
        BlockPos pos = new BlockPos(1, 1, 1);

        BlockState standing = lantern.defaultBlockState();
        check(helper, !standing.getValue(RedLanternBlock.HANGING), "a red lantern does not default to standing");
        helper.setBlock(pos, standing);
        check(helper, helper.getBlockState(pos).getLightEmission(helper.getLevel(), helper.absolutePos(pos)) == 13,
                "a standing red lantern does not light 13");

        BlockState hanging = standing.setValue(RedLanternBlock.HANGING, true);
        helper.setBlock(pos, hanging);
        check(helper, helper.getBlockState(pos).getLightEmission(helper.getLevel(), helper.absolutePos(pos)) == 13,
                "a hanging red lantern does not light 13");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack stack = new ItemStack(lantern);
        BlockPos absolute = helper.absolutePos(pos);
        BlockState placedUnder = lantern.getStateForPlacement(new BlockPlaceContext(player,
                InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.DOWN, absolute, false)));
        check(helper, placedUnder != null && placedUnder.getValue(RedLanternBlock.HANGING),
                "clicking a ceiling did not hang the red lantern");
        BlockState placedOnTop = lantern.getStateForPlacement(new BlockPlaceContext(player,
                InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false)));
        check(helper, placedOnTop != null && !placedOnTop.getValue(RedLanternBlock.HANGING),
                "clicking a floor did not stand the red lantern");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void redLanternFallsWithoutSupport(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos.below(), Blocks.STONE);
        helper.setBlock(pos, ModBlocks.RED_LANTERN.get());
        check(helper, helper.getBlockState(pos).getBlock() == ModBlocks.RED_LANTERN.get(),
                "a standing red lantern did not stay on a floor");

        helper.setBlock(pos.below(), Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, pos);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1.0E-6D;
    }
}
