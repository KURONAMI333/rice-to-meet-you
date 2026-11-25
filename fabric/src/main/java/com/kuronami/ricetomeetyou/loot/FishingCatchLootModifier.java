package com.kuronami.ricetomeetyou.loot;

import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class FishingCatchLootModifier {

    /**
     * NeoForge runs global loot modifiers only for the table that was queried directly. Fishing
     * queries {@code gameplay/fishing}; its fish/junk/treasure sub-tables are rolled raw, so the
     * modifier has to look at the top-level id and find the fish in the result.
     */
    //? if >=1.21.11 {
    /*public static final Identifier FISHING =
    *///?} else {
    public static final ResourceLocation FISHING =
    //?}
            //? if >=1.21.11 {
            /*Identifier.fromNamespaceAndPath("minecraft", "gameplay/fishing");
            *///?} else if >=1.21 {
            ResourceLocation.fromNamespaceAndPath("minecraft", "gameplay/fishing");
            //?} else {
            /*com.kuronami.ricetomeetyou.compat.RL.of("minecraft", "gameplay/fishing");
            *///?}

    /** Chance that a caught cod or salmon becomes one of this mod's fish (DESIGN 4.2.2: vanilla shares drop). */
    public static final float REPLACE_CHANCE = 0.3F;

    /**
     * Catch pool ordered by weight. The first three keep the shares the 0.1 build shipped; the fish
     * added for 0.2 are slotted in beside them instead of taking over vanilla's share.
     */
    private static final FishSpecies[] CATCH_SPECIES = {
            FishSpecies.BONITO, FishSpecies.SHRIMP, FishSpecies.TUNA, FishSpecies.MACKEREL,
            FishSpecies.YELLOWTAIL, FishSpecies.SEA_BREAM, FishSpecies.EEL, FishSpecies.OCTOPUS
    };
    private static final int[] CATCH_WEIGHTS = {6, 3, 1, 4, 2, 2, 2, 1};


    /**
     * Fabric has no queried-table id on the context, so compare the rolled table with the server's
     * {@code gameplay/fishing} table by identity. The mixin runs once per top-level roll, like NeoForge.
     */
    public static ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context,
                                                   LootTable table) {
        //? if >=1.21 {
        LootTable fishing = context.getLevel().getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, FISHING));
        //?} else {
        /*LootTable fishing = context.getLevel().getServer().getLootData().getLootTable(FISHING);
        *///?}
        if (table != fishing) {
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
            FishSpecies species = rollSpecies(random);
            ItemStack fish = new ItemStack(species.rawItem());
            FishSizes.attach(fish, species.rollSize(random));
            loot.set(i, fish);
            return loot;
        }
        return loot;
    }

    public static FishSpecies rollSpecies(RandomSource random) {
        int total = 0;
        for (int weight : CATCH_WEIGHTS) {
            total += weight;
        }
        int roll = random.nextInt(total);
        for (int i = 0; i < CATCH_WEIGHTS.length; i++) {
            roll -= CATCH_WEIGHTS[i];
            if (roll < 0) {
                return CATCH_SPECIES[i];
            }
        }
        return FishSpecies.BONITO;
    }

}
