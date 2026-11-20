package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.register.ModDataComponents;

import net.minecraft.world.item.ItemStack;

/** P2-5c: てっさへの毒の印の引き継ぎ。毒の仕組み（PoisonMark）自体は変更しない。 */
public final class ExtraPrepSetup {

    private ExtraPrepSetup() {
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
