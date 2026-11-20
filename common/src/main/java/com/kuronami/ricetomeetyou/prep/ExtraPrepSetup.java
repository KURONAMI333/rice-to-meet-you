package com.kuronami.ricetomeetyou.prep;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** P2-5c: うなぎ・鱈の捌きと、てっさへの毒の印の引き継ぎ。毒の仕組み（PoisonMark）自体は変更しない。 */
public final class ExtraPrepSetup {

    private static final RandomSource RANDOM = RandomSource.create();
    private static final float EEL_LIVER_CHANCE = 0.25F;

    private ExtraPrepSetup() {
    }

    public static void init() {
        FilletRegistry.registerItems(ModItems.RAW_EEL.get(), result -> {
            List<ItemStack> produced = new ArrayList<>();
            produced.add(new ItemStack(ModItems.EEL_FILLET.get(), result.fillets()));
            if (RANDOM.nextFloat() < EEL_LIVER_CHANCE) {
                produced.add(new ItemStack(ModItems.EEL_LIVER.get()));
            }
            return produced;
        });
        FilletRegistry.registerItems(Items.COD, result -> List.of(new ItemStack(ModItems.ARA.get())));
    }

    /** 捌いたフグの切り身を包丁で切っててっさにする。出来は作業と活け締めから決め、毒の印を写す。 */
    public static ItemStack createTessa(ItemStack fillet, Quality workQuality) {
        Quality quality = QualityRules.dishQuality(workQuality, LiveFish.hasIkejime(fillet));
        ItemStack dish = new ItemStack(ModItems.TESSA.get(), fillet.getCount());
        dish.set(ModDataComponents.QUALITY, new QualityData(quality));
        return carryPoison(fillet, dish);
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
