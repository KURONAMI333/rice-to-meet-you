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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class TakenokoLootModifier {


    public static ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        //? if >=26.1 {
        /*addTakenoko(generatedLoot, param(context, LootContextParams.BLOCK_STATE));
        *///?} else {
        addTakenoko(generatedLoot, context.getParamOrNull(LootContextParams.BLOCK_STATE));        //?}

        return generatedLoot;
    }

    public static void addTakenoko(ObjectArrayList<ItemStack> loot, BlockState state) {
        if (state != null && state.is(Blocks.BAMBOO_SAPLING)) {
            loot.add(new ItemStack(ModItems.TAKENOKO.get()));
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
