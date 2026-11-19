package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.register.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** 装置の材料枠がスタック上限（最大スタック数）を守ること。IItemHandler の経路で試す。 */
@GameTestHolder("rice_to_meet_you")
public class DeviceStackLimitGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nonStackableItemNeverExceedsOneInDeviceInput(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, ModBlocks.POT.get().defaultBlockState());
        IItemHandler items = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(pos), Direction.NORTH);
        expect(helper, items != null, "no item capability on the device");

        ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
        expect(helper, pickaxe.getMaxStackSize() == 1, "the test item is stackable");

        ItemStack simulatedFirst = items.insertItem(DeviceBlockEntity.INPUT_A, pickaxe.copy(), true);
        expect(helper, simulatedFirst.isEmpty(), "simulate refused the first insert");
        expect(helper, items.getStackInSlot(DeviceBlockEntity.INPUT_A).isEmpty(),
                "simulate changed the slot");

        ItemStack remainder = items.insertItem(DeviceBlockEntity.INPUT_A, pickaxe.copy(), false);
        expect(helper, remainder.isEmpty(), "the first insert was refused");
        expect(helper, items.getStackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 1,
                "the first insert did not put exactly one item in the slot");

        ItemStack simulatedSecond = items.insertItem(DeviceBlockEntity.INPUT_A, pickaxe.copy(), true);
        expect(helper, ItemStack.isSameItemSameComponents(simulatedSecond, pickaxe),
                "simulate accepted a second, non-stackable item");
        expect(helper, items.getStackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 1,
                "simulate changed the slot on the second insert");

        ItemStack secondRemainder = items.insertItem(DeviceBlockEntity.INPUT_A, pickaxe.copy(), false);
        expect(helper, ItemStack.isSameItemSameComponents(secondRemainder, pickaxe),
                "a second, non-stackable item was accepted");
        expect(helper, items.getStackInSlot(DeviceBlockEntity.INPUT_A).getCount() == 1,
                "the device input stacked a non-stackable item");
        helper.succeed();
    }

    /** 保存容器も同じ IItemHandler 経路で、最大スタック数1の物を1つしか受けないこと。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void nonStackableItemNeverExceedsOneInStorageInput(GameTestHelper helper) {
        com.kuronami.ricetomeetyou.storage.ItemPort port =
                new com.kuronami.ricetomeetyou.storage.ItemPort(1, 64, stack -> true);
        ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
        ItemStack simulated = port.insertItem(0, pickaxe.copy(), true);
        expect(helper, simulated.isEmpty(), "simulate refused the first storage insert");
        expect(helper, port.getStackInSlot(0).isEmpty(), "simulate changed the storage slot");
        expect(helper, port.insertItem(0, pickaxe.copy(), false).isEmpty(), "the first storage insert was refused");

        ItemStack simulatedSecond = port.insertItem(0, pickaxe.copy(), true);
        expect(helper, ItemStack.isSameItemSameComponents(simulatedSecond, pickaxe),
                "simulate accepted a second, non-stackable item in storage");
        ItemStack secondRemainder = port.insertItem(0, pickaxe.copy(), false);
        expect(helper, ItemStack.isSameItemSameComponents(secondRemainder, pickaxe),
                "storage accepted a second, non-stackable item");
        expect(helper, port.getStackInSlot(0).getCount() == 1, "storage stacked a non-stackable item");
        helper.succeed();
    }

    private static void expect(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
