package com.kuronami.ricetomeetyou.gametest;

import java.util.HashSet;
import java.util.Set;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.dish.DishFood;
import com.kuronami.ricetomeetyou.event.DishDefaultComponents;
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

    /** タグ dishes と DISH_PATHS が同じ品を持つ（片方だけに足した漏れを落とす）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void tagAndDefaultPathsMatch(GameTestHelper helper) {
        Set<String> tagged = new HashSet<>();
        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(PrepTags.DISHES)) {
            tagged.add(BuiltInRegistries.ITEM.getKey(holder.value()).toString());
        }
        Set<String> paths = new HashSet<>();
        for (String path : DishDefaultComponents.DISH_PATHS) {
            paths.add(RiceToMeetYou.MODID + ":" + path);
        }
        if (!tagged.equals(paths)) {
            Set<String> missingInTag = new HashSet<>(paths);
            missingInTag.removeAll(tagged);
            Set<String> missingInPaths = new HashSet<>(tagged);
            missingInPaths.removeAll(paths);
            helper.fail("dishes tag and DISH_PATHS differ: only in paths " + missingInTag
                    + ", only in tag " + missingInPaths);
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

    /** バニラ相当の可食材料がすべて FOOD 成分を持ち、空腹時に手から食べられる（粉・調味料・道具は非喫食）。 */
    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void allEdibleIngredientsHaveFoodAndCanBeEaten(GameTestHelper helper) {
        for (String path : com.kuronami.ricetomeetyou.dish.IngredientFoods.ids()) {
            var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, path);
            Item item = BuiltInRegistries.ITEM.get(id);
            ItemStack stack = new ItemStack(item);
            if (!stack.has(DataComponents.FOOD)) {
                helper.fail("edible ingredient missing FOOD component: " + path);
                return;
            }
        }
        for (String inedible : java.util.List.of("rice", "wheat_flour", "soy_sauce", "salt", "knife")) {
            var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, inedible);
            if (new ItemStack(BuiltInRegistries.ITEM.get(id)).has(DataComponents.FOOD)) {
                helper.fail("non-edible material unexpectedly has FOOD component: " + inedible);
                return;
            }
        }
        // 実際に手持ちで食べられることを確認（生野菜・生魚・生肉・ご飯）
        for (Item item : java.util.List.of(
                com.kuronami.ricetomeetyou.world.ModCrops.produce("cabbage").asItem(),
                ModItems.RAW_TUNA.get(),
                ModItems.MARBLED_BEEF.get(),
                ModItems.COOKED_RICE.get())) {
            ItemStack stack = new ItemStack(item);
            var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
            player.getFoodData().setFoodLevel(10);
            var res = stack.getItem().use(helper.getLevel(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
            if (res.getResult() != net.minecraft.world.InteractionResult.CONSUME || !player.isUsingItem()) {
                helper.fail("hungry player could not eat ingredient " + BuiltInRegistries.ITEM.getKey(item));
                return;
            }
        }
        helper.succeed();
    }
}
