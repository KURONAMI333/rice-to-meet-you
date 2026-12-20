package com.kuronami.ricetomeetyou.platform.registry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.Registry;
//? if >=1.21.11 {
/*import net.minecraft.resources.Identifier;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}
import net.minecraft.resources.ResourceKey;

/**
 * 単体テスト専用の登録先。ローダーの実装が無い common のテストでも、{@code ModDataComponents} のように
 * 静的初期化で登録先を要求するクラスを読み込めるようにする。登録は覚えるだけで、レジストリへは入れない。
 */
public final class TestRegistrationProviderFactory implements RegistrationProvider.Factory {

    @Override
    public <T> RegistrationProvider<T> create(ResourceKey<? extends Registry<T>> registryKey, String modid) {
        return new RegistrationProvider<T>() {
            private final List<RegistryHolder<T>> entries = new ArrayList<>();

            @Override
            @SuppressWarnings("unchecked")
            public <R extends T> RegistryHolder<R> register(String name, Supplier<R> factory) {
                RegistryHolder<R> holder = new RegistryHolder<R>() {
                    //? if >=1.21.11 {
                    /*@Override
                    public Identifier getId() {
                        return Identifier.fromNamespaceAndPath(modid, name);
                    }
                    *///?} else {
                    @Override
                    public ResourceLocation getId() {
                        return com.kuronami.ricetomeetyou.compat.RL.of(modid, name);
                    }
                    //?}

                    @Override
                    public R get() {
                        return factory.get();
                    }
                };
                this.entries.add((RegistryHolder<T>) holder);
                return holder;
            }

            @Override
            public Collection<RegistryHolder<T>> getEntries() {
                return this.entries;
            }
        };
    }
}
