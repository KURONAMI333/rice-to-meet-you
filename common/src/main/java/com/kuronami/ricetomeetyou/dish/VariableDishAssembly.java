package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.prep.SashimiRules;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityData;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 皿の刺身と丼の海鮮丼を、載せた具の列を持つ料理アイテムへ組み立てる。 */
public final class VariableDishAssembly {

    private VariableDishAssembly() {
    }

    public static ItemStack assemble(String vesselId, List<ItemStack> placed) {
        if (placed.isEmpty()) {
            return ItemStack.EMPTY;
        }
        boolean donburi = "donburi".equals(vesselId);
        if (!donburi && !"plate".equals(vesselId)) {
            return ItemStack.EMPTY;
        }
        List<ItemStack> pieces = new ArrayList<>();
        int rice = 0;
        for (ItemStack stack : placed) {
            if (SashimiRules.isPiece(stack)) {
                pieces.add(stack);
            } else if (isAssembled(stack, ModItems.KAISENDON.get(), ModItems.BROKEN_KAISENDON.get())) {
                if (!donburi) {
                    return ItemStack.EMPTY;
                }
                rice++;
                expand(stack, pieces);
            } else if (isAssembled(stack, ModItems.SASHIMI.get(), ModItems.BROKEN_SASHIMI.get())) {
                expand(stack, pieces);
            } else if (donburi && PrepTags.isCookedRice(stack)) {
                rice++;
            } else {
                return ItemStack.EMPTY;
            }
        }
        if (donburi && (rice == 0 || pieces.isEmpty())) {
            return ItemStack.EMPTY;
        }
        List<String> ingredientIds = new ArrayList<>();
        Quality quality = null;
        for (ItemStack piece : pieces) {
            String source = SashimiRules.sourceFor(piece);
            for (int i = 0; i < piece.getCount(); i++) {
                ingredientIds.add(source);
            }
            Quality pieceQuality = ModDataComponents.peekQuality(piece);
            quality = QualityRules.weakest(quality, pieceQuality == null ? Quality.REGULAR : pieceQuality);
        }
        Quality dishQuality = quality == null ? Quality.REGULAR : quality;
        ItemStack result = new ItemStack(donburi
                ? (dishQuality == Quality.POOR ? ModItems.BROKEN_KAISENDON.get() : ModItems.KAISENDON.get())
                : (dishQuality == Quality.POOR ? ModItems.BROKEN_SASHIMI.get() : ModItems.SASHIMI.get()));
        result.set(ModDataComponents.INGREDIENTS,
                new IngredientListData(ingredientIds.stream().map(Ingredient::new).toList()));
        result.set(ModDataComponents.QUALITY, new QualityData(dishQuality));
        DishFood.apply(result);
        if (donburi) {
            result.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                    Component.translatable(KaisendonNaming.translationKey(
                            KaisendonNaming.nameKey(ingredientIds))));
        }
        return result;
    }

    private static boolean isAssembled(ItemStack stack, Item good, Item broken) {
        return !stack.isEmpty() && (stack.is(good) || stack.is(broken));
    }

    private static void expand(ItemStack dish, List<ItemStack> pieces) {
        Quality quality = ModDataComponents.getQuality(dish);
        for (Ingredient ingredient : ModDataComponents.getIngredients(dish)) {
            ItemStack virtual = new ItemStack(ModItems.SASHIMI_PIECE.get());
            virtual.set(ModDataComponents.INGREDIENTS,
                    new IngredientListData(List.of(ingredient)));
            virtual.set(ModDataComponents.QUALITY, new QualityData(quality));
            pieces.add(virtual);
        }
    }
}
