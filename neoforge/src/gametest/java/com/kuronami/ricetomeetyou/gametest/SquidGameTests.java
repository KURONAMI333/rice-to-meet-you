package com.kuronami.ricetomeetyou.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class SquidGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void vanillaSquidKeepsItsInkSacDrop(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, Blocks.WATER);
        Squid squid = helper.spawn(EntityType.SQUID, pos);
        squid.kill();

        boolean inkSac = false;
        for (ItemEntity drop : helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(pos)).inflate(4.0))) {
            if (drop.getItem().getItem() == Items.INK_SAC) {
                inkSac = true;
            }
        }
        helper.assertTrue(inkSac, "vanilla squid no longer drops an ink sac");
        helper.succeed();
    }
}
