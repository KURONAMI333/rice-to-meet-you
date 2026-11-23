package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.fish.FishSizeData;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.FishTier;
import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.gather.FishTankBlockEntity;
import com.kuronami.ricetomeetyou.gather.IsoTubBlockEntity;
import com.kuronami.ricetomeetyou.gather.TrapBlockEntity;
import com.kuronami.ricetomeetyou.gather.TrapBlock;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 生け簀・網桶・罠の item 口が右クリックと同じ物・同じ上限で出し入れできること（P6-1b）。 */
@GameTestHolder("rice_to_meet_you")
public class GatherPortGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void gatherPortsAreVisibleFromAllSixFaces(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        checkPort(helper, pos, ModBlocks.FISH_TANK.get());
        checkPort(helper, pos, ModBlocks.ISO_TUB.get());
        checkPort(helper, pos, ModBlocks.FISHING_NET.get());
        checkPort(helper, pos, ModBlocks.OCTOPUS_POT.get());
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void trapPortTakesCatchButAcceptsNothing(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.FISHING_NET.get().defaultBlockState());
        TrapBlockEntity trap = helper.getBlockEntity(pos);
        ItemStack fish = liveFish();
        putCatch(helper, trap, fish);
        check(helper, trap.catchCount() == 1, "the catch was not recorded");

        IItemHandler port = itemPort(helper, pos, Direction.NORTH);
        check(helper, port != null, "the trap has no item capability");
        ItemStack offered = new ItemStack(Items.COD, 4);
        ItemStack remainder = port.insertItem(0, offered.copy(), false);
        check(helper, remainder.getCount() == offered.getCount(), "the trap accepted an inserted item");
        check(helper, trap.catchCount() == 1, "inserting into the trap changed its catch");

        ItemStack preview = port.extractItem(0, 1, true);
        check(helper, ItemStack.isSameItemSameComponents(preview, fish), "simulate did not see the catch");
        check(helper, trap.catchCount() == 1, "simulate removed the catch");
        ItemStack shown = port.getStackInSlot(0).copy();
        ItemStack taken = port.extractItem(0, 1, false);
        check(helper, ItemStack.isSameItemSameComponents(taken, fish), "the port returned a different fish");
        check(helper, ItemStack.isSameItemSameComponents(taken, shown), "the port showed a different fish than it gave");
        check(helper, trap.catchCount() == 0, "the port did not remove the catch");

        // 右クリックの取出しがそのまま動くこと。
        putCatch(helper, trap, fish);
        helper.setBlock(pos, helper.getBlockState(pos).setValue(TrapBlock.FILLED, true));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.useBlock(pos, player);
        check(helper, trap.catchCount() == 0, "right click no longer drains the trap");
        check(helper, droppedFish(helper) != null, "right click no longer drops the catch");
        check(helper, !helper.getBlockState(pos).getValue(TrapBlock.FILLED), "the trap stayed filled");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishTankPortMovesTheSameLiveFishAsRightClick(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.FISH_TANK.get().defaultBlockState());
        FishTankBlockEntity tank = helper.getBlockEntity(pos);
        tank.setWater(true);
        List<FishTankBlockEntity> cluster = FishTankBlockEntity.cluster(helper.getLevel(), helper.absolutePos(pos));

        IItemHandler port = itemPort(helper, pos, Direction.NORTH);
        check(helper, port != null, "the fish tank has no item capability");
        ItemStack fish = liveFish();
        check(helper, port.insertItem(0, fish.copy(), true).isEmpty(), "simulate refused the fish");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 0, "simulate stored a fish");
        check(helper, port.insertItem(0, fish.copy(), false).isEmpty(), "the port did not insert the fish");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 1, "the fish was not recorded in the tank");
        check(helper, ItemStack.isSameItemSameComponents(cluster.get(0).fish().get(0), fish),
                "the port recorded a different fish than right click");

        ItemStack shown = port.getStackInSlot(0).copy();
        ItemStack taken = port.extractItem(0, 1, false);
        check(helper, ItemStack.isSameItemSameComponents(taken, fish), "the port returned a different fish");
        check(helper, ItemStack.isSameItemSameComponents(taken, shown), "the port showed a different fish than it gave");
        check(helper, LiveFish.isLiveFish(taken), "the port returned a dead fish");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 0, "the port did not remove the fish");

        // 右クリックの入出が変わっていないこと。
        ItemStack caught = liveFish();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockState state = helper.getLevel().getBlockState(helper.absolutePos(pos));
        player.setItemInHand(InteractionHand.MAIN_HAND, caught.copy());
        ItemInteractionResult used = state.useItemOn(caught.copy(), helper.getLevel(), player,
                InteractionHand.MAIN_HAND, hit(helper, pos));
        check(helper, used == ItemInteractionResult.SUCCESS, "right click no longer releases a live fish");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 1, "right click did not record the fish");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        check(helper, state.useWithoutItem(helper.getLevel(), player, hit(helper, pos)) == InteractionResult.SUCCESS,
                "bare hand no longer takes a fish");
        check(helper, holds(player, caught), "right click did not return the same fish");
        check(helper, FishTankBlockEntity.fishCount(cluster) == 0, "right click did not take the fish");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void isoTubPortSharesTheNineSlotContainer(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.ISO_TUB.get());
        IsoTubBlockEntity tub = helper.getBlockEntity(pos);
        IItemHandler port = itemPort(helper, pos, Direction.NORTH);
        check(helper, port != null, "the tub has no item capability");
        check(helper, port.getSlots() == IsoTubBlockEntity.SLOTS, "the tub port is not the nine slot container");

        ItemStack carrots = new ItemStack(Items.CARROT, 8);
        check(helper, port.insertItem(0, carrots.copy(), true).isEmpty(), "simulate refused the tub insert");
        check(helper, tub.contents().getItem(0).isEmpty(), "simulate changed the tub contents");
        check(helper, port.insertItem(0, carrots.copy(), false).isEmpty(), "the port did not fill the tub");
        check(helper, tub.contents().getItem(0).getCount() == 8, "the tub container did not see the insert");

        ItemStack taken = port.extractItem(0, 3, false);
        check(helper, taken.getItem() == Items.CARROT && taken.getCount() == 3, "the tub port extracted wrong items");
        check(helper, tub.contents().getItem(0).getCount() == 5, "the tub container did not see the extract");
        check(helper, port.insertItem(0, new ItemStack(Items.APPLE), false).getCount() == 1,
                "the tub stacked a different item in the same slot");

        // 右クリックは今までどおり中身を触らずメニューを開く。
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockState state = helper.getLevel().getBlockState(helper.absolutePos(pos));
        check(helper, state.useWithoutItem(helper.getLevel(), player, hit(helper, pos)) == InteractionResult.SUCCESS,
                "right click no longer opens the tub");
        check(helper, tub.contents().getItem(0).getCount() == 5, "right click changed the tub contents");
        ItemStack rest = port.extractItem(0, 64, false);
        check(helper, rest.getItem() == Items.CARROT && rest.getCount() == 5, "emptying a tub slot through the port lost the items");
        check(helper, tub.contents().getItem(0).isEmpty(), "the tub slot was not emptied");
        helper.succeed();
    }

    private static void checkPort(GameTestHelper helper, BlockPos pos, net.minecraft.world.level.block.Block block) {
        helper.setBlock(pos, block.defaultBlockState());
        for (Direction side : Direction.values()) {
            IItemHandler port = itemPort(helper, pos, side);
            check(helper, port != null && port.getSlots() > 0,
                    "no item port on " + block + " from " + side);
        }
    }

    private static void putCatch(GameTestHelper helper, TrapBlockEntity trap, ItemStack fish) {
        ListTag list = new ListTag();
        list.add(fish.copy().save(helper.getLevel().registryAccess()));
        CompoundTag tag = new CompoundTag();
        tag.put("Catches", list);
        trap.loadCustomOnly(tag, helper.getLevel().registryAccess());
    }

    private static ItemStack droppedFish(GameTestHelper helper) {
        for (ItemEntity drop : helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(new BlockPos(1, 2, 1))).inflate(3))) {
            if (LiveFish.isLiveFish(drop.getItem())) {
                return drop.getItem();
            }
        }
        return null;
    }

    private static ItemStack liveFish() {
        ItemStack fish = FishSpecies.SHRIMP.fishStack(new FishSizeData(0.4F, FishTier.SMALL));
        fish.set(ModDataComponents.LIVE_FISH, true);
        fish.set(ModDataComponents.IKEJIME, true);
        return fish;
    }

    private static boolean holds(Player player, ItemStack fish) {
        if (ItemStack.isSameItemSameComponents(player.getItemInHand(InteractionHand.MAIN_HAND), fish)) {
            return true;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (ItemStack.isSameItemSameComponents(stack, fish)) {
                return true;
            }
        }
        return false;
    }

    private static BlockHitResult hit(GameTestHelper helper, BlockPos pos) {
        BlockPos abs = helper.absolutePos(pos);
        return new BlockHitResult(Vec3.atCenterOf(abs), Direction.UP, abs, false);
    }

    private static IItemHandler itemPort(GameTestHelper helper, BlockPos pos, Direction side) {
        return helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), side);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
