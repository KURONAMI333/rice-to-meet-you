package com.kuronami.ricetomeetyou.loot;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.squid.Squid;
*///?} else {
import net.minecraft.world.entity.animal.Squid;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SquidMeatLootModifier {

    private static final float GUTS_CHANCE = 0.25F;


    public static ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        //? if >=26.1 {
        /*Entity entity = param(context, LootContextParams.THIS_ENTITY);
        *///?} else {
        Entity entity = context.getParamOrNull(LootContextParams.THIS_ENTITY);        //?}

        if (!(entity instanceof Squid)) {
            return generatedLoot;
        }
        int count = 1 + context.getRandom().nextInt(2);
        generatedLoot.add(new ItemStack(ModItems.RAW_SQUID.get(), count));
        addGuts(generatedLoot, context.getRandom());
        return generatedLoot;
    }

    /** イカの身と一緒に、ワタが稀に1個出る（DESIGN l.885-886）。乱数を外から受けて試験できる形にする。 */
    public static void addGuts(ObjectArrayList<ItemStack> loot, RandomSource random) {
        if (random.nextFloat() < GUTS_CHANCE) {
            loot.add(new ItemStack(ModItems.SQUID_GUTS.get()));
        }
    }

    //? if >=1.21.11 {
    /* private static <T> T param(LootContext ctx, net.minecraft.util.context.ContextKey<T> key) {
        return ctx.getOptional(key);
    }
    *///?} else {
    private static <T> T param(LootContext ctx,
            net.minecraft.world.level.storage.loot.parameters.LootContextParam<T> key) {
        return ctx.getParamOrNull(key);
    }
    //?}

}
