package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.register.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * クライアントへの更新パケットは BE の loadAdditional を通る。サーバーで空にした欄が、
 * 読み込み側に古いまま残らないこと（マルチで他人が取った物が見え続けない）。
 */
@GameTestHolder("rice_to_meet_you")
public class ResyncGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void prepTableUpdateClearsFieldsTheServerEmptied(GameTestHelper helper) {
        BlockPos server = new BlockPos(0, 1, 0);
        BlockPos client = new BlockPos(2, 1, 0);
        helper.setBlock(server, ModBlocks.PREP_TABLE.get());
        helper.setBlock(client, ModBlocks.PREP_TABLE.get());
        PrepTableBlockEntity serverSide = (PrepTableBlockEntity) helper.getBlockEntity(server);
        PrepTableBlockEntity clientSide = (PrepTableBlockEntity) helper.getBlockEntity(client);
        clientSide.setMaterial(new ItemStack(Items.SALMON));
        clientSide.setSecond(new ItemStack(Items.WHEAT));
        clientSide.setTool(new ItemStack(Items.IRON_SWORD));

        CompoundTag update = serverSide.getUpdateTag(helper.getLevel().registryAccess());
        clientSide.loadWithComponents(update, helper.getLevel().registryAccess());

        if (!clientSide.material().isEmpty() || !clientSide.second().isEmpty() || !clientSide.tool().isEmpty()) {
            throw new IllegalStateException("stale prep table contents after update: "
                    + clientSide.material() + " / " + clientSide.second() + " / " + clientSide.tool());
        }
        helper.succeed();
    }
}
