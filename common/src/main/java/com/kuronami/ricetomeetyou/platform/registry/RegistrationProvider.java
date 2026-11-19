package com.kuronami.ricetomeetyou.platform.registry;

import java.util.Collection;
import java.util.ServiceLoader;
import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface RegistrationProvider<T> {

    <R extends T> RegistryHolder<R> register(String name, Supplier<R> factory);

    Collection<RegistryHolder<T>> getEntries();

    static <T> RegistrationProvider<T> get(ResourceKey<? extends Registry<T>> registryKey, String modid) {
        return Factory.INSTANCE.create(registryKey, modid);
    }

    interface Factory {

        Factory INSTANCE = ServiceLoader.load(Factory.class).findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No RegistrationProvider.Factory implementation found (the loader implementation is missing from META-INF/services)"));

        <T> RegistrationProvider<T> create(ResourceKey<? extends Registry<T>> registryKey, String modid);
    }
}
