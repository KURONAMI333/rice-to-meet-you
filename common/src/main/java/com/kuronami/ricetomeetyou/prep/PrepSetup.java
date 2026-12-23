package com.kuronami.ricetomeetyou.prep;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.fish.FishTags;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PrepSetup {

    /** 捌く時にいくら・たらこが出る率（試作値）。DESIGN l.408・l.544「時々出る」。 */
    private static final double ROE_CHANCE = 0.25D;

    private PrepSetup() {
    }

    public static void init() {
        FilletRegistry.register(Items.SALMON, result ->
                new ItemStack(ModItems.SALMON_FILLET.get(), result.fillets()));
        FilletRegistry.registerByproduct(Items.SALMON, ROE_CHANCE,
                () -> new ItemStack(ModItems.IKURA.get(), 1));
        FilletRegistry.registerByproduct(Items.COD, ROE_CHANCE,
                () -> new ItemStack(ModItems.TARAKO.get(), 1));
        FilletRegistry.register(Items.PUFFERFISH, result -> {
            ItemStack stack = new ItemStack(ModItems.PUFFERFISH_FILLET.get(), result.fillets());
            if (result.poison()) {
                ModDataComponents.set(stack, ModDataComponents.POISON, new PoisonMark(true));
            }
            return stack;
        });
        java.util.function.Function<CuttingRules.Result, List<ItemStack>> tunaFillets = result -> {
            TunaCutRules.Split split = TunaCutRules.split(result.tier(), result.superbBonus());
            List<ItemStack> fillets = new ArrayList<>();
            fillets.add(new ItemStack(ModItems.TUNA_AKAMI_FILLET.get(), split.akami()));
            fillets.add(new ItemStack(ModItems.TUNA_TORO_FILLET.get(), split.toro()));
            return fillets;
        };
        FilletRegistry.registerTag(FishTags.RAW_TUNA, tunaFillets);
        FilletRegistry.registerItems("rice_to_meet_you:raw_tuna", tunaFillets);
        FilletRegistry.registerId("rice_to_meet_you:raw_yellowtail", result ->
                new ItemStack(ModItems.YELLOWTAIL_FILLET.get(), result.fillets()));
        FilletRegistry.registerId("rice_to_meet_you:raw_sea_bream", result ->
                new ItemStack(ModItems.SEA_BREAM_FILLET.get(), result.fillets()));
        FilletRegistry.registerId("rice_to_meet_you:raw_mackerel", result ->
                new ItemStack(ModItems.MACKEREL_FILLET.get(), result.fillets()));
        NigiriRecipes.registerOutput("rice_to_meet_you:tuna_akami_fillet", "tuna_akami_nigiri");
        NigiriRecipes.registerOutput("rice_to_meet_you:tuna_toro_fillet", "tuna_toro_nigiri");
        com.kuronami.ricetomeetyou.dish.NigiriDishes.register();
    }
}
