package com.kuronami.ricetomeetyou.gametest;

import com.kuronami.ricetomeetyou.dish.DishFood;
import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("rice_to_meet_you")
public class DishDefaultFoodGameTests {

    /** タグ dishes の全部が既定で食物成分を持つ（一覧の書き漏れを落とす）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void everyDishHasFoodByDefault(GameTestHelper helper) {
        int count = 0;
        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(PrepTags.DISHES)) {
            count++;
            ItemStack stack = new ItemStack(holder);
            if (!stack.has(DataComponents.FOOD)) {
                helper.fail("dish has no default food: " + BuiltInRegistries.ITEM.getKey(holder.value()));
                return;
            }
        }
        if (count < 30) {
            helper.fail("dishes tag looked empty or partial: " + count);
            return;
        }
        helper.succeed();
    }

    /** 右クリックの経路で付けた物と、作った物・既定の物が重なる（成分が同じ）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void appliedAndDefaultDishesStack(GameTestHelper helper) {
        ItemStack fresh = new ItemStack(ModItems.SALT_ONIGIRI.get());
        ItemStack applied = new ItemStack(ModItems.SALT_ONIGIRI.get());
        DishFood.apply(applied);
        if (!ItemStack.isSameItemSameComponents(fresh, applied)) {
            helper.fail("applied food made a different stack: " + fresh.getComponentsPatch() + " vs "
                    + applied.getComponentsPatch());
            return;
        }
        helper.succeed();
    }
}
