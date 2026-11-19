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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

public class FishingCatchLootModifier extends LootModifier {

    /**
     * NeoForge runs global loot modifiers only for the table that was queried directly. Fishing
     * queries {@code gameplay/fishing}; its fish/junk/treasure sub-tables are rolled raw, so the
     * modifier has to look at the top-level id and find the fish in the result.
     */
    public static final ResourceLocation FISHING =
            ResourceLocation.fromNamespaceAndPath("minecraft", "gameplay/fishing");

    /** Chance that a caught cod or salmon becomes one of this mod's fish (DESIGN 4.2.2: vanilla shares drop). */
    public static final float REPLACE_CHANCE = 0.3F;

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
        if (!FISHING.equals(context.getQueriedLootTableId())) {
            return generatedLoot;
        }
        return replaceCaughtFish(generatedLoot, context.getRandom());
    }

    /** Replaces at most one caught cod or salmon. Junk, treasure and pufferfish are left alone. */
    public static ObjectArrayList<ItemStack> replaceCaughtFish(ObjectArrayList<ItemStack> loot, RandomSource random) {
        for (int i = 0; i < loot.size(); i++) {
            ItemStack caught = loot.get(i);
            if (!caught.is(Items.COD) && !caught.is(Items.SALMON)) {
                continue;
            }
            if (random.nextFloat() >= REPLACE_CHANCE) {
                return loot;
            }
            int roll = random.nextInt(10);
            FishSpecies species = roll < 6 ? FishSpecies.BONITO : (roll < 9 ? FishSpecies.SHRIMP : FishSpecies.TUNA);
            ItemStack fish = new ItemStack(species.rawItem());
            FishSizes.attach(fish, species.rollSize(random));
            loot.set(i, fish);
            return loot;
        }
        return loot;
    }

    public static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS,
                ResourceLocation.fromNamespaceAndPath(RiceToMeetYou.MODID, "fishing_catch"),
                () -> CODEC);
    }
}
