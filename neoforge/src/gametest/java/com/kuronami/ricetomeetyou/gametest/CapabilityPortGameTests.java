package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.register.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 既に登録済みの器具・保管・道具掛けの口を、今の挙動のまま固定する（P6-1a、本体は触らない）。 */
@GameTestHolder("rice_to_meet_you")
public class CapabilityPortGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void registeredItemPortsAreVisibleFromAllSixFaces(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);

        helper.setBlock(pos, ModBlocks.POT.get());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        for (Direction side : Direction.values()) {
            IItemHandler port = itemPort(helper, pos, side);
            check(helper, port != null, "no device item capability from " + side);
            check(helper, port.getSlots() == DeviceBlockEntity.SLOTS,
                    "device slot count differs from " + side);
            check(helper, port.extractItem(DeviceBlockEntity.INPUT_A, 1, false).isEmpty(),
                    "a device material can be pulled out from " + side);
        }
        IItemHandler devicePort = itemPort(helper, pos, Direction.NORTH);
        check(helper, devicePort.insertItem(DeviceBlockEntity.INPUT_A,
                new ItemStack(Items.WHEAT, 3), false).isEmpty(), "device capability did not insert material");
        check(helper, device.stackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 3,
                "material did not reach the device slot");
        check(helper, devicePort.extractItem(DeviceBlockEntity.OUTPUT, 1, false).isEmpty(),
                "an empty output slot gave back the inserted material");
        for (Direction side : Direction.values()) {
            check(helper, itemPort(helper, pos, side).extractItem(DeviceBlockEntity.INPUT_A, 1, false).isEmpty(),
                    "a device material can be pulled from " + side);
        }
        device.setStackInSlot(DeviceBlockEntity.OUTPUT, new ItemStack(Items.BREAD, 6));
        for (Direction side : Direction.values()) {
            check(helper, itemPort(helper, pos, side).extractItem(DeviceBlockEntity.OUTPUT, 1, false)
                    .getItem() == Items.BREAD, "finished item cannot be taken from " + side);
        }
        check(helper, device.stackInSlot(DeviceBlockEntity.OUTPUT).isEmpty(),
                "six faces did not take all six finished items");

        helper.setBlock(pos, ModBlocks.BASKET.get());
        for (Direction side : Direction.values()) {
            IItemHandler port = itemPort(helper, pos, side);
            check(helper, port != null, "no basket item capability from " + side);
            check(helper, port.insertItem(0, new ItemStack(Items.CARROT), false).isEmpty(),
                    "basket capability did not insert from " + side);
            check(helper, port.extractItem(0, 1, false).getItem() == Items.CARROT,
                    "basket capability did not extract from " + side);
        }

        helper.setBlock(pos, ModBlocks.TOOL_RACK.get());
        for (Direction side : Direction.values()) {
            IItemHandler port = itemPort(helper, pos, side);
            check(helper, port != null, "no tool rack item capability from " + side);
            check(helper, port.getSlots() == 4, "tool rack slot count differs from " + side);
            check(helper, port.insertItem(0, new ItemStack(Items.IRON_SWORD), false).isEmpty(),
                    "tool rack capability did not insert from " + side);
            check(helper, port.extractItem(0, 1, false).getItem() == Items.IRON_SWORD,
                    "tool rack capability did not extract from " + side);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void deviceFluidPortRefusesFluidOutsideTheRecipe(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.POT.get());
        DeviceBlockEntity device = helper.getBlockEntity(pos);
        IFluidHandler fluids = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK,
                helper.absolutePos(pos), Direction.NORTH);
        check(helper, fluids != null, "no fluid capability on the pot");

        FluidStack lava = new FluidStack(Fluids.LAVA, 500);
        check(helper, !fluids.isFluidValid(0, lava), "the pot accepts a fluid outside its recipe");
        check(helper, fluids.fill(lava, IFluidHandler.FluidAction.EXECUTE) == 0,
                "the pot filled with a fluid outside its recipe");
        check(helper, device.fluidAmount() == 0, "a rejected fluid changed the pot contents");
        check(helper, fluids.drain(lava, IFluidHandler.FluidAction.EXECUTE).isEmpty(),
                "draining another fluid took something out of an empty pot");

        check(helper, fluids.fill(new FluidStack(Fluids.WATER, 250),
                IFluidHandler.FluidAction.EXECUTE) == 250, "the recipe fluid was refused");
        check(helper, device.fluidAmount() == 250, "the recipe fluid did not reach the pot");
        helper.succeed();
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
