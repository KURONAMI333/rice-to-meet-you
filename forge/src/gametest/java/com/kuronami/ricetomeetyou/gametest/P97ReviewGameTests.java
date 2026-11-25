package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** P9-7 の指摘の確認。 */
@GameTestHolder("rice_to_meet_you")
public class P97ReviewGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void dishStacksAgainAfterItsLastComponentWasRemoved(GameTestHelper helper) {
        ItemStack plain = new ItemStack(ModItems.SALT_ONIGIRI.get());
        ItemStack marked = plain.copy();
        ModDataComponents.set(marked, ModDataComponents.IKEJIME, true);
        if (marked.getTag() == null || !ModDataComponents.has(marked, ModDataComponents.IKEJIME)) {
            helper.fail("component was not written to the 1.20.1 tag");
            return;
        }
        ModDataComponents.remove(marked, ModDataComponents.IKEJIME);
        if (marked.getTag() != null) {
            helper.fail("an empty components tag kept the item from stacking: " + marked.getTag());
            return;
        }
        if (!ItemStack.isSameItemSameTags(plain, marked)) {
            helper.fail("a dish with its last component removed no longer stacks with a plain one");
            return;
        }
        helper.succeed();
    }
}
