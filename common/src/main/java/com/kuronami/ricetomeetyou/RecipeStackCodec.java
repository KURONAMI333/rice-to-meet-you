package com.kuronami.ricetomeetyou;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.item.ItemStack;

public final class RecipeStackCodec {
    private RecipeStackCodec() {
    }

    // 26.x parses datapack recipes before default components are bound, so
    // ItemStack.CODEC rejects modded results ("does not have components yet")
    // and a plain "new ItemStack(holder, count)" throws "Components not bound
    // yet". Build a temporary stack with an empty component map, then rebuild it
    // with the real defaults when the recipe actually assembles output.
    //? if >=1.21.11 {
    /*private static final java.lang.reflect.Constructor<ItemStack> UNBOUND_STACK = unboundConstructor();

    private static java.lang.reflect.Constructor<ItemStack> unboundConstructor() {
        try {
            java.lang.reflect.Constructor<ItemStack> ctor = ItemStack.class.getDeclaredConstructor(
                    net.minecraft.core.Holder.class, int.class,
                    net.minecraft.core.component.PatchedDataComponentMap.class);
            ctor.setAccessible(true);
            return ctor;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static final Codec<ItemStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            net.minecraft.world.item.Item.CODEC.fieldOf("id").forGetter(ItemStack::typeHolder),
            Codec.INT.optionalFieldOf("count", 1).forGetter(ItemStack::getCount)
    ).apply(instance, (item, count) -> {
        try {
            return UNBOUND_STACK.newInstance(item, count,
                    new net.minecraft.core.component.PatchedDataComponentMap(
                            net.minecraft.core.component.DataComponentMap.EMPTY));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }));

    public static ItemStack materialize(ItemStack template) {
        return template.isEmpty() ? ItemStack.EMPTY : new ItemStack(template.getItem(), template.getCount());
    }
    *///?} else {
    public static final Codec<ItemStack> CODEC = ItemStack.CODEC;

    public static ItemStack materialize(ItemStack template) {
        return template.copy();
    }
    //?}
}
