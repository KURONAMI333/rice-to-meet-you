package com.kuronami.ricetomeetyou.loot;

import java.util.Optional;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
//? if >=1.21.11 {
/* import net.minecraft.world.entity.animal.squid.Squid;
*///?} else {
//? if >=1.21.11 {
/*import net.minecraft.world.entity.animal.squid.Squid;
*///?} else {
import net.minecraft.world.entity.animal.Squid;
//?}
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

public class SquidMeatLootModifier extends LootModifier {

    private static final float GUTS_CHANCE = 0.25F;

    public static final MapCodec<SquidMeatLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).apply(instance, SquidMeatLootModifier::new));

    //? if >=1.21.11 {
    /* public SquidMeatLootModifier(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }
    *///?} else {
    public SquidMeatLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }
    //?}

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        Entity entity = param(context, LootContextParams.THIS_ENTITY);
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

    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                //? if >=1.21.11 {
                /* Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "squid_meat"),
                *///?} else {
                ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "squid_meat"),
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
