package com.kuronami.ricetomeetyou.loot;

import java.util.Optional;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

public class TakenokoLootModifier extends LootModifier {

    public static final Codec<TakenokoLootModifier> CODEC = RecordCodecBuilder.create(instance ->
            codecStart(instance).apply(instance, TakenokoLootModifier::new));

    //? if >=1.21.11 {
    /* public TakenokoLootModifier(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }
    *///?} else {
    public TakenokoLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }
    //?}

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        addTakenoko(generatedLoot, param(context, LootContextParams.BLOCK_STATE));
        return generatedLoot;
    }

    public static void addTakenoko(ObjectArrayList<ItemStack> loot, BlockState state) {
        if (state != null && state.is(Blocks.BAMBOO_SAPLING)) {
            loot.add(new ItemStack(ModItems.TAKENOKO.get()));
        }
    }

    public static void register(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                //? if >=1.21.11 {
                /* Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "takenoko"),
                *///?} else {
                new ResourceLocation(RiceToMeetYou.MODID, "takenoko"),
                //?}
                () -> CODEC);
    }

    private static <T> T param(LootContext ctx,
            //? if >=1.21.11 {
            /* net.minecraft.util.context.ContextKey<T>
            *///?} else {
            net.minecraft.world.level.storage.loot.parameters.LootContextParam<T>
            //?}
            key) {
        //? if >=1.21.11 {
        /* return ctx.getOptional(key);
        *///?} else {
        return ctx.getParamOrNull(key);
        //?}
    }

}
