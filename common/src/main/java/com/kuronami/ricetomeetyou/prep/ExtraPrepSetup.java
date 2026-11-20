package com.kuronami.ricetomeetyou.prep;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** P2-5c: うなぎ・イカを捌く時の副産物と、てっさへの毒の印の引き継ぎ。 */
public final class ExtraPrepSetup {

    private ExtraPrepSetup() {
    }

    public static void init() {
        FilletRegistry.registerItems(ModItems.RAW_EEL.get(), result -> {
            List<ItemStack> out = new ArrayList<>();
            out.add(new ItemStack(ModItems.EEL_FILLET.get(), Math.max(1, result.fillets())));
            out.add(new ItemStack(ModItems.ARA.get()));
            out.add(new ItemStack(ModItems.EEL_LIVER.get()));
            return out;
        });
        FilletRegistry.registerItems(ModItems.RAW_SQUID.get(), result -> {
            List<ItemStack> out = new ArrayList<>();
            out.add(new ItemStack(ModItems.RAW_SQUID.get(), Math.max(1, result.fillets())));
            out.add(new ItemStack(ModItems.SQUID_GUTS.get()));
            out.add(new ItemStack(ModItems.ARA.get()));
            return out;
        });
        FilletRegistry.registerItems(Items.COD, result -> List.of(
                new ItemStack(Items.COD, Math.max(1, result.fillets())),
                new ItemStack(ModItems.ARA.get())));
    }

    /** 捌いたフグの切り身が毒を持つ時だけ、てっさにも同じ印を付ける。 */
    public static ItemStack carryPoison(ItemStack source, ItemStack dish) {
        PoisonMark mark = source.get(ModDataComponents.POISON);
        if (mark != null && mark.poisonous()) {
            dish.set(ModDataComponents.POISON, new PoisonMark(true));
        }
        return dish;
    }
}
