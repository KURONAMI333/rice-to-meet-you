package com.kuronami.ricetomeetyou.loot;

import java.util.Optional;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.config.FishConfig;
import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

public class FishSizeLootModifier extends LootModifier {

    public static final MapCodec<FishSizeLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).apply(instance, FishSizeLootModifier::new));

    //? if >=1.21.11 {
    /* public FishSizeLootModifier(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }
    *///?} else {
    public FishSizeLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }
    //?}

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        FishSizeRules.Params params = FishConfig.params();
        for (ItemStack stack : generatedLoot) {
            if (!FishSpecies.carriesSize(stack)) {
                continue;
            }
            if (stack.has(ModDataComponents.FISH_SIZE)) {
                FishSizes.snap(stack, params);
            } else {
                FishSizes.attachFromRoll(stack, context.getRandom().nextFloat(), params);
            }
        }
        return generatedLoot;
    }

    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                //? if >=1.21.11 {
                /* Identifier.fromNamespaceAndPath(RiceToMeetYou.MODID, "fish_size"),
                *///?} else {
                ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "fish_size"),
                //?}
                () -> CODEC);
    }
}
