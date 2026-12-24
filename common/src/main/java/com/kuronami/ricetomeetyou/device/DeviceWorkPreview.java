package com.kuronami.ricetomeetyou.device;

import java.util.List;

import com.kuronami.ricetomeetyou.platform.RecipeQueries;
import com.kuronami.ricetomeetyou.register.ModRecipes;

//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21 {
import net.minecraft.world.item.crafting.CraftingInput;
//?} else {
/*import net.minecraft.world.SimpleContainer;
*///?}
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 手作業中の器具の見た目を完成形へ切り替えるための、クライアントでも安全なレシピ照合。
 * 入力スロットと器具の種類から一致する {@link DeviceRecipe} の結果アイテム ID を返す。
 * レシピが無い・レベルが無い・照合に失敗した場合は null を返し、例外を外へ出さない。
 */
public final class DeviceWorkPreview {

    private static Object cachedToken;
    private static String cachedKey = "";
    //? if >=1.21.11 {
    /*private static Identifier cachedResult;
    *///?} else {
    private static ResourceLocation cachedResult;
    //?}

    private DeviceWorkPreview() {
    }

    /** 一致するレシピの結果アイテム ID。無ければ null。 */
    //? if >=1.21.11 {
    /*public static Identifier resultItemId(DeviceBlockEntity device) {
    *///?} else {
    public static ResourceLocation resultItemId(DeviceBlockEntity device) {
    //?}
        if (device == null) {
            return null;
        }
        try {
            Level level = device.getLevel();
            if (level == null) {
                return null;
            }
            DeviceKind kind = device.deviceKind();
            if (kind == null) {
                return null;
            }
            ItemStack a = device.stackInSlot(DeviceBlockEntity.INPUT_A);
            ItemStack b = device.stackInSlot(DeviceBlockEntity.INPUT_B);
            ItemStack c = device.stackInSlot(DeviceBlockEntity.INPUT_C);
            if (a.isEmpty() && b.isEmpty() && c.isEmpty()) {
                return null;
            }
            Object token = RecipeQueries.token(level);
            String key = kind.name() + "|" + itemKey(a) + "|" + itemKey(b) + "|" + itemKey(c);
            if (token == cachedToken && key.equals(cachedKey)) {
                return cachedResult;
            }
            RecipeType<DeviceRecipe> type = recipeType(kind);
            if (type == null) {
                return null;
            }
            //? if >=1.21 {
            CraftingInput input = CraftingInput.of(3, 1, List.of(a, b, c));
            //?} else {
            /*SimpleContainer input = new SimpleContainer(3);
            input.setItem(0, a);
            input.setItem(1, b);
            input.setItem(2, c);
            *///?}
            var matches = RecipeQueries.allOf(level, type).stream()
                    .filter(holder -> holder.value().matches(input, level))
                    .sorted(java.util.Comparator.comparing(
                            holder -> !holder.value().usesOnlyItemIngredients()));
            var first = matches.findFirst();
            //? if >=1.21.11 {
            /*Identifier resolved = null;
            *///?} else {
            ResourceLocation resolved = null;
            //?}
            if (first.isPresent()) {
                ItemStack result = first.get().value().result();
                if (result != null && !result.isEmpty()) {
                    resolved = BuiltInRegistries.ITEM.getKey(result.getItem());
                }
            }
            cachedToken = token;
            cachedKey = key;
            cachedResult = resolved;
            return resolved;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static String itemKey(ItemStack stack) {
        return stack == null || stack.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private static RecipeType<DeviceRecipe> recipeType(DeviceKind kind) {
        return switch (kind) {
            case KAMA -> ModRecipes.KAMADO_TYPE.get();
            case SHIKOMI_DARU -> ModRecipes.FERMENTATION_TYPE.get();
            case SUSHI_OKE -> ModRecipes.SUSHI_MIXING_TYPE.get();
            case POT -> ModRecipes.POT_TYPE.get();
            case PAN -> ModRecipes.PAN_TYPE.get();
            case TAKOYAKI_PLATE -> ModRecipes.TAKOYAKI_TYPE.get();
            case FRYER -> ModRecipes.FRYER_TYPE.get();
            case GRILL -> ModRecipes.GRILL_TYPE.get();
            case STONE_MILL -> ModRecipes.GRINDING_TYPE.get();
            case DRYING_BASKET -> ModRecipes.DRYING_TYPE.get();
            case STEAMER -> ModRecipes.STEAMING_TYPE.get();
            case MORTAR -> ModRecipes.POUNDING_TYPE.get();
            case KAKIGORI_SHAVER -> ModRecipes.SHAVING_TYPE.get();
            case TAIYAKI_MOLD -> ModRecipes.TAIYAKI_TYPE.get();
        };
    }
}
