package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PrepSetup {

    private PrepSetup() {
    }

    public static void init() {
        FilletRegistry.register(Items.SALMON, result ->
                new ItemStack(ModItems.SALMON_FILLET.get(), result.fillets()));
        FilletRegistry.register(Items.PUFFERFISH, result -> {
            ItemStack stack = new ItemStack(ModItems.PUFFERFISH_FILLET.get(), result.fillets());
            if (result.poison()) {
                stack.set(ModDataComponents.POISON, new PoisonMark(true));
            }
            return stack;
        });
    }
}
