package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.storage.FoodContainerBlockEntity;
import com.kuronami.ricetomeetyou.storage.StorageKind;
import com.kuronami.ricetomeetyou.storage.ToolRackBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder("rice_to_meet_you")
public class StorageGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void basketStoresAndRejects(GameTestHelper helper) {
        exerciseContainer(helper, StorageKind.BASKET, ModBlocks.BASKET.get(), ModItems.BASKET.get(),
                Items.CARROT, Items.APPLE);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void riceBinStoresAndRejects(GameTestHelper helper) {
        exerciseContainer(helper, StorageKind.RICE_BIN, ModBlocks.RICE_BIN.get(), ModItems.RICE_BIN.get(),
                Items.WHEAT, Items.WHEAT_SEEDS);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void jarStoresAndRejects(GameTestHelper helper) {
        exerciseContainer(helper, StorageKind.JAR, ModBlocks.JAR.get(), ModItems.JAR.get(),
                ModItems.SAKE.get(), ModItems.VINEGAR.get());
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void fishBoxStoresAndRejects(GameTestHelper helper) {
        exerciseContainer(helper, StorageKind.FISH_BOX, ModBlocks.FISH_BOX.get(), ModItems.FISH_BOX.get(),
                Items.COD, Items.SALMON);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void hangingStoresAndRejects(GameTestHelper helper) {
        exerciseContainer(helper, StorageKind.HANGING, ModBlocks.HANGING.get(), ModItems.HANGING.get(),
                Items.DRIED_KELP, Items.WHEAT);
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void toolRackHangsAndTakesTools(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        Block block = ModBlocks.TOOL_RACK.get();
        Item blockItem = ModItems.TOOL_RACK.get();
        check(helper, blockItem instanceof BlockItem, "tool rack has no block item");
        check(helper, Block.byItem(blockItem) == block, "tool rack block item places a different block");

        helper.setBlock(pos, block);
        check(helper, helper.getBlockEntity(pos) instanceof ToolRackBlockEntity, "tool rack has no block entity");
        ToolRackBlockEntity rack = (ToolRackBlockEntity) helper.getBlockEntity(pos);

        check(helper, rack.hang(new ItemStack(Items.IRON_SWORD), 0).isEmpty(), "rack rejected a hangable tool");
        check(helper, rack.hang(new ItemStack(Items.IRON_SWORD), 1).isEmpty(), "rack rejected a second tool");
        check(helper, rack.hangingCount() == 2, "rack did not hold two tools");

        ItemStack junk = new ItemStack(Items.COBBLESTONE);
        check(helper, rack.hang(junk, 2).getCount() == 1, "rack accepted a non-tool item");

        ItemStack taken = rack.take(0);
        check(helper, taken.getItem() == Items.IRON_SWORD, "taking a tool from the rack failed");
        check(helper, rack.hangingCount() == 1, "taking did not remove one tool");

        IItemHandler capability = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(pos), Direction.NORTH);
        check(helper, capability != null, "tool rack has no item capability");
        check(helper, capability.insertItem(0, new ItemStack(Items.IRON_SWORD), false).isEmpty(),
                "capability could not insert a tool");
        check(helper, capability.extractItem(0, 1, false).getItem() == Items.IRON_SWORD,
                "capability could not extract a tool");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void toolRackHangsNoodleStrainer(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.TOOL_RACK.get());
        ToolRackBlockEntity rack = helper.getBlockEntity(pos);
        check(helper, rack.hang(new ItemStack(ModItems.NOODLE_STRAINER.get()), 0).isEmpty(),
                "rack rejected the noodle strainer");
        check(helper, rack.hangingCount() == 1, "rack did not hold the noodle strainer");
        check(helper, rack.take(0).getItem() == ModItems.NOODLE_STRAINER.get(),
                "rack did not return the noodle strainer");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void basketRightClickInsertsAndTakes(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.BASKET.get());
        Player player = helper.makeMockPlayer(GameType.CREATIVE);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CARROT, 3));
        helper.useBlock(pos, player);
        FoodContainerBlockEntity container = helper.getBlockEntity(pos);
        check(helper, container.storedCount() == 3, "right click did not insert items into the basket");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(),
                "right click did not consume the inserted stack");

        helper.useBlock(pos, player);
        check(helper, container.storedCount() == 2, "empty-handed right click did not take an item");
        check(helper, player.getInventory().contains(new ItemStack(Items.CARROT)),
                "taken item was not added to the inventory");
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void toolRackRightClickHangsAndTakes(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.TOOL_RACK.get());
        ToolRackBlockEntity rack = helper.getBlockEntity(pos);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        helper.useBlock(pos, player);
        check(helper, rack.hangingCount() == 1, "right click did not hang the tool");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).isEmpty(),
                "right click did not consume the hung tool");

        helper.useBlock(pos, player);
        check(helper, rack.hangingCount() == 0, "empty-handed right click did not take the tool");
        helper.succeed();
    }

    private static void exerciseContainer(GameTestHelper helper, StorageKind kind, Block block, Item blockItem,
            Item primary, Item second) {
        BlockPos pos = new BlockPos(1, 1, 1);
        check(helper, blockItem instanceof BlockItem, kind.path() + " has no block item");
        check(helper, Block.byItem(blockItem) == block, kind.path() + " block item places a different block");

        helper.setBlock(pos, block);
        check(helper, helper.getBlockEntity(pos) instanceof FoodContainerBlockEntity,
                kind.path() + " has no block entity");
        FoodContainerBlockEntity container = (FoodContainerBlockEntity) helper.getBlockEntity(pos);

        check(helper, container.insert(new ItemStack(primary, 4)).isEmpty(),
                kind.path() + " rejected an accepted item");
        check(helper, container.storedCount() == 4, kind.path() + " stored the wrong amount");

        check(helper, container.insert(new ItemStack(second)).getCount() == 1,
                kind.path() + " accepted a second item type");
        check(helper, container.insert(new ItemStack(Items.COBBLESTONE)).getCount() == 1,
                kind.path() + " accepted a rejected item");
        check(helper, container.storedCount() == 4, kind.path() + " changed contents on rejection");

        ItemStack taken = container.extract(2);
        check(helper, taken.getItem() == primary && taken.getCount() == 2,
                kind.path() + " extraction returned the wrong stack");
        check(helper, container.storedCount() == 2, kind.path() + " extraction left the wrong amount");

        IItemHandler capability = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,
                helper.absolutePos(pos), Direction.NORTH);
        check(helper, capability != null, kind.path() + " has no item capability");
        check(helper, capability.insertItem(0, new ItemStack(primary, 3), false).isEmpty(),
                kind.path() + " capability insert failed");
        check(helper, capability.insertItem(0, new ItemStack(Items.COBBLESTONE), false).getCount() == 1,
                kind.path() + " capability accepted a rejected item");
        ItemStack capTaken = capability.extractItem(0, 1, false);
        check(helper, capTaken.getItem() == primary && capTaken.getCount() == 1,
                kind.path() + " capability extract failed");

        container.insert(new ItemStack(primary, kind.capacity()));
        check(helper, container.storedCount() == kind.capacity(), kind.path() + " did not fill to capacity");
        check(helper, container.visualStage() == kind.stageCount(),
                kind.path() + " did not reach the final visual stage");
        helper.succeed();
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }
}
