package com.kuronami.ricetomeetyou.loot;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

public class FishingCatchLootModifier extends LootModifier {

    public static final ResourceLocation FISHING_FISH =
            ResourceLocation.fromNamespaceAndPath("minecraft", "gameplay/fishing/fish");

    public static final MapCodec<FishingCatchLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).apply(instance, FishingCatchLootModifier::new));

    public FishingCatchLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!FISHING_FISH.equals(context.getQueriedLootTableId())) {
            return generatedLoot;
        }
        RandomSource random = context.getRandom();
        int roll = random.nextInt(10);
        FishSpecies species = roll < 6 ? FishSpecies.BONITO : (roll < 9 ? FishSpecies.SHRIMP : FishSpecies.TUNA);
        ItemStack fish = new ItemStack(species.rawItem());
        FishSizes.attach(fish, species.rollSize(random));
        generatedLoot.add(fish);
        return generatedLoot;
    }

    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "fishing_catch"),
                () -> CODEC);
    }
}
