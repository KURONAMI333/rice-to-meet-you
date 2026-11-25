package com.kuronami.ricetomeetyou.register;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

//? if <1.21 {
/*class ModDataComponentsEmptyTest {

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void removingTheLastComponentDropsTheTag() {
        ItemStack stack = new ItemStack(Items.APPLE);
        ModDataComponents.set(stack, ModDataComponents.IKEJIME, true);
        assertNotNull(stack.getTag());
        assertTrue(ModDataComponents.has(stack, ModDataComponents.IKEJIME));
        ModDataComponents.remove(stack, ModDataComponents.IKEJIME);
        assertFalse(ModDataComponents.has(stack, ModDataComponents.IKEJIME));
        assertNull(stack.getTag());
    }
}
*///?} else {
/*// 1.21 以降はバニラの DataComponentMap が空の成分を扱うのでこの確認は要らない。
*///?}
