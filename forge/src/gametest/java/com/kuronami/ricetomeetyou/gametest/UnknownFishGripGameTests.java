package com.kuronami.ricetomeetyou.gametest;

import java.util.List;

import com.kuronami.ricetomeetyou.dish.Ingredient;
import com.kuronami.ricetomeetyou.dish.IngredientListData;
import com.kuronami.ricetomeetyou.prep.NigiriRecipes;
import com.kuronami.ricetomeetyou.prep.PrepTableBlockEntity;
import com.kuronami.ricetomeetyou.register.ModBlocks;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * 知らない魚（{@code #c:foods/raw_fish} で受けた他MODの魚・バニラのタラ）の切り身は握りに当たらない。
 * 刺身・海鮮丼・ちらしにだけ載る（DESIGN 4.6.8）。他MODの jar が無くても走るよう、切り身の元の魚の記録で作る。
 */
@GameTestHolder("rice_to_meet_you")
public class UnknownFishGripGameTests {

    @PrefixGameTestTemplate(false)
    @GameTest(template = "empty3x3x3")
    public static void unknownFishFilletCannotBeGripped(GameTestHelper helper) {
        ItemStack rice = new ItemStack(ModItems.SUSHI_RICE.get());
        boolean known = grips(helper, fillet("rice_to_meet_you:raw_tuna"), rice);
        boolean unrecorded = grips(helper, new ItemStack(ModItems.TUNA_AKAMI_FILLET.get()), rice);
        boolean cod = grips(helper, fillet("minecraft:cod"), rice);
        boolean foreign = grips(helper, fillet("aquaculture:atlantic_cod"), rice);
        if (!known || !unrecorded) {
            helper.fail("tuna fillet from our tuna no longer grips: known=" + known + " unrecorded=" + unrecorded);
            return;
        }
        if (cod || foreign) {
            helper.fail("fillet from an unknown fish grips into tuna nigiri: cod=" + cod + " foreign=" + foreign);
            return;
        }
        helper.succeed();
    }

    private static ItemStack fillet(String source) {
        ItemStack stack = new ItemStack(ModItems.TUNA_AKAMI_FILLET.get());
        ModDataComponents.set(stack, ModDataComponents.INGREDIENTS, new IngredientListData(List.of(new Ingredient(source))));
        return stack;
    }

    /** 調理台に酢飯と切り身を置き、握りの作業の対象になるか（どちらの順でも）を調理台そのものに聞く。 */
    private static boolean grips(GameTestHelper helper, ItemStack fillet, ItemStack rice) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.PREP_TABLE.get().defaultBlockState());
        PrepTableBlockEntity table = (PrepTableBlockEntity) ForgeTestSupport.blockEntity(helper, pos);
        table.setMaterial(rice.copy());
        table.setSecond(fillet.copy());
        boolean riceFirst = table.hasRiceAndFillet();
        table.setMaterial(fillet.copy());
        table.setSecond(rice.copy());
        boolean filletFirst = table.hasRiceAndFillet();
        if (riceFirst != filletFirst) {
            helper.fail("prep table answer depends on the order: riceFirst=" + riceFirst + " filletFirst=" + filletFirst);
        }
        return riceFirst && NigiriRecipes.accepts(fillet);
    }
}
