package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.device.DeviceBlockEntity;
import com.kuronami.ricetomeetyou.platform.registry.RegistryHolder;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.serving.VesselBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** 置ける物を壊した時に、物が増えも消えもしないこと。 */
@GameTestHolder("rice_to_meet_you")
public class BlockDropGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyBlockHasLootTable(GameTestHelper helper) {
        var tables = helper.getLevel().getServer().getLootData();
        for (RegistryHolder<Block> holder : ModBlocks.BLOCKS.getEntries()) {
            Block block = holder.get();
            if (block instanceof com.kuronami.ricetomeetyou.furniture.NodateGasaPartBlock) {
                continue;
            }
            helper.assertTrue(tables.getLootTable(block.getLootTable()) != LootTable.EMPTY,
                    "no loot table: " + block);
        }
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingVesselDropsItselfAndContents(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.PLATE.get());
        if (!(ForgeTestSupport.blockEntity(helper, pos) instanceof VesselBlockEntity vessel)) {
            helper.fail("plate has no block entity");
            return;
        }
        helper.assertTrue(vessel.contents().place(0.2f, 0.2f, new ItemStack(ModItems.SALT_ONIGIRI.get())), "could not place");
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        helper.assertItemEntityPresent(ModItems.PLATE.get(), pos, 2.0);
        helper.assertItemEntityPresent(ModItems.SALT_ONIGIRI.get(), pos, 2.0);
        helper.succeed();
    }

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void breakingDeviceDropsItselfAndContents(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.KAMA.get());
        if (!(ForgeTestSupport.blockEntity(helper, pos) instanceof DeviceBlockEntity device)) {
            helper.fail("kama has no block entity");
            return;
        }
        device.setStackInSlot(0, new ItemStack(Items.WHEAT, 3));
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        helper.assertItemEntityPresent(ModItems.KAMA.get(), pos, 2.0);
        helper.assertItemEntityPresent(Items.WHEAT, pos, 2.0);
        helper.succeed();
    }
}
