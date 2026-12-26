package com.kuronami.ricetomeetyou.loot;

import com.kuronami.ricetomeetyou.RiceToMeetYou;
import com.kuronami.ricetomeetyou.config.FishConfig;
import com.kuronami.ricetomeetyou.fish.FishSizeRules;
import com.kuronami.ricetomeetyou.fish.FishSizes;
import com.kuronami.ricetomeetyou.fish.FishSpecies;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class FishSizeLootModifier {


    public static ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        FishSizeRules.Params params = FishConfig.params();
        for (ItemStack stack : generatedLoot) {
            if (!FishSpecies.carriesSize(stack)) {
                continue;
            }
            if (ModDataComponents.has(stack, ModDataComponents.FISH_SIZE)) {
                FishSizes.snap(stack, params);
            } else {
                FishSizes.attachFromRoll(stack, context.getRandom().nextFloat(), params);
            }
        }
        return generatedLoot;
    }

}
