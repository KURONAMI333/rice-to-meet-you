package com.kuronami.ricetomeetyou.dish;

import java.util.ArrayList;
import java.util.List;

import com.kuronami.ricetomeetyou.prep.PrepTags;
import com.kuronami.ricetomeetyou.prep.SashimiRules;
import com.kuronami.ricetomeetyou.quality.Quality;
import com.kuronami.ricetomeetyou.quality.QualityRules;
import com.kuronami.ricetomeetyou.register.ModDataComponents;
import com.kuronami.ricetomeetyou.register.ModItems;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * 皿の刺身、丼の海鮮丼とちらし寿司を、載せた具の列を持つ料理アイテムへ組み立てる。
 *
 * <p>丼は既定で海鮮丼になる。器のメニューでちらし寿司を選んだ時（または既にちらしが載っている時）は、
 * 酢飯の上に好きな具を並べたちらし寿司になる（DESIGN 4.6.7「具を自分で好きに並べる料理」）。
 * ちらしは酢飯だけで作り、普通のご飯や海鮮丼が混じると組み立てない。
 */
public final class VariableDishAssembly {

    private VariableDishAssembly() {
    }

    public static ItemStack assemble(String vesselId, List<ItemStack> placed) {
        return assemble(vesselId, placed, "");
    }

    /** 器で選ばれている料理（{@code selectedDish}、未選択は空）を見て組み立てる。 */
    public static ItemStack assemble(String vesselId, List<ItemStack> placed, String selectedDish) {
        if (placed.isEmpty()) {
            return ItemStack.EMPTY;
        }
        boolean donburi = "donburi".equals(vesselId);
        if (!donburi && !"plate".equals(vesselId)) {
            return ItemStack.EMPTY;
        }
        boolean hasSushiRice = placed.stream().anyMatch(PrepTags::isSushiRice);
        boolean hasPlainRice = placed.stream()
                .anyMatch(stack -> PrepTags.isCookedRice(stack) && !PrepTags.isSushiRice(stack));
        boolean hasChirashi = placed.stream().anyMatch(stack -> stack.is(ModItems.CHIRASHI.get()));
        boolean hasKaisendon = placed.stream().anyMatch(stack -> stack.is(ModItems.KAISENDON.get()));
        if (hasSushiRice && hasPlainRice) {
            return ItemStack.EMPTY;
        }
        boolean chirashi = donburi && (DishCatalog.CHIRASHI.id().equals(selectedDish)
                || hasChirashi
                || (hasSushiRice && !hasKaisendon));
        List<ItemStack> pieces = new ArrayList<>();
        int rice = 0;
        for (ItemStack stack : placed) {
            if (SashimiRules.isPiece(stack)) {
                pieces.add(stack);
            } else if (stack.is(ModItems.CHIRASHI.get())) {
                if (!chirashi) {
                    return ItemStack.EMPTY;
                }
                rice++;
                expand(stack, pieces);
            } else if (stack.is(ModItems.KAISENDON.get())) {
                if (!donburi || chirashi) {
                    return ItemStack.EMPTY;
                }
                rice++;
                expand(stack, pieces);
            } else if (stack.is(ModItems.SASHIMI.get())) {
                expand(stack, pieces);
            } else if (donburi && (PrepTags.isCookedRice(stack) || PrepTags.isSushiRice(stack))) {
                if (chirashi && !PrepTags.isSushiRice(stack)) {
                    return ItemStack.EMPTY;
                }
                if (!chirashi && PrepTags.isSushiRice(stack)) {
                    return ItemStack.EMPTY;
                }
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
        ItemStack result = new ItemStack(chirashi ? ModItems.CHIRASHI.get()
                : donburi ? ModItems.KAISENDON.get() : ModItems.SASHIMI.get());
        ModDataComponents.set(result, ModDataComponents.INGREDIENTS,
                new IngredientListData(ingredientIds.stream().map(Ingredient::new).toList()));
        DishFood.apply(result);
        if (donburi && !chirashi) {
            //? if >=1.21 {
            result.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
                    Component.translatable(KaisendonNaming.translationKey(
                            KaisendonNaming.nameKey(ingredientIds))));
            //?} else {
            /*result.setHoverName(Component.translatable(KaisendonNaming.translationKey(
                    KaisendonNaming.nameKey(ingredientIds))));
            *///?}
        }
        ModDataComponents.setQuality(result, dishQuality);
        return result;
    }

    private static void expand(ItemStack dish, List<ItemStack> pieces) {
        Quality quality = ModDataComponents.getQuality(dish);
        for (Ingredient ingredient : ModDataComponents.getIngredients(dish)) {
            ItemStack virtual = new ItemStack(ModItems.SASHIMI_PIECE.get());
            ModDataComponents.set(virtual, ModDataComponents.INGREDIENTS,
                    new IngredientListData(List.of(ingredient)));
            ModDataComponents.setQuality(virtual, quality);
            pieces.add(virtual);
        }
    }
}
