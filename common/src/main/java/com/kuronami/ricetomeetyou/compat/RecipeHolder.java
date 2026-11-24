//? if <1.21 {
package com.kuronami.ricetomeetyou.compat;

import net.minecraft.resources.ResourceLocation;

/** 1.20.1 には RecipeHolder が無い。レシピ ID と本体の組として同じ形を提供する。 */
public record RecipeHolder<T>(ResourceLocation id, T value) {
}
//?} else {
/*package com.kuronami.ricetomeetyou.compat;

public final class RecipeHolder<T> {
}
*///?}
