package com.kuronami.ricetomeetyou.mixin;

//? if >=26.1 {
/*import com.mojang.datafixers.util.Either;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;
import java.util.function.Consumer;

@Mixin(Ingredient.class)
public abstract class EmptyIngredientMixin {

    @Redirect(method = "<init>", at = @At(value = "INVOKE",
            target = "Lcom/mojang/datafixers/util/Either;ifRight(Ljava/util/function/Consumer;)Lcom/mojang/datafixers/util/Either;"))
    @SuppressWarnings({"rawtypes", "unchecked"})
    private Either riceToMeetYou$allowEmpty(Either instance, Consumer consumer) {
        Object right = instance.right().orElse(null);
        if (right instanceof List<?> list && list.isEmpty()) {
            return instance;
        }
        return (Either) instance.ifRight(consumer);
    }
}
*///?}
