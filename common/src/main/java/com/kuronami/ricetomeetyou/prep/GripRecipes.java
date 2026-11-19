package com.kuronami.ricetomeetyou.prep;

import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 握る型の料理の材料の組み合わせと出力を決める純粋な表。 */
public final class GripRecipes {

    public record Plan(String recipeId, String outputId, boolean takesPartQuality) {
    }

    private static final String NS = "rice_to_meet_you:";

    private static final Plan SALT_ONIGIRI = new Plan(NS + "grip_salt_onigiri", NS + "salt_onigiri", false);
    private static final Plan SALMON_ONIGIRI = new Plan(NS + "grip_salmon_onigiri", NS + "salmon_onigiri", false);
    private static final Plan SANSHOKU_DANGO = new Plan(NS + "grip_sanshoku_dango", NS + "sanshoku_dango", false);
    private static final Plan DAIFUKU = new Plan(NS + "grip_daifuku", NS + "daifuku", true);

    private GripRecipes() {
    }

    public static Plan planFor(ItemStack material, ItemStack second) {
        Plan plan = orderedPlanFor(material, second);
        return plan != null ? plan : orderedPlanFor(second, material);
    }

    private static Plan orderedPlanFor(ItemStack first, ItemStack second) {
        if (PrepTags.isCookedRice(first) && second.is(ModItems.SALT.get())) {
            return SALT_ONIGIRI;
        }
        if (PrepTags.isCookedRice(first) && PrepTags.isGrilledSalmon(second)) {
            return SALMON_ONIGIRI;
        }
        if (PrepTags.isDango(first) && first.getCount() >= 3 && second.is(Items.STICK)) {
            return SANSHOKU_DANGO;
        }
        if (PrepTags.isMochi(first) && PrepTags.isAdzukiPaste(second)) {
            return DAIFUKU;
        }
        return null;
    }

    public static ItemStack create(Plan plan, Quality quality) {
        String id = plan.outputId() + (quality == Quality.POOR ? "_broken" : "");
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        if (item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        ItemStack result = new ItemStack(item);
        result.set(ModDataComponents.QUALITY, new QualityData(quality));
        com.kuronami.ricetomeetyou.dish.DishFood.apply(result);
        return result;
    }

    public static int materialCount(Plan plan) {
        return plan == SANSHOKU_DANGO ? 3 : 1;
    }
}
