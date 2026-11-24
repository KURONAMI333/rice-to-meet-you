package com.kuronami.ricetomeetyou.platform.registry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
//? if >=1.21.11 {
/* import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NeoForgeRegistrationProvider<T> implements RegistrationProvider<T> {

    private static final List<NeoForgeRegistrationProvider<?>> ALL = new ArrayList<>();

    private final DeferredRegister<T> deferredRegister;
    private final ResourceKey<? extends Registry<T>> registryKey;
    private final List<RegistryHolder<T>> entries = new ArrayList<>();
    private final Collection<RegistryHolder<T>> entriesView = Collections.unmodifiableCollection(entries);

    private NeoForgeRegistrationProvider(ResourceKey<? extends Registry<T>> registryKey, String modid) {
        this.deferredRegister = DeferredRegister.create(registryKey, modid);
        this.registryKey = registryKey;
        synchronized (ALL) {
            ALL.add(this);
        }
    }

    @Override
    public <R extends T> RegistryHolder<R> register(String name, Supplier<R> factory) {
        final DeferredHolder<T, R> deferred;
        //? if >=26.3 {
        /* if (net.minecraft.core.registries.Registries.BLOCK.equals(this.registryKey)) {
            deferred = this.deferredRegister.register(name, id -> {
                PendingBlockId.set(id);
                try {
                    return factory.get();
                } finally {
                    PendingBlockId.clear();
                }
            });
        } else if (net.minecraft.core.registries.Registries.ITEM.equals(this.registryKey)) {
            deferred = this.deferredRegister.register(name, id -> {
                PendingItemId.set(id);
                try {
                    return factory.get();
                } finally {
                    PendingItemId.clear();
                }
            });
        } else {
            deferred = this.deferredRegister.register(name, factory);
        }
        *///?} else {
        deferred = this.deferredRegister.register(name, factory);
        //?}
        final RegistryHolder<R> holder = new Holder<>(deferred);
        @SuppressWarnings("unchecked")
        final RegistryHolder<T> upcast = (RegistryHolder<T>) holder;
        this.entries.add(upcast);
        return holder;
    }

    @Override
    public Collection<RegistryHolder<T>> getEntries() {
        return this.entriesView;
    }

    public static void registerAll(IEventBus bus) {
        synchronized (ALL) {
            for (final NeoForgeRegistrationProvider<?> provider : ALL) {
                provider.deferredRegister.register(bus);
            }
        }
    }

    private record Holder<T>(DeferredHolder<? super T, T> deferred) implements RegistryHolder<T> {

        @Override
        public T get() {
            return this.deferred.get();
        }

        @Override
        //? if >=1.21.11 {
        /* public Identifier getId() {
        *///?} else {
        public ResourceLocation getId() {
        //?}
            return this.deferred.getId();
        }
    }

    public static final class Factory implements RegistrationProvider.Factory {

        @Override
        public <T> RegistrationProvider<T> create(ResourceKey<? extends Registry<T>> registryKey, String modid) {
            return new NeoForgeRegistrationProvider<>(registryKey, modid);
        }
    }
}
