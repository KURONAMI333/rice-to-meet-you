package com.kuronami.ricetomeetyou.prep;

import java.util.HashMap;
import java.util.Map;

import com.kuronami.ricetomeetyou.fish.LiveFish;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;
import com.kuronami.ricetomeetyou.quality.QualityData;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 切り身から握りの出力 ID を決める純粋な表。縦切り専用の品は ID で持つ。 */
public final class NigiriRecipes {

    private static final String NAMESPACE = "rice_to_meet_you";
    private static final Map<String, String> EXTRA_OUTPUTS = new HashMap<>();

    private NigiriRecipes() {
    }

    public static void registerOutput(String filletId, String outputId) {
        EXTRA_OUTPUTS.put(filletId, outputId);
    }

    public static String outputId(Item fillet, Quality quality) {
        String name;
        if (fillet == ModItems.SALMON_FILLET.get()) {
            name = "salmon_nigiri";
        } else {
            name = EXTRA_OUTPUTS.get(BuiltInRegistries.ITEM.getKey(fillet).toString());
        }
        if (name == null) {
            return "";
        }
        return NAMESPACE + ":" + name + (quality == Quality.POOR ? "_broken" : "");
    }

    public static ItemStack create(ItemStack fillet, Quality workQuality) {
        Quality quality = QualityRules.dishQuality(workQuality, LiveFish.hasIkejime(fillet),
                ModDataComponents.peekQuality(fillet));
        String id = outputId(fillet.getItem(), quality);
        if (id.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        if (item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        ItemStack result = new ItemStack(item);
        result.set(ModDataComponents.QUALITY, new QualityData(quality));
        com.kuronami.ricetomeetyou.dish.DishFood.apply(result);
        return result;
    }
}
