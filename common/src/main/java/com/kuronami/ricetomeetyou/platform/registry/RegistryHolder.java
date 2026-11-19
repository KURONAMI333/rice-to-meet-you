package com.kuronami.ricetomeetyou.platform.registry;

import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;

public interface RegistryHolder<T> extends Supplier<T> {

    ResourceLocation getId();

    @Override
    T get();
}
