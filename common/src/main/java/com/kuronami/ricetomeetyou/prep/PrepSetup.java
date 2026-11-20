package com.kuronami.ricetomeetyou.prep;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.fish.FishTags;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PrepSetup {

    private PrepSetup() {
    }

    public static void init() {
        FilletRegistry.registerItems(Items.SALMON, result -> List.of(
                new ItemStack(ModItems.SALMON_FILLET.get(), result.fillets()),
                new ItemStack(ModItems.IKURA.get(), 1)));
        FilletRegistry.registerItems(Items.COD, result -> List.of(
                new ItemStack(ModItems.COD_FILLET.get(), result.fillets()),
                new ItemStack(ModItems.TARAKO.get(), 1)));
        FilletRegistry.register(Items.PUFFERFISH, result -> {
            ItemStack stack = new ItemStack(ModItems.PUFFERFISH_FILLET.get(), result.fillets());
            if (result.poison()) {
                stack.set(ModDataComponents.POISON, new PoisonMark(true));
            }
            return stack;
        });
        FilletRegistry.registerTag(FishTags.RAW_TUNA, result -> {
            TunaCutRules.Split split = TunaCutRules.split(result.tier());
            List<ItemStack> fillets = new ArrayList<>();
            fillets.add(new ItemStack(ModItems.TUNA_AKAMI_FILLET.get(), split.akami()));
            fillets.add(new ItemStack(ModItems.TUNA_TORO_FILLET.get(), split.toro()));
            return fillets;
        });
        NigiriRecipes.registerOutput("rice_to_meet_you:tuna_akami_fillet", "tuna_akami_nigiri");
        NigiriRecipes.registerOutput("rice_to_meet_you:tuna_toro_fillet", "tuna_toro_nigiri");
    }
}
